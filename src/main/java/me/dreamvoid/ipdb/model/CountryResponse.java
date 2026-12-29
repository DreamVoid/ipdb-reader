package me.dreamvoid.ipdb.model;

import me.dreamvoid.ipdb.record.Continent;
import me.dreamvoid.ipdb.record.Country;
import me.dreamvoid.ipdb.record.Traits;

/**
 * 国家数据模型
 */
public final class CountryResponse extends AbstractCountryResponse {

    /**
     * 创建国家响应
     *
     * @param continent 大洲记录
     * @param country   国家记录
     * @param traits    特征记录
     */
    public CountryResponse(Continent continent, Country country, Traits traits) {
        super(continent, country, traits);
    }
}
