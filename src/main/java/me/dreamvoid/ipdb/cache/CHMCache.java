package me.dreamvoid.ipdb.cache;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于 {@link ConcurrentHashMap} 的线程安全缓存
 *
 * <p>缓存没有淘汰策略，达到设定容量后不再接受新条目。</p>
 */
public class CHMCache implements NodeCache {

    private static final int DEFAULT_CAPACITY = 4096;

    private final int capacity;
    private final ConcurrentHashMap<Integer, Object> cache;
    private volatile boolean cacheFull = false;

    /**
     * 使用默认容量创建缓存
     */
    public CHMCache() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * 使用指定容量创建缓存
     *
     * @param capacity 缓存可容纳的最大条目数
     */
    public CHMCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.cache = new ConcurrentHashMap<>(capacity);
    }

    /**
     * 获取指定键对应的缓存值
     *
     * @param key 缓存键
     * @return 缓存值，不存在时返回 {@code null}
     */
    @Override
    public Object get(int key) {
        return this.cache.get(key);
    }

    /**
     * 缓存指定键值对，缓存已满时忽略该操作
     *
     * @param key   缓存键
     * @param value 要缓存的值
     */
    @Override
    public void put(int key, Object value) {
        if (this.cacheFull) {
            return;
        }
        if (this.cache.size() < this.capacity) {
            this.cache.put(key, value);
        } else {
            this.cacheFull = true;
        }
    }
}
