package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.component.common.dto.recommend.PostCandidate;
import com.szu.alumni.component.common.dto.recommend.RankedPost;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.friend.FriendshipDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 精排服务
 * 对召回的候选帖子进行多维度打分和排序
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RankingService {

    private final VectorStoreService vectorStoreService;
    private final UserProfileService userProfileService;
    private final UserBehaviorService userBehaviorService;
    private final FriendshipDao friendshipDao;

    // 各维度权重配置
    private static final double VECTOR_WEIGHT = 0.30;      // 向量相似度权重 30%
    private static final double SOCIAL_WEIGHT = 0.25;      // 社交关系权重 25%
    private static final double QUALITY_WEIGHT = 0.20;     // 内容质量权重 20%
    private static final double TIME_WEIGHT = 0.15;        // 时效性权重 15%
    private static final double DIVERSITY_WEIGHT = 0.10;   // 多样性权重 10%

    // 时间衰减参数（小时）
    private static final double TIME_DECAY_HALF_LIFE = 48.0; // 48小时半衰期

    /**
     * 精排打分
     * 对候选帖子进行综合评分并排序
     * 
     * @param userId 用户ID
     * @param candidates 候选帖子列表
     * @return 排序后的帖子列表
     */
    public List<PostEntity> rankPosts(Long userId, List<PostCandidate> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return new ArrayList<>();
        }

        log.info("开始精排: userId={}, candidateCount={}", userId, candidates.size());
        long startTime = System.currentTimeMillis();

        try {
            // 1. 获取用户画像向量
            float[] userVector = userProfileService.buildUserInterestVector(userId);

            // 2. 获取好友ID集合
            Set<Long> friendIds = getFriendIds(userId);

            // 3. 获取用户已读帖子ID（只过滤VIEW行为，不过滤LIKE/COMMENT，保留正向信号）
            Set<Long> readPostIds = new HashSet<>(userBehaviorService.getUserReadPostIds(userId, 7));

            // 4. 并行计算每个候选的综合得分
            List<RankedPost> rankedPosts = candidates.parallelStream()
                .filter(candidate -> !readPostIds.contains(candidate.getPostId())) // 过滤已浏览
                .filter(candidate -> !userId.equals(candidate.getPost().getUserId())) // 过滤用户自己发布的帖子
                .map(candidate -> {
                    PostEntity post = candidate.getPost();
                    
                    // 计算各维度得分
                    double vectorScore = calculateVectorSimilarity(userVector, post) * VECTOR_WEIGHT;
                    double socialScore = calculateSocialScore(post, friendIds) * SOCIAL_WEIGHT;
                    double qualityScore = calculateQualityScore(post) * QUALITY_WEIGHT;
                    double timeScore = calculateTimeScore(post) * TIME_WEIGHT;
                    double diversityScore = calculateDiversityScore(post) * DIVERSITY_WEIGHT;

                    // 综合得分
                    double totalScore = vectorScore + socialScore + qualityScore 
                                      + timeScore + diversityScore;

                    // 构建得分详情
                    RankedPost.ScoreDetail scoreDetail = RankedPost.ScoreDetail.builder()
                        .vectorScore(vectorScore)
                        .socialScore(socialScore)
                        .qualityScore(qualityScore)
                        .timeScore(timeScore)
                        .diversityScore(diversityScore)
                        .build();

                    return RankedPost.builder()
                        .post(post)
                        .score(totalScore)
                        .recallType(candidate.getRecallType())
                        .scoreDetail(scoreDetail)
                        .build();
                })
                .sorted(Comparator.comparing(RankedPost::getScore).reversed()) // 按得分降序
                .collect(Collectors.toList());

            // 5. 多样性打散
            List<RankedPost> diversified = diversifyResults(rankedPosts);

            // 6. 提取帖子实体
            List<PostEntity> result = diversified.stream()
                .map(RankedPost::getPost)
                .collect(Collectors.toList());

            long costTime = System.currentTimeMillis() - startTime;
            log.info("精排完成: userId={}, resultCount={}, costTime={}ms", 
                userId, result.size(), costTime);

            return result;

        } catch (Exception e) {
            log.error("精排失败: userId={}", userId, e);
            // 降级：返回原始候选列表
            return candidates.stream()
                .map(PostCandidate::getPost)
                .collect(Collectors.toList());
        }
    }

    /**
     * 计算向量相似度得分
     * 使用余弦相似度衡量用户兴趣与帖子内容的匹配度
     * 
     * @param userVector 用户兴趣向量
     * @param post 帖子
     * @return 相似度得分 [0, 1]
     */
    private double calculateVectorSimilarity(float[] userVector, PostEntity post) {
        try {
            // 获取帖子向量
            float[] postVector = vectorStoreService.getPostVector(post.getId());
            
            if (postVector == null || userVector == null) {
                return 0.0;
            }

            // 计算余弦相似度
            double similarity = VectorUtil.cosineSimilarity(userVector, postVector);
            
            // 归一化到 [0, 1]
            return (similarity + 1.0) / 2.0;

        } catch (Exception e) {
            log.error("计算向量相似度失败: postId={}", post.getId(), e);
            return 0.0;
        }
    }

    /**
     * 计算社交关系得分
     * 直接好友发布得满分1.0，有共同好友则按共同好友数线性衰减，无关系则为0
     *
     * @param post      帖子
     * @param friendIds 当前用户的好友ID集合
     * @return 社交得分 [0, 1]
     */
    private double calculateSocialScore(PostEntity post, Set<Long> friendIds) {
        try {
            Long authorId = post.getUserId();

            // 直接好友发布，得分最高
            if (friendIds.contains(authorId)) {
                return 1.0;
            }

            // 计算与帖子作者的共同好友数：
            // 获取帖子作者的好友列表，与当前用户好友列表取交集
            List<FriendshipEntity> authorFriendships = friendshipDao.getFriendList(authorId);
            if (authorFriendships == null || authorFriendships.isEmpty()) {
                return 0.0;
            }

            // 统计共同好友数量（交集大小）
            long commonFriendCount = authorFriendships.stream()
                    .map(FriendshipEntity::getFriendId)
                    .filter(friendIds::contains)
                    .count();

            if (commonFriendCount == 0) {
                return 0.0;
            }

            // 共同好友越多得分越高，上限0.8（留0.2与直接好友区分）
            // 公式：min(commonCount / 10, 0.8)，即10个共同好友时达到上限
            return Math.min(commonFriendCount / 10.0, 0.8);

        } catch (Exception e) {
            log.error("计算社交得分失败: postId={}", post.getId(), e);
            return 0.0;
        }
    }

    /**
     * 计算内容质量得分
     * 基于点赞、评论、分享等互动指标
     * 
     * @param post 帖子
     * @return 质量得分 [0, 1]
     */
    private double calculateQualityScore(PostEntity post) {
        try {
            // 获取互动数据
            int likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
            int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
            int shareCount = post.getShareCount() != null ? post.getShareCount() : 0;

            // 计算互动得分（加权）
            double engagementScore = likeCount * 1.0 
                                   + commentCount * 2.0 
                                   + shareCount * 3.0;

            // 归一化（使用对数缩放，避免头部效应）
            double normalizedScore = Math.log1p(engagementScore) / Math.log1p(100.0);
            
            // 限制在 [0, 1] 范围
            return Math.min(normalizedScore, 1.0);

        } catch (Exception e) {
            log.error("计算质量得分失败: postId={}", post.getId(), e);
            return 0.0;
        }
    }

    /**
     * 计算时效性得分
     * 使用指数衰减函数，新帖子获得更高分数
     * 
     * @param post 帖子
     * @return 时效性得分 [0, 1]
     */
    private double calculateTimeScore(PostEntity post) {
        try {
            if (post.getCreateTime() == null) {
                return 0.0;
            }

            // 计算发布时间距今的小时数
            long hoursSinceCreation = ChronoUnit.HOURS.between(
                post.getCreateTime(), 
                LocalDateTime.now()
            );

            // 指数衰减函数: e^(-t/λ)
            // λ = TIME_DECAY_HALF_LIFE（半衰期）
            double decayScore = Math.exp(-hoursSinceCreation / TIME_DECAY_HALF_LIFE);

            return Math.max(0.0, Math.min(1.0, decayScore));

        } catch (Exception e) {
            log.error("计算时效性得分失败: postId={}", post.getId(), e);
            return 0.0;
        }
    }

    /**
     * 计算多样性得分
     * 这里返回固定值，实际的多样性在打散阶段处理
     * 
     * @param post 帖子
     * @return 多样性得分
     */
    private double calculateDiversityScore(PostEntity post) {
        // 多样性主要在打散阶段处理
        // 这里可以根据帖子类型给予不同的基础分
        return 0.5;
    }

    /**
     * 多样性打散
     * 避免连续推荐相同作者或相同标签的帖子
     * 
     * @param rankedPosts 排序后的帖子列表
     * @return 打散后的列表
     */
    private List<RankedPost> diversifyResults(List<RankedPost> rankedPosts) {
        if (rankedPosts == null || rankedPosts.size() <= 3) {
            return rankedPosts;
        }

        try {
            List<RankedPost> result = new ArrayList<>();

            for (RankedPost rankedPost : rankedPosts) {
                PostEntity post = rankedPost.getPost();
                Long authorId = post.getUserId();
                String postType = post.getPostType();

                // 检查最近3个帖子的作者和类型多样性
                if (result.size() >= 3) {
                    // 获取最近3个帖子（直接从列表取子列表）
                    List<RankedPost> recent3 = result.subList(result.size() - 3, result.size());

                    // 统计最近3个帖子中与当前帖子同一作者的数量
                    // 注意：不能用Set统计，因为Set会去重导致无法正确计数
                    long sameAuthorCount = recent3.stream()
                        .filter(p -> p.getPost().getUserId().equals(authorId))
                        .count();

                    // 如果最近3个帖子中已经有2个来自同一作者，跳过当前帖子
                    if (sameAuthorCount >= 2) {
                        continue; // 跳过，保证作者多样性
                    }

                    // 收集最近3个帖子的类型（用Set去重，仅判断是否全部为同一类型）
                    Set<String> recentTypes = recent3.stream()
                        .map(p -> p.getPost().getPostType())
                        .collect(Collectors.toSet());

                    // 如果最近3个帖子都是同一类型，且当前帖子也是该类型，跳过
                    if (recentTypes.size() == 1 && recentTypes.contains(postType)) {
                        continue; // 跳过，保证类型多样性
                    }
                }

                result.add(rankedPost);
            }

            log.debug("多样性打散: 原始={}, 打散后={}", rankedPosts.size(), result.size());
            return result;

        } catch (Exception e) {
            log.error("多样性打散失败", e);
            return rankedPosts;
        }
    }

    /**
     * 获取用户好友ID集合
     * 
     * @param userId 用户ID
     * @return 好友ID集合
     */
    private Set<Long> getFriendIds(Long userId) {
        try {
            List<FriendshipEntity> friendships = friendshipDao.getFriendList(userId);
            
            if (friendships == null || friendships.isEmpty()) {
                return new HashSet<>();
            }

            return friendships.stream()
                .map(FriendshipEntity::getFriendId)
                .collect(Collectors.toSet());

        } catch (Exception e) {
            log.error("获取好友列表失败: userId={}", userId, e);
            return new HashSet<>();
        }
    }

    /**
     * 批量精排（带分页支持）
     * 
     * @param userId 用户ID
     * @param candidates 候选列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页后的帖子列表
     */
    public List<PostEntity> rankPostsWithPaging(Long userId, List<PostCandidate> candidates, 
                                                 int pageNum, int pageSize) {
        // 1. 全量精排
        List<PostEntity> allRanked = rankPosts(userId, candidates);

        // 2. 分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, allRanked.size());

        if (start >= allRanked.size()) {
            return new ArrayList<>();
        }

        return allRanked.subList(start, end);
    }
}
