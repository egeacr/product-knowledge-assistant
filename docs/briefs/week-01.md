# Hafta 1 Brief — Java Core I: OOP, Collections, Generics, Exceptions
**Tarih:** 7–13 Aralık 2026 · **Süre:** hafta içi ~5 saat + haftasonu 8 saat

## Bu haftanın sonunda
- Java'nın nesne modelini, koleksiyonlarını, generics'i ve exception'ları **Spring'in ihtiyaç duyduğu derinlikte** hatırlamış olacaksın.
- `katas/week01-core` içindeki 26 test yeşil olacak.
- **Hazır kurulu Spring Boot projesinde** (`app/`) ürün kataloğunun domain katmanını sen yazmış olacaksın.
  Uygulama açılırken 16 ürünü CSV'den yükleyecek. Nesneleri `new` ile değil, Spring ile bağlayacaksın.
  Neden böyle yaptığımızı `docs/lessons/01-from-new-to-spring-di.md` anlatıyor.

## Haftanın akışı
| Oturum | Ne zaman (öneri) | Süre | Konu | Çıktı |
|---|---|---|---|---|
| 0 | Pazartesi | 45 dk | Kurulum | Repo + JDK 25 + kata kırmızı |
| 1 | Pazartesi/Salı | 1,5 sa | Dil temelleri, OOP, equals/hashCode, immutability | Kata Bölüm 1: `Money` |
| 2 | Çarşamba | 1,5 sa | Interface, polymorphism, composition, enum, Collections | Kata Bölüm 2: `Cart` + `ShippingPolicy` |
| 3 | Perşembe | 1,25 sa | Generics + Exceptions | Kata Bölüm 3: `InMemoryRepository` |
| Sınav | Cuma | 30 dk | Claude'a "Hafta 1 sınavı" de | Geçtin / tekrar |
| Cmt | Kütüphane | 4 sa | Proje: domain + repository + service, akşam Ders 01 | T1.1 – T1.3 |
| Pzr | Kütüphane | 4 sa | Proje: CSV loader + Spring ile bağlama | T1.4 – T1.6 + retro |

Her oturum aynı sırayla ilerliyor: **Oku/izle (30–40 dk) → Mentor notunu oku → Kata'yı yaz → Kontrol sorularını kendine sor.**
Bir kontrol sorusunu cevaplayamıyorsan bir sonraki oturuma geçmeden Claude'a sor.

### 📖 "Oku" adımı nasıl yapılır?
**dev.java**, Java'nın resmi ve ücretsiz öğrenme sitesi (Oracle'ın Java ekibi hazırlıyor, İngilizce).
Brief'lerde her oturum için hangi sayfaların okunacağı link, süre ve "neye odaklan" notuyla yazıyor. Her sayfada:
1. Linki aç, önce başlıklara göz gezdir.
2. Bildiğin kısmı hızlı geç. ⭐ işaretli konuları dikkatle oku.
3. İlginç bir kod örneği görünce **JShell**'de dene. JShell, Java kodunu proje açmadan tek satır tek satır
   çalıştırmanı sağlar: terminalde `jshell` yaz (JDK ile gelir) ya da IntelliJ → *Tools → JShell Console*.
   Örneğin şunu dene: `Integer a = 1000, b = 1000;` ve sonra `a == b`
4. Tablodaki süreyi aşma. Amaç ezberlemek değil hatırlamak. Mentor notu ve kata zaten pekiştirecek.
5. Anlamadığın bir paragraf olursa Claude'a yapıştır: "Bunu Türkçe ve TypeScript karşılığıyla anlat".

---

## Oturum 0 — Kurulum (45 dk)
Proje klasörü hazır, sıfırdan bir şey açmana gerek yok. Klasörde ne nerede, `START-HERE.md` dosyasında yazıyor.

1. **JDK 25:** IntelliJ → *File → Project Structure → SDKs → + → Download JDK → Version 25, Vendor: Eclipse Temurin*.
2. **Projeyi aç:** IntelliJ → *File → Open →* proje klasörünün **kökündeki** `pom.xml` → "Open as Project".
   Kök pom tüm alt projeleri (`app`, `katas/week01-core`, `katas/week02-streams`) tek seferde açar.
   *Project Structure → Project → SDK* = 25.
