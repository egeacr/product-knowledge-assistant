# Hafta 2 Brief — Java Core II: Functional + Modern Java + Spring'in temeli olan Java
**Tarih:** 14–20 Aralık 2026 · **Süre:** hafta içi ~5 saat + haftasonu 8 saat

## Bu haftanın sonunda
- Stream, Optional ve record'u akıcı yazıyor olacaksın. Ekip kodunun büyük kısmı böyle görünüyor.
- **Annotation, reflection ve dynamic proxy**'nin ne olduğunu bileceksin. Spring ve LangChain4j'nin "sihri" bunlar
  (`docs/lessons/02-annotations-reflection-proxy.md`).
- Uygulaman bir REST API sunuyor ve LangChain4j ile lokal LLM'e soru soruyor olacak.

## Çalışma yöntemi (Hafta 1 retro'sundan)
Her görevde aynı döngü:
1. **Kısa teori** (mentor notu, 5 dk). Uzun okuma yok.
2. **İskelet:** imza ve yapı hazır, önemli satırlarda `// TODO: sen yaz`.
3. **Sen yazarsın**, testler yeşile döner, Claude review eder.
4. **Takılırsan ipucu merdiveni:** kavram → yaklaşım → pseudo-code → en son küçük snippet.
   Claude'a "T2.2 ipucu 1" gibi yaz.

Her oturumda bir de **🔁 Hafta 1 telafi** kutusu var: geçen hafta ☐ kalan kavramlardan 2–3 tanesi,
5 dakikalık teori + JShell'de 1 deneme. `java-core-map.md`'de ☐ → ☑ yapmak için.

## Haftanın akışı
| Oturum | Süre | Konu | Çıktı |
|---|---|---|---|
| 0 | 30 dk | Hafta 1 review düzeltmeleri | T2.0 |
| 1 | 1,5 sa | Lambda, functional interface, Stream temelleri | Stream kata 1–8 |
| 2 | 1,5 sa | Collectors, Optional, record, sealed, pattern matching, text block | Stream kata 9–15 + Discount kata |
| 3 | 1,5 sa | Ders 02: annotation, reflection, dynamic proxy + concurrency | ProxyDemo'yu çalıştır ve dene |
| Sınav | 30 dk | "Hafta 2 sınavı" | 5 soru + Hafta 1'den 2 soru |
| Cmt | 4 sa | Stream refactor + REST API + controller testi | T2.1 – T2.3 |
| Pzr | 4 sa | LangChain4j: `/chat` + "ilkel RAG" `/ask` | T2.4 – T2.6 + retro |

---

## Oturum 0 — T2.0 [Must] Review düzeltmeleri (30 dk)
Önce [docs/reviews/week-01.md](../reviews/week-01.md)'yi oku (10 dk). Sonra sırayla:
1. **R1 (TDD):** `CartTest`'e ödenmiş sepetten silmeyi deneyen bir test yaz → **kırmızı** gör → `Cart`'ı düzelt → yeşil.
   ```java
   @Test
   void removeAfterCheckoutFails() {
       // TODO: sen yaz: sepete ekle, checkout et
       // TODO: sen yaz: remove'un IllegalStateException attığını doğrula (assertThatThrownBy)
   }
   ```
   ```java
   private void requireOpen() {
       // TODO: sen yaz: status OPEN değilse IllegalStateException
   }
   ```
2. **R3 + R4:** `Money`'de `requireSameCurrency` çıkar, BigDecimal idiomlarını düzelt. `MoneyTest` yeşil kalmalı.
3. **R6 + R7:** Eski `TODO` yorumlarını sil, `app` ve `katas/week01-core`'a Reformat Code.
4. R2 için kararını ver ve uygula (exception ya da javadoc).
- ✅ `./mvnw -pl app,katas/week01-core test` yeşil · commit: `Apply week 1 review fixes`

---

## Oturum 1 — Lambda, functional interface, Stream temelleri (1,5 sa)

