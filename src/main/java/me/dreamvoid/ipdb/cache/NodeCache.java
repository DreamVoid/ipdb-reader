package me.dreamvoid.ipdb.cache;

import me.dreamvoid.ipdb.Reader;

/**
 * 可插拔的已解码记录缓存
 *
 * <p>缓存的作用域为单个 {@link Reader}，并需在并发查询时保持线程安全。</p>
 */
public interface NodeCache {

    /**
     * 获取指定键对应的缓存值
     *
     * @param key 缓存键
     * @return 缓存值，不存在时返回 {@code null}
     */
    Object get(int key);

    /**
     * 缓存指定键值对
     *
     * @param key   缓存键
     * @param value 要缓存的值
     */
    void put(int key, Object value);
}
