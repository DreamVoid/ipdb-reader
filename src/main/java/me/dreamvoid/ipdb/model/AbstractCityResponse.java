package me.dreamvoid.ipdb.model;

import me.dreamvoid.ipdb.record.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 包含城市数据的响应模型的抽象基类
 */
public abstract class AbstractCityResponse extends AbstractCountryResponse {

    private final City city;
    private final Location location;
    private final List<Subdivision> subdivisions;
    private final District district;

    /**
     * 创建城市响应模型
     *
     * @param continent    大洲记录
     * @param country      国家记录
     * @param city         城市记录
     * @param location     位置记录
     * @param subdivisions 行政区列表
     * @param district     区县记录
     * @param traits       特征记录
     */
    protected AbstractCityResponse(Continent continent, Country country, City city, Location location, List<Subdivision> subdivisions, District district, Traits traits) {
        super(continent, country, traits);
        this.city = city != null ? city : new City();
        this.location = location != null ? location : new Location();
        this.subdivisions = subdivisions != null ? Collections.unmodifiableList(new ArrayList<>(subdivisions)) : Collections.<Subdivision>emptyList();
        this.district = district != null ? district : new District();
    }

    /**
     * 获取 IP 地址对应的城市记录
     *
     * @return 城市记录
     */
    public City getCity() {
        return this.city;
    }

    /**
     * 获取 IP 地址对应的位置记录
     *
     * @return 位置记录
     */
    public Location getLocation() {
        return this.location;
    }

    /**
     * 获取 IP 地址对应的行政区列表
     *
     * @return 按从最宽泛到最具体排序的行政区列表
     */
    public List<Subdivision> getSubdivisions() {
        return new ArrayList<>(this.subdivisions);
    }

    /**
     * 获取 IP 地址对应的区县记录
     *
     * @return 区县记录
     */
    public District getDistrict() {
        return this.district;
    }

    /**
     * 获取最具体的行政区
     *
     * @return 最具体的行政区，不存在时返回空的行政区记录
     */
    public Subdivision getMostSpecificSubdivision() {
        if (this.subdivisions.isEmpty()) {
            return new Subdivision();
        }
        return this.subdivisions.get(this.subdivisions.size() - 1);
    }

    /**
     * 获取最宽泛的行政区
     *
     * @return 最宽泛的行政区，不存在时返回空的行政区记录
     */
    public Subdivision getLeastSpecificSubdivision() {
        if (this.subdivisions.isEmpty()) {
            return new Subdivision();
        }
        return this.subdivisions.get(0);
    }
}
