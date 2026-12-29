package me.dreamvoid.ipdb;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import me.dreamvoid.ipdb.cache.NoCache;
import me.dreamvoid.ipdb.cache.NodeCache;
import me.dreamvoid.ipdb.exception.AddressNotFoundException;
import me.dreamvoid.ipdb.exception.InvalidDatabaseException;
import me.dreamvoid.ipdb.exception.IpdbException;
import me.dreamvoid.ipdb.model.*;
import me.dreamvoid.ipdb.record.*;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.util.*;

/**
 * 提供 IPDB 数据库的查询方法
 *
 * <p>实例在构造后不可变，可安全地在多线程间共享，建议复用一个实例而不是每次查询都创建新实例。</p>
 */
public class DatabaseReader implements Closeable {

    private static final Gson GSON = new Gson();

    /**
     * 数据库类型标志位
     */
    private enum DatabaseType {
        COUNTRY, CITY, ASN, RISK, DISTRICT, IDC, BASE_STATION;

        /**
         * 此类型对应的位标志
         */
        final int type = 1 << ordinal();
    }

    private final Reader reader;
    private final Metadata metadata;
    private final int databaseType;

    /**
     * 使用构建器创建数据库读取器
     *
     * @param builder 数据库读取器构建器
     * @throws IOException 打开或解析数据库时发生错误
     */
    private DatabaseReader(Builder builder) throws IOException {
        if (builder.stream != null) {
            this.reader = new Reader(builder.stream, builder.cache);
        } else if (builder.database != null) {
            this.reader = new Reader(builder.database, builder.mode, builder.cache);
        } else {
            throw new IllegalArgumentException("Unsupported Builder configuration: expected either File or InputStream");
        }
        this.metadata = this.reader.getMetadata();
        this.databaseType = computeDatabaseType(this.metadata);
    }

    /**
     * {@code DatabaseReader} 的构建器
     */
    public static final class Builder {
        private final File database;
        private final InputStream stream;
        private Reader.FileMode mode = Reader.FileMode.MEMORY_MAPPED;
        private NodeCache cache = NoCache.getInstance();

        /**
         * 使用输入流作为数据库来源创建构建器
         *
         * @param stream 包含数据库内容的输入流
         */
        public Builder(InputStream stream) {
            this.stream = stream;
            this.database = null;
        }

        /**
         * 使用数据库文件创建构建器
         *
         * @param database 数据库文件
         */
        public Builder(File database) {
            this.database = database;
            this.stream = null;
        }

        /**
         * 设置节点缓存
         *
         * @param cache 要使用的缓存
         * @return 当前构建器
         */
        public Builder withCache(NodeCache cache) {
            if (cache == null) {
                throw new IllegalArgumentException("cache cannot be null");
            }
            this.cache = cache;
            return this;
        }

        /**
         * 设置数据库文件的打开模式
         *
         * @param mode 文件打开模式
         * @return 当前构建器
         */
        public Builder fileMode(Reader.FileMode mode) {
            if (mode == null) {
                throw new IllegalArgumentException("fileMode cannot be null");
            }
            if (this.stream != null && mode != Reader.FileMode.MEMORY) {
                throw new IllegalArgumentException("Only FileMode.MEMORY is supported when using an InputStream.");
            }
            this.mode = mode;
            return this;
        }

        /**
         * 根据当前配置构建 {@code DatabaseReader}
         *
         * @return 新的 {@code DatabaseReader} 实例
         * @throws IOException 打开或解析数据库时发生错误
         */
        public DatabaseReader build() throws IOException {
            return new DatabaseReader(this);
        }
    }

    /**
     * 根据元数据字段计算数据库类型标志
     *
     * @param metadata 数据库元数据
     * @return 数据库类型标志位
     */
    private static int computeDatabaseType(Metadata metadata) {
        Set<String> fields = new HashSet<>(metadata.getFields());
        int type = 0;
        if (fields.contains("country_name") || fields.contains("country_code")) {
            type |= DatabaseType.COUNTRY.type;
        }
        if (fields.contains("country_name") && fields.contains("city_name")) {
            type |= DatabaseType.CITY.type;
        }
        if (fields.contains("asn") || fields.contains("asn_info")) {
            type |= DatabaseType.ASN.type;
        }
        if (fields.contains("score") || fields.contains("behavior") || fields.contains("risk_score") || fields.contains("risk_type")) {
            type |= DatabaseType.RISK.type;
        }
        if (fields.contains("district_name") || fields.contains("district_info")) {
            type |= DatabaseType.DISTRICT.type;
        }
        if (fields.contains("idc")) {
            type |= DatabaseType.IDC.type;
        }
        if (fields.contains("base_station")) {
            type |= DatabaseType.BASE_STATION.type;
        }
        return type;
    }

