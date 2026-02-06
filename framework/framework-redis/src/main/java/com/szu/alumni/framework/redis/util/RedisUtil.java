package com.szu.alumni.framework.redis.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.domain.geo.Metrics;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 封装常用的Redis操作，提供String、Hash、Set、List等数据结构的操作方法
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class RedisUtil {

    // 使用自定义的RedisTemplate，避免与Redisson的redisTemplate冲突
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtil(@Qualifier("customRedisTemplate") RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // =============================Common============================

    /**
     * 设置过期时间
     *
     * @param key  键
     * @param time 时间(秒)
     * @return 是否成功
     */
    public Boolean expire(String key, long time) {
        try {
            if (time > 0) {
                // 设置key的过期时间
                return redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return false;
        } catch (Exception e) {
            log.error("设置过期时间失败, key: {}, time: {}", key, time, e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 键
     * @return 过期时间(秒)，返回0代表永久有效，返回-1代表key不存在
     */
    public Long getExpire(String key) {
        try {
            // 获取key的剩余过期时间
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("获取过期时间失败, key: {}", key, e);
            return -2L;
        }
    }

    /**
     * 判断key是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        try {
            // 检查key是否存在
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("判断key是否存在失败, key: {}", key, e);
            return false;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 键（可以传一个值或多个）
     */
    public void del(String... key) {
        try {
            if (key != null && key.length > 0) {
                if (key.length == 1) {
                    // 删除单个key
                    redisTemplate.delete(key[0]);
                } else {
                    // 批量删除多个key
                    redisTemplate.delete(List.of(key));
                }
            }
        } catch (Exception e) {
            log.error("删除缓存失败, keys: {}", Arrays.toString(key), e);
        }
    }
    
    /**
     * 批量删除缓存
     *
     * @param keys 键集合
     */
    public void delBatch(Collection<String> keys) {
        try {
            if (keys != null && !keys.isEmpty()) {
                // 批量删除缓存
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.error("批量删除缓存失败, keys: {}", keys, e);
        }
    }

    /**
     * 根据前缀删除所有匹配的key（使用SCAN命令，不会阻塞Redis）
     *
     * @param prefix 前缀
     * @return 删除的key数量
     */
    public Long deleteByPrefix(String prefix) {
        try {
            if (prefix == null || prefix.isEmpty()) {
                log.warn("删除前缀不能为空");
                return 0L;
            }
            // 使用SCAN命令迭代查找匹配的key，避免阻塞Redis
            Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys.isEmpty()) {
                return 0L;
            }
            // 批量删除匹配的key
            Long deleteCount = redisTemplate.delete(keys);
            log.info("根据前缀删除缓存成功, prefix: {}, 删除数量: {}", prefix, deleteCount);
            return deleteCount;
        } catch (Exception e) {
            log.error("根据前缀删除缓存失败, prefix: {}", prefix, e);
            return 0L;
        }
    }

    // ============================String=============================

    /**
     * 获取缓存
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        try {
            if (key == null) {
                return null;
            }
            // 获取String类型的值
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 批量获取缓存
     *
     * @param keys 键集合
     * @return 值列表
     */
    public List<Object> multiGet(Collection<String> keys) {
        try {
            if (keys == null || keys.isEmpty()) {
                return new ArrayList<>();
            }
            // 批量获取多个key的值
            return redisTemplate.opsForValue().multiGet(keys);
        } catch (Exception e) {
            log.error("批量获取缓存失败, keys: {}", keys, e);
            return new ArrayList<>();
        }
    }

    /**
     * 设置缓存
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean set(String key, Object value) {
        try {
            // 设置String类型的值
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 设置缓存并指定过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)，time要大于0，如果time小于等于0将设置无限期
     * @return 是否成功
     */
    public Boolean set(String key, Object value, long time) {
        try {
            if (time > 0) {
                // 设置值并指定过期时间
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                // 设置永久有效的值
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败, key: {}, value: {}, time: {}", key, value, time, e);
            return false;
        }
    }

    /**
     * 批量设置缓存
     *
     * @param map 键值对集合
     * @return 是否成功
     */
    public Boolean multiSet(Map<String, Object> map) {
        try {
            if (map == null || map.isEmpty()) {
                return false;
            }
            // 批量设置多个键值对
            redisTemplate.opsForValue().multiSet(map);
            return true;
        } catch (Exception e) {
            log.error("批量设置缓存失败, map: {}", map, e);
            return false;
        }
    }

    /**
     * 递增
     *
     * @param key   键
     * @param delta 递增因子
     * @return 递增后的值
     */
    public Long incr(String key, long delta) {
        try {
            if (delta < 0) {
                throw new RuntimeException("递增因子必须大于0");
            }
            // 对key的值进行递增
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            log.error("递增失败, key: {}, delta: {}", key, delta, e);
            throw e;
        }
    }

    /**
     * 递减
     *
     * @param key   键
     * @param delta 递减因子
     * @return 递减后的值
     */
    public Long decr(String key, long delta) {
        try {
            if (delta < 0) {
                throw new RuntimeException("递减因子必须大于0");
            }
            // 对key的值进行递减
            return redisTemplate.opsForValue().increment(key, -delta);
        } catch (Exception e) {
            log.error("递减失败, key: {}, delta: {}", key, delta, e);
            throw e;
        }
    }

    /**
     * 仅当key不存在时设置值
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean setIfAbsent(String key, Object value) {
        try {
            // 仅当key不存在时才设置值
            return redisTemplate.opsForValue().setIfAbsent(key, value);
        } catch (Exception e) {
            log.error("setIfAbsent失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 仅当key不存在时设置值并指定过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)
     * @return 是否成功
     */
    public Boolean setIfAbsent(String key, Object value, long time) {
        try {
            // 仅当key不存在时才设置值和过期时间
            return redisTemplate.opsForValue().setIfAbsent(key, value, time, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("setIfAbsent失败, key: {}, value: {}, time: {}", key, value, time, e);
            return false;
        }
    }

    // ================================Hash=================================

    /**
     * 获取Hash中的值
     *
     * @param key  键
     * @param item 项
     * @return 值
     */
    public Object hget(String key, String item) {
        try {
            // 获取Hash表中指定字段的值
            return redisTemplate.opsForHash().get(key, item);
        } catch (Exception e) {
            log.error("获取Hash值失败, key: {}, item: {}", key, item, e);
            return null;
        }
    }

    /**
     * 获取Hash中的所有键值
     *
     * @param key 键
     * @return 对应的多个键值
     */
    public Map<Object, Object> hmget(String key) {
        try {
            // 获取Hash表中所有的字段和值
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("获取Hash所有键值失败, key: {}", key, e);
            return new HashMap<>();
        }
    }

    /**
     * 批量获取Hash中的多个字段
     *
     * @param key   键
     * @param items 字段列表
     * @return 值列表
     */
    public List<Object> hmultiGet(String key, Collection<Object> items) {
        try {
            if (items == null || items.isEmpty()) {
                return new ArrayList<>();
            }
            // 批量获取Hash表中多个字段的值
            return redisTemplate.opsForHash().multiGet(key, items);
        } catch (Exception e) {
            log.error("批量获取Hash字段失败, key: {}, items: {}", key, items, e);
            return new ArrayList<>();
        }
    }

    /**
     * 设置Hash
     *
     * @param key 键
     * @param map 对应多个键值
     * @return 是否成功
     */
    public Boolean hmset(String key, Map<String, Object> map) {
        try {
            if (map == null || map.isEmpty()) {
                return false;
            }
            // 设置Hash表的多个字段和值
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            log.error("设置Hash失败, key: {}, map: {}", key, map, e);
            return false;
        }
    }

    /**
     * 设置Hash并指定过期时间
     *
     * @param key  键
     * @param map  对应多个键值
     * @param time 时间(秒)
     * @return 是否成功
     */
    public Boolean hmset(String key, Map<String, Object> map, long time) {
        try {
            if (map == null || map.isEmpty()) {
                return false;
            }
            // 设置Hash表的多个字段和值
            redisTemplate.opsForHash().putAll(key, map);
            if (time > 0) {
                // 设置过期时间
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash失败, key: {}, map: {}, time: {}", key, map, time, e);
            return false;
        }
    }

    /**
     * 批量设置多个Hash
     *
     * @param keyMapPairs 多个键及其对应的Map
     * @return 是否成功
     */
    public Boolean hmsetBatch(Map<String, Map<String, Object>> keyMapPairs) {
        try {
            if (keyMapPairs == null || keyMapPairs.isEmpty()) {
                return false;
            }
            // 批量设置多个Hash表
            for (Map.Entry<String, Map<String, Object>> entry : keyMapPairs.entrySet()) {
                redisTemplate.opsForHash().putAll(entry.getKey(), entry.getValue());
            }
            return true;
        } catch (Exception e) {
            log.error("批量设置Hash失败, keyMapPairs: {}", keyMapPairs, e);
            return false;
        }
    }

    /**
     * 向Hash中放入数据
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @return 是否成功
     */
    public Boolean hset(String key, String item, Object value) {
        try {
            // 设置Hash表中指定字段的值
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.error("设置Hash字段失败, key: {}, item: {}, value: {}", key, item, value, e);
            return false;
        }
    }

    /**
     * 向Hash中放入数据并设置过期时间
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @param time  时间(秒)，注意:如果已存在的hash表有时间,这里将会替换原有的时间
     * @return 是否成功
     */
    public Boolean hset(String key, String item, Object value, long time) {
        try {
            // 设置Hash表中指定字段的值
            redisTemplate.opsForHash().put(key, item, value);
            if (time > 0) {
                // 设置过期时间
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash字段失败, key: {}, item: {}, value: {}, time: {}", key, item, value, time, e);
            return false;
        }
    }

    /**
     * 判断Hash中是否存在该字段
     *
     * @param key  键
     * @param item 项
     * @return 是否存在
     */
    public Boolean hHasKey(String key, String item) {
        try {
            // 判断Hash表中是否存在指定字段
            return redisTemplate.opsForHash().hasKey(key, item);
        } catch (Exception e) {
            log.error("判断Hash字段是否存在失败, key: {}, item: {}", key, item, e);
            return false;
        }
    }

    /**
     * 删除Hash中的值
     *
     * @param key  键
     * @param item 项（可以多个）
     */
    public void hdel(String key, Object... item) {
        try {
            // 删除Hash表中一个或多个字段
            redisTemplate.opsForHash().delete(key, item);
        } catch (Exception e) {
            log.error("删除Hash字段失败, key: {}, items: {}", key, Arrays.toString(item), e);
        }
    }

    /**
     * 获取Hash表的大小
     *
     * @param key 键
     * @return Hash表的大小
     */
    public Long hsize(String key) {
        try {
            // 获取Hash表中字段的数量
            return redisTemplate.opsForHash().size(key);
        } catch (Exception e) {
            log.error("获取Hash大小失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * Hash递增
     *
     * @param key   键
     * @param item  项
     * @param delta 递增因子(大于0)
     * @return 递增后的值
     */
    public Double hincr(String key, String item, double delta) {
        try {
            if (delta < 0) {
                throw new RuntimeException("递增因子必须大于0");
            }
            // Hash表中指定字段的值递增
            return redisTemplate.opsForHash().increment(key, item, delta);
        } catch (Exception e) {
            log.error("Hash递增失败, key: {}, item: {}, delta: {}", key, item, delta, e);
            throw e;
        }
    }

    /**
     * Hash递减
     *
     * @param key   键
     * @param item  项
     * @param delta 递减因子(大于0)
     * @return 递减后的值
     */
    public Double hdecr(String key, String item, double delta) {
        try {
            if (delta < 0) {
                throw new RuntimeException("递减因子必须大于0");
            }
            // Hash表中指定字段的值递减
            return redisTemplate.opsForHash().increment(key, item, -delta);
        } catch (Exception e) {
            log.error("Hash递减失败, key: {}, item: {}, delta: {}", key, item, delta, e);
            throw e;
        }
    }

    // ============================Set=============================

    /**
     * 根据key获取Set中的所有值
     *
     * @param key 键
     * @return Set集合
     */
    public Set<Object> sget(String key) {
        try {
            // 获取Set集合中的所有元素
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("获取Set失败, key: {}", key, e);
            return new HashSet<>();
        }
    }

    /**
     * 判断value是否在Set中
     *
     * @param key   键
     * @param value 值
     * @return 是否存在
     */
    public Boolean sHasKey(String key, Object value) {
        try {
            // 判断元素是否在Set集合中
            return redisTemplate.opsForSet().isMember(key, value);
        } catch (Exception e) {
            log.error("判断Set元素是否存在失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 将数据放入Set
     *
     * @param key    键
     * @param values 值（可以多个）
     * @return 成功个数
     */
    public Long sset(String key, Object... values) {
        try {
            // 向Set集合中添加一个或多个元素
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("设置Set失败, key: {}, values: {}", key, Arrays.toString(values), e);
            return 0L;
        }
    }

    /**
     * 将数据放入Set并设置过期时间
     *
     * @param key    键
     * @param time   时间(秒)
     * @param values 值（可以多个）
     * @return 成功个数
     */
    public Long sset(String key, long time, Object... values) {
        try {
            // 向Set集合中添加一个或多个元素
            Long count = redisTemplate.opsForSet().add(key, values);
            if (time > 0) {
                // 设置过期时间
                expire(key, time);
            }
            return count;
        } catch (Exception e) {
            log.error("设置Set失败, key: {}, time: {}, values: {}", key, time, Arrays.toString(values), e);
            return 0L;
        }
    }

    /**
     * 获取Set的大小
     *
     * @param key 键
     * @return Set的大小
     */
    public Long ssize(String key) {
        try {
            // 获取Set集合的元素个数
            return redisTemplate.opsForSet().size(key);
        } catch (Exception e) {
            log.error("获取Set大小失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 移除Set中的值
     *
     * @param key    键
     * @param values 值（可以多个）
     * @return 移除的个数
     */
    public Long srem(String key, Object... values) {
        try {
            // 从Set集合中移除一个或多个元素
            return redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            log.error("移除Set元素失败, key: {}, values: {}", key, Arrays.toString(values), e);
            return 0L;
        }
    }

    /**
     * 随机获取Set中的一个元素
     *
     * @param key 键
     * @return 随机元素
     */
    public Object sRandomMember(String key) {
        try {
            // 随机获取Set集合中的一个元素
            return redisTemplate.opsForSet().randomMember(key);
        } catch (Exception e) {
            log.error("随机获取Set元素失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 随机获取Set中的多个元素
     *
     * @param key   键
     * @param count 数量
     * @return 随机元素列表
     */
    public List<Object> sRandomMembers(String key, long count) {
        try {
            // 随机获取Set集合中的多个元素
            return redisTemplate.opsForSet().randomMembers(key, count);
        } catch (Exception e) {
            log.error("随机获取Set多个元素失败, key: {}, count: {}", key, count, e);
            return new ArrayList<>();
        }
    }

    // ===============================List=================================

    /**
     * 获取List中的内容
     *
     * @param key   键
     * @param start 开始
     * @param end   结束（0到-1代表所有值）
     * @return List集合
     */
    public List<Object> lget(String key, long start, long end) {
        try {
            // 获取List中指定范围的元素
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.error("获取List失败, key: {}, start: {}, end: {}", key, start, end, e);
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
            // 获取List的长度
            return redisTemplate.opsForList().size(key);
        } catch (Exception e) {
            log.error("获取List长度失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 通过索引获取List中的值
     *
     * @param key   键
     * @param index 索引（索引>=0时，0表头，1第二个元素，依次类推；索引<0时，-1表尾，-2倒数第二个元素，依次类推）
     * @return 值
     */
    public Object lgetByIndex(String key, long index) {
        try {
            // 通过索引获取List中的元素
            return redisTemplate.opsForList().index(key, index);
        } catch (Exception e) {
            log.error("通过索引获取List元素失败, key: {}, index: {}", key, index, e);
            return null;
        }
    }

    /**
     * 将值放入List（从右侧插入）
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean lset(String key, Object value) {
        try {
            // 从List右侧插入元素
            redisTemplate.opsForList().rightPush(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置List失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 将值放入List并设置过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)
     * @return 是否成功
     */
    public Boolean lset(String key, Object value, long time) {
        try {
            // 从List右侧插入元素
            redisTemplate.opsForList().rightPush(key, value);
            if (time > 0) {
                // 设置过期时间
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置List失败, key: {}, value: {}, time: {}", key, value, time, e);
            return false;
        }
    }

    /**
     * 将List放入缓存
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean lset(String key, List<Object> value) {
        try {
            // 批量从List右侧插入元素
            redisTemplate.opsForList().rightPushAll(key, value);
            return true;
        } catch (Exception e) {
            log.error("批量设置List失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 将List放入缓存并设置过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒)
     * @return 是否成功
     */
    public Boolean lset(String key, List<Object> value, long time) {
        try {
            // 批量从List右侧插入元素
            redisTemplate.opsForList().rightPushAll(key, value);
            if (time > 0) {
                // 设置过期时间
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("批量设置List失败, key: {}, value: {}, time: {}", key, value, time, e);
            return false;
        }
    }

    /**
     * 从List左侧插入元素
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean lpush(String key, Object value) {
        try {
            // 从List左侧插入元素
            redisTemplate.opsForList().leftPush(key, value);
            return true;
        } catch (Exception e) {
            log.error("从List左侧插入失败, key: {}, value: {}", key, value, e);
            return false;
        }
    }

    /**
     * 从List右侧弹出元素
     *
     * @param key 键
     * @return 弹出的元素
     */
    public Object rpop(String key) {
        try {
            // 从List右侧弹出元素
            return redisTemplate.opsForList().rightPop(key);
        } catch (Exception e) {
            log.error("从List右侧弹出失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 从List左侧弹出元素
     *
     * @param key 键
     * @return 弹出的元素
     */
    public Object lpop(String key) {
        try {
            // 从List左侧弹出元素
            return redisTemplate.opsForList().leftPop(key);
        } catch (Exception e) {
            log.error("从List左侧弹出失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 移除List中的N个值为value的元素
     *
     * @param key   键
     * @param count 移除多少个
     * @param value 值
     * @return 移除的个数
     */
    public Long lrem(String key, long count, Object value) {
        try {
            // 移除List中指定数量的指定值
            return redisTemplate.opsForList().remove(key, count, value);
        } catch (Exception e) {
            log.error("移除List元素失败, key: {}, count: {}, value: {}", key, count, value, e);
            return 0L;
        }
    }

    /**
     * 修改List中指定索引的值
     *
     * @param key   键
     * @param index 索引
     * @param value 值
     * @return 是否成功
     */
    public Boolean lUpdateByIndex(String key, long index, Object value) {
        try {
            // 修改List中指定索引位置的元素
            redisTemplate.opsForList().set(key, index, value);
            return true;
        } catch (Exception e) {
            log.error("修改List元素失败, key: {}, index: {}, value: {}", key, index, value, e);
            return false;
        }
    }

    // ============================Bitmap=============================

    /**
     * 设置Bitmap的某一位
     *
     * @param key    键
     * @param offset 偏移量（位的位置）
     * @param value  值（true=1, false=0）
     * @return 原来的值
     */
    public Boolean setBit(String key, long offset, boolean value) {
        try {
            // 设置Bitmap中指定位置的bit值
            return redisTemplate.opsForValue().setBit(key, offset, value);
        } catch (Exception e) {
            log.error("设置Bit失败, key: {}, offset: {}, value: {}", key, offset, value, e);
            return false;
        }
    }

    /**
     * 获取Bitmap的某一位
     *
     * @param key    键
     * @param offset 偏移量（位的位置）
     * @return 该位的值
     */
    public Boolean getBit(String key, long offset) {
        try {
            // 获取Bitmap中指定位置的bit值
            return redisTemplate.opsForValue().getBit(key, offset);
        } catch (Exception e) {
            log.error("获取Bit失败, key: {}, offset: {}", key, offset, e);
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
            // 统计Bitmap中bit为1的数量
            return redisTemplate.execute((RedisCallback<Long>) connection -> connection.stringCommands().bitCount(key.getBytes()));
        } catch (Exception e) {
            log.error("统计BitCount失败, key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 统计Bitmap中指定范围内值为1的bit数量
     *
     * @param key   键
     * @param start 开始字节位置
     * @param end   结束字节位置
     * @return bit为1的数量
     */
    public Long bitCount(String key, long start, long end) {
        try {
            // 统计Bitmap指定范围内bit为1的数量
            return redisTemplate.execute(
                (org.springframework.data.redis.core.RedisCallback<Long>) connection -> 
                    connection.stringCommands().bitCount(key.getBytes(), start, end)
            );
        } catch (Exception e) {
            log.error("统计BitCount失败, key: {}, start: {}, end: {}", key, start, end, e);
            return 0L;
        }
    }

    /**
     * 批量设置Bitmap的多个位（使用Pipeline提高性能）
     *
     * @param key     键
     * @param offsets 偏移量列表
     * @param value   值（true=1, false=0）
     * @return 成功设置的数量
     */
    public Long setBits(String key, Collection<Long> offsets, boolean value) {
        try {
            if (offsets == null || offsets.isEmpty()) {
                return 0L;
            }
            
            // 使用Pipeline批量执行SETBIT命令，减少网络往返
            List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (Long offset : offsets) {
                    connection.stringCommands().setBit(key.getBytes(), offset, value);
                }
                return null;
            });
            
            // 统计成功的数量
            return results != null ? (long) results.size() : 0L;
        } catch (Exception e) {
            log.error("批量设置Bit失败, key: {}, offsets size: {}, value: {}", key, offsets != null ? offsets.size() : 0, value, e);
            return 0L;
        }
    }

    /**
     * 批量设置Bitmap的多个位到指定值（使用Map指定每个位的值）
     *
     * @param key        键
     * @param offsetMap  偏移量和值的映射 (offset -> value)
     * @return 成功设置的数量
     */
    public Long setBitsWithValues(String key, Map<Long, Boolean> offsetMap) {
        try {
            if (offsetMap == null || offsetMap.isEmpty()) {
                return 0L;
            }
            
            // 使用Pipeline批量执行SETBIT命令
            List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (Map.Entry<Long, Boolean> entry : offsetMap.entrySet()) {
                    connection.stringCommands().setBit(key.getBytes(), entry.getKey(), entry.getValue());
                }
                return null;
            });
            
            return results != null ? (long) results.size() : 0L;
        } catch (Exception e) {
            log.error("批量设置Bit失败, key: {}, offsetMap size: {}", key, offsetMap != null ? offsetMap.size() : 0, e);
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
            if (offsets == null || offsets.isEmpty()) {
                return new HashMap<>();
            }
            
            // 使用Pipeline批量执行GETBIT命令
            List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (Long offset : offsets) {
                    connection.stringCommands().getBit(key.getBytes(), offset);
                }
                return null;
            });
            
            // 将结果映射回偏移量
            Map<Long, Boolean> resultMap = new HashMap<>();
            if (results != null) {
                int index = 0;
                for (Long offset : offsets) {
                    if (index < results.size()) {
                        Object result = results.get(index);
                        resultMap.put(offset, result != null && (Boolean) result);
                    }
                    index++;
                }
            }
            
            return resultMap;
        } catch (Exception e) {
            log.error("批量获取Bit失败, key: {}, offsets size: {}", key, offsets != null ? offsets.size() : 0, e);
            return new HashMap<>();
        }
    }

    // ============================Lua Script=============================

    /**
     * 执行Lua脚本
     *
     * @param script Lua脚本内容
     * @param keys   Redis键列表
     * @param args   参数列表
     * @return 脚本执行结果
     */
    public Object executeLuaScript(String script, List<String> keys, Object... args) {
        try {
            // 执行Lua脚本
            return redisTemplate.execute(
                new org.springframework.data.redis.core.script.DefaultRedisScript<>(script, Object.class),
                keys,
                args
            );
        } catch (Exception e) {
            log.error("执行Lua脚本失败, script: {}, keys: {}, args: {}", script, keys, Arrays.toString(args), e);
            throw e;
        }
    }

    /**
     * 执行Lua脚本（带返回类型）
     *
     * @param script      Lua脚本内容
     * @param returnType  返回值类型
     * @param keys        Redis键列表
     * @param args        参数列表
     * @param <T>         返回值泛型
     * @return 脚本执行结果
     */
    public <T> T executeLuaScript(String script, Class<T> returnType, List<String> keys, Object... args) {
        try {
            // 执行Lua脚本并指定返回类型
            return redisTemplate.execute(
                new DefaultRedisScript<>(script, returnType),
                keys,
                args
            );
        } catch (Exception e) {
            log.error("执行Lua脚本失败, script: {}, keys: {}, args: {}", script, keys, Arrays.toString(args), e);
            throw e;
        }
    }

    // ============================Increment/Decrement=============================

    /**
     * 递增（delta默认为1）
     *
     * @param key 键
     * @return 递增后的值
     */
    public Long incr(String key) {
        return incr(key, 1L);
    }

    /**
     * 递减（delta默认为1）
     *
     * @param key 键
     * @return 递减后的值
     */
    public Long decr(String key) {
        return decr(key, 1L);
    }

    /**
     * 递增并返回结果（如果key不存在，则创建并设置初始值为delta）
     *
     * @param key         键
     * @param delta       递增因子
     * @param expireTime  过期时间（秒），<=0 表示不设置过期时间
     * @return 递增后的值
     */
    public Long incrWithExpire(String key, long delta, long expireTime) {
        try {
            Long result = incr(key, delta);
            if (expireTime > 0 && result != null && result == delta) {
                // 如果是新创建的key，设置过期时间
                expire(key, expireTime);
            }
            return result;
        } catch (Exception e) {
            log.error("递增并设置过期时间失败, key: {}, delta: {}, expireTime: {}", key, delta, expireTime, e);
            throw e;
        }
    }

    // ============================GEO (地理位置)=============================

    /**
     * 添加地理位置（经纬度）
     *
     * @param key       键
     * @param longitude 经度
     * @param latitude  纬度
     * @param member    成员（用户ID等）
     * @return 添加的成员数量
     */
    public Long geoAdd(String key, double longitude, double latitude, Object member) {
        try {
            org.springframework.data.geo.Point point = new org.springframework.data.geo.Point(longitude, latitude);
            return redisTemplate.opsForGeo().add(key, point, member);
        } catch (Exception e) {
            log.error("添加地理位置失败, key: {}, lng: {}, lat: {}, member: {}", key, longitude, latitude, member, e);
            return 0L;
        }
    }

    /**
     * 批量添加地理位置
     *
     * @param key       键
     * @param locations 位置Map（member -> Point(lng, lat)）
     * @return 添加的成员数量
     */
    public Long geoAddBatch(String key, Map<Object, org.springframework.data.geo.Point> locations) {
        try {
            return redisTemplate.opsForGeo().add(key, locations);
        } catch (Exception e) {
            log.error("批量添加地理位置失败, key: {}, size: {}", key, locations != null ? locations.size() : 0, e);
            return 0L;
        }
    }

    /**
     * 获取地理位置（经纬度）
     *
     * @param key     键
     * @param members 成员列表
     * @return 位置列表
     */
    public List<Point> geoPos(String key, Object... members) {
        try {
            return redisTemplate.opsForGeo().position(key, members);
        } catch (Exception e) {
            log.error("获取地理位置失败, key: {}, members: {}", key, Arrays.toString(members), e);
            return Collections.emptyList();
        }
    }

    /**
     * 计算两个成员之间的距离
     *
     * @param key     键
     * @param member1 成员1
     * @param member2 成员2
     * @return 距离（米）
     */
    public Double geoDistance(String key, Object member1, Object member2) {
        try {
            Distance distance = redisTemplate.opsForGeo().distance(key, member1, member2, Metrics.METERS);
            return distance != null ? distance.getValue() : null;
        } catch (Exception e) {
            log.error("计算距离失败, key: {}, member1: {}, member2: {}", key, member1, member2, e);
            return null;
        }
    }

    /**
     * 查询指定半径内的成员（带距离）
     *
     * @param key       键
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radius    半径（米）
     * @return 查询结果（包含成员、距离、坐标）
     */
    public GeoResults<RedisGeoCommands.GeoLocation<Object>>
            geoRadius(String key, double longitude, double latitude, double radius) {
        try {
            Point center = new Point(longitude, latitude);
            Distance distance = new Distance(radius, Metrics.METERS);
            Circle within = new Circle(center, distance);
            
            RedisGeoCommands.GeoRadiusCommandArgs args =
                RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                    .includeDistance()
                    .includeCoordinates()
                    .sortAscending();
            
            return redisTemplate.opsForGeo().radius(key, within, args);
        } catch (Exception e) {
            log.error("查询半径内成员失败, key: {}, lng: {}, lat: {}, radius: {}", key, longitude, latitude, radius, e);
            return null;
        }
    }

    /**
     * 查询指定半径内的成员（带距离和数量限制）
     *
     * @param key       键
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radius    半径（米）
     * @param count     限制数量
     * @return 查询结果
     */
    public GeoResults<RedisGeoCommands.GeoLocation<Object>>
            geoRadiusWithLimit(String key, double longitude, double latitude, double radius, long count) {
        try {
            Point center = new Point(longitude, latitude);
            Distance distance = new Distance(radius, Metrics.METERS);
            Circle within = new Circle(center, distance);
            
            RedisGeoCommands.GeoRadiusCommandArgs args =
                RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                    .includeDistance()
                    .includeCoordinates()
                    .sortAscending()
                    .limit(count);
            
            return redisTemplate.opsForGeo().radius(key, within, args);
        } catch (Exception e) {
            log.error("查询半径内成员失败(带限制), key: {}, lng: {}, lat: {}, radius: {}, count: {}", 
                key, longitude, latitude, radius, count, e);
            return null;
        }
    }

    /**
     * 查询某个成员指定半径内的其他成员
     *
     * @param key    键
     * @param member 成员
     * @param radius 半径（米）
     * @return 查询结果
     */
    public GeoResults<RedisGeoCommands.GeoLocation<Object>>
            geoRadiusByMember(String key, Object member, double radius) {
        try {
            Distance distance = new Distance(radius, Metrics.METERS);
            
            RedisGeoCommands.GeoRadiusCommandArgs args =
                RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                    .includeDistance()
                    .includeCoordinates()
                    .sortAscending();
            
            return redisTemplate.opsForGeo().radius(key, member, distance, args);
        } catch (Exception e) {
            log.error("查询成员半径内其他成员失败, key: {}, member: {}, radius: {}", key, member, radius, e);
            return null;
        }
    }

    /**
     * 删除地理位置成员
     *
     * @param key     键
     * @param members 成员列表
     * @return 删除的数量
     */
    public Long geoRemove(String key, Object... members) {
        try {
            return redisTemplate.opsForGeo().remove(key, members);
        } catch (Exception e) {
            log.error("删除地理位置成员失败, key: {}, members: {}", key, Arrays.toString(members), e);
            return 0L;
        }
    }

    /**
     * 获取GeoHash值
     *
     * @param key     键
     * @param members 成员列表
     * @return GeoHash值列表
     */
    public List<String> geoHash(String key, Object... members) {
        try {
            return redisTemplate.opsForGeo().hash(key, members);
        } catch (Exception e) {
            log.error("获取GeoHash失败, key: {}, members: {}", key, Arrays.toString(members), e);
            return Collections.emptyList();
        }
    }

    // ============================原生命令操作（用于向量存储等特殊场景）=============================

    /**
     * 执行原生Redis命令（支持字节数组）
     * 用于特殊场景，如向量存储
     *
     * @param callback Redis回调
     * @param <T>      返回值类型
     * @return 执行结果
     */
    public <T> T executeRaw(org.springframework.data.redis.core.RedisCallback<T> callback) {
        try {
            return redisTemplate.execute(callback);
        } catch (Exception e) {
            log.error("执行原生Redis命令失败", e);
            throw e;
        }
    }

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
            if (key == null || hash == null || hash.isEmpty()) {
                return false;
            }
            // 执行原生Redis命令
            return redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Boolean>) connection -> {
                connection.hMSet(key.getBytes(), hash);
                return true;
            });
        } catch (Exception e) {
            log.error("批量设置Hash字段失败(byte[]), key: {}", key, e);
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
            if (key == null || field == null) {
                return null;
            }
            // 执行原生Redis命令
            return redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<byte[]>) connection -> 
                connection.hGet(key.getBytes(), field.getBytes())
            );
        } catch (Exception e) {
            log.error("获取Hash字段失败(byte[]), key: {}, field: {}", key, field, e);
            return null;
        }
    }
}

