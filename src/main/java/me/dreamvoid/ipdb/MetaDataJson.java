package me.dreamvoid.ipdb;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

/**
 * 数据库元数据的 JSON 映射结构
 */
final class MetaDataJson {

    /**
     * 数据库构建时间戳（Unix 时间，秒）
     */
    @SerializedName("build")
    long build;

    /**
     * IP 版本掩码
     */
    @SerializedName("ip_version")
    int ipVersion;

    /**
     * 搜索树节点数量
     */
    @SerializedName("node_count")
    int nodeCount;

    /**
     * 语言键到起始列偏移量的映射
     */
    @SerializedName("languages")
    Map<String, Integer> languages;

    /**
     * 字段名称列表
     */
    @SerializedName("fields")
    List<String> fields;

    /**
     * 树与数据区的总大小（字节）
     */
    @SerializedName("total_size")
    long totalSize;
}
