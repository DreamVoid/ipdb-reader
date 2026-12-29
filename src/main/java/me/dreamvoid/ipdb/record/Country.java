package me.dreamvoid.ipdb.record;

import com.google.gson.annotations.SerializedName;

/**
 * 与 IP 地址关联的国家记录
 */
public final class Country extends AbstractNamedRecord {

    @SerializedName("iso_code")
    private final String isoCode;

    @SerializedName("country_code3")
    private final String countryCode3;

    @SerializedName("is_in_european_union")
    private final boolean isInEuropeanUnion;

    @SerializedName("currency_code")
    private final String currencyCode;

    @SerializedName("currency_name")
    private final String currencyName;

    @SerializedName("idd_code")
    private final String iddCode;

    /**
     * 创建空的国家记录
     */
    public Country() {
        this(null, null, null, false, null, null, null);
    }

    /**
     * 创建国家记录
     *
     * @param name              国家名称
     * @param isoCode           两位 ISO 3166-1 alpha 国家代码
     * @param countryCode3      三位国家代码
     * @param isInEuropeanUnion 是否属于欧盟
     * @param currencyCode      货币代码
     * @param currencyName      本地化货币名称
     * @param iddCode           国际直拨电话区号
     */
    public Country(String name, String isoCode, String countryCode3, boolean isInEuropeanUnion, String currencyCode, String currencyName, String iddCode) {
        super(name);
        this.isoCode = isoCode;
        this.countryCode3 = countryCode3;
        this.isInEuropeanUnion = isInEuropeanUnion;
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.iddCode = iddCode;
    }

    /**
     * 获取国家的两位 ISO 3166-1 alpha 代码
     *
     * @return 两位 ISO 3166-1 alpha 代码
     */
    public String getIsoCode() {
        return this.isoCode;
    }

    /**
     * 获取三位国家代码
     *
     * @return 三位国家代码
     */
    public String getCountryCode3() {
        return this.countryCode3;
    }

    /**
     * 判断国家是否为欧盟成员国
     *
     * @return 属于欧盟时返回 {@code true}
     */
    public boolean isInEuropeanUnion() {
        return this.isInEuropeanUnion;
    }

    /**
     * 获取国家的货币代码
     *
     * @return 货币代码
     */
    public String getCurrencyCode() {
        return this.currencyCode;
    }

    /**
     * 获取国家货币的本地化名称
     *
     * @return 货币名称
     */
    public String getCurrencyName() {
        return this.currencyName;
    }

    /**
     * 获取国际直拨电话区号
     *
     * @return 国际直拨电话区号
     */
    public String getIddCode() {
        return this.iddCode;
    }
}
