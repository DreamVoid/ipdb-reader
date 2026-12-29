package me.dreamvoid.ipdb.exception;

/**
 * 查询 IPDB 数据库时抛出的受检异常的基类
 */
public class IpdbException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * 使用指定的错误信息创建异常
     *
     * @param message 错误信息
     */
    public IpdbException(String message) {
        super(message);
    }

    /**
     * 使用指定的错误信息和原因创建异常
     *
     * @param message 错误信息
     * @param cause   导致此异常的原因
     */
    public IpdbException(String message, Throwable cause) {
        super(message, cause);
    }
}
