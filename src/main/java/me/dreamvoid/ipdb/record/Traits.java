package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;
import me.dreamvoid.ipdb.Network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 与 IP 地址关联的特征记录
 */
public final class Traits extends AbstractRecord {

    @SerializedName("ip_address")
    private final String ipAddress;

    @SerializedName("network")
    private final Network network;

    @SerializedName("autonomous_system_number")
    private final Long autonomousSystemNumber;

    @SerializedName("autonomous_system_organization")
    private final String autonomousSystemOrganization;

    @SerializedName("owner_domain")
    private final String ownerDomain;

    @SerializedName("isp_domain")
    private final String ispDomain;

    @SerializedName("line")
    private final String line;

    @SerializedName("idc")
    private final String idc;

    @SerializedName("base_station")
    private final String baseStation;

    @SerializedName("is_anycast")
    private final boolean isAnycast;

    @SerializedName("route")
    private final String route;

    @SerializedName("area_code")
    private final String areaCode;

    @SerializedName("usage_type")
    private final String usageType;

    @SerializedName("asn_info")
    private final List<AsnInfo> asnInfos;

    /**
     * 创建空的特征记录
     */
    public Traits() {
        this(null, null, null, null, null, null, null, null, null, false, null, null, null, null);
    }

    /**
     * 创建特征记录
     *
     * @param ipAddress                    IP 地址
     * @param network                      所属网络
     * @param autonomousSystemNumber       自治系统号
     * @param autonomousSystemOrganization 自治系统所属组织
     * @param ownerDomain                  所有者域名
     * @param ispDomain                    ISP 域名
     * @param line                         线路信息
     * @param idc                          IDC 或 VPN 信息
     * @param baseStation                  基站信息
     * @param isAnycast                    是否属于任播网络
     * @param route                        路由前缀
     * @param areaCode                     区号
     * @param usageType                    使用类型
     * @param asnInfos                     ASN 信息列表
     */
    public Traits(String ipAddress, Network network, Long autonomousSystemNumber, String autonomousSystemOrganization, String ownerDomain, String ispDomain, String line, String idc, String baseStation, boolean isAnycast, String route, String areaCode, String usageType, List<AsnInfo> asnInfos) {
        this.ipAddress = ipAddress;
        this.network = network;
        this.autonomousSystemNumber = autonomousSystemNumber;
        this.autonomousSystemOrganization = autonomousSystemOrganization;
        this.ownerDomain = ownerDomain;
        this.ispDomain = ispDomain;
        this.line = line;
        this.idc = idc;
        this.baseStation = baseStation;
        this.isAnycast = isAnycast;
        this.route = route;
        this.areaCode = areaCode;
        this.usageType = usageType;
        this.asnInfos = asnInfos != null ? Collections.unmodifiableList(new ArrayList<>(asnInfos)) : Collections.<AsnInfo>emptyList();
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

    /**
     * 获取自治系统号
     *
     * @return 自治系统号
     */
    public Long getAutonomousSystemNumber() {
        return this.autonomousSystemNumber;
    }

    /**
     * 获取自治系统号对应的组织
     *
     * @return 自治系统所属组织
     */
    public String getAutonomousSystemOrganization() {
        return this.autonomousSystemOrganization;
    }

    /**
     * 获取所有者域名
     *
     * @return 所有者域名
     */
    public String getOwnerDomain() {
        return this.ownerDomain;
    }

    /**
     * 获取 ISP 域名
     *
     * @return ISP 域名
     */
    public String getIspDomain() {
        return this.ispDomain;
    }

    /**
     * 获取线路信息
     *
     * @return 线路信息
     */
    public String getLine() {
        return this.line;
    }

    /**
     * 获取 IDC 或 VPN 信息
     *
     * @return IDC 或 VPN 信息
     */
    public String getIdc() {
        return this.idc;
    }

    /**
     * 获取基站信息
     *
     * @return 基站信息
     */
    public String getBaseStation() {
        return this.baseStation;
    }

    /**
     * 判断 IP 地址是否属于任播网络
     *
     * @return 属于任播网络时返回 {@code true}
     */
    public boolean isAnycast() {
        return this.isAnycast;
    }

    /**
     * 获取路由前缀
     *
     * @return 路由前缀
     */
    public String getRoute() {
        return this.route;
    }

    /**
     * 获取区号
     *
     * @return 区号
     */
    public String getAreaCode() {
        return this.areaCode;
    }

    /**
     * 获取使用类型
     *
     * @return 使用类型
     */
    public String getUsageType() {
        return this.usageType;
    }

    /**
     * 获取 ASN 信息列表
     *
     * @return ASN 信息列表
     */
    public List<AsnInfo> getAsnInfos() {
        return new ArrayList<>(this.asnInfos);
    }
}
