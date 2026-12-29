package me.dreamvoid.ipdb;

/**
 * 可序列化为 JSON 的记录与响应模型实现此接口
 */
public interface JsonSerializable {

    /**
     * 将当前对象序列化为 JSON 字符串
     *
     * @return 当前对象的 JSON 表示
     */
    default String toJson() {
        return JsonSupport.toJson(this);
    }
}
