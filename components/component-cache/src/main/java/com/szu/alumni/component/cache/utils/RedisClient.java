package com.szu.alumni.component.cache.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.framework.base.util.JsonUtil;
import com.szu.alumni.framework.redis.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
                }
            }
            return result;
        } catch (Exception e) {
            log.error("Redis sget失败, key: {}", key, e);
            return new HashSet<>();
        }
    }

    /**
     * 从Set集合中移除元素
     * 注意：如果Set中存储的是序列化后的JSON字符串，这里也需要序列化要删除的元素
     *
     * @param key    Set键
     * @param values 要移除的元素
     */
    public void srem(String key, String... values) {
        try {
            if (values == null || values.length == 0) {
                return;
            }
            // 序列化要删除的元素（与sset存储时保持一致）
            List<String> jsonValues = new ArrayList<>();
            for (String value : values) {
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
}
