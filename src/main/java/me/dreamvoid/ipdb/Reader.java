package me.dreamvoid.ipdb;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import me.dreamvoid.ipdb.cache.NoCache;
import me.dreamvoid.ipdb.cache.NodeCache;
import me.dreamvoid.ipdb.exception.ClosedDatabaseException;
import me.dreamvoid.ipdb.exception.InvalidDatabaseException;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/**
 * IPDB 数据库格式的底层读取器
 *
 * <p>实例在构造后不可变，可安全地在多线程间共享，使用 {@link #close()} 释放底层文件缓冲。</p>
 */
public final class Reader implements Closeable {

    /**
     * 打开 IPDB 数据库时使用的文件模式
     */
    public enum FileMode {
        /**
         * 将数据库文件映射到虚拟内存
         */
        MEMORY_MAPPED,
        /**
         * 构造读取器时将数据库完整加载到内存
         */
        MEMORY
    }

    private static final Gson GSON = new Gson();

    private final Metadata metadata;
    private final NodeCache cache;
    private final long nodeCount;
    private final long treeSize;
    private final long dataOffset;
    private final long totalSize;
    private final long v4offset;
    private final AtomicReference<BufferHolder> bufferHolderReference;

    /**
     * 使用内存映射模式打开数据库文件
     *
     * @param database 数据库文件
     * @throws IOException 打开或解析数据库时发生错误
     */
    public Reader(File database) throws IOException {
        this(database, FileMode.MEMORY_MAPPED, NoCache.getInstance());
    }

    /**
     * 使用指定文件模式打开数据库文件
     *
     * @param database 数据库文件
     * @param fileMode 文件打开模式
     * @throws IOException 打开或解析数据库时发生错误
     */
    public Reader(File database, FileMode fileMode) throws IOException {
        this(database, fileMode, NoCache.getInstance());
    }

    /**
     * 使用内存映射模式和指定缓存打开数据库文件
     *
     * @param database 数据库文件
     * @param cache    节点缓存
     * @throws IOException 打开或解析数据库时发生错误
     */
    public Reader(File database, NodeCache cache) throws IOException {
        this(database, FileMode.MEMORY_MAPPED, cache);
    }

    /**
     * 使用指定文件模式和缓存打开数据库文件
     *
     * @param database 数据库文件
     * @param fileMode 文件打开模式
     * @param cache    节点缓存
     * @throws IOException 打开或解析数据库时发生错误
     */
    public Reader(File database, FileMode fileMode, NodeCache cache) throws IOException {
        this(BufferHolder.open(database, fileMode), cache);
    }

    /**
     * 从输入流读取数据库
     *
     * @param in 包含数据库内容的输入流
     * @throws IOException 读取或解析数据库时发生错误
     */
    public Reader(InputStream in) throws IOException {
        this(in, NoCache.getInstance());
    }

    /**
     * 从输入流读取数据库并使用指定缓存
     *
     * @param in    包含数据库内容的输入流
     * @param cache 节点缓存
     * @throws IOException 读取或解析数据库时发生错误
     */
    public Reader(InputStream in, NodeCache cache) throws IOException {
        this(BufferHolder.fromStream(in), cache);
    }