    /**
     * 检查数据库是否支持指定查询类型
     *
     * @param expected 期望的数据库类型
     * @param method   调用的查询方法名
     */
    private void ensureSupported(DatabaseType expected, String method) {
        if ((this.databaseType & expected.type) == 0) {
            throw new UnsupportedOperationException("Invalid attempt to open a " + this.metadata.getFields() + " database using the " + method + " method");
        }
    }

    /**
     * 保存一次查询的原始记录与网络信息
     */
    private static final class Lookup {
        final RawRecord raw;
        final String ipAddress;
        final Network network;

        /**
         * 创建查询结果
         *
         * @param raw       原始记录
         * @param ipAddress 查询的 IP 地址字符串
         * @param network   记录所属的网络
         */
        Lookup(RawRecord raw, String ipAddress, Network network) {
            this.raw = raw;
            this.ipAddress = ipAddress;
            this.network = network;
        }
    }

    /**
     * 将查询结果映射为响应对象
     *
     * @param <T> 响应类型
     */
    private interface LookupMapper<T> {
        /**
         * 将查询结果映射为响应对象
         *
         * @param lookup 查询结果
         * @return 响应对象
         * @throws IOException 读取数据库时发生错误
         */
        T map(Lookup lookup) throws IOException;
    }

    /**
     * 执行查询并将结果映射为响应
     *
     * @param ipAddress 要查询的 IP 地址
     * @param mapper    查询结果映射器
     * @param <T>       响应类型
     * @return 包含响应的 Optional，地址未收录时为空
     * @throws IOException 读取数据库时发生错误
     */
    private <T> Optional<T> withLookup(InetAddress ipAddress, LookupMapper<T> mapper) throws IOException {
        Optional<Lookup> result = lookup(ipAddress);
        if (!result.isPresent()) {
            return Optional.empty();
        }
        return Optional.of(mapper.map(result.get()));
    }

    /**
     * 查询 IP 地址并获取原始记录与网络信息
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 查询结果，地址未收录时为空
     * @throws IOException 读取数据库时发生错误
     */
    private Optional<Lookup> lookup(InetAddress ipAddress) throws IOException {
        if (ipAddress == null) {
            throw new NullPointerException("ipAddress");
        }
        DatabaseRecord<RawRecord> record = this.reader.lookupRecord(ipAddress);
        RawRecord raw = record.getData();
        if (raw == null) {
            return Optional.empty();
        }
        return Optional.of(new Lookup(raw, ipAddress.getHostAddress(), record.getNetwork()));
    }

    /**
     * 创建地址未收录异常
     *
     * @param ipAddress 未收录的 IP 地址
     * @return 地址未收录异常
     */
    private static AddressNotFoundException notFound(InetAddress ipAddress) {
        return new AddressNotFoundException("The address " + ipAddress.getHostAddress() + " is not in the database.");
    }