### Oku / izle (~40 dk)
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [When to Use Nested Classes, Local Classes, Anonymous Classes, and Lambda Expressions](https://dev.java/learn/language/oop/classes-objects/design-best-practices/) | 5 dk | Anonymous class'tan lambda'ya geçiş. Geçen haftaki `CsvProductLoaderTest`'teki anonymous class'ı hatırla |
| [Lambda Expressions](https://dev.java/learn/language/fp/lambdas/) | 15 dk | ⭐ Functional interface, method reference |
| [The Stream API](https://dev.java/learn/api/collections-and-streams/streams/) | 20 dk | ⭐ İlk kısımlar: filter/map/reduce, intermediate ve terminal operasyonlar. Collectors kısmı Oturum 2'de |
- **Effective Java:** Item 42 (anonymous class yerine lambda), 43 (method reference), 44 (standart functional interface'ler), 45 (stream'i ölçülü kullan)

### Mentor notu
**1. Lambda = tek metotlu bir interface'in implementasyonu.** Geçen hafta `ShippingPolicy`'yi lambda ile verebildin,
çünkü `ShippingPolicy`'nin tek bir abstract metodu var. Yani bir *functional interface*.
Java'nın hazır olanları: `Function<T,R>` (T → R), `Predicate<T>` (T → boolean), `Supplier<T>` (() → T), `Consumer<T>` (T → void).

**2. TypeScript köprüsü**
| TypeScript | Java |
|---|---|
| `arr.filter(p => p.stock > 0)` | `list.stream().filter(p -> p.stock() > 0).toList()` |
| `arr.map(p => p.name)` | `.map(Product::name)` (method reference) |
| `arr.reduce((a, b) => a + b, 0)` | `.reduce(BigDecimal.ZERO, BigDecimal::add)` |
| `arr.find(...)` | `.filter(...).findFirst()` → `Optional` |
| `arr.some(...)` / `arr.every(...)` | `.anyMatch(...)` / `.allMatch(...)` |
| `arr.flatMap(p => p.tags)` | `.flatMap(p -> p.tags().stream())` |

**3. Stream lazy'dir.** `filter` ve `map` (intermediate) terminal bir operasyon (`toList`, `count`, `reduce`) gelene kadar
**hiç çalışmaz**. Bu sayede `filter → findFirst` ilk eşleşmede durur, tüm listeyi gezmez.

### 🔁 Hafta 1 telafi (10 dk): pass-by-value, stack/heap, ConcurrentModificationException
- **Pass-by-value:** Java metoda her zaman **kopya** verir. Nesnede kopyalanan şey **referans** (adres).
  Metot içinde `list.add(x)` çağıranı etkiler, `list = new ArrayList<>()` etkilemez.
- **Stack/heap:** Lokal değişkenler stack'te (metot bitince silinir), nesneler heap'te (GC temizler).
  Lambda'nın sadece *effectively final* lokal değişken kullanabilmesinin sebebi bu.
- **CME:** `for (p : list) { list.remove(p); }` → `ConcurrentModificationException`.
  Doğrusu: `list.removeIf(...)` ya da stream ile yeni liste.
- **JShell'de dene:** CME'yi kendin üret, sonra `removeIf` ile düzelt.

### Yaz: Stream kata 1–8 (45 dk)
`katas/week02-streams` → `StreamKata.java`. İlk 3 metotta TypeScript ipucu var.

---

## Oturum 2 — Collectors, Optional, record, sealed, pattern matching (1,5 sa)

### Oku / izle (~30 dk)
| Sayfa | Süre | Neye odaklan |
|---|---|---|
| [The Stream API](https://dev.java/learn/api/collections-and-streams/streams/) (devamı) | 10 dk | ⭐ Collectors: `groupingBy`, `partitioningBy`, `toMap`, `joining` |
| [Using Records to Model Immutable Data](https://dev.java/learn/language/oop/records/) | 10 dk | ⭐ Compact constructor (validation buraya), record'a neler eklenemez |
| [Using Pattern Matching](https://dev.java/learn/language/fp/pattern-matching/) | 10 dk | `instanceof` ve `switch` ile pattern matching, record pattern |
- **Effective Java:** Item 46 (stream'de yan etkisiz fonksiyonlar), Item 55 (Optional'ı ölçülü dön)

### Mentor notu
**1. Collectors cheat sheet:** `groupingBy(f)` → `Map<K, List<V>>` · `groupingBy(f, counting())` → `Map<K, Long>` ·
`partitioningBy(pred)` → `Map<Boolean, List<V>>` · `toMap(k, v, merge)` · `joining(", ")`

**2. Optional kuralları:** Dönüş tipi olarak kullan. Field ya da parametre olarak kullanma.
`opt.get()` yerine `orElse`, `orElseThrow`, `map` ve `ifPresent` kullan.

**3. Record:** `record Product(String id, ...)` canonical constructor, accessor (`id()`), `equals`/`hashCode`/`toString` üretir.
Validation için **compact constructor** kullanılır. Record'un `equals`'ı **tüm alanları** karşılaştırır.
Bu, haftasonundaki ADR sorusunun ta kendisi.

**4. Sealed + switch = TypeScript discriminated union.** Derleyici tüm alt tipleri bildiği için `switch`'te
bir case'i unutursan kod derlenmez. `default` yazma, bu korumayı kaybedersin.

**5. Text block:** `"""` ile çok satırlı string. Prompt şablonları için ideal, haftasonu kullanacaksın.

### 🔁 Hafta 1 telafi (10 dk): interface vs abstract class, List ve Set türleri
- **Interface vs abstract class:** Interface = sözleşme, state (alan) tutmaz, bir sınıf birden fazlasını implement eder.
  Abstract class = ortak kod + state, sadece bir tanesinden extend edilir. Varsayılan seçim: **interface**.
  `sealed interface Discount` bunun örneği.
- **ArrayList vs LinkedList:** Pratikte hep `ArrayList`. LinkedList'in avantajı teoride kalır.
- **Set türleri:** `HashSet` (sırasız, en hızlı) · `LinkedHashSet` (ekleme sırası) · `TreeSet` (sıralı, `Comparable` ister).
- **JShell'de dene:** Aynı 5 String'i üç Set'e ekle, `println` ile sıraları karşılaştır.

### Yaz: Stream kata 9–15 + Discount kata (50 dk)

---

## Oturum 3 — Annotation, reflection, dynamic proxy, concurrency (1,5 sa)

### Oku (45 dk)
- 📖 **Ders 02:** `docs/lessons/02-annotations-reflection-proxy.md`. Bu haftanın en önemli dokümanı.
- [Virtual Threads](https://dev.java/learn/api/virtual-threads/) (15 dk): sadece ilk kısımlar, fikir düzeyinde
- Opsiyonel pekiştirme (Ders 02'den sonra): [Annotations](https://dev.java/learn/language/annotations-exceptions/annotations/), [Introduction to Java Reflection](https://dev.java/learn/api/reflection-method-handles/introduction_to_java_reflection/)
- **Effective Java:** Item 39 (naming pattern yerine annotation), Item 65 (reflection yerine interface)

### Mentor notu
**1. Virtual threads:** LLM çağrısı saniyeler sürer ve thread bu sürede sadece bekler (I/O-bound).
Virtual thread'ler bekleyen binlerce işi ucuza çalıştırır. CPU-bound işleri ise hızlandırmaz.
Spring Boot'ta tek satırla açılıyor: `spring.threads.virtual.enabled: true`.

**2. Spring bean'leri singleton'dır:** Tüm istekler aynı service nesnesini paylaşır. Service'te mutable bir instance alanı
(ör. `private List<String> lastResults`) varsa iki istek birbirinin verisini bozar. Geçen haftaki immutability burada işe yarıyor.

### 🔁 Hafta 1 telafi (10 dk): type erasure, raw type, access modifier, exception hiyerarşisi
- **Type erasure:** Generic tipler sadece derlemede var. Çalışırken `List<String>` ile `List<Integer>` aynı `List`.
  Reflection bu yüzden generic tipi her zaman göremez.
- **Raw type:** `List list = ...` (tipsiz). Derleyici korumasını kapatır, **asla yazma**.
- **Access modifier:** `private` < package-private (hiçbir şey yazmamak) < `protected` < `public`.
  Reflection `setAccessible(true)` ile `private`'a bile erişebilir. Spring'in field injection'ı böyle çalışır.
- **Exception hiyerarşisi:** `Throwable` → `Error` (dokunma) ve `Exception` → `RuntimeException` (unchecked).
  `RuntimeException` dışındaki her `Exception` checked.
- **Exception yutmak:** `catch (Exception e) {}` boş bırakma. Ya logla + yeniden fırlat, ya da sar (cause ile).

### Dene: ProxyDemo (30 dk)
`docs/lessons/examples/ProxyDemo.java`'yı çalıştır (`java ProxyDemo.java`) ve dosyanın başındaki 3 deneyi yap.
Bu 40 satır, Pazar günü kullanacağın LangChain4j `AiServices`'in özü.

---

## Sınav (Cuma) — "Hafta 2 sınavı"
1. Lambda aslında nedir? `ShippingPolicy`'yi neden lambda ile verebildin?
2. Stream neden lazy? Intermediate ve terminal operasyon farkı ne?
3. Optional ne için var, nerede kullanılmamalı?
4. Annotation tek başına bir şey yapar mı? Spring bir `@Service` sınıfını nasıl bulup oluşturur?
5. Sadece interface yazdığın halde LangChain4j sana nasıl çalışan bir nesne verebiliyor?
6. *(Hafta 1 tekrarı)* Checked ve unchecked exception farkı ne? `IOException`'ı neden `CatalogLoadException` ile sardık?
7. *(Hafta 1 tekrarı)* `List<Integer>` neden bir `List<Number>` değil? Olsaydı ne bozulurdu?

---

## Haftasonu projesi: REST API + ilk LLM entegrasyonu

### Cumartesi (4 sa)

> 🔁 **Hafta 1 telafi (10 dk): JVM, classpath, Maven lifecycle.**
> `.java` → `javac` → `.class` (bytecode) → JVM çalıştırır. **Classpath** = JVM'in `.class` ve kaynak dosyaları aradığı
> yerler (`getResourceAsStream("/catalog/...")` buradan okur). Maven lifecycle: `compile → test → package → install`,
> bir adımı çalıştırmak öncekileri de çalıştırır. Dene: `./mvnw -pl app package`, sonra
> `java -jar app/target/*.jar`. Uygulama IntelliJ olmadan ayağa kalkıyor.

**T2.1 [Must] Stream refactor (1 sa)**
- Başlamadan önce 10 dk: [Refactoring from the Imperative to the Functional Style](https://dev.java/learn/language/fp/refactoring-to-functional-style/). Yapacağın işin ta kendisi.
- `ProductService` ve `CsvProductLoader`'daki döngüleri stream'e çevir (`reader.lines()` işine yarayabilir)
- **Testler değişmeden yeşil kalmalı.** Refactor'da güvenlik ağı böyle çalışır, bunu zaten biliyorsun.
- Hangi metot stream'le daha okunaklı oldu, hangisi olmadı? LEARNING_LOG'a yaz.

**T2.2 [Must] REST API (2 sa)**
- İskelet (yeni metotlar mevcut `ProductController`'a):
  ```java
  public record ProductResponse(/* TODO: sen yaz: dışarıya hangi alanlar açılsın? */) {
      static ProductResponse from(Product product) {
          // TODO: sen yaz
      }
  }
  ```
  ```java
  @GetMapping
  public List<ProductResponse> findAll(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) Category category) {
      // TODO: sen yaz: q varsa ara, category varsa filtrele, yoksa hepsi. Sonra ProductResponse'a map'le
  }

  @GetMapping("/{id}")
  public ProductResponse getById(@PathVariable String id) {
      // TODO: sen yaz
  }
  ```
- `product/ProductController` (`@RestController`):
  - `GET /products` (opsiyonel `?q=` ve `?category=` parametreleri, `@RequestParam(required = false)`)
  - `GET /products/{id}` (`@PathVariable`). Ürün yoksa **404**: şimdilik `ProductNotFoundException`'a
    `@ResponseStatus(HttpStatus.NOT_FOUND)` ekle (Hafta 3'te `@ControllerAdvice` ile düzgün hata gövdesi yapacağız)
- **Entity'yi dışarı açma:** `ProductResponse` adında bir **record** DTO oluştur ve controller onu dönsün.
  Neden? Entity değişince API sözleşmen bozulmasın diye.
- ✅ `curl localhost:8080/products?category=sports` ve `curl -i localhost:8080/products/P999` (404)

**T2.3 [Should] Controller testi (1 sa)** — senin alanın, Java tarafı
- `@WebMvcTest(ProductController.class)` + `MockMvc`. `ProductService`'i `@MockitoBean` ile mock'la.
- Testi baştan sona **sen yazıyorsun** (senin uzmanlık alanın). Claude sadece Spring Boot 4 import'larında yardım eder:
  `@WebMvcTest` artık `org.springframework.boot.webmvc.test.autoconfigure` paketinde.
- 200, 404 ve query parametresi senaryoları. RestAssured'dan bildiğin her şeyin MockMvc karşılığı var.

### Pazar (4 sa)

**T2.4 [Must] LangChain4j + Ollama: `POST /chat` (2 sa)**
1. **Bağımlılıklar ve config'i Claude'la birlikte ekle** ("LangChain4j ve Ollama bağımlılıklarını ekleyelim" de).
   Spring Boot 4.2 ile uyumlu versiyonu birlikte kontrol edeceğiz, bu kısımla tek başına uğraşma.
2. Sen yaz: `assistant/ShopAssistant` interface'i, `@SystemMessage` ile persona ("Sen bir e-ticaret asistanısın...")
3. Sen yaz: `assistant/ChatController`: `POST /chat`, istek `ChatRequest(String message)`, cevap `ChatResponse(String answer)`, ikisi de **record**
- ✅ `curl -X POST localhost:8080/chat -H 'Content-Type: application/json' -d '{"message":"Merhaba"}'` cevap veriyor
- 🔍 Debugger'da enjekte edilen `ShopAssistant` nesnesinin gerçek sınıfına bak. Ders 02'de ne görmüştün?

**T2.5 [Should] "İlkel RAG": `POST /ask` (1,5 sa)**
- **Text block** ile bir prompt şablonu yaz: kuralları ("sadece verilen ürün bilgilerine dayan, bilmiyorsan söyle"),
  **tüm kataloğu** metin olarak ve kullanıcının sorusunu içersin.
- "Kamp için ne önerirsin?", "En ucuz elektronik ürün hangisi?" gibi sorularla dene. Cevap süresini ölç.
- LEARNING_LOG'a cevapla: 16 ürünle çalıştı. **100.000 ürün olsaydı ne olurdu?** (context window, maliyet, gecikme, alakasız bilgi)
  Bu cevap Hafta 4'teki gerçek RAG'in gerekçesi olacak.

**T2.6 [Could] Virtual threads:** `application.yml`'da aç, 3 `/ask` isteğini paralel gönder, farkı gözlemle.

**ADR-0001 (İngilizce):** "Should `Product` be a record or a class?" Elinde artık `ProductResponse` record'u var,
entity ile DTO'nun farklı ihtiyaçları üzerinden kararını yaz. `docs/adr/0001-product-record-or-class.md`

**Retro:** LEARNING_LOG, `docs/java-core-map.md` Bölüm 7–11, ilerleme tablosu. Commit + push, "Hafta 2 review".

## İş köprüsü
- Ekip kodunda annotation'lara bak: hangileri Spring'in, hangileri LangChain4j'nin, var mı ekibin kendi yazdığı?
- LangChain4j interface'lerini bul (`@SystemMessage`, `@UserMessage` gibi). Arkasında ne çalıştığını artık anlatabilir misin?

## Bitti tanımı
- [ ] T2.0 review düzeltmeleri commit'lendi
- [ ] `katas/week02-streams`: 22 test yeşil
- [ ] Sınav geçildi
- [ ] T2.1, T2.2, T2.4 (Must) tamam, tüm `app` testleri yeşil
- [ ] Ders 02 okundu, ProxyDemo denendi
- [ ] ADR-0001 yazıldı
- [ ] `java-core-map.md`: Hafta 1'deki ☐ kavramlar telafi kutularıyla ☑ ya da 🟡 oldu
- [ ] LEARNING_LOG ve ilerleme tablosu güncel