    /**
     * 使用缓冲区持有对象和缓存创建读取器
     *
     * @param holder 缓冲区持有对象
     * @param cache  节点缓存
     * @throws IOException 解析数据库时发生错误
     */
    private Reader(BufferHolder holder, NodeCache cache) throws IOException {
        if (cache == null) {
            throw new NullPointerException("cache");
        }
        this.cache = cache;
        this.bufferHolderReference = new AtomicReference<>(holder);

        BufferHolder.Buffer buffer = holder.getBuffer();
        long fileSize = buffer.capacity();
        if (fileSize < 5) {
            throw new InvalidDatabaseException("database file size error");
        }

        long metaLength = readUInt32(buffer, 0);
        if (metaLength <= 0 || metaLength > fileSize - 4) {
            throw new InvalidDatabaseException("database metadata length error");
        }
        byte[] metaBytes = readBytes(buffer, 4, (int) metaLength);
        MetaDataJson rawMeta;
        try {
            rawMeta = GSON.fromJson(new String(metaBytes, StandardCharsets.UTF_8), MetaDataJson.class);
        } catch (JsonParseException e) {
            throw new InvalidDatabaseException("database metadata error", e);
        }
        if (rawMeta == null) {
            throw new InvalidDatabaseException("database metadata error");
        }
        if (rawMeta.fields == null || rawMeta.fields.isEmpty()) {
            throw new InvalidDatabaseException("database metadata error: fields");
        }
        if (rawMeta.languages == null || rawMeta.languages.isEmpty()) {
            throw new InvalidDatabaseException("database metadata error: languages");
        }
        if (rawMeta.nodeCount <= 0) {
            throw new InvalidDatabaseException("database metadata error: node_count");
        }
        if ((rawMeta.ipVersion & ~0x03) != 0 || (rawMeta.ipVersion & 0x03) == 0) {
            throw new InvalidDatabaseException("database metadata error: ip_version");
        }
        if (rawMeta.totalSize < 0) {
            throw new InvalidDatabaseException("database metadata error: total_size");
        }

        long expectedFileSize;
        try {
            expectedFileSize = Math.addExact(Math.addExact(4L, metaLength), rawMeta.totalSize);
        } catch (ArithmeticException e) {
            throw new InvalidDatabaseException("database file size error", e);
        }
        if (expectedFileSize != fileSize) {
            throw new InvalidDatabaseException("database file size error");
        }

        long treeSize = (long) rawMeta.nodeCount * 8L;
        if (treeSize < 0 || treeSize > rawMeta.totalSize) {
            throw new InvalidDatabaseException("database metadata error: node_count");
        }

        Set<String> uniqueFields = new LinkedHashSet<>();
        for (String field : rawMeta.fields) {
            if (field == null || field.trim().isEmpty()) {
                throw new InvalidDatabaseException("database metadata error: fields");
            }
            if (!uniqueFields.add(field)) {
                throw new InvalidDatabaseException("database metadata error: duplicate field " + field);
            }
        }

        int fieldCount = rawMeta.fields.size();
        long expectedColumns = (long) fieldCount * (long) rawMeta.languages.size();
        Map<String, Integer> languageOffsets = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : rawMeta.languages.entrySet()) {
            String language = entry.getKey();
            Integer offset = entry.getValue();
            if (language == null || language.trim().isEmpty() || offset == null || offset < 0) {
                throw new InvalidDatabaseException("database metadata error: languages");
            }
            if ((long) offset + fieldCount > expectedColumns) {
                throw new InvalidDatabaseException("database metadata error: language offset out of range");
            }
            languageOffsets.put(language, offset);
        }

        this.metadata = new Metadata(rawMeta.build, rawMeta.ipVersion, rawMeta.nodeCount, rawMeta.totalSize, rawMeta.fields, languageOffsets);
        this.nodeCount = rawMeta.nodeCount;
        this.treeSize = treeSize;
        this.dataOffset = 4L + metaLength;
        this.totalSize = rawMeta.totalSize;

