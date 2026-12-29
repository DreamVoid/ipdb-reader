package me.dreamvoid.ipdb;

/**
 * 从数据库行解码出的原始字段值
 */
final class RawRecord {

    private final Metadata metadata;
    private final String[] values;

    /**
     * 创建原始记录
     *
     * @param metadata 数据库元数据
     * @param values   按列排列的原始字段值
     */
    RawRecord(Metadata metadata, String[] values) {
        this.metadata = metadata;
        this.values = values;
    }

    /**
     * 获取指定语言对应的字段值数组
     *
     * @param language 语言键
     * @return 该语言的字段值数组
     */
    String[] valuesFor(String language) {
        Integer offset = this.metadata.getLanguageOffset(language);
        if (offset == null) {
            throw new IllegalArgumentException("Unsupported language: " + language);
        }
        String[] result = new String[this.metadata.getFieldCount()];
        System.arraycopy(this.values, offset, result, 0, result.length);
        return result;
    }

    /**
     * 获取指定语言中指定字段的值
     *
     * @param language 语言键
     * @param field    字段名
     * @return 字段值，字段不存在或为空白时返回 {@code null}
     */
    String get(String language, String field) {
        Integer offset = this.metadata.getLanguageOffset(language);
        Integer index = this.metadata.getFieldIndex(field);
        if (offset == null || index == null) {
            return null;
        }
        int column = offset + index;
        if (column < 0 || column >= this.values.length) {
            return null;
        }
        String value = this.values[column];
        return isBlank(value) ? null : value;
    }

    /**
     * 获取指定字段在任意语言中的首个非空值
     *
     * @param field 字段名
     * @return 字段值，字段不存在或为空白时返回 {@code null}
     */
    String get(String field) {
        Integer index = this.metadata.getFieldIndex(field);
        if (index == null) {
            return null;
        }
        for (String language : this.metadata.getLanguages()) {
            Integer offset = this.metadata.getLanguageOffset(language);
            int column = offset + index;
            if (column >= 0 && column < this.values.length) {
                String value = this.values[column];
                if (!isBlank(value)) {
                    return value;
                }
            }
        }
        return null;
    }

    /**
     * 判断字符串是否为空白
     *
     * @param value 要判断的字符串
     * @return 为 {@code null} 或仅包含空白字符时返回 {@code true}
     */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
