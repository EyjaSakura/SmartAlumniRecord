-- =============================================================================
-- 本地权限种子：帖子相关权限 + USER 角色绑定（仅本地 / 测试）
-- =============================================================================
-- 背景：本地库 tb_permission 几乎为空，USER 角色无任何权限绑定，
--       导致发帖等接口在 PermissionUtil 空 IN () 时报 SQL 语法错误 / 500。
-- 警告：请勿对线上库执行
-- =============================================================================

USE smart_alumni_db;

-- 1) 帖子模块权限（按 permission_code 幂等）
INSERT INTO tb_permission
  (parent_id, permission_code, permission_name, permission_type, url, method, description, sort_order, status, deleted)
VALUES
  (0, 'post', '帖子管理', 1, NULL, NULL, '帖子管理模块', 1, 1, 0),
  (0, 'post:create', '发布帖子', 2, '/api/community/posts', 'POST', '发布新帖子', 2, 1, 0),
  (0, 'post:update', '编辑帖子', 2, '/api/community/posts/*', 'PUT', '编辑帖子', 3, 1, 0),
  (0, 'post:delete', '删除帖子', 2, '/api/community/posts/*', 'DELETE', '删除帖子', 4, 1, 0),
  (0, 'post:like', '点赞帖子', 2, '/api/community/posts/*/like', 'POST', '点赞帖子', 5, 1, 0),
  (0, 'post:unlike', '取消点赞', 2, '/api/community/posts/*/like', 'DELETE', '取消点赞', 6, 1, 0),
  (0, 'post:share', '分享帖子', 2, '/api/community/posts/*/share', 'POST', '分享帖子', 7, 1, 0),
  (0, 'post:top', '置顶帖子', 2, '/api/community/posts/*/top', 'PUT', '置顶帖子', 8, 1, 0),
  (0, 'post:untop', '取消置顶', 2, '/api/community/posts/*/untop', 'PUT', '取消置顶', 9, 1, 0),
  (0, 'post:comment:publish', '发布评论', 2, '/api/community/posts/publish/comments', 'POST', '发布评论/回复', 10, 1, 0),
  (0, 'post:comment:like', '点赞评论', 2, '/api/community/posts/comments/*/like', 'POST', '点赞评论', 11, 1, 0),
  (0, 'post:comment:unlike', '取消评论点赞', 2, '/api/community/posts/comments/*/like', 'DELETE', '取消评论点赞', 12, 1, 0)
ON DUPLICATE KEY UPDATE
  permission_name = VALUES(permission_name),
  permission_type = VALUES(permission_type),
  url = VALUES(url),
  method = VALUES(method),
  description = VALUES(description),
  sort_order = VALUES(sort_order),
  status = 1,
  deleted = 0;

-- 回填 parent_id：子权限挂到 post
UPDATE tb_permission child
JOIN tb_permission parent ON parent.permission_code = 'post' AND parent.deleted = 0
SET child.parent_id = parent.id
WHERE child.permission_code IN (
  'post:create','post:update','post:delete','post:like','post:unlike','post:share',
  'post:top','post:untop','post:comment:publish','post:comment:like','post:comment:unlike'
) AND child.deleted = 0;

-- 2) 给 USER / STUDENT / ALUMNI 绑定普通用户可用的帖子权限
INSERT INTO tb_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM tb_role r
CROSS JOIN tb_permission p
WHERE r.role_code IN ('USER', 'STUDENT', 'ALUMNI')
  AND r.deleted = 0
  AND p.deleted = 0
  AND p.permission_code IN (
    'post', 'post:create', 'post:update', 'post:delete',
    'post:like', 'post:unlike', 'post:share',
    'post:comment:publish', 'post:comment:like', 'post:comment:unlike'
  )
  AND NOT EXISTS (
    SELECT 1 FROM tb_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 3) 管理角色额外拥有置顶等权限（含全部帖子权限）
INSERT INTO tb_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM tb_role r
CROSS JOIN tb_permission p
WHERE r.role_code IN ('SUPER_ADMIN', 'ADMIN', 'COLLEGE_ADMIN', 'TEACHER')
  AND r.deleted = 0
  AND p.deleted = 0
  AND p.permission_code LIKE 'post%'
  AND NOT EXISTS (
    SELECT 1 FROM tb_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
