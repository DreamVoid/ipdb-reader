[简体中文](/README.md) | [English](/README.en-US.md)

# IPDB Reader

IPDB database reader

## Get started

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

The `tryXXX` methods return `Optional.empty()` when the address is not in the database; the other methods throw `AddressNotFoundException`. 

`DatabaseReader` is thread-safe and should be reused. 

Use `withCache(new CHMCache())` to cache decoded rows, and `fileMode(Reader.FileMode.MEMORY)` to load the database into memory instead of memory mapping it.

## Requirements

Java 8 and above is needed.

## License

[Apache License 2.0](/LICENSE)

## Credits

- [ipipdotnet/ipdb-java](https://github.com/ipipdotnet/ipdb-java)
- [metowolf/qqwry.ipdb](https://github.com/metowolf/qqwry.ipdb)
