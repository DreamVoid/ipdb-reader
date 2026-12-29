package me.dreamvoid.ipdb.model;

import me.dreamvoid.ipdb.JsonSerializable;

/**
 * IPDB 响应模型的基类
 */
public abstract class AbstractResponse implements JsonSerializable {

    /**
     * 返回包含类名与 JSON 内容的字符串表示
     *
     * @return 字符串表示
     */
    @Override
    public String toString() {
        return getClass().getName() + " [ " + toJson() + " ]";
    }
}
