package me.dreamvoid.ipdb.exception;

import java.io.IOException;

/**
 * 在数据库读取器关闭后尝试查询时抛出
 */
public class ClosedDatabaseException extends IOException {

    private static final long serialVersionUID = 1L;

    /**
     * 创建表示数据库已关闭的异常
     */
    public ClosedDatabaseException() {
        super("The IPDB database has been closed.");
    }
}
