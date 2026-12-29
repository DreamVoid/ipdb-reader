package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的区县记录
 */
public final class District extends AbstractNamedRecord {

    @SerializedName("china_district_code")
    private final String chinaDistrictCode;

    @SerializedName("china_admin_code")
    private final String chinaAdminCode;

    @SerializedName("covering_radius")
    private final Double coveringRadius;

    @SerializedName("latitude")
    private final Double latitude;

    @SerializedName("longitude")
    private final Double longitude;

    /**
     * 创建空的区县记录
     */
    public District() {
        this(null, null, null, null, null, null);
    }

    /**
     * 创建区县记录
     *
     * @param name              区县名称
     * @param chinaDistrictCode 中国行政区划区县代码
     * @param chinaAdminCode    中国行政区划代码
     * @param coveringRadius    近似覆盖半径（千米）
     * @param latitude          近似纬度
     * @param longitude         近似经度
     */
    public District(String name, String chinaDistrictCode, String chinaAdminCode, Double coveringRadius, Double latitude, Double longitude) {
        super(name);
        this.chinaDistrictCode = chinaDistrictCode;
        this.chinaAdminCode = chinaAdminCode;
        this.coveringRadius = coveringRadius;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * 获取中国行政区划区县代码
     *
     * @return 区县代码
     */
    public String getChinaDistrictCode() {
        return this.chinaDistrictCode;
    }

    /**
     * 获取中国行政区划代码
     *
     * @return 行政区划代码
     */
    public String getChinaAdminCode() {
        return this.chinaAdminCode;
    }

    /**
     * 获取近似覆盖半径
     *
     * @return 以千米为单位的覆盖半径
     */
    public Double getCoveringRadius() {
        return this.coveringRadius;
    }

    /**
     * 获取区县的近似纬度
     *
     * @return 近似纬度
     */
    public Double getLatitude() {
        return this.latitude;
    }

    /**
     * 获取区县的近似经度
     *
     * @return 近似经度
     */
    public Double getLongitude() {
        return this.longitude;
    }
}