        long offset = 0L;
        if (this.metadata.isIPv4()) {
            long node = 0L;
            for (int i = 0; i < 96 && node < this.nodeCount; i++) {
                node = readNode(buffer, node, i >= 80 ? 1 : 0);
            }
            offset = node;
        }
        this.v4offset = offset;
    }

    /**
     * 获取此数据库的元数据
     *
     * @return 数据库元数据
     */
    public Metadata getMetadata() {
        return this.metadata;
    }

    /**
     * 查询 IP 地址并返回指定语言的原始字段值
     *
     * @param ipAddress 要查询的 IPv4 或 IPv6 地址
     * @param language  数据库元数据中的语言键
     * @return 包含原始字段值的记录，地址未收录时其数据为 {@code null}
     * @throws IOException 数据库已关闭或损坏
     */
    public DatabaseRecord<String[]> getRecord(InetAddress ipAddress, String language) throws IOException {
        if (language == null || this.metadata.getLanguageOffset(language) == null) {
            throw new IllegalArgumentException("Unsupported language: " + language);
        }
        DatabaseRecord<RawRecord> record = lookupRecord(ipAddress);
        RawRecord raw = record.getData();
        if (raw == null) {
            return new DatabaseRecord<>(null, record.getNetwork());
        }
        return new DatabaseRecord<>(raw.valuesFor(language), record.getNetwork());
    }

    /**
     * 查询 IP 地址并返回指定语言的原始字段值
     *
     * @param ipAddress 要查询的 IPv4 或 IPv6 地址
     * @param language  数据库元数据中的语言键
     * @return 原始字段值，地址未收录时返回 {@code null}
     * @throws IOException 数据库已关闭或损坏
     */
    public String[] get(InetAddress ipAddress, String language) throws IOException {
        return getRecord(ipAddress, language).getData();
    }

    /**
     * 查询 IP 地址并返回原始记录
     *
     * @param ipAddress 要查询的 IP 地址
     * @return 包含原始记录的数据库记录，地址未收录时数据为 {@code null}
     * @throws IOException 读取数据库时发生错误
     */
    DatabaseRecord<RawRecord> lookupRecord(InetAddress ipAddress) throws IOException {
        if (ipAddress == null) {
            throw new NullPointerException("ipAddress");
        }
        BufferHolder.Buffer buffer = getBufferHolder().getBuffer();
        long[] traversal = traverse(ipAddress, buffer);
        long node = traversal[0];
        int prefixLength = (int) traversal[1];
        Network network = new Network(ipAddress, prefixLength);
        if (node <= this.nodeCount) {
            return new DatabaseRecord<>(null, network);
        }

        long relativeResolved = (node - this.nodeCount) + this.treeSize;
        if (relativeResolved < 0 || relativeResolved + 2 > this.totalSize) {
            throw new InvalidDatabaseException("database resolve error");
        }
        int cacheKey = (int) relativeResolved;
        RawRecord raw = null;
        Object cached = this.cache.get(cacheKey);
        if (cached instanceof RawRecord) {
            raw = (RawRecord) cached;
        }
        if (raw == null) {
            raw = decodeRow(buffer, relativeResolved);
            this.cache.put(cacheKey, raw);
        }
        return new DatabaseRecord<>(raw, network);
    }

    /**
     * 在搜索树中遍历 IP 地址
     *
     * @param ipAddress 要查询的 IP 地址
     * @param buffer    数据库缓冲区
     * @return 包含终止节点索引与已匹配前缀长度的数组
     * @throws IOException 读取节点时发生错误
     */
    private long[] traverse(InetAddress ipAddress, BufferHolder.Buffer buffer) throws IOException {
        byte[] address = ipAddress.getAddress();
        int bitLength = address.length * 8;
        boolean ipv4Query = address.length == 4;
        if ((ipv4Query && !this.metadata.isIPv4()) || (!ipv4Query && !this.metadata.isIPv6())) {
            return new long[]{-1L, 0L};
        }

        long node = ipv4Query ? this.v4offset : 0L;
        int consumed = 0;
        for (int i = 0; i < bitLength; i++) {
            if (node >= this.nodeCount) {
                break;
            }
            int bit = (address[i / 8] >> (7 - (i % 8))) & 1;
            node = readNode(buffer, node, bit);
            consumed++;
        }
        return new long[]{node, consumed};
    }

    /**
     * 解码指定位置的原始数据行
     *
     * @param buffer           数据库缓冲区
     * @param relativeResolved 数据行相对偏移量
     * @return 解码后的原始记录
     * @throws InvalidDatabaseException 数据行格式错误时抛出
     */
    private RawRecord decodeRow(BufferHolder.Buffer buffer, long relativeResolved) throws InvalidDatabaseException {
        long lengthPosition = this.dataOffset + relativeResolved;
        long size = readUInt16(buffer, lengthPosition);
        if (relativeResolved + 2 + size > this.totalSize || size > Integer.MAX_VALUE - 2) {
            throw new InvalidDatabaseException("database resolve error");
        }
        byte[] bytes = readBytes(buffer, lengthPosition + 2, (int) size);
        String row = new String(bytes, StandardCharsets.UTF_8);
        String[] values = row.split("\t", -1);
        if (values.length < this.metadata.getExpectedColumns()) {
            throw new InvalidDatabaseException("database row has fewer columns than expected");
        }
        return new RawRecord(this.metadata, values);
    }

    /**
     * 读取搜索树节点的子节点索引
     *
     * @param buffer 数据库缓冲区
     * @param node   节点索引
     * @param index  子节点分支索引（0 或 1）
     * @return 子节点索引
     * @throws InvalidDatabaseException 节点索引越界或读取失败时抛出
     */
    private long readNode(BufferHolder.Buffer buffer, long node, int index) throws InvalidDatabaseException {
        if (node < 0 || node >= this.nodeCount) {
            throw new InvalidDatabaseException("invalid node index: " + node);
        }
        long position = this.dataOffset + node * 8L + index * 4L;
        return readUInt32(buffer, position);
    }

    /**
     * 获取当前缓冲区持有对象
     *
     * @return 缓冲区持有对象
     * @throws ClosedDatabaseException 数据库已关闭时抛出
     */
    private BufferHolder getBufferHolder() throws ClosedDatabaseException {
        BufferHolder holder = this.bufferHolderReference.get();
        if (holder == null) {
            throw new ClosedDatabaseException();
        }
        return holder;
    }

    /**
     * 读取无符号 16 位整数
     *
     * @param buffer   数据库缓冲区
     * @param position 起始字节偏移量
     * @return 读取到的无符号 16 位整数
     * @throws InvalidDatabaseException 读取越界时抛出
     */
    private static long readUInt16(BufferHolder.Buffer buffer, long position) throws InvalidDatabaseException {
        if (position < 0 || position + 2 > buffer.capacity()) {
            throw new InvalidDatabaseException("database file is truncated");
        }
        return ((buffer.get(position) & 0xFFL) << 8) | (buffer.get(position + 1) & 0xFFL);
    }

    /**
     * 读取无符号 32 位整数
     *
     * @param buffer   数据库缓冲区
     * @param position 起始字节偏移量
     * @return 读取到的无符号 32 位整数
     * @throws InvalidDatabaseException 读取越界时抛出
     */
    private static long readUInt32(BufferHolder.Buffer buffer, long position) throws InvalidDatabaseException {
        if (position < 0 || position + 4 > buffer.capacity()) {
            throw new InvalidDatabaseException("database file is truncated");
        }
        return ((buffer.get(position) & 0xFFL) << 24) | ((buffer.get(position + 1) & 0xFFL) << 16) | ((buffer.get(position + 2) & 0xFFL) << 8) | (buffer.get(position + 3) & 0xFFL);
    }

    /**
     * 读取指定长度的字节数组
     *
     * @param buffer   数据库缓冲区
     * @param position 起始字节偏移量
     * @param length   要读取的字节数
     * @return 读取到的字节数组
     * @throws InvalidDatabaseException 读取越界时抛出
     */
    private static byte[] readBytes(BufferHolder.Buffer buffer, long position, int length) throws InvalidDatabaseException {
        if (position < 0 || length < 0 || position + length > buffer.capacity()) {
            throw new InvalidDatabaseException("database file is truncated");
        }
        byte[] result = new byte[length];
        buffer.get(position, result, 0, length);
        return result;
    }

    /**
     * 关闭数据库并释放底层缓冲区
     */
    @Override
    public void close() {
        this.bufferHolderReference.set(null);
    }
}
