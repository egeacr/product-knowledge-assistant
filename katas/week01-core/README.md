# Kata — Hafta 1: Java Core I

Testler hazır, implementasyon senin. 26 test var, hepsi kırmızı başlıyor.
Her bölüm, brief'teki bir oturuma karşılık geliyor (`docs/briefs/week-01.md`).

| Bölüm | Oturum | Dosyalar | Test | Öncelik |
|---|---|---|---|---|
| 1. Value object | 1 | `money/Money`, `money/CurrencyMismatchException` | `MoneyTest` (7) | Must |
| 2. Polymorphism + Collections | 2 | `cart/StandardShipping`, `cart/ExpressShipping`, `cart/Cart` | `ShippingTest` (2), `CartTest` (9) | Must |
| 3. Generics + Exceptions | 3 | `repository/InMemoryRepository`, `repository/EntityNotFoundException` | `InMemoryRepositoryTest` (6) | Should |
| 3b. PECS | 3 | `generics/GenericUtils` | `GenericUtilsTest` (2) | Could |

Hazır verilenler (değiştirme): `ShippingPolicy`, `CartStatus`, `Identifiable`, `Repository`.
Bunlar "sözleşme". Sen implementasyonu yazıyorsun. Gerçek projelerde de çoğu zaman böyle çalışılır.

## Nasıl çalışılır
1. Proje kökünü IntelliJ'de açtıysan bu kata zaten projede görünüyor (kök `pom.xml` tüm alt projeleri açar). SDK: **JDK 25**.
2. Bir test sınıfını çalıştır, kırmızıyı gör.
3. Javadoc'taki kuralları oku. Testler de birer şartname, onları da oku.
4. Kodu yaz → testi çalıştır → yeşil → bir sonraki test.
5. Bölüm bitince **refactor**: isimler net mi, magic number var mı, tekrar eden kod var mı?

Terminalden (proje kökünde):
```bash
./mvnw -pl katas/week01-core test
```
Sadece bir bölüm için:
```bash
./mvnw -pl katas/week01-core test -Dtest=MoneyTest
```

## Kurallar
- **Bu hafta stream ve lambda yok**, döngü kullan. Hafta 2'de aynı fikirleri stream ile yazacaksın, farkı göreceksin.
- AI tamamlama kapalı. Takılırsan: (1) javadoc ve teste tekrar bak, (2) dokümana bak, (3) Claude'dan **ipucu** iste.
- Bir testte 15 dakikadan fazla takılırsan not al, sonrakine geç, sonra dön.

## Bitirince
- LEARNING_LOG'a yaz: Hangi test seni en çok düşündürdü ve neden?
- Claude'a "Hafta 1 kata review" de ve kodunu göster. Senior gözüyle inceleyecek.
