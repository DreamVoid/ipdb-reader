package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的城市记录
 */
public final class City extends AbstractNamedRecord {

    @SerializedName("china_city_code")
    private final String chinaCityCode;

    /**
     * 创建空的城市记录
     */
    public City() {
        this(null, null);
    }

    /**
     * 创建城市记录
     *
     * @param name          城市名称
     * @param chinaCityCode 中国行政区划城市代码
     */
    public City(String name, String chinaCityCode) {
        super(name);
        this.chinaCityCode = chinaCityCode;
    }

    /**
     * 获取中国行政区划城市代码
     *
     * @return 中国行政区划城市代码
     */
    public String getChinaCityCode() {
        return this.chinaCityCode;
    }
}
