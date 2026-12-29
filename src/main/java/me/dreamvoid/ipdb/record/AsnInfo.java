package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的 ASN 信息记录
 */
public final class AsnInfo extends AbstractRecord {

    @SerializedName("asn")
    private final Long autonomousSystemNumber;

    @SerializedName("reg")
    private final String registry;

    @SerializedName("cc")
    private final String countryIsoCode;

    @SerializedName("net")
    private final String networkName;

    @SerializedName("org")
    private final String organization;

    @SerializedName("type")
    private final String type;

    @SerializedName("domain")
    private final String domain;

    /**
     * 创建空的 ASN 信息记录
     */
    public AsnInfo() {
        this(null, null, null, null, null, null, null);
    }

    /**
     * 创建 ASN 信息记录
     *
     * @param autonomousSystemNumber 自治系统号
     * @param registry               区域互联网注册管理机构
     * @param countryIsoCode         两位国家代码
     * @param networkName            网络名称
     * @param organization           组织名称
     * @param type                   ASN 类型
     * @param domain                 与 ASN 关联的域名
     */
    public AsnInfo(Long autonomousSystemNumber, String registry, String countryIsoCode, String networkName, String organization, String type, String domain) {
        this.autonomousSystemNumber = autonomousSystemNumber;
        this.registry = registry;
        this.countryIsoCode = countryIsoCode;
        this.networkName = networkName;
        this.organization = organization;
        this.type = type;
        this.domain = domain;
    }

    /**
     * 获取自治系统号
     *
     * @return 自治系统号
     */
    public Long getAutonomousSystemNumber() {
        return this.autonomousSystemNumber;
    }

    /**
     * 获取区域互联网注册管理机构
     *
     * @return 区域互联网注册管理机构
     */
    public String getRegistry() {
        return this.registry;
    }

    /**
     * 获取两位国家代码
     *
     * @return 两位国家代码
     */
    public String getCountryIsoCode() {
        return this.countryIsoCode;
    }

    /**
     * 获取网络名称
     *
     * @return 网络名称
     */
    public String getNetworkName() {
        return this.networkName;
    }

    /**
     * 获取组织名称
     *
     * @return 组织名称
     */
    public String getOrganization() {
        return this.organization;
    }

    /**
     * 获取 ASN 类型
     *
     * @return ASN 类型
     */
    public String getType() {
        return this.type;
    }

    /**
     * 获取与 ASN 关联的域名
     *
     * @return 域名
     */
    public String getDomain() {
        return this.domain;
    }
}
