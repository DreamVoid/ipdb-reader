package me.dreamvoid.ipdb;

import java.time.Instant;
import java.util.*;

/**
 * IPDB 数据库的不可变元数据
 */
public final class Metadata {

    private final long buildEpoch;
    private final int ipVersion;
    private final boolean ipv4;
    private final boolean ipv6;
    private final int nodeCount;
    private final long totalSize;
    private final List<String> languages;
    private final List<String> fields;
    private final Map<String, Integer> languageOffsets;
    private final Map<String, Integer> fieldIndices;

    /**
     * 创建数据库元数据
     *
     * @param buildEpoch      数据库构建时间戳（Unix 时间，秒）
     * @param ipVersionMask   IP 版本掩码
     * @param nodeCount       搜索树节点数量
     * @param totalSize       树与数据区的总大小（字节）
     * @param fields          字段名称列表
     * @param languageOffsets 语言键到起始列偏移量的映射
     */
    Metadata(long buildEpoch, int ipVersionMask, int nodeCount, long totalSize, List<String> fields, Map<String, Integer> languageOffsets) {
        this.buildEpoch = buildEpoch;
        this.ipv4 = (ipVersionMask & 0x01) == 0x01;
        this.ipv6 = (ipVersionMask & 0x02) == 0x02;
        this.ipVersion = this.ipv6 ? 6 : 4;
        this.nodeCount = nodeCount;
        this.totalSize = totalSize;
        this.fields = Collections.unmodifiableList(new ArrayList<>(fields));

        Map<String, Integer> fieldMap = new LinkedHashMap<>();
        for (int i = 0; i < fields.size(); i++) {
            fieldMap.put(fields.get(i), i);
        }
        this.fieldIndices = Collections.unmodifiableMap(fieldMap);

        final Map<String, Integer> offsets = new LinkedHashMap<>(languageOffsets);
        List<String> sortedLanguages = new ArrayList<>(offsets.keySet());
        Collections.sort(sortedLanguages, new Comparator<String>() {
            @Override
            public int compare(String left, String right) {
                return Integer.compare(offsets.get(left), offsets.get(right));
            }
        });
        this.languages = Collections.unmodifiableList(sortedLanguages);
        this.languageOffsets = Collections.unmodifiableMap(offsets);
    }

    /**
     * 获取数据库构建时间戳
     *
     * @return 以秒为单位的 Unix 时间戳
     */
    public long getBuildEpoch() {
        return this.buildEpoch;
    }

    /**
     * 获取数据库构建时间
     *
     * @return UTC 时间的数据库构建时间
     */
    public Instant getBuildTime() {
        return Instant.ofEpochSecond(this.buildEpoch);
    }

    /**
     * 获取数据库的 IP 版本
     *
     * @return 数据库的 IP 版本：4 或 6
     */
    public int getIpVersion() {
        return this.ipVersion;
    }

    /**
     * 判断数据库是否包含 IPv4 数据
     *
     * @return 包含 IPv4 数据时返回 {@code true}
     */
    public boolean isIPv4() {
        return this.ipv4;
    }

    /**
     * 判断数据库是否包含 IPv6 数据
     *
     * @return 包含 IPv6 数据时返回 {@code true}
     */
    public boolean isIPv6() {
        return this.ipv6;
    }

    /**
     * 获取搜索树中的节点数量
     *
     * @return 搜索树的节点数量
     */
    public int getNodeCount() {
        return this.nodeCount;
    }

    /**
     * 获取树与数据区的总大小
     *
     * @return 树与数据区的总字节数
     */
    public long getTotalSize() {
        return this.totalSize;
    }

    /**
     * 获取数据库支持的语言
     *
     * @return 按数据偏移排序的语言列表
     */
    public List<String> getLanguages() {
        return new ArrayList<>(this.languages);
    }

    /**
     * 获取数据库包含的字段
     *
     * @return 按数据库列顺序排列的字段列表
     */
    public List<String> getFields() {
        return new ArrayList<>(this.fields);
    }

    /**
     * 获取指定语言的列偏移量
     *
     * @param language 语言键
     * @return 列偏移量，语言不存在时返回 {@code null}
     */
    Integer getLanguageOffset(String language) {
        return this.languageOffsets.get(language);
    }

    /**
     * 获取指定字段的列索引
     *
     * @param field 字段名
     * @return 列索引，字段不存在时返回 {@code null}
     */
    Integer getFieldIndex(String field) {
        return this.fieldIndices.get(field);
    }

    /**
     * 获取字段数量
     *
     * @return 字段数量
     */
    int getFieldCount() {
        return this.fields.size();
    }

    /**
     * 获取数据行应有的列数
     *
     * @return 字段数量与语言数量的乘积
     */
    int getExpectedColumns() {
        return this.fields.size() * this.languages.size();
    }
}