    /**
     * 查询指定 IP 地址的国家数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的国家数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public CountryResponse country(InetAddress ipAddress) throws IOException, IpdbException {
        return tryCountry(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的国家数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含国家数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<CountryResponse> tryCountry(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.COUNTRY, "country");
        return withLookup(ipAddress, lookup -> new CountryResponse(buildContinent(lookup.raw), buildCountry(lookup.raw), buildTraits(lookup)));
    }

    /**
     * 查询指定 IP 地址的城市数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的城市数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public CityResponse city(InetAddress ipAddress) throws IOException, IpdbException {
        return tryCity(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的城市数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含城市数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<CityResponse> tryCity(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.CITY, "city");
        return withLookup(ipAddress, lookup -> new CityResponse(buildContinent(lookup.raw), buildCountry(lookup.raw), buildCity(lookup.raw), buildLocation(lookup.raw), buildSubdivisions(lookup.raw), buildDistrict(lookup.raw), buildTraits(lookup)));
    }

    /**
     * 查询指定 IP 地址的 ASN 数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的 ASN 数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public AsnResponse asn(InetAddress ipAddress) throws IOException, IpdbException {
        return tryAsn(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的 ASN 数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含 ASN 数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<AsnResponse> tryAsn(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.ASN, "asn");
        return withLookup(ipAddress, this::buildAsnResponse);
    }

    /**
     * 查询指定 IP 地址的 IP 风险数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的 IP 风险数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public RiskResponse risk(InetAddress ipAddress) throws IOException, IpdbException {
        return tryRisk(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的 IP 风险数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含 IP 风险数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<RiskResponse> tryRisk(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.RISK, "risk");
        return withLookup(ipAddress, this::buildRiskResponse);
    }

    /**
     * 查询指定 IP 地址的区县数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的区县数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public DistrictResponse district(InetAddress ipAddress) throws IOException, IpdbException {
        return tryDistrict(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的区县数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含区县数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<DistrictResponse> tryDistrict(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.DISTRICT, "district");
        return withLookup(ipAddress, lookup -> new DistrictResponse(buildContinent(lookup.raw), buildCountry(lookup.raw), buildCity(lookup.raw), buildLocation(lookup.raw), buildSubdivisions(lookup.raw), buildDistrict(lookup.raw), buildTraits(lookup)));
    }

    /**
     * 查询指定 IP 地址的 IDC 数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的 IDC 数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public IdcResponse idc(InetAddress ipAddress) throws IOException, IpdbException {
        return tryIdc(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的 IDC 数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含 IDC 数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<IdcResponse> tryIdc(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.IDC, "idc");
        return withLookup(ipAddress, lookup -> new IdcResponse(buildContinent(lookup.raw), buildCountry(lookup.raw), buildCity(lookup.raw), buildLocation(lookup.raw), buildSubdivisions(lookup.raw), buildDistrict(lookup.raw), buildTraits(lookup)));
    }

    /**
     * 查询指定 IP 地址的基站数据
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 该 IP 地址对应的基站数据
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public BaseStationResponse baseStation(InetAddress ipAddress) throws IOException, IpdbException {
        return tryBaseStation(ipAddress).orElseThrow(() -> notFound(ipAddress));
    }

    /**
     * 查询指定 IP 地址的基站数据，地址未收录时返回空结果
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含基站数据的 Optional，地址未收录时为空
     * @throws IOException   读取数据库时发生 I/O 错误
     * @throws IpdbException 查询过程中发生错误
     */
    public Optional<BaseStationResponse> tryBaseStation(InetAddress ipAddress) throws IOException, IpdbException {
        ensureSupported(DatabaseType.BASE_STATION, "baseStation");
        return withLookup(ipAddress, lookup -> new BaseStationResponse(buildContinent(lookup.raw), buildCountry(lookup.raw), buildCity(lookup.raw), buildLocation(lookup.raw), buildSubdivisions(lookup.raw), buildDistrict(lookup.raw), buildTraits(lookup)));
    }

    /**
     * 构建大洲记录
     *
     * @param raw 原始记录
     * @return 大洲记录
     */
    private Continent buildContinent(RawRecord raw) {
        return new Continent(raw.get("continent_code"));
    }

    /**
     * 构建国家记录
     *
     * @param raw 原始记录
     * @return 国家记录
     */
    private Country buildCountry(RawRecord raw) {
        return new Country(raw.get("country_name"), raw.get("country_code"), raw.get("country_code3"), parseBoolean(raw.get("european_union")), raw.get("currency_code"), raw.get("currency_name"), raw.get("idd_code"));
    }

    /**
     * 构建城市记录
     *
     * @param raw 原始记录
     * @return 城市记录
     */
    private City buildCity(RawRecord raw) {
        return new City(raw.get("city_name"), raw.get("china_city_code"));
    }

    /**
     * 构建位置记录
     *
     * @param raw 原始记录
     * @return 位置记录
     */
    private Location buildLocation(RawRecord raw) {
        return new Location(parseDouble(raw.get("latitude")), parseDouble(raw.get("longitude")), raw.get("timezone"), raw.get("utc_offset"));
    }

