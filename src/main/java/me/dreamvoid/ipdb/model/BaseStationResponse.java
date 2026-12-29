package me.dreamvoid.ipdb.model;

import me.dreamvoid.ipdb.record.*;

import java.util.List;

/**
 * 基站数据模型
 */
public final class BaseStationResponse extends AbstractCityResponse {

    /**
     * 创建基站响应
     *
     * @param continent    大洲记录
     * @param country      国家记录
     * @param city         城市记录
     * @param location     位置记录
     * @param subdivisions 行政区列表
     * @param district     区县记录
     * @param traits       特征记录
     */
    public BaseStationResponse(Continent continent, Country country, City city, Location location, List<Subdivision> subdivisions, District district, Traits traits) {
        super(continent, country, city, location, subdivisions, district, traits);
    }
}
