package me.dreamvoid.ipdb.model;

import com.google.gson.annotations.SerializedName;
import me.dreamvoid.ipdb.Network;

/**
 * IP 风险数据模型
 */
public final class RiskResponse extends AbstractResponse {

    @SerializedName("score")
    private final Integer score;

    @SerializedName("behavior")
    private final String behavior;

    @SerializedName("country_code")
    private final String countryCode;

    @SerializedName("first_seen")
    private final String firstSeen;

    @SerializedName("last_seen")
    private final String lastSeen;

    @SerializedName("risk_type")
    private final String riskType;

    @SerializedName("risk_score")
    private final Integer riskScore;

    @SerializedName("ip_address")
    private final String ipAddress;

    @SerializedName("network")
    private final Network network;

    /**
     * 创建 IP 风险响应
     *
     * @param score       风险分数
     * @param behavior    行为描述
     * @param countryCode 两位国家代码
     * @param firstSeen   首次出现日期
     * @param lastSeen    最近出现日期
     * @param riskType    风险类型
     * @param riskScore   V2 风险字段集中的风险分数
     * @param ipAddress   查询的 IP 地址
     * @param network     记录所属的网络
     */
    public RiskResponse(Integer score, String behavior, String countryCode, String firstSeen, String lastSeen, String riskType, Integer riskScore, String ipAddress, Network network) {
        this.score = score;
        this.behavior = behavior;
        this.countryCode = countryCode;
        this.firstSeen = firstSeen;
        this.lastSeen = lastSeen;
        this.riskType = riskType;
        this.riskScore = riskScore;
        this.ipAddress = ipAddress;
        this.network = network;
    }

    /**
     * 获取风险分数
     *
     * @return 风险分数
     */
    public Integer getScore() {
        return this.score;
    }

    /**
     * 获取行为描述
     *
     * @return 行为描述
     */
    public String getBehavior() {
        return this.behavior;
    }

    /**
     * 获取两位国家代码
     *
     * @return 两位国家代码
     */
    public String getCountryCode() {
        return this.countryCode;
    }

    /**
     * 获取首次出现日期
     *
     * @return 首次出现日期
     */
    public String getFirstSeen() {
        return this.firstSeen;
    }

    /**
     * 获取最近出现日期
     *
     * @return 最近出现日期
     */
    public String getLastSeen() {
        return this.lastSeen;
    }

    /**
     * 获取风险类型
     *
     * @return 风险类型
     */
    public String getRiskType() {
        return this.riskType;
    }

    /**
     * 获取 V2 风险字段集中的风险分数
     *
     * @return V2 风险分数
     */
    public Integer getRiskScore() {
        return this.riskScore;
    }

    /**
     * 获取模型数据对应的 IP 地址
     *
     * @return IP 地址
     */
    public String getIpAddress() {
        return this.ipAddress;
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
