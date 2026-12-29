package me.dreamvoid.ipdb.cache;

/**
 * 不进行任何缓存的 {@link NodeCache} 实现
 */
public final class NoCache implements NodeCache {

    private static final NoCache INSTANCE = new NoCache();

    /**
     * 创建无缓存实例
     */
    private NoCache() {
    }

    /**
     * 获取共享实例
     *
     * @return 共享的 {@code NoCache} 实例
     */
    public static NoCache getInstance() {
        return INSTANCE;
    }

    /**
     * 获取缓存值，此实现始终返回 {@code null}
     *
     * @param key 缓存键
     * @return 始终为 {@code null}
     */
    @Override
    public Object get(int key) {
        return null;
    }

    /**
     * 写入缓存值，此实现不执行任何操作
     *
     * @param key   缓存键
     * @param value 要缓存的值
     */
    @Override
    public void put(int key, Object value) {
        // No-op.
    }
}
