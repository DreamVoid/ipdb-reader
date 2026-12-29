package me.dreamvoid.ipdb.model;

import com.google.gson.annotations.SerializedName;
import me.dreamvoid.ipdb.Network;
import me.dreamvoid.ipdb.record.AsnInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ASN 数据模型
 */
public final class AsnResponse extends AbstractResponse {

    @SerializedName("autonomous_system_number")
    private final Long autonomousSystemNumber;

    @SerializedName("autonomous_system_organization")
    private final String autonomousSystemOrganization;

    @SerializedName("asn_info")
    private final List<AsnInfo> asnInfos;

    @SerializedName("ip_address")
    private final String ipAddress;

    @SerializedName("network")
    private final Network network;

    /**
     * 创建 ASN 响应
     *
     * @param autonomousSystemNumber       自治系统号
     * @param autonomousSystemOrganization 自治系统所属组织
     * @param asnInfos                     ASN 信息列表
     * @param ipAddress                    查询的 IP 地址
     * @param network                      记录所属的网络
     */
    public AsnResponse(Long autonomousSystemNumber, String autonomousSystemOrganization, List<AsnInfo> asnInfos, String ipAddress, Network network) {
        this.autonomousSystemNumber = autonomousSystemNumber;
        this.autonomousSystemOrganization = autonomousSystemOrganization;
        this.asnInfos = asnInfos != null ? Collections.unmodifiableList(new ArrayList<>(asnInfos)) : Collections.<AsnInfo>emptyList();
        this.ipAddress = ipAddress;
        this.network = network;
    }

    /**
     * 获取 IP 地址对应的自治系统号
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
     * 获取 ASN 信息列表
     *
     * @return ASN 信息列表
     */
    public List<AsnInfo> getAsnInfos() {
        return new ArrayList<>(this.asnInfos);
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
