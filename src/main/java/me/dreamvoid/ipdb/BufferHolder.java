package me.dreamvoid.ipdb;

import me.dreamvoid.ipdb.exception.InvalidDatabaseException;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

/**
 * 持有数据库底层字节缓冲区
 */
final class BufferHolder {

    /**
     * 按位置读取字节的缓冲区抽象
     */
    interface Buffer {
        /**
         * 获取缓冲区容量
         *
         * @return 缓冲区字节数
         */
        long capacity();

        /**
         * 读取指定位置的字节
         *
         * @param position 字节偏移量
         * @return 读取到的字节
         */
        byte get(long position);

        /**
         * 从指定位置读取字节到目标数组
         *
         * @param position    起始字节偏移量
         * @param destination 目标数组
         * @param offset      目标数组写入起始偏移量
         * @param length      要读取的字节数
         */
        void get(long position, byte[] destination, int offset, int length);
    }

    private final Buffer buffer;

    /**
     * 使用指定缓冲区创建持有对象
     *
     * @param buffer 底层缓冲区
     */
    private BufferHolder(Buffer buffer) {
        this.buffer = buffer;
    }

    /**
     * 获取底层缓冲区
     *
     * @return 底层缓冲区
     */
    Buffer getBuffer() {
        return this.buffer;
    }

    /**
     * 打开数据库文件并创建缓冲区
     *
     * @param file     数据库文件
     * @param fileMode 文件打开模式
     * @return 缓冲区持有对象
     * @throws IOException 读取文件时发生错误
     */
    static BufferHolder open(File file, Reader.FileMode fileMode) throws IOException {
        if (file == null) {
            throw new NullPointerException("database");
        }
        if (fileMode == null) {
            throw new NullPointerException("fileMode");
        }
        if (!file.exists()) {
            throw new FileNotFoundException(file.getPath());
        }
        long size = file.length();
        if (size <= 0) {
            throw new InvalidDatabaseException("database file size error");
        }
        if (size > Integer.MAX_VALUE) {
            throw new InvalidDatabaseException("database file too large: " + size + " bytes");
        }
        if (fileMode == Reader.FileMode.MEMORY_MAPPED) {
            FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ);
            try {
                MappedByteBuffer mapped = channel.map(FileChannel.MapMode.READ_ONLY, 0, size);
                return new BufferHolder(new MappedBuffer(mapped.asReadOnlyBuffer()));
            } finally {
                channel.close();
            }
        }
        byte[] data = Files.readAllBytes(file.toPath());
        if (data.length == 0) {
            throw new InvalidDatabaseException("database file size error");
        }
        return new BufferHolder(new HeapBuffer(data));
    }

    /**
     * 从输入流读取数据并创建缓冲区
     *
     * @param in 包含数据库内容的输入流
     * @return 缓冲区持有对象
     * @throws IOException 读取输入流时发生错误
     */
    static BufferHolder fromStream(InputStream in) throws IOException {
        if (in == null) {
            throw new NullPointerException("in");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        byte[] data = out.toByteArray();
        if (data.length == 0) {
            throw new InvalidDatabaseException("database file size error");
        }
        return new BufferHolder(new HeapBuffer(data));
    }

    /**
     * 基于字节数组的缓冲区实现
     */
    private static final class HeapBuffer implements Buffer {
        private final byte[] data;

        /**
         * 使用指定字节数组创建缓冲区
         *
         * @param data 字节数组
         */
        private HeapBuffer(byte[] data) {
            this.data = data;
        }

        /**
         * 获取缓冲区容量
         *
         * @return 字节数组长度
         */
        @Override
        public long capacity() {
            return this.data.length;
        }

        /**
         * 读取指定位置的字节
         *
         * @param position 字节偏移量
         * @return 读取到的字节
         */
        @Override
        public byte get(long position) {
            return this.data[(int) position];
        }

        /**
         * 从指定位置读取字节到目标数组
         *
         * @param position    起始字节偏移量
         * @param destination 目标数组
         * @param offset      目标数组写入起始偏移量
         * @param length      要读取的字节数
         */
        @Override
        public void get(long position, byte[] destination, int offset, int length) {
            System.arraycopy(this.data, (int) position, destination, offset, length);
        }
    }

    /**
     * 基于内存映射文件的缓冲区实现
     */
    private static final class MappedBuffer implements Buffer {
        private final ByteBuffer buffer;

        /**
         * 使用指定字节缓冲区创建映射缓冲区
         *
         * @param buffer 只读字节缓冲区
         */
        private MappedBuffer(ByteBuffer buffer) {
            this.buffer = buffer;
        }

        /**
         * 获取缓冲区容量
         *
         * @return 缓冲区字节数
         */
        @Override
        public long capacity() {
            return this.buffer.capacity();
        }

        /**
         * 读取指定位置的字节
         *
         * @param position 字节偏移量
         * @return 读取到的字节
         */
        @Override
        public byte get(long position) {
            return this.buffer.get((int) position);
        }

        /**
         * 从指定位置读取字节到目标数组
         *
         * @param position    起始字节偏移量
         * @param destination 目标数组
         * @param offset      目标数组写入起始偏移量
         * @param length      要读取的字节数
         */
        @Override
        public void get(long position, byte[] destination, int offset, int length) {
            ByteBuffer duplicate = this.buffer.duplicate();
            duplicate.position((int) position);
            duplicate.get(destination, offset, length);
        }
    }
}