    /**
     * 构建行政区列表
     *
     * @param raw 原始记录
     * @return 行政区列表
     */
    private List<Subdivision> buildSubdivisions(RawRecord raw) {
        String name = raw.get("region_name");
        String chinaRegionCode = raw.get("china_region_code");
        if (name == null && chinaRegionCode == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(new Subdivision(name, chinaRegionCode));
    }

    /**
     * 构建区县记录
     *
     * @param raw 原始记录
     * @return 区县记录
     * @throws InvalidDatabaseException 区县 JSON 信息格式错误时抛出
     */
    private District buildDistrict(RawRecord raw) throws InvalidDatabaseException {
        String name = raw.get("district_name");
        DistrictInfoJson primaryInfo = null;
        for (String language : this.metadata.getLanguages()) {
            String json = raw.get(language, "district_info");
            if (json == null) {
                continue;
            }
            DistrictInfoJson info = parseDistrictInfo(json);
            if (info == null) {
                continue;
            }
            if (primaryInfo == null) {
                primaryInfo = info;
            }
            if (name == null) {
                name = blankToNull(info.districtName);
            }
        }

        String chinaDistrictCode = raw.get("china_district_code");
        String chinaAdminCode = raw.get("china_admin_code");
        Double coveringRadius = parseDouble(raw.get("covering_radius"));
        Double latitude = parseDouble(raw.get("latitude"));
        Double longitude = parseDouble(raw.get("longitude"));
        if (primaryInfo != null) {
            if (chinaDistrictCode == null) {
                chinaDistrictCode = blankToNull(primaryInfo.chinaDistrictCode);
            }
            if (chinaAdminCode == null) {
                chinaAdminCode = blankToNull(primaryInfo.chinaAdminCode);
            }
            if (coveringRadius == null) {
                coveringRadius = parseDouble(primaryInfo.coveringRadius);
            }
            if (latitude == null) {
                latitude = parseDouble(primaryInfo.latitude);
            }
            if (longitude == null) {
                longitude = parseDouble(primaryInfo.longitude);
            }
        }
        return new District(name, chinaDistrictCode, chinaAdminCode, coveringRadius, latitude, longitude);
    }

    /**
     * 构建特征记录
     *
     * @param lookup 查询结果
     * @return 特征记录
     * @throws InvalidDatabaseException ASN 信息格式错误时抛出
     */
    private Traits buildTraits(Lookup lookup) throws InvalidDatabaseException {
        RawRecord raw = lookup.raw;
        List<AsnInfo> asnInfos = buildAsnInfos(raw);
        Long asn = parseAsn(raw.get("asn"));
        String asnOrganization = null;
        if (!asnInfos.isEmpty()) {
            AsnInfo first = asnInfos.get(0);
            if (asn == null) {
                asn = first.getAutonomousSystemNumber();
            }
            asnOrganization = first.getOrganization();
        }
        return new Traits(lookup.ipAddress, lookup.network, asn, asnOrganization, raw.get("owner_domain"), raw.get("isp_domain"), raw.get("line"), raw.get("idc"), raw.get("base_station"), parseBoolean(raw.get("anycast")), raw.get("route"), raw.get("area_code"), raw.get("usage_type"), asnInfos);
    }

    /**
     * 构建 ASN 响应
     *
     * @param lookup 查询结果
     * @return ASN 响应
     * @throws InvalidDatabaseException ASN 信息格式错误时抛出
     */
    private AsnResponse buildAsnResponse(Lookup lookup) throws InvalidDatabaseException {
        RawRecord raw = lookup.raw;
        List<AsnInfo> asnInfos = buildAsnInfos(raw);
        Long asn = parseAsn(raw.get("asn"));
        String organization = null;
        if (!asnInfos.isEmpty()) {
            AsnInfo first = asnInfos.get(0);
            if (asn == null) {
                asn = first.getAutonomousSystemNumber();
            }
            organization = first.getOrganization();
        }
        return new AsnResponse(asn, organization, asnInfos, lookup.ipAddress, lookup.network);
    }

    /**
     * 构建 IP 风险响应
     *
     * @param lookup 查询结果
     * @return IP 风险响应
     */
    private RiskResponse buildRiskResponse(Lookup lookup) {
        RawRecord raw = lookup.raw;
        return new RiskResponse(parseInt(raw.get("score")), raw.get("behavior"), raw.get("country_code"), raw.get("first_seen"), raw.get("last_seen"), raw.get("risk_type"), parseInt(raw.get("risk_score")), lookup.ipAddress, lookup.network);
    }

    /**
     * 解析 ASN 信息列表
     *
     * @param raw 原始记录
     * @return ASN 信息列表
     * @throws InvalidDatabaseException ASN 信息 JSON 格式错误时抛出
     */
    private List<AsnInfo> buildAsnInfos(RawRecord raw) throws InvalidDatabaseException {
        String json = raw.get("asn_info");
        if (json == null) {
            return Collections.emptyList();
        }
        AsnInfoJson[] entries;
        try {
            entries = GSON.fromJson(json, AsnInfoJson[].class);
        } catch (JsonParseException e) {
            throw new InvalidDatabaseException("invalid asn_info field", e);
        }
        if (entries == null || entries.length == 0) {
            return Collections.emptyList();
        }
        List<AsnInfo> result = new ArrayList<>(entries.length);
        for (AsnInfoJson entry : entries) {
            if (entry == null) {
                continue;
            }
            result.add(new AsnInfo(entry.asn, blankToNull(entry.registry), blankToNull(entry.countryIsoCode), blankToNull(entry.networkName), blankToNull(entry.organization), blankToNull(entry.type), blankToNull(entry.domain)));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * 解析区县 JSON 信息
     *
     * @param json 区县信息的 JSON 字符串
     * @return 区县信息对象
     * @throws InvalidDatabaseException JSON 格式错误时抛出
     */
    private static DistrictInfoJson parseDistrictInfo(String json) throws InvalidDatabaseException {
        try {
            return GSON.fromJson(json, DistrictInfoJson.class);
        } catch (JsonParseException e) {
            throw new InvalidDatabaseException("invalid district_info field", e);
        }
    }

    /**
     * 将空白字符串转换为 {@code null}
     *
     * @param value 要检查的字符串
     * @return 输入为 {@code null} 或空白时返回 {@code null}，否则返回原值
     */
    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value;
    }

    /**
     * 解析浮点数
     *
     * @param value 字符串值
     * @return 解析结果，无法解析时返回 {@code null}
     */
    private static Double parseDouble(String value) {
        String trimmed = value != null ? value.trim() : null;
        if (trimmed == null || trimmed.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 解析整数
     *
     * @param value 字符串值
     * @return 解析结果，无法解析时返回 {@code null}
     */
    private static Integer parseInt(String value) {
        String trimmed = value != null ? value.trim() : null;
        if (trimmed == null || trimmed.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 解析 ASN，支持带 {@code AS} 前缀的格式
     *
     * @param value 字符串值
     * @return 解析结果，无法解析时返回 {@code null}
     */
    private static Long parseAsn(String value) {
        String trimmed = value != null ? value.trim() : null;
        if (trimmed == null || trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.startsWith("AS") || trimmed.startsWith("as")) {
            trimmed = trimmed.substring(2).trim();
        }
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 解析布尔值
     *
     * @param value 字符串值
     * @return {@code 1}、{@code true} 或 {@code yes} 时返回 {@code true}，其余返回 {@code false}
     */
    private static boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return "1".equals(trimmed) || "true".equalsIgnoreCase(trimmed) || "yes".equalsIgnoreCase(trimmed);
    }

    /**
     * 获取当前打开数据库的元数据
     *
     * @return 当前打开数据库的元数据
     */
    public Metadata getMetadata() {
        return this.metadata;
    }

    /**
     * 关闭数据库并释放底层资源
     */
    @Override
    public void close() {
        this.reader.close();
    }

    /**
     * 区县额外信息的 JSON 映射结构
     */
    private static final class DistrictInfoJson {
        @SerializedName("district_name")
        String districtName;

        @SerializedName("china_district_code")
        String chinaDistrictCode;

        @SerializedName("china_admin_code")
        String chinaAdminCode;

        @SerializedName("covering_radius")
        String coveringRadius;

        @SerializedName("latitude")
        String latitude;

        @SerializedName("longitude")
        String longitude;
    }

    /**
     * ASN 信息的 JSON 映射结构
     */
    private static final class AsnInfoJson {
        @SerializedName("asn")
        Long asn;

        @SerializedName("reg")
        String registry;

        @SerializedName("cc")
        String countryIsoCode;

        @SerializedName("net")
        String networkName;

        @SerializedName("org")
        String organization;

        @SerializedName("type")
        String type;

        @SerializedName("domain")
        String domain;
    }
}
