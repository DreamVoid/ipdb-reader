[简体中文](/README.md) | [English](/README.en-US.md)

# IPDB Reader

IPDB 格式离线数据库解析

## 快速开始

```java
try (DatabaseReader reader = new DatabaseReader.Builder(new File("/path/to/database.ipdb")).build()) {
    InetAddress ip = InetAddress.getByName("114.114.114.114");

    CityResponse response = reader.city(ip);
    System.out.println(response.getCountry().getName());
    System.out.println(response.getCountry().getIsoCode());
    System.out.println(response.getCity().getName());
    System.out.println(response.getTraits().getIspDomain());
    System.out.println(response.getTraits().getNetwork());

    Optional<CityResponse> result = reader.tryCity(ip);
    Metadata metadata = reader.getMetadata();
}
```

`tryXXX` 方法在地址未收录时返回 `Optional.empty()`，普通方法抛出 `AddressNotFoundException`。

`DatabaseReader` 不可变且线程安全，建议复用一个实例。

可通过 `withCache(new CHMCache())` 缓存已解码的数据行，通过 `fileMode(Reader.FileMode.MEMORY)` 改为全量加载而非内存映射。

## 运行要求

需要 Java 8。

## 许可证

[Apache License 2.0](/LICENSE)

## 致谢

- [ipipdotnet/ipdb-java](https://github.com/ipipdotnet/ipdb-java)
- [metowolf/qqwry.ipdb](https://github.com/metowolf/qqwry.ipdb)
