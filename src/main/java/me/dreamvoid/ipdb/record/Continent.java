package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的大洲记录
 */
public final class Continent extends AbstractRecord {

    @SerializedName("code")
    private final String code;

    /**
     * 创建空的大洲记录
     */
    public Continent() {
        this(null);
    }

    /**
     * 创建大洲记录
     *
     * @param code 大洲代码
     */
    public Continent(String code) {
        this.code = code;
    }

    /**
     * 获取大洲代码
     *
     * @return 大洲代码
     */
    public String getCode() {
        return this.code;
    }
}
