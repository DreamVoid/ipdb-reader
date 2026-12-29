package me.dreamvoid.ipdb.record;

/**
 * 带有名称的记录基类
 */
public abstract class AbstractNamedRecord extends AbstractRecord {

    private final String name;

    /**
     * 创建空的命名记录
     */
    protected AbstractNamedRecord() {
        this(null);
    }

    /**
     * 创建命名记录
     *
     * @param name 记录名称
     */
    protected AbstractNamedRecord(String name) {
        this.name = name;
    }

    /**
     * 获取此记录的名称
     *
     * @return 记录名称，不存在时返回 {@code null}
     */
    public String getName() {
        return this.name;
    }
}
