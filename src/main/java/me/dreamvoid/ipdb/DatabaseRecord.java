package me.dreamvoid.ipdb;

/**
 * 已解码的数据库记录及其所属网络
 *
 * @param <T> 解码后的记录数据类型
 */
public final class DatabaseRecord<T> {

    private final T data;
    private final Network network;

    /**
     * 创建数据库记录
     *
     * @param data    解码后的记录数据
     * @param network 记录所属的网络
     */
    public DatabaseRecord(T data, Network network) {
        this.data = data;
        this.network = network;
    }

    /**
     * 获取解码后的记录数据
     *
     * @return 解码后的记录数据，地址未收录时返回 {@code null}
     */
    public T getData() {
        return this.data;
    }

    /**
     * 获取记录所属的网络
     *
     * @return 记录所属的网络
     */
    public Network getNetwork() {
        return this.network;
    }
}
