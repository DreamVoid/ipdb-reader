package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的行政区记录
 */
public final class Subdivision extends AbstractNamedRecord {

    @SerializedName("china_region_code")
    private final String chinaRegionCode;

    /**
     * 创建空的行政区记录
     */
    public Subdivision() {
        this(null, null);
    }

    /**
     * 创建行政区记录
     *
     * @param name            行政区名称
     * @param chinaRegionCode 中国行政区划区域代码
     */
    public Subdivision(String name, String chinaRegionCode) {
        super(name);
        this.chinaRegionCode = chinaRegionCode;
    }

    /**
     * 获取中国行政区划区域代码
     *
     * @return 中国行政区划区域代码
     */
    public String getChinaRegionCode() {
        return this.chinaRegionCode;
    }
}
