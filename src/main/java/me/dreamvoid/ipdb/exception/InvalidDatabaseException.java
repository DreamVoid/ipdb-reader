package me.dreamvoid.ipdb.exception;

import java.io.IOException;

/**
 * 当 IPDB 数据库文件格式错误或已损坏时抛出
 */
public class InvalidDatabaseException extends IOException {

    private static final long serialVersionUID = 7818375828106090155L;

    /**
     * 使用指定的错误信息创建异常
     *
     * @param message 错误信息
     */
    public InvalidDatabaseException(String message) {
        super(message);
    }

    /**
     * 使用指定的错误信息和原因创建异常
     *
     * @param message 错误信息
     * @param cause   导致此异常的原因
     */
    public InvalidDatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 使用指定的原因创建异常
     *
     * @param cause 导致此异常的原因
     */
    public InvalidDatabaseException(Throwable cause) {
        super(cause);
    }
}
