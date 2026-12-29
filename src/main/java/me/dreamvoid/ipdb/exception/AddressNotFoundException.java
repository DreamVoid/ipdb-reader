package me.dreamvoid.ipdb.exception;

/**
 * 当请求的 IP 地址未收录在数据库中时抛出
 */
public class AddressNotFoundException extends IpdbException {

    private static final long serialVersionUID = 1L;

    /**
     * 使用指定的错误信息创建异常
     *
     * @param message 错误信息
     */
    public AddressNotFoundException(String message) {
        super(message);
    }

    /**
     * 使用指定的错误信息和原因创建异常
     *
     * @param message 错误信息
     * @param cause   导致此异常的原因
     */
    public AddressNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
