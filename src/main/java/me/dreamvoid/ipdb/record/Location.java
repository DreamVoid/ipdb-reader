package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的位置记录
 */
public final class Location extends AbstractRecord {

    @SerializedName("latitude")
    private final Double latitude;

    @SerializedName("longitude")
    private final Double longitude;

    @SerializedName("time_zone")
    private final String timeZone;

    @SerializedName("utc_offset")
    private final String utcOffset;

    /**
     * 创建空的位置记录
     */
    public Location() {
        this(null, null, null, null);
    }

    /**
     * 创建位置记录
     *
     * @param latitude  近似纬度
     * @param longitude 近似经度
     * @param timeZone  时区
     * @param utcOffset UTC 偏移
     */
    public Location(Double latitude, Double longitude, String timeZone, String utcOffset) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timeZone = timeZone;
        this.utcOffset = utcOffset;
    }

    /**
     * 获取位置的近似纬度
     *
     * @return 近似纬度
     */
    public Double getLatitude() {
        return this.latitude;
    }

    /**
     * 获取位置的近似经度
     *
     * @return 近似经度
     */
    public Double getLongitude() {
        return this.longitude;
    }

    /**
     * 获取位置对应的时区
     *
     * @return 时区
     */
    public String getTimeZone() {
        return this.timeZone;
    }

    /**
     * 获取位置对应的 UTC 偏移
     *
     * @return UTC 偏移
     */
    public String getUtcOffset() {
        return this.utcOffset;
    }
}
