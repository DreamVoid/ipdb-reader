package me.dreamvoid.ipdb.record;

import me.dreamvoid.ipdb.JsonSerializable;

/**
 * 响应中包含的记录基类
 */
public abstract class AbstractRecord implements JsonSerializable {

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
