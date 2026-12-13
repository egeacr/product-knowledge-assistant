# Learning Log

## Hafta 1

### Immutability (Money kata)
**Immutable sınıf = oluştuktan sonra hiçbir şekilde değişemeyen sınıf.**

`private final` önemli ama **tek başına yetmez.** 4 kuralın hepsi gerekli:
1. Sınıf `final` → kimse alt sınıf açıp davranışı bozamaz
2. Alanlar `private final` → dışarıdan erişilemez, bir kez atanınca değişmez
3. Setter yok. "Değiştiren" metotlar **yeni nesne** döner (`add` → `return new Money(...)`)
4. Mutable alanlar (List, Map...) **kopyalanarak** alınır ve verilir (`List.copyOf(...)`)

**Neden 4. kural?** `final` sadece **referansı** sabitler, nesnenin içini değil:
```java
private final List<String> tags = new ArrayList<>();
tags = new ArrayList<>();   // ❌ derlenmez (final)
tags.add("x");              // ✅ derlenir! Liste hâlâ değişebilir
```

**Neden önemli?** Immutable nesne güvenle paylaşılır, kimse habersizce değiştiremez, thread-safe'tir.
Spring bean'leri tüm istekler arasında paylaşıldığı için bu düşünce tarzı Spring'de kritik.

### Ternary operatör: `koşul ? a : b`
"Koşul doğruysa **a**, değilse **b**." Kısa bir if/else'in tek satırlık hali. TypeScript'teki ile aynı.
```java
return line == null ? 0 : line.quantity;

// uzun hali:
if (line == null) {
    return 0;
} else {
    return line.quantity;
}
```
Sadece **basit** seçimlerde kullan. İç içe ternary okunmaz hale gelir.

### İç koleksiyonu dışarı sızdırma (Cart.lines())
**Problem:** Cart'ın içinde satırları tutan bir Map var. Bu Map'i direkt `return lines;` ile verirsek,
dışarıdaki kod `cart.lines().put(...)` yazıp sepeti **bizim kurallarımızı atlayarak** değiştirebilir
(adet kontrolü yok, checkout kontrolü yok).

**Çözüm:** İç Map'i asla verme. **Yeni bir Map oluştur, doldur, salt-okunur yapıp onu ver.**
```java
public Map<String, Integer> lines() {
    Map<String, Integer> result = new LinkedHashMap<>();            // 1. boş bir kopya
    for (Map.Entry<String, Line> entry : lines.entrySet()) {        // 2. iç Map'i gez
        result.put(entry.getKey(), entry.getValue().quantity);      // 3. sadece SKU → adet kopyala
    }
    return Collections.unmodifiableMap(result);                     // 4. salt-okunur ver
}
```
- **Neden metodun içinde yeni bir Map?** Dışarıya iç Map'in **kendisi** değil, bir **fotokopisi** gitsin diye.
  Fotokopiyi karalasalar bile asıl sepet etkilenmez.
- **Neden `Map<String, Integer>`, `Map<String, Line>` değil?** `Line` Cart'ın private iç detayı.
  Dışarının sadece adetlere ihtiyacı var, gerekenden fazlasını verme.
- **`Map.Entry` nedir?** Map'teki **bir satır**: bir key + bir value çifti.
  `entrySet()` tüm satırları verir, `getKey()` key'i (SKU), `getValue()` value'yu (Line) okur.
  TypeScript karşılığı: `for (const [key, value] of Object.entries(map))`
- **`Collections.unmodifiableMap`:** Kopyayı da kilitler. Biri `put` derse `UnsupportedOperationException` alır.

**Kural:** Bir sınıf, iç koleksiyonunu (List, Map, Set) asla doğrudan dışarı vermez. Kopya ya da salt-okunur görünüm verir.

### Spring DI — Ders 01 (eksiklerim)

**1. IoC (Inversion of Control)**
Nesneyi **oluşturma ve bağlama** (`new` çağırma) işi bizden Spring'e geçer.
- Spring'siz: `new ProductService(new InMemoryProductRepository())` → biz yazarız
- Spring'le: Spring oluşturur, hazır nesneyi bize verir. Annotation sadece "bunu sen yönet" etiketi.

**2. Spring constructor'ın ne istediğini nasıl biliyor? → Reflection**
Reflection = Java'nın çalışırken bir sınıfa "neyin var?" diye sorabilmesi.
1. Spring `ProductService`'e sorar: "Constructor'ın ne istiyor?" → `ProductRepository`
2. Kendi deposuna bakar: "Bu tipte bir nesnem var mı?" → `InMemoryProductRepository`
3. Onu constructor'a verip `ProductService`'i oluşturur.

Annotation → **hangi** sınıfları yöneteceğini söyler. Reflection → **neye ihtiyaçları** olduğunu söyler.
(Detayı: Ders 02, Hafta 2)

**3. Neden constructor injection? 3 sebep**
1. Alanlar `final` olur → sonradan değişmez
2. Bağımlılıklar constructor'da açıkça görünür
3. **Spring olmadan test edilir:** `new ProductService(repo)` ← en önemlisi

**4. Unit testte Spring kullanmamak = avantaj**
- **Hızlı:** Spring'i başlatmak saniyeler, `new` milisaniye
- **Odaklı:** Sadece iş mantığını test eder, Spring ayarlarını değil
- "Spring her şeyi doğru bağladı mı?" sorusunu **tek bir** integration test cevaplar (`PkaApplicationTests`)
→ Test piramidi: çok sayıda hızlı unit test, az sayıda yavaş integration test.

**5. Singleton ve sorumluluğu**
Singleton = uygulamada o sınıftan **tek bir nesne** var ve tüm istekler onu **paylaşır**.
- Neden? Ucuz (bir kez oluşur), service'in her istek için yeni kopyaya ihtiyacı yok.
- **Sorumluluk:** Service alanlarında isteğe özel veri **tutma**:
  ```java
  private String lastQuery;   // ❌ iki kullanıcı aynı anda arama yaparsa birbirinin verisini ezer
  ```
- **Kural:** Service alanlarında sadece `final` bağımlılıklar olur (ör. `repository`).
  Değişen veri metot parametresi ya da lokal değişken olarak dolaşır.

### `split(";", -1)`: neden `-1`?
Normalde `split` **sondaki boş parçaları siler.** `-1` ile hepsi korunur.
```java
"a;b;".split(";")       // [a, b]       → 2 parça (sondaki boş parça silindi!)
"a;b;".split(";", -1)   // [a, b, ""]   → 3 parça (boş parça korundu)
```
**Neden önemli?** CSV'de son kolon (açıklama) boşsa `-1` olmadan satır 6 kolon sayılır
ve geçerli bir satır yanlışlıkla "expected 7 columns but got 6" hatası alır.

**Kural:** CSV gibi sabit kolon sayılı veriyi bölerken `split(ayraç, -1)` kullan.
