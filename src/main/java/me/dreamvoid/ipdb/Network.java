package me.dreamvoid.ipdb;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * 表示 CIDR 表示法中的 IP 网络
 */
public final class Network {

    private final InetAddress ipAddress;
    private final InetAddress networkAddress;
    private final int prefixLength;

    /**
     * 使用指定的 IP 地址和前缀长度创建网络
     *
     * @param ipAddress    IP 地址
     * @param prefixLength 网络前缀长度
     */
    public Network(InetAddress ipAddress, int prefixLength) {
        if (ipAddress == null) {
            throw new NullPointerException("ipAddress");
        }
        byte[] address = ipAddress.getAddress();
        int maxBits = address.length * 8;
        if (prefixLength < 0 || prefixLength > maxBits) {
            throw new IllegalArgumentException("Invalid prefix length " + prefixLength + " for " + ipAddress.getHostAddress());
        }
        byte[] networkBytes = new byte[address.length];
        int remaining = prefixLength;
        for (int i = 0; i < address.length; i++) {
            if (remaining >= 8) {
                networkBytes[i] = address[i];
                remaining -= 8;
            } else if (remaining > 0) {
                int mask = 0xFF << (8 - remaining);
                networkBytes[i] = (byte) (address[i] & mask);
                remaining = 0;
            } else {
                networkBytes[i] = 0;
            }
        }
        try {
            this.networkAddress = InetAddress.getByAddress(networkBytes);
        } catch (UnknownHostException e) {
            throw new IllegalStateException(e);
        }
        this.ipAddress = ipAddress;
        this.prefixLength = prefixLength;
    }

    /**
     * 获取构造此网络时使用的原始 IP 地址
     *
     * @return 原始 IP 地址
     */
    public InetAddress getIpAddress() {
        return this.ipAddress;
    }

    /**
     * 获取此网络的第一个地址
     *
     * @return 网络地址
     */
    public InetAddress getNetworkAddress() {
        return this.networkAddress;
    }

    /**
     * 获取网络前缀长度
     *
     * @return 前缀长度
     */
    public int getPrefixLength() {
        return this.prefixLength;
    }

    /**
     * 返回 CIDR 形式的字符串表示
     *
     * @return 如 {@code 192.0.2.0/24} 形式的字符串
     */
    @Override
    public String toString() {
        return this.networkAddress.getHostAddress() + "/" + this.prefixLength;
    }

    /**
     * 判断指定对象是否与此网络相等
     *
     * @param other 要比较的对象
     * @return 两者相等时返回 {@code true}
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Network)) {
            return false;
        }
        Network network = (Network) other;
        return this.prefixLength == network.prefixLength && Arrays.equals(this.networkAddress.getAddress(), network.networkAddress.getAddress());
    }

    /**
     * 返回此网络的哈希码
     *
     * @return 哈希码
     */
    @Override
    public int hashCode() {
        int result = Arrays.hashCode(this.networkAddress.getAddress());
        result = 31 * result + this.prefixLength;
        return result;
    }
}
