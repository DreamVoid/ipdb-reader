package me.dreamvoid.ipdb.model;

import me.dreamvoid.ipdb.record.Continent;
import me.dreamvoid.ipdb.record.Country;
import me.dreamvoid.ipdb.record.Traits;

/**
 * 包含国家数据的响应模型的抽象基类
 */
public abstract class AbstractCountryResponse extends AbstractResponse {

    private final Continent continent;
    private final Country country;
    private final Traits traits;

    /**
     * 创建国家响应模型
     *
     * @param continent 大洲记录
     * @param country   国家记录
     * @param traits    特征记录
     */
    protected AbstractCountryResponse(Continent continent, Country country, Traits traits) {
        this.continent = continent != null ? continent : new Continent();
        this.country = country != null ? country : new Country();
        this.traits = traits != null ? traits : new Traits();
    }

    /**
     * 获取 IP 地址对应的大洲记录
     *
     * @return 大洲记录
     */
    public Continent getContinent() {
        return this.continent;
    }

    /**
     * 获取 IP 地址对应的国家记录
     *
     * @return 国家记录
     */
    public Country getCountry() {
        return this.country;
    }

    /**
     * 获取 IP 地址对应的特征记录
     *
     * @return 特征记录
     */
    public Traits getTraits() {
        return this.traits;
    }
}
