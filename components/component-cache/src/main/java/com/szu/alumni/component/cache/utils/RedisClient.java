package com.szu.alumni.component.cache.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.script.LuaScriptLoader;
import com.szu.alumni.framework.base.util.JsonUtil;
import com.szu.alumni.framework.redis.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Redis客户端封装
 * 提供基于Json序列化的通用缓存读写能力
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisClient {

    private final RedisUtil redisUtil;
    private final LuaScriptLoader luaScriptLoader;

    /**
     * 设置缓存（永久）
     *
     * @param key   缓存键
     * @param value 缓存值，支持任意类型
     * @param <T>   泛型类型
     * @return 是否设置成功
     */
    public <T> Boolean set(String key, T value) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化对象，保证Redis中统一存储为字符串
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用底层RedisUtil执行写入操作
            return Boolean.TRUE.equals(redisUtil.set(key, jsonValue));
        } catch (Exception e) {
            log.error("Redis set失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置缓存（带过期时间）
     *
     * @param key   缓存键
     * @param value 缓存值
     * @param time  过期时间（秒）
     * @param <T>   泛型类型
     * @return 是否设置成功
     */
    public <T> Boolean set(String key, T value, long time) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化对象，确保数据格式一致
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用RedisUtil写入并设置过期时间
            return Boolean.TRUE.equals(redisUtil.set(key, jsonValue, time));
        } catch (Exception e) {
            log.error("Redis set失败(带过期), key: {}, time: {}", key, time, e);
            return false;
        }
    }

    /**
     * 获取缓存并转换为指定类型
     *
     * @param key   缓存键
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 解析后的对象
     */
    public <T> T get(String key, Class<T> clazz) {
        try {
            // 调用RedisUtil读取原始数据
            Object cacheValue = redisUtil.get(key);
            if (cacheValue == null) {
                return null;
            }
            if (clazz.isInstance(cacheValue)) {
                return clazz.cast(cacheValue);
            }
            if (cacheValue instanceof String stringValue) {
                // 使用JsonUtil反序列化为指定类型
                return JsonUtil.fromJson(stringValue, clazz);
            }
            return null;
        } catch (Exception e) {
            log.error("Redis get失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存并转换为复杂类型
     *
     * @param key           缓存键
     * @param typeReference 类型引用
     * @param <T>           泛型类型
     * @return 解析后的对象
     */
    public <T> T get(String key, TypeReference<T> typeReference) {
        try {
            // 调用RedisUtil读取原始数据
            Object cacheValue = redisUtil.get(key);
            if (cacheValue == null) {
                return null;
            }
            if (cacheValue instanceof String stringValue) {
                // 使用JsonUtil反序列化为复杂类型
                return JsonUtil.fromJson(stringValue, typeReference);
            }
            return null;
        } catch (Exception e) {
            log.error("Redis get复杂类型失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 设置缓存（仅当Key不存在）
     *
     * @param key   缓存键
     * @param value 缓存值
     * @param <T>   泛型类型
     * @return 是否设置成功
     */
    public <T> Boolean setIfAbsent(String key, T value) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化对象，保证幂等写入
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用RedisUtil执行setIfAbsent逻辑
            return Boolean.TRUE.equals(redisUtil.setIfAbsent(key, jsonValue));
        } catch (Exception e) {
            log.error("Redis setIfAbsent失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置缓存（仅当Key不存在并指定过期时间）
     *
     * @param key   缓存键
     * @param value 缓存值
     * @param time  过期时间（秒）
     * @param <T>   泛型类型
     * @return 是否设置成功
     */
    public <T> Boolean setIfAbsent(String key, T value, long time) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化对象，避免直接存储对象引用
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用RedisUtil执行setIfAbsent并设置过期时间
            return Boolean.TRUE.equals(redisUtil.setIfAbsent(key, jsonValue, time));
        } catch (Exception e) {
            log.error("Redis setIfAbsent失败(带过期), key: {}, time: {}", key, time, e);
            return false;
        }
    }

    /**
     * 批量设置缓存
     *
     * @param data 键值对数据
     * @param <T>  泛型类型
     * @return 是否成功
     */
    public <T> Boolean multiSet(Map<String, T> data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        try {
            // 将对象序列化为JSON字符串存储
            Map<String, Object> jsonMap = new HashMap<>();
            for (Map.Entry<String, T> entry : data.entrySet()) {
                // 使用JsonUtil序列化每一个对象
                String jsonValue = JsonUtil.toJson(entry.getValue());
                if (jsonValue != null) {
                    jsonMap.put(entry.getKey(), jsonValue);
                }
            }
            if (jsonMap.isEmpty()) {
                return false;
            }
            // 调用RedisUtil执行批量写入
            return Boolean.TRUE.equals(redisUtil.multiSet(jsonMap));
        } catch (Exception e) {
            log.error("Redis multiSet失败, data size: {}", data.size(), e);
            return false;
        }
    }

    /**
     * 批量获取缓存
     *
     * @param keys  键集合
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 对象列表
     */
    public <T> List<T> multiGet(Collection<String> keys, Class<T> clazz) {
        if (keys == null || keys.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            // 调用RedisUtil执行批量读取
            List<Object> values = redisUtil.multiGet(keys);
            List<T> result = new ArrayList<>();
            if (values == null) {
                return result;
            }
            for (Object value : values) {
                if (value instanceof String stringValue) {
                    // 使用JsonUtil反序列化每一个元素
                    T parsed = JsonUtil.fromJson(stringValue, clazz);
                    if (parsed != null) {
                        result.add(parsed);
                    }
                } else if (clazz.isInstance(value)) {
                    result.add(clazz.cast(value));
                }
            }
            return result;
        } catch (Exception e) {
            log.error("Redis multiGet失败, keys size: {}", keys.size(), e);
            return new ArrayList<>();
        }
    }

    /**
     * 设置Hash字段
     *
     * @param key   Hash键
     * @param item  字段名
     * @param value 字段值
     * @param <T>   泛型类型
     * @return 是否成功
     */
    public <T> Boolean hset(String key, String item, T value) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化Hash字段，保证跨语言兼容
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用RedisUtil写入Hash字段
            return Boolean.TRUE.equals(redisUtil.hset(key, item, jsonValue));
        } catch (Exception e) {
            log.error("Redis hset失败, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    /**
     * 设置Hash字段并指定过期时间
     *
     * @param key   Hash键
     * @param item  字段名
     * @param value 字段值
     * @param time  过期时间（秒）
     * @param <T>   泛型类型
     * @return 是否成功
     */
    public <T> Boolean hset(String key, String item, T value, long time) {
        if (value == null) {
            return false;
        }
        try {
            // 使用JsonUtil序列化Hash字段，避免直接存储对象
            String jsonValue = JsonUtil.toJson(value);
            if (jsonValue == null) {
                return false;
            }
            // 调用RedisUtil写入Hash字段并设置过期时间
            return Boolean.TRUE.equals(redisUtil.hset(key, item, jsonValue, time));
        } catch (Exception e) {
            log.error("Redis hset失败(带过期), key: {}, item: {}, time: {}", key, item, time, e);
            return false;
        }
    }

    /**
     * 获取Hash字段
     *
     * @param key   Hash键
     * @param item  字段名
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 字段值
     */
    public <T> T hget(String key, String item, Class<T> clazz) {
        try {
            // 调用RedisUtil读取Hash字段
            Object value = redisUtil.hget(key, item);
            if (value == null) {
                return null;
            }
            if (clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            if (value instanceof String stringValue) {
                // 使用JsonUtil反序列化字段值
                return JsonUtil.fromJson(stringValue, clazz);
            }
            return null;
        } catch (Exception e) {
            log.error("Redis hget失败, key: {}, item: {}", key, item, e);
            return null;
        }
    }

    /**
     * 获取Hash字段（复杂类型）
     *
     * @param key           Hash键
     * @param item          字段名
     * @param typeReference 类型引用
     * @param <T>           泛型类型
     * @return 字段值
     */
    public <T> T hget(String key, String item, TypeReference<T> typeReference) {
        try {
            // 调用RedisUtil读取Hash字段
            Object value = redisUtil.hget(key, item);
            if (value == null) {
                return null;
            }
            if (value instanceof String stringValue) {
                // 使用JsonUtil反序列化复杂类型字段
                return JsonUtil.fromJson(stringValue, typeReference);
            }
            return null;
        } catch (Exception e) {
            log.error("Redis hget复杂类型失败, key: {}, item: {}", key, item, e);
            return null;
        }
    }

    /**
     * 批量设置Hash字段
     *
     * @param key Hash键
     * @param map 字段数据
     * @param <T> 泛型类型
     * @return 是否成功
     */
    public <T> Boolean hmset(String key, Map<String, T> map) {
        if (map == null || map.isEmpty()) {
            return false;
        }
        try {
            // 将字段序列化为JSON字符串
            Map<String, Object> jsonMap = new HashMap<>();
            for (Map.Entry<String, T> entry : map.entrySet()) {
                // 使用JsonUtil序列化每一个字段值
                String jsonValue = JsonUtil.toJson(entry.getValue());
                if (jsonValue != null) {
                    jsonMap.put(entry.getKey(), jsonValue);
                }
            }
            if (jsonMap.isEmpty()) {
                return false;
            }
            // 调用RedisUtil批量设置Hash字段
            return Boolean.TRUE.equals(redisUtil.hmset(key, jsonMap));
        } catch (Exception e) {
            log.error("Redis hmset失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 批量设置Hash字段并指定过期时间
     *
     * @param key  Hash键
     * @param map  字段数据
     * @param time 过期时间（秒）
     * @param <T>  泛型类型
     * @return 是否成功
     */
    public <T> Boolean hmset(String key, Map<String, T> map, long time) {
        if (map == null || map.isEmpty()) {
            return false;
        }
        try {
            // 将字段序列化为JSON字符串
            Map<String, Object> jsonMap = new HashMap<>();
            for (Map.Entry<String, T> entry : map.entrySet()) {
                // 使用JsonUtil序列化每一个字段值
                String jsonValue = JsonUtil.toJson(entry.getValue());
                if (jsonValue != null) {
                    jsonMap.put(entry.getKey(), jsonValue);
                }
            }
            if (jsonMap.isEmpty()) {
                return false;
            }
            // 调用RedisUtil批量设置Hash字段并设置过期
            return Boolean.TRUE.equals(redisUtil.hmset(key, jsonMap, time));
        } catch (Exception e) {
            log.error("Redis hmset失败(带过期), key: {}, time: {}", key, time, e);
            return false;
        }
    }

    /**
     * 获取Hash全部字段并转换类型
     *
     * @param key   Hash键
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 字段值映射
     */
    public <T> Map<String, T> hmget(String key, Class<T> clazz) {
        try {
            // 调用RedisUtil获取所有字段
            Map<Object, Object> rawMap = redisUtil.hmget(key);
            Map<String, T> result = new HashMap<>();
            if (rawMap == null || rawMap.isEmpty()) {
                return result;
            }
            for (Map.Entry<Object, Object> entry : rawMap.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String stringValue) {
                    // 使用JsonUtil反序列化字段值
                    T parsed = JsonUtil.fromJson(stringValue, clazz);
                    if (parsed != null) {
                        result.put(String.valueOf(entry.getKey()), parsed);
                    }
                } else if (clazz.isInstance(value)) {
                    result.put(String.valueOf(entry.getKey()), clazz.cast(value));
                }
            }
            return result;
        } catch (Exception e) {
            log.error("Redis hmget失败, key: {}", key, e);
            return new HashMap<>();
        }
    }

    /**
     * 删除Hash字段
     *
     * @param key  Hash键
     * @param item 字段名
     */
    public void hdel(String key, String... item) {
        try {
            // 调用RedisUtil删除Hash字段
            redisUtil.hdel(key, (Object[]) item);
        } catch (Exception e) {
            log.error("Redis hdel失败, key: {}, items: {}", key, Arrays.toString(item), e);
        }
    }

    /**
     * 向Set集合添加元素
     *
     * @param key    Set键
     * @param values 元素集合
     * @param <T>    泛型类型
     * @return 新增元素数量
     */
    public <T> Long sset(String key, Collection<T> values) {
        if (values == null || values.isEmpty()) {
            return 0L;
        }
        try {
            // 使用JsonUtil序列化集合元素
            List<String> jsonValues = new ArrayList<>();
            for (T value : values) {
                String jsonValue = JsonUtil.toJson(value);
                if (jsonValue != null) {
                    jsonValues.add(jsonValue);
                }
            }
            if (jsonValues.isEmpty()) {
                return 0L;
            }
            // 调用RedisUtil写入Set集合
            return redisUtil.sset(key, jsonValues.toArray());
        } catch (Exception e) {
            log.error("Redis sset失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 向Set集合添加元素并设置过期时间
     *
     * @param key    Set键
     * @param values 元素集合
     * @param time   过期时间（秒）
     * @param <T>    泛型类型
     * @return 新增元素数量
     */
    public <T> Long sset(String key, Collection<T> values, long time) {
        if (values == null || values.isEmpty()) {
            return 0L;
        }
        try {
            // 使用JsonUtil序列化集合元素
            List<String> jsonValues = new ArrayList<>();
            for (T value : values) {
                String jsonValue = JsonUtil.toJson(value);
                if (jsonValue != null) {
                    jsonValues.add(jsonValue);
                }
            }
            if (jsonValues.isEmpty()) {
                return 0L;
            }
            // 调用RedisUtil写入Set集合并设置过期时间
            return redisUtil.sset(key, time, jsonValues.toArray());
        } catch (Exception e) {
            log.error("Redis sset失败(带过期), key: {}, time: {}", key, time, e);
            return 0L;
        }
    }

    /**
     * 获取Set集合并转换为指定类型
     *
     * @param key   Set键
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 元素集合
     */
    public <T> Set<T> sget(String key, Class<T> clazz) {
        try {
            // 调用RedisUtil读取Set集合
            Set<Object> rawSet = redisUtil.sget(key);
            Set<T> result = new HashSet<>();
            if (rawSet == null || rawSet.isEmpty()) {
                return result;
            }
            for (Object value : rawSet) {
                if (value instanceof String stringValue) {
                    // 使用JsonUtil反序列化集合元素
                    T parsed = JsonUtil.fromJson(stringValue, clazz);
                    if (parsed != null) {
                        result.add(parsed);
                    }
                } else if (clazz.isInstance(value)) {
                    result.add(clazz.cast(value));
                } else if (value instanceof Number numberValue && Number.class.isAssignableFrom(clazz)) {
                    T converted = convertNumberByReflection(numberValue, clazz);
                    if (converted != null) {
                        result.add(converted);
                    }
                }
            }
            return result;
        } catch (Exception e) {
            log.error("Redis sget失败, key: {}", key, e);
            return new HashSet<>();
        }
    }

    /**
     * Number 类型之间的精确转换
     * 支持常见的数字类型：Long, Integer, Double, Float, Short, Byte
     *
     * @param numberValue 原始 Number 值
     * @param clazz       目标类型
     * @param <T>         泛型类型
     * @return 转换后的对象，不支持的类型返回 null
     */
    @SuppressWarnings("unchecked")
    private <T> T convertNumberByReflection(Number numberValue, Class<T> clazz) {
        // 1. 转换为 Long
        if (clazz == Long.class) {
            return (T) Long.valueOf(numberValue.longValue());
        }
        
        // 2. 转换为 Integer
        if (clazz == Integer.class) {
            return (T) Integer.valueOf(numberValue.intValue());
        }
        
        // 3. 转换为 Double
        if (clazz == Double.class) {
            return (T) Double.valueOf(numberValue.doubleValue());
        }
        
        // 4. 转换为 Float
        if (clazz == Float.class) {
            return (T) Float.valueOf(numberValue.floatValue());
        }
        
        // 5. 转换为 Short
        if (clazz == Short.class) {
            return (T) Short.valueOf(numberValue.shortValue());
        }
        
        // 6. 转换为 Byte
        if (clazz == Byte.class) {
            return (T) Byte.valueOf(numberValue.byteValue());
        }
        
        // 7. 不支持的类型
        log.warn("不支持的 Number 类型转换: {} → {}", 
                numberValue.getClass().getSimpleName(), 
                clazz.getSimpleName());
        return null;
    }

    /**
     * 从Set集合中移除元素
     * 注意：如果Set中存储的是序列化后的JSON字符串，这里也需要序列化要删除的元素
     *
     * @param key    Set键
     * @param values 要移除的元素
     */
    public <T> void srem(String key, T... values) {
        try {
            if (values == null || values.length == 0) {
                return;
            }
            // 序列化要删除的元素（与sset存储时保持一致）
            List<String> jsonValues = new ArrayList<>();
            for (T value : values) {
                String jsonValue = JsonUtil.toJson(value);
                if (jsonValue != null) {
                    jsonValues.add(jsonValue);
                }
            }
            if (jsonValues.isEmpty()) {
                return;
            }
            // 调用RedisUtil从Set集合中移除元素
            redisUtil.srem(key, jsonValues.toArray());
        } catch (Exception e) {
            log.error("Redis srem失败, key: {}, values: {}", key, Arrays.toString(values), e);
        }
    }


    /**
     * 删除缓存
     *
     * @param keys 键集合
     */
    public void delete(String... keys) {
        try {
            // 调用RedisUtil删除指定Key
            redisUtil.del(keys);
        } catch (Exception e) {
            log.error("Redis delete失败, keys: {}", Arrays.toString(keys), e);
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 键集合
     */
    public void delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        try {
            // 调用RedisUtil批量删除Key
            redisUtil.delBatch(keys);
        } catch (Exception e) {
            log.error("Redis delete batch失败, keys size: {}", keys.size(), e);
        }
    }

    /**
     * 判断Key是否存在
     *
     * @param key 缓存键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        try {
            // 调用RedisUtil检查Key是否存在
            return redisUtil.hasKey(key);
        } catch (Exception e) {
            log.error("Redis hasKey失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置过期时间
     *
     * @param key  缓存键
     * @param time 过期时间（秒）
     * @return 是否成功
     */
    public Boolean expire(String key, long time) {
        try {
            // 调用RedisUtil设置Key的过期时间
            return redisUtil.expire(key, time);
        } catch (Exception e) {
            log.error("Redis expire失败, key: {}, time: {}", key, time, e);
            return false;
        }
    }

    /**
     * 获取Key的剩余过期时间
     *
     * @param key 缓存键
     * @return 剩余过期时间（秒），-1表示永不过期，-2表示key不存在
     */
    public Long getExpire(String key) {
        try {
            // 调用RedisUtil获取Key的剩余过期时间
            return redisUtil.getExpire(key);
        } catch (Exception e) {
            log.error("Redis getExpire失败, key: {}", key, e);
            return -2L;
        }
    }

    /**
     * 根据前缀删除所有匹配的key
     *
     * @param prefix 前缀
     * @return 删除的key数量
     */
    public Long deleteByPrefix(String prefix) {
        try {
            // 调用RedisUtil根据前缀删除key
            return redisUtil.deleteByPrefix(prefix);
        } catch (Exception e) {
            log.error("Redis deleteByPrefix失败, prefix: {}", prefix, e);
            return 0L;
        }
    }

    // ========== 帖子点赞相关操作 ==========

    /**
     * 点赞帖子（使用Lua脚本保证原子性）
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 1-点赞成功, 0-已点赞, -1-参数错误
     */
    public Integer likePost(Long postId, Long userId) {
        try {
            String script = luaScriptLoader.getScript(LuaScriptLoader.POST_LIKE_SCRIPT);
            
            List<String> keys = Arrays.asList(
                CacheConstants.getPostLikeBitmapKey(postId),
                CacheConstants.getPostLikeCountKey(postId),
                CacheConstants.getUserLikePostsKey(userId)
            );

            // 执行Lua脚本
            Object result = redisUtil.executeLuaScript(script, Long.class, keys, userId, postId);
            
            // 点赞成功，设置过期时间
            if (result != null && ((Long) result) == 1L) {
                redisUtil.expire(keys.get(0), CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE);
                redisUtil.expire(keys.get(1), CacheConstants.ExpireTime.POST_LIKE_COUNT_EXPIRE);
                redisUtil.expire(keys.get(2), CacheConstants.ExpireTime.USER_LIKE_POSTS_EXPIRE);
            }
            
            return result != null ? ((Long) result).intValue() : -1;
        } catch (Exception e) {
            log.error("点赞帖子失败, postId: {}, userId: {}", postId, userId, e);
            return -1;
        }
    }

    /**
     * 取消点赞（使用Lua脚本保证原子性）
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 1-取消成功, 0-未点赞, -1-参数错误
     */
    public Integer unlikePost(Long postId, Long userId) {
        try {
            String script = luaScriptLoader.getScript(LuaScriptLoader.POST_UNLIKE_SCRIPT);
            
            List<String> keys = Arrays.asList(
                CacheConstants.getPostLikeBitmapKey(postId),
                CacheConstants.getPostLikeCountKey(postId),
                CacheConstants.getUserLikePostsKey(userId)
            );
            
            // 直接传递 Long 对象，避免 JSON 序列化
            Object result = redisUtil.executeLuaScript(
                script,
                Long.class,
                keys,
                userId,    // 直接传递 Long，不要 toString()
                postId     // 直接传递 Long，不要 toString()
            );
            
            return result != null ? ((Long) result).intValue() : -1;
        } catch (Exception e) {
            log.error("取消点赞失败, postId: {}, userId: {}", postId, userId, e);
            return -1;
        }
    }

    /**
     * 检查是否在bitMap中
     */
    public Boolean isInBitMap(String key, long offset) {
        try {
            return redisUtil.getBit(key, offset);
        } catch (Exception e) {
            log.error("查询失败, key: {}, offset: {}", key, offset, e);
            return false;
        }
    }

    /**
     * 获取帖子点赞数
     *
     * @param postId 帖子ID
     * @return 点赞数
     */
    public Long getPostLikeCount(Long postId) {
        try {
            String countKey = CacheConstants.getPostLikeCountKey(postId);
            Object value = redisUtil.get(countKey);
            if (value == null) {
                return 0L;
            }
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            return Long.parseLong(value.toString());
        } catch (Exception e) {
            log.error("获取帖子点赞数失败, postId: {}", postId, e);
            return 0L;
        }
    }

    /**
     * 获取帖子点赞状态和点赞数
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return [是否点赞, 点赞数]
     */
    public Map<String, Object> getPostLikeInfo(Long postId, Long userId) {
        try {
            String script = luaScriptLoader.getScript(LuaScriptLoader.POST_CHECK_AND_LIKE_SCRIPT);
            
            List<String> keys = Arrays.asList(
                CacheConstants.getPostLikeBitmapKey(postId),
                CacheConstants.getPostLikeCountKey(postId)
            );
            
            // 直接传递 Long 对象，避免 JSON 序列化
            @SuppressWarnings("unchecked")
            List<Long> result = (List<Long>) redisUtil.executeLuaScript(
                script,
                List.class,
                keys,
                userId     // 直接传递 Long，不要 toString()
            );
            
            Map<String, Object> info = new HashMap<>();
            if (result != null && result.size() >= 2) {
                info.put("isLiked", result.get(0) == 1L);
                info.put("likeCount", result.get(1));
            } else {
                info.put("isLiked", false);
                info.put("likeCount", 0L);
            }
            
            return info;
        } catch (Exception e) {
            log.error("获取帖子点赞信息失败, postId: {}, userId: {}", postId, userId, e);
            Map<String, Object> info = new HashMap<>();
            info.put("isLiked", false);
            info.put("likeCount", 0L);
            return info;
        }
    }

    /**
     * 增加String(number)的数
     */
    public Long increment(String key, long time) {
        try {
            return redisUtil.incrWithExpire(key, 1L, time);
        } catch (Exception e) {
            log.error("增加失败, key: {}", key, e);
            return 0L;
        }
    }

    // ========== Bitmap 操作 ==========

    /**
     * 设置Bitmap的某一位
     *
     * @param key    键
     * @param offset 偏移量
     * @param value  值
     * @return 原来的值
     */
    public Boolean setBit(String key, long offset, boolean value) {
        try {
            return redisUtil.setBit(key, offset, value);
        } catch (Exception e) {
            log.error("Redis setBit失败, key: {}, offset: {}, value: {}", key, offset, value, e);
            return false;
        }
    }

    /**
     * 获取Bitmap的某一位
     *
     * @param key    键
     * @param offset 偏移量
     * @return 该位的值
     */
    public Boolean getBit(String key, long offset) {
        try {
            return redisUtil.getBit(key, offset);
        } catch (Exception e) {
            log.error("Redis getBit失败, key: {}, offset: {}", key, offset, e);
            return false;
        }
    }

    /**
     * 统计Bitmap中值为1的bit数量
     *
     * @param key 键
     * @return bit为1的数量
     */
    public Long bitCount(String key) {
        try {
            return redisUtil.bitCount(key);
        } catch (Exception e) {
            log.error("Redis bitCount失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 批量设置Bitmap的多个位
     *
     * @param key     键
     * @param offsets 偏移量列表
     * @param value   值
     * @return 成功设置的数量
     */
    public Long setBits(String key, Collection<Long> offsets, boolean value) {
        try {
            return redisUtil.setBits(key, offsets, value);
        } catch (Exception e) {
            log.error("Redis setBits失败, key: {}, offsets size: {}, value: {}", 
                    key, offsets != null ? offsets.size() : 0, value, e);
            return 0L;
        }
    }

    /**
     * 批量设置Bitmap的多个位（每个位可以有不同的值）
     *
     * @param key       键
     * @param offsetMap 偏移量和值的映射
     * @return 成功设置的数量
     */
    public Long setBitsWithValues(String key, Map<Long, Boolean> offsetMap) {
        try {
            return redisUtil.setBitsWithValues(key, offsetMap);
        } catch (Exception e) {
            log.error("Redis setBitsWithValues失败, key: {}, offsetMap size: {}", 
                    key, offsetMap != null ? offsetMap.size() : 0, e);
            return 0L;
        }
    }

    /**
     * 批量获取Bitmap的多个位的值
     *
     * @param key     键
     * @param offsets 偏移量列表
     * @return 偏移量和值的映射
     */
    public Map<Long, Boolean> getBits(String key, Collection<Long> offsets) {
        try {
            return redisUtil.getBits(key, offsets);
        } catch (Exception e) {
            log.error("Redis getBits失败, key: {}, offsets size: {}", 
                    key, offsets != null ? offsets.size() : 0, e);
            return new HashMap<>();
        }
    }

    /**
     * 批量同步帖子点赞数据到Bitmap
     * 从数据库查询的用户ID列表批量设置到Redis Bitmap中
     *
     * @param postId  帖子ID
     * @param userIds 点赞的用户ID列表
     * @return 成功设置的数量
     */
    public Long syncPostLikesToBitmap(Long postId, List<Long> userIds) {
        try {
            if (userIds == null || userIds.isEmpty()) {
                return 0L;
            }
            
            String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
            
            // 批量设置bitmap
            Long count = setBits(bitmapKey, userIds, true);
            
            // 设置过期时间
            if (count != null && count > 0) {
                redisUtil.expire(bitmapKey, CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE);
            }
            
            return count;
        } catch (Exception e) {
            log.error("批量同步帖子点赞数据到Bitmap失败, postId: {}, userIds size: {}", 
                    postId, userIds != null ? userIds.size() : 0, e);
            return 0L;
        }
    }

    // ========== 自增自减操作 ==========

    /**
     * 递增
     *
     * @param key 键
     * @return 递增后的值
     */
    public Long incr(String key) {
        try {
            return redisUtil.incr(key, 1L);
        } catch (Exception e) {
            log.error("Redis incr失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 递减
     *
     * @param key 键
     * @return 递减后的值
     */
    public Long decr(String key) {
        try {
            return redisUtil.decr(key);
        } catch (Exception e) {
            log.error("Redis decr失败, key: {}", key, e);
            return 0L;
        }
    }

    // ============================GEO (地理位置)=============================

    /**
     * 添加地理位置
     *
     * @param key       缓存键
     * @param longitude 经度
     * @param latitude  纬度
     * @param member    成员ID
     * @return 添加成功的数量
     */
    public Long geoAdd(String key, double longitude, double latitude, Long member) {
        try {
            return redisUtil.geoAdd(key, longitude, latitude, member);
        } catch (Exception e) {
            log.error("添加地理位置失败, key: {}, lng: {}, lat: {}, member: {}", key, longitude, latitude, member, e);
            return 0L;
        }
    }

    /**
     * 添加地理位置（带过期时间）
     *
     * @param key        缓存键
     * @param longitude  经度
     * @param latitude   纬度
     * @param member     成员ID
     * @param expireTime 过期时间（秒）
     * @return 添加成功的数量
     */
    public Long geoAdd(String key, double longitude, double latitude, Long member, long expireTime) {
        try {
            Long result = redisUtil.geoAdd(key, longitude, latitude, member);
            if (result != null && result > 0 && expireTime > 0) {
                redisUtil.expire(key, expireTime);
            }
            return result;
        } catch (Exception e) {
            log.error("添加地理位置失败(带过期), key: {}, lng: {}, lat: {}, member: {}", 
                key, longitude, latitude, member, e);
            return 0L;
        }
    }

    /**
     * 查询指定半径内的成员（带距离和数量限制）
     *
     * @param key       缓存键
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radius    半径（米）
     * @param count     限制数量
     * @return 查询结果（成员ID列表）
     */
    public List<Long> geoRadiusWithDistance(String key, double longitude, double latitude, double radius, long count) {
        try {
            var results = redisUtil.geoRadiusWithLimit(key, longitude, latitude, radius, count);
            if (results == null || results.getContent().isEmpty()) {
                return Collections.emptyList();
            }
            
            List<Long> memberIds = new ArrayList<>();
            for (var result : results.getContent()) {
                Object member = result.getContent().getName();
                if (member instanceof Long) {
                    memberIds.add((Long) member);
                } else if (member instanceof String) {
                    try {
                        memberIds.add(Long.parseLong((String) member));
                    } catch (NumberFormatException e) {
                        log.warn("无法转换成员ID: {}", member);
                    }
                }
            }
            return memberIds;
        } catch (Exception e) {
            log.error("查询附近成员失败, key: {}, lng: {}, lat: {}, radius: {}, count: {}", 
                key, longitude, latitude, radius, count, e);
            return Collections.emptyList();
        }
    }

    /**
     * 查询指定半径内的成员（简化版）
     *
     * @param key       缓存键
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radius    半径（米）
     * @return 查询结果（成员ID列表）
     */
    public List<Long> geoRadius(String key, double longitude, double latitude, double radius) {
        return geoRadiusWithDistance(key, longitude, latitude, radius, 100);
    }

    /**
     * 计算两个成员之间的距离
     *
     * @param key     缓存键
     * @param member1 成员ID1
     * @param member2 成员ID2
     * @return 距离（米）
     */
    public Double geoDistance(String key, Long member1, Long member2) {
        try {
            return redisUtil.geoDistance(key, member1, member2);
        } catch (Exception e) {
            log.error("计算距离失败, key: {}, member1: {}, member2: {}", key, member1, member2, e);
            return null;
        }
    }

    /**
     * 删除地理位置成员
     *
     * @param key    缓存键
     * @param members 成员ID列表
     * @return 删除的数量
     */
    public Long geoRemove(String key, Long... members) {
        try {
            return redisUtil.geoRemove(key, (Object[]) members);
        } catch (Exception e) {
            log.error("删除地理位置成员失败, key: {}, members: {}", key, Arrays.toString(members), e);
            return 0L;
        }
    }

    // ============================List 操作=============================

    /**
     * 向List右侧插入元素
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean rightPush(String key, Object value) {
        try {
            return redisUtil.lset(key, value);
        } catch (Exception e) {
            log.error("Redis rightPush失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 批量向List右侧插入元素
     *
     * @param key    键
     * @param values 值列表
     * @return 是否成功
     */
    public Boolean rightPushAll(String key, List<Object> values) {
        try {
            return redisUtil.lset(key, values);
        } catch (Exception e) {
            log.error("Redis rightPushAll失败, key: {}, size: {}", key, values != null ? values.size() : 0, e);
            return false;
        }
    }

    /**
     * 批量向List右侧插入元素并设置过期时间
     *
     * @param key    键
     * @param values 值列表
     * @param time   过期时间（秒）
     * @return 是否成功
     */
    public Boolean rightPushAll(String key, List<Object> values, long time) {
        try {
            return redisUtil.lset(key, values, time);
        } catch (Exception e) {
            log.error("Redis rightPushAll失败(带过期), key: {}, size: {}, time: {}", 
                    key, values != null ? values.size() : 0, time, e);
            return false;
        }
    }

    /**
     * 获取List指定范围的元素
     *
     * @param key   键
     * @param start 开始位置
     * @param end   结束位置
     * @return 元素列表
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> range(String key, long start, long end) {
        try {
            List<Object> lget = redisUtil.lget(key, start, end);
            return lget.stream().map(item -> (T) item).toList();
        } catch (Exception e) {
            log.error("Redis range失败, key: {}, start: {}, end: {}", key, start, end, e);
            return new ArrayList<>();
        }
    }

    /**
     * 获取List的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long lsize(String key) {
        try {
            return redisUtil.lsize(key);
        } catch (Exception e) {
            log.error("Redis lsize失败, key: {}", key, e);
            return 0L;
        }
    }

    // ============================向量存储操作（特殊场景）=============================

    /**
     * 批量设置Hash字段（支持byte[]键值）
     * 用于向量存储等特殊场景
     *
     * @param key  键
     * @param hash 字段映射（byte[] -> byte[]）
     * @return 是否成功
     */
    public Boolean hmsetBytes(String key, Map<byte[], byte[]> hash) {
        try {
            return redisUtil.hmsetBytes(key, hash);
        } catch (Exception e) {
            log.error("Redis hmsetBytes失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取Hash字段值（支持byte[]）
     * 用于向量存储等特殊场景
     *
     * @param key   键
     * @param field 字段
     * @return 字段值（byte[]）
     */
    public byte[] hgetBytes(String key, String field) {
        try {
            return redisUtil.hgetBytes(key, field);
        } catch (Exception e) {
            log.error("Redis hgetBytes失败, key: {}, field: {}", key, field, e);
            return null;
        }
    }

    /**
     * 执行原生Redis命令（支持字节数组）
     * 用于特殊场景，如向量搜索（FT.SEARCH）
     *
     * @param callback Redis回调
     * @param <T>      返回值类型
     * @return 执行结果
     */
    public <T> T executeRaw(RedisCallback<T> callback) {
        try {
            return redisUtil.executeRaw(callback);
        } catch (Exception e) {
            log.error("Redis executeRaw失败", e);
            throw e;
        }
    }
}