3. **AI tamamlamayı kapat:** *Settings → Editor → General → Code Completion* altında Full Line / inline önerileri kapat.
4. **Uygulamayı çalıştır:** `app/src/main/java/dev/pka/PkaApplication.java` → `main`'in yanındaki yeşil ▶️.
   Tarayıcıda `http://localhost:8080/actuator/health` → `{"status":"UP"}`. Spring Boot çalışıyor.
5. **Kata'yı dene:** `katas/week01-core` içinde `MoneyTest`'e sağ tıkla → *Run*. Testlerin **kırmızı** olduğunu gör.
6. **GitHub:** GitHub'da `product-knowledge-assistant` adında boş bir repo aç ve proje klasöründe şunları çalıştır:
   `git init` → `git add .` → `git commit -m "Initial project setup"` → GitHub'ın verdiği `git remote add` ve `git push` komutları.
7. Evdeyken (internet iyiyken) **Ollama**'yı native uygulama olarak kur ve `ollama pull llama3.2` çalıştır. Hafta 2'de lazım olacak.

---

## Oturum 1 — Dil temelleri, OOP, equals/hashCode, immutability (1,5 sa)

### Oku / izle (~40 dk)
**Classes and Objects** (dev.java → Object Oriented-Programming altında):
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [Creating Classes](https://dev.java/learn/language/oop/classes-objects/creating-classes/) | 5 dk | Field tanımlama, access modifier'lar (`private`, `public`) |
| [Defining Methods](https://dev.java/learn/language/oop/classes-objects/defining-methods/) | 3 dk | Göz gezdir. Overloading |
| [Providing Constructors for your Classes](https://dev.java/learn/language/oop/classes-objects/defining-constructors/) | 5 dk | Constructor yazmazsan ne olur (default constructor) |
| [Calling Methods and Constructors](https://dev.java/learn/language/oop/classes-objects/calling-methods-constructors/) | 5 dk | ⭐ Parametre geçişi: Java her zaman **pass-by-value**. Nesne geçince ne kopyalanıyor? |
| [Creating and Using Objects](https://dev.java/learn/language/oop/classes-objects/creating-objects/) | 3 dk | Garbage collector kısmı |
| [More on Classes](https://dev.java/learn/language/oop/classes-objects/more-on-classes/) | 10 dk | ⭐ `this`, access control, **`static`** (class member) ve `final` |

**Numbers and Strings** (dev.java → Language Basics altında):
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [Strings](https://dev.java/learn/language/constructs/numbers-strings/strings/) | 5 dk | ⭐ String immutable. `==` ile `equals` farkı |
| [String Builders](https://dev.java/learn/language/constructs/numbers-strings/string-builders/) | 2 dk | Döngüde String birleştirirken neden StringBuilder |
| [Autoboxing and Unboxing](https://dev.java/learn/language/constructs/numbers-strings/autoboxing/) | 3 dk | ⭐ `int` ↔ `Integer` dönüşümü, `null` unboxing → NPE |

Atla: "Numbers" ve "Characters" sayfaları (bu proje için gerekmiyor, BigDecimal'i mentor notu anlatıyor).
- **Effective Java:** Item 10 (equals sözleşmesi), Item 11 (hashCode), Item 17 (immutability)
- Video tercih edersen YouTube'da "Coding with John" kanalının *equals and hashCode* ve *immutable class* videoları

### Mentor notu
**1. `==` ve `equals` farkı.** `==` referans karşılaştırır ("aynı nesne mi?"). `equals` değer karşılaştırır ("eşit mi?").
TypeScript'teki `===` nesneler için Java'daki `==` gibidir.

**2. equals/hashCode sözleşmesi.** İki nesne `equals` ise `hashCode`'ları **aynı olmak zorunda**.
`HashMap` ve `HashSet` önce `hashCode` ile "kovayı" bulur, sonra `equals` ile karşılaştırır.
Sadece `equals`'ı override edersen eşit iki nesne farklı kovalara düşer ve set'te iki kez görünür.
```java
// Kalıp: equals ve hashCode aynı alanları kullanmalı
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Point other)) return false;   // pattern matching instanceof
    return x == other.x && y == other.y;
}
@Override public int hashCode() { return Objects.hash(x, y); }
```

**3. Immutable bir sınıfın 4 kuralı:**
(1) sınıf `final`, (2) tüm alanlar `private final`, (3) setter yok, "değiştiren" metotlar **yeni nesne döner**,
(4) mutable alanlar (List vb.) defensive copy ile alınır ve verilir. Neden önemli? Immutable nesne thread-safe'tir.
Spring bean'leri tüm istekler arasında paylaşıldığı için bu düşünce tarzı Spring'de hayati.

**4. BigDecimal.** Para için asla `double` kullanılmaz (`0.1 + 0.2 != 0.3`). BigDecimal'de karşılaştırmayı
`compareTo` ile yap: `new BigDecimal("10.0").equals(new BigDecimal("10.00"))` → **false** (scale farklı).

**5. Value object ve entity farkı** (Cumartesi T1.2'de lazım olacak). `Money` bir value object: tüm değerleri aynıysa eşittir.
`Product` bir entity: **id'si** aynıysa eşittir, fiyatı değişse bile aynı üründür.

### Yaz: Kata Bölüm 1 — `Money` (40 dk)
`katas/week01-core/src/main/java/kata/week01/money/Money.java`. Testler: `MoneyTest` (7 test).
Sıra: alanlar + constructor → `of`/`zero` → `add`/`multiply` → `equals`/`hashCode`/`toString` → `compareTo`.

### Kontrol soruları
- `Money.add` neden `this`'i değiştirmiyor da yeni nesne dönüyor?
- `HashSet<Money>`'ye `10 TRY` ve `10.00 TRY` eklersen set'in boyutu kaç olur? Neden?

---

## Oturum 2 — Interface, polymorphism, composition, enum, Collections (1,5 sa)

### Oku / izle (~40 dk)
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [Interfaces](https://dev.java/learn/language/oop/interfaces/defining-interfaces/) + [Implementing an Interface](https://dev.java/learn/language/oop/interfaces/examples/) | 5 dk | Göz gezdir. Default method |
| [Using an Interface as a Type](https://dev.java/learn/language/oop/interfaces/interfaces-as-a-type/) | 3 dk | ⭐ "Programming to an interface": `Cart`'ın `ShippingPolicy` almasının sebebi |
| [Polymorphism](https://dev.java/learn/language/oop/inheritance/polymorphism/) | 5 dk | ⭐ Derleme zamanı tipi ile çalışma zamanı tipi farkı |
| [Object as a Superclass](https://dev.java/learn/language/oop/inheritance/objects/) | 7 dk | ⭐ `equals`, `hashCode`, `toString`. Oturum 1 ile bağla |
| [Abstract Methods and Classes](https://dev.java/learn/language/oop/inheritance/abstract-classes/) | 5 dk | Abstract class ile interface arasındaki fark |
| [Nested Classes](https://dev.java/learn/language/oop/classes-objects/nested-classes/) | 5 dk | Static nested class (Cart'taki satır sınıfı için) |
| [Enums](https://dev.java/learn/language/oop/classes-objects/enums/) | 3 dk | Enum'a alan ve metot eklemek |
| [The Collections Framework](https://dev.java/learn/api/collections-and-streams/collections-framework/) | 10 dk | ⭐ List, Set ve Map ile implementasyonları. Stream kısmını atla (Hafta 2) |

Atla: [Inheritance](https://dev.java/learn/language/oop/inheritance/what-is-inheritance/) ve [Overriding and Hiding Methods](https://dev.java/learn/language/oop/inheritance/overriding/). Kalıtımı zaten biliyorsun, vaktin kalırsa göz gezdir.
- **Effective Java:** Item 18 (composition over inheritance), Item 20 (interface > abstract class), Item 64 (nesnelere interface'leri üzerinden referans ver)

### Mentor notu
**1. Programming to an interface.** `Cart` bir `ShippingPolicy` istiyor, `StandardShipping` değil.
Böylece `Cart`'ı değiştirmeden yeni kargo kuralları ekleyebilir ve testte sahte (fake) bir policy verebilirsin.
**Bu, Spring'deki dependency injection'ın ta kendisi.** Spring sadece `new`'leri senin yerine yapar.
```java
var cart = new Cart(new StandardShipping());   // constructor injection, elle
```

**2. Composition over inheritance.** "`ExpressCart extends Cart`" yerine "`Cart` bir `ShippingPolicy`'ye **sahip**".
Kalıtım sıkı bağ kurar: üst sınıf değişince alt sınıflar kırılır. Spring uygulamalarında kalıtım nadirdir,
neredeyse her şey composition'dır.

**3. Hangi koleksiyon?**
| İhtiyaç | Seçim |
|---|---|
| Sıralı liste, index ile erişim | `ArrayList` |
| Tekrarsız, sıra önemsiz | `HashSet` |
| Tekrarsız, ekleme sırası korunsun | `LinkedHashSet` |
| Key → value, sıra önemsiz | `HashMap` |
| Key → value, **ekleme sırası korunsun** | `LinkedHashMap` ← Cart'ta bunu düşün |
| Key → value, key'e göre sıralı | `TreeMap` |
| Birden fazla thread aynı anda yazıyor | `ConcurrentHashMap` |

**4. İç durumu sızdırma.** `return lines;` dersen çağıran kod sepetinin içini değiştirebilir.
`Collections.unmodifiableMap(...)` (canlı ama salt-okunur görünüm) ya da `Map.copyOf(...)` (kopya) döndür.
Dikkat: `Map.copyOf` ekleme sırasını **korumaz**.

**5. Enum.** Sadece sabit listesi değil, sınıftır: alanı, constructor'ı ve metodu olabilir. Durum (status) modellemek için ideal.

### Yaz: Kata Bölüm 2 — `Cart` + `ShippingPolicy` (45 dk)
`kata.week01.cart` paketi. Önce `StandardShipping` ve `ExpressShipping`, sonra `Cart`.
Testler: `ShippingTest` (2) + `CartTest` (9).
İpucu: Sepet satırını (sku → birim fiyat + adet) tutmak için `Cart` içinde bir `private static` nested class tasarla.

### Kontrol soruları
- Testte `subtotal -> Money.zero("TRY")` yazarak bir `ShippingPolicy` verebiliyorsun. Bu neden derleniyor? (Hafta 2'ye köprü)
- `HashMap` bir key'i nasıl bulur? `hashCode` hep aynı değeri dönseydi ne olurdu?

---

## Oturum 3 — Generics + Exceptions (1,25 sa)

### Oku / izle (~30 dk)
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [Generics](https://dev.java/learn/language/fp/generics/) | 15 dk | ⭐ Bounded type (`<T extends ...>`), wildcard (`? extends` / `? super`), type erasure |
| [Exceptions](https://dev.java/learn/language/annotations-exceptions/exceptions/) | 15 dk | ⭐ Checked ile unchecked farkı, try-with-resources, exception zincirleme (cause) |
- **Effective Java:** Item 26 (raw type kullanma), Item 31 (bounded wildcard / PECS), Item 9 (try-with-resources),
  Item 70 (checked vs runtime), Item 73 (soyutlamaya uygun exception), Item 77 (exception'ı yutma)

### Mentor notu
**1. Generic sınıf.** `Repository<T extends Identifiable<ID>, ID>` şunu söylüyor: "T herhangi bir tip olabilir,
yeter ki bir `id()` metodu olsun." Derleyici bu sayede `entity.id()` çağrısına izin veriyor.
Spring Data'daki `JpaRepository<Product, Long>` tam olarak bu fikir.

**2. Neden `List<Integer>` bir `List<Number>` değil?** Öyle olsaydı `List<Number>`'a `Double` ekleyip
Integer listesini bozabilirdin. Çözüm wildcard:
- `? extends T` → bu koleksiyondan **okuyacağım** (Producer)
- `? super T` → bu koleksiyona **yazacağım** (Consumer)
- Kural: **PECS** = Producer Extends, Consumer Super

**3. Type erasure.** Generic tipler sadece derleme zamanında var. Çalışma zamanında `List<String>` ve `List<Integer>` aynı `List`'tir.
Hafta 3'te Jackson'da `TypeReference` görünce sebebi bu olacak.

**4. Checked ve unchecked exception.**
- Checked (`IOException`): derleyici yakalamaya ya da `throws` yazmaya zorlar. Kurtarılabilir durumlar için.
- Unchecked (`RuntimeException`): zorlama yok. Programlama hataları ve iş kuralı ihlalleri için.
- **Spring neredeyse her yerde unchecked kullanır.** Bu yüzden `EntityNotFoundException extends RuntimeException`.
  `@Transactional` da varsayılan olarak sadece unchecked exception'da rollback yapar (Hafta 6).

**5. Sarmalama (wrapping).** Alt katmanın exception'ını üst katmana uygun hale getir ama **cause'u kaybetme**:
```java
catch (IOException e) {
    throw new CatalogLoadException("Could not read " + path, e);   // e = cause, stack trace korunur
}
```

### Yaz: Kata Bölüm 3 — `InMemoryRepository` (35 dk)
`kata.week01.repository` paketi. Testler: `InMemoryRepositoryTest` (6).
**Could:** `GenericUtils` (PECS alıştırması, 2 test).

### Kontrol soruları
- `findById` neden `Optional` dönüyor, `getById` neden exception atıyor? İkisi ne zaman tercih edilir?
- `findAll()` iç listeyi doğrudan dönseydi hangi test kırılırdı?

---

## Sınav (Cuma, 30 dk) — Claude'a "Hafta 1 sınavı" de
1. equals/hashCode sözleşmesi nedir? Sadece `equals`'ı override edersen `HashSet`'te ne bozulur?
   `Money` ile `Product`'ın eşitliği neden farklı tanımlanmalı?
2. Immutable bir sınıf nasıl yazılır? Immutability'nin Spring'deki singleton bean'lerle ilgisi ne?
3. `Cart` neden `ShippingPolicy` interface'ini constructor'dan alıyor? Bunun dependency injection ile ilişkisi ne?
4. `Repository<T extends Identifiable<ID>, ID>` ne anlatıyor? `List<Integer>` neden `List<Number>` değil? PECS nedir?
5. Checked ve unchecked exception farkı nedir? Spring neden unchecked'i tercih eder? Bir exception'ı sarmalarken neye dikkat edersin?

---

## Haftasonu projesi: Spring Boot projesinde ürün kataloğu

### Proje nerede, sen neyi yazacaksın?
İskelet hazır: Spring Boot 4.2 + Java 25, `pom.xml`, `application.yml`, paket yapısı, örnek veri ve **testler**.
Sınıfların içi kata'lardaki gibi `TODO` ile boş. Javadoc'larda kurallar yazıyor, testler de şartname.
```
app/src/main/java/dev/pka/
├── PkaApplication.java              hazır: uygulamanın giriş noktası
├── product/
│   ├── Category.java                ✍️ T1.2  fromString
│   ├── Product.java                 ✍️ T1.2  alanlar, validation, equals/hashCode (entity!)
│   ├── ProductNotFoundException     hazır
│   ├── ProductRepository.java       hazır: interface (sözleşme)
│   ├── InMemoryProductRepository    ✍️ T1.3
│   └── ProductService.java          ✍️ T1.3
└── catalog/
    ├── CatalogLoadException         hazır
    ├── CsvProductLoader.java        ✍️ T1.4
    └── CatalogInitializer.java      ✍️ T1.5  Spring ile bağlama
app/src/main/resources/
├── application.yml                  hazır: ayarlar
└── catalog/products.csv             hazır: 16 uydurma ürün
app/src/test/java/dev/pka/           hazır: 17 test (senin kabul kriterlerin)
```
**Neden "package by feature"?** Paketler katmana göre (`service/`, `repository/`) değil özelliğe göre (`product/`, `catalog/`) ayrıldı.
İlgili kod bir arada durur. Büyük Spring projelerinde yaygın bir tercih.

### Cumartesi (4 sa)

**T1.1 [Must] Projeyi tanı (15 dk)**
- Uygulamayı çalıştır (Oturum 0'da yaptıysan geç). Yukarıdaki ağaçtaki her dosyayı bir kez aç ve oku.
- `pom.xml`'deki yorumları oku: parent ne işe yarıyor, starter'lar ne getiriyor?
- ⚠️ Spring Boot 4'te web starter'ının adı `spring-boot-starter-webmvc` (3.x'te `spring-boot-starter-web`). Ekibin hangisini kullanıyor, bak.

**T1.2 [Must] Domain: `Category` + `Product` (1,25 sa)**
- Kata'daki `Money` ile aynı teknikler: `private final` alanlar, constructor'da validation, `equals`/`hashCode`.
- **Fark:** `Product` bir entity. Eşitlik **sadece id'ye** göre. Neden böyle olduğunu `Product`'ın javadoc'unda oku.
- ✅ `ProductTest` (4 test) yeşil

**T1.3 [Must] Repository + Service (1,5 sa)**
- `InMemoryProductRepository`: kata'daki `InMemoryRepository`'nin neredeyse aynısı.
- `ProductService`: repository constructor'dan gelir (`private final`). Bu hafta **döngüyle** yaz, stream yok.
- ✅ `ProductServiceTest` (6 test) yeşil. Bu testte Spring yok, nesneleri `new` ile oluşturuyoruz. Neden? Ders 01, bölüm 6.

**📖 Ders 01'i oku (45 dk, akşam):** `docs/lessons/01-from-new-to-spring-di.md`. Yarın T1.5'te bunu uygulayacaksın.

### Pazar (4 sa)

**T1.4 [Must] CSV loader (1,5 sa)**
- `BufferedReader` + **try-with-resources**, `while` + `readLine()`, satır numarası takibi.
- Hataları satır numarasıyla ve **cause'u koruyarak** `CatalogLoadException`'a sar (Oturum 3, mentor notu 5).
- ✅ `CsvProductLoaderTest` (6 test) yeşil. Testlerde text block (`"""`) ve anonymous class var, ikisine de bak.

**T1.5 [Must] Spring ile bağla (1 sa)**
- `CatalogInitializer`'ın javadoc'undaki 4 adımı uygula. Hangi sınıfa hangi annotation? → Ders 01, bölüm 5.
- Hiçbir yerde `new` ile servis/repository oluşturma. Constructor'da iste, Spring versin.
- 🔍 `ProductService` constructor'ına breakpoint koy, uygulamayı **Debug** ile başlat, call stack'e bak (Ders 01, bölüm 4).
- ✅ Uygulama açılırken logda `Loaded 16 products into the catalog`
- ✅ `PkaApplicationTests` yeşil → **tüm `app` testleri (17) yeşil**

**T1.6 [Could] İlk endpoint (45 dk)** (Hafta 2'nin ön izlemesi)
- `product/ProductController`: `@RestController`, `GET /products` → `productService.findAll()`
- Tarayıcıda `http://localhost:8080/products` → 16 ürünlük JSON. Jackson'ın getter'ları kullandığını fark et.

**Retro (30 dk):** `LEARNING_LOG.md`'ye 5 madde yaz ve ROADMAP'teki tabloyu güncelle. Commit + push, sonra Claude'a "Hafta 1 review" de.

---

## İş köprüsü
- Ekibin reposunu klonla ve lokalde çalıştır.
- `pom.xml`'den Spring Boot ve LangChain4j versiyonlarını not al (Hafta 3'te bunları kullanacaksın).
- Ekip kodunda bir `equals`/`hashCode`, bir custom exception ve bir generic interface bul. Bu hafta öğrendiklerinle oku.

## Bitti tanımı
- [ ] Kata: en az Must kısmı (Money + Cart + Shipping = 18 test) yeşil
- [ ] Sınav geçildi
- [ ] `app`: 17 test yeşil (T1.2–T1.5)
- [ ] Ders 01 okundu, kontrol soruları cevaplanabiliyor
- [ ] `docs/java-core-map.md`'de Bölüm 1–6 işaretlendi
- [ ] LEARNING_LOG ve ilerleme tablosu güncel
