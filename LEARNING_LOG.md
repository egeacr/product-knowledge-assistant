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

---

## Hafta 1 sınavı — tekrar notları (kısa ve net)

### 1. equals / hashCode
**Kural:** equals ile eşitse → hashCode da aynı olmalı.

**Benzetme:** HashSet bir **dolap**, hashCode **çekmece numarası**.
1. Set önce hashCode'a bakar → nesneyi o çekmeceye koyar.
2. Sonra sadece o çekmecenin içinde equals ile "aynısı var mı?" diye bakar.
3. hashCode yazmazsan → aynı iki Money **farklı çekmecelere** gider → Set ikisini de alır → `size() = 2` ❌

**Money vs Product:**
- **Money** → değeriyle tanınır → 10 TL = 10 TL → **tüm alanlara** bak.
- **Product** → kimliğiyle tanınır → fiyatı değişse de aynı ürün → **sadece id'ye** bak.

> Değeriyle tanınan → tüm alanlar. Kimliğiyle tanınan → id.

### 2. Immutability
**4 kural:**
1. Sınıf `final`
2. Alanlar `private final`
3. Setter yok, değiştiren metot **yeni nesne** döner
4. İçinde List/Map varsa **kopyasını** ver

**Spring ilişkisi:** Bean tek bir nesne, **herkes aynı anda** kullanıyor.
İçinde değişen veri varsa istekler birbirini **ezer**. Değişmiyorsa → güvenli (thread-safe).

> Herkesin aynı anda kullandığı şey değişmemeli.

### 3. Interface + Dependency Injection
**DI = ihtiyacın olanı kendin yapma, dışarıdan al.**

**Benzetme:** Cart bir **araba**, ShippingPolicy **lastik**.
- `new StandardShipping()` içeride → lastik **kaynaklı**, değiştiremezsin.
- Constructor'dan → lastik **takılıp çıkarılır**: standart, ekspres, testte sahte lastik.

Elle: `new Cart(new ExpressShipping())` → bu da DI.
Spring: `@Service` koyarsın → takma işini **Spring yapar**.

> Kendin yaratma, dışarıdan iste.

### 4. Generics
`Repository<T extends Identifiable<ID>, ID>` → **"T ne olursa olsun, yeter ki id'si olsun."**
- Bir kez yaz → User, Product, Order... hepsiyle çalışsın.
- `extends Identifiable` → `entity.id()` yazabilmemizi garanti eder.

**`List<Integer>` neden `List<Number>` değil?**
**Benzetme:** "Sadece elma" sepetini "meyve sepeti" diye kabul etseydik, birisi içine **armut** koyabilirdi.
Java bu yüzden izin vermez.

**PECS:** İçinden **okuyorsan** → `? extends`. İçine **yazıyorsan** → `? super`.

> Elma bir meyvedir, ama elma sepeti meyve sepeti değildir.

### 5. Exceptions
| | Checked | Unchecked |
|---|---|---|
| Örnek | `IOException` | `IllegalArgumentException` |
| Derleyici | **Zorlar:** catch et ya da `throws` yaz | Zorlamaz |
| Türediği yer | `Exception` | `RuntimeException` |

**Neden IOException'ı sardık?** Checked olduğu için çağıran **herkesi** uğraştırırdı.
Unchecked `CatalogLoadException`'a sardık → kimse zorlanmaz + mesaja satır numarası ekledik.

**Neden cause (`e`) verdik?** Asıl hata kaybolmasın:
```
CatalogLoadException: Line 5 ...     ← ne yapıyorduk
Caused by: NumberFormatException     ← gerçekte ne oldu
```

> Sar ama asıl hatayı içine koy.

---

## Hafta 1 retro (13 Ara)
- **İyi giden:** Spring tarafı iyi oturdu (DI, bean'ler, constructor injection).
- **Zorlanan (sınavdan):** Exceptions (checked/unchecked) ve generics. Kod yazıldı ama teori geride kaldı.
- **Hafta 2'de değişecek:** Önce kısa teori. Daha interaktif ilerleyelim: hazır kodu kopyalamak yerine
  önemli kısımları ben yazayım, Claude iskeleti ve yönü versin.

---

## Hafta 2

### Stream kopya kağıdı
Örnek liste: Çadır (sports, 1000, stok 2) · Mat (sports, 200, stok 0) · Kulaklık (electronics, 500, stok 3)

Stream = **boru hattı**: kaynak → ara işlemler → sonuç.
```java
products.stream()     // kaynak
    .filter(...)      // ara işlem (0 veya daha fazla)
    .toList();        // sonuç (tek). Bu olmazsa hiçbir şey çalışmaz
```

**Ara işlemler** (yine stream döner):
| İşlem | Ne yapar | Örnek | Sonuç |
|---|---|---|---|
| `filter` | şartı sağlayanları tutar | `.filter(p -> p.stock() > 0)` | Çadır, Kulaklık |
| `map` | her elemanı başka şeye çevirir | `.map(Product::name)` | "Çadır", "Mat", "Kulaklık" |
| `sorted` | sıralar | `.sorted(Comparator.comparing(Product::price))` | Mat, Kulaklık, Çadır |
| `.reversed()` | sıralamayı ters çevirir | `comparing(Product::price).reversed()` | Çadır, Kulaklık, Mat |
| `limit` / `skip` | ilk n'i al / ilk n'i atla | `.skip(page * size).limit(size)` | sayfalama |
| `flatMap` | liste içindeki listeleri düzleştirir | `.flatMap(p -> p.tags().stream())` | tüm etiketler |
| `distinct` | tekrarları siler | | |

**Sonuç işlemleri** (stream biter):
| İşlem | Ne döner | Örnek |
|---|---|---|
| `toList()` | liste | |
| `count()` | sayı | |
| `min` / `max` | **Optional** (liste boş olabilir) | `.min(Comparator.comparing(Product::price))` |
| `anyMatch` / `allMatch` / `noneMatch` | boolean | `.anyMatch(p -> p.stock() == 0)` → true |
| `reduce` | tek değer | `.reduce(BigDecimal.ZERO, BigDecimal::add)` → toplam |
| `mapToDouble(...).average()` | OptionalDouble | `.orElse(0.0)` ile aç |

**`collect(Collectors.xxx)`: sonuç Map ya da metin olacaksa**
| Collector | Sonuç |
|---|---|
| `groupingBy(Product::category)` | sports → [Çadır, Mat] |
| `groupingBy(Product::category, counting())` | sports → 2 |
| `groupingBy(Product::category, averagingDouble(...))` | sports → 600.0 |
| `toMap(anahtar, değer, (a, b) -> kazanan)` | her anahtara **tek** değer. 3. parametre çakışma kuralı |
| `partitioningBy(p -> p.stock() > 0)` | true → [...], false → [...] |
| `joining(", ")` | "Çadır, Mat" |

**Sık yaptığım hatalar:**
- `counting()`'i `groupingBy`'ın parantezinin **dışına** yazmak → derlenmez.
- BigDecimal'de `>` kullanmak → `compareTo(...) > 0` olmalı.
- `skip(page)` yazmak → doğrusu `skip(page * size)`.

**Ne zaman stream kullanmamalı?** Döngü durum taşıyorsa (sayaç, satır numarası, try/catch). `CsvProductLoader` bu yüzden döngüyle kaldı.

> filter = ele, map = dönüştür, collect = topla.

### Method reference: `Product::isInStock`
**Evet, `isInStock` bir metot.** `::` ile o metodu **çağırmıyorsun**, **gösteriyorsun**: "her ürün için bu metodu sen çağır."
```java
.filter(p -> p.isInStock())     // lambda
.filter(Product::isInStock)     // aynısı, kısa hali
```
**Kural:** Lambda sadece `x -> x.birMetot()` yapıyorsa → `Tip::birMetot` yaz.

| Lambda | Method reference |
|---|---|
| `p -> p.getPrice()` | `Product::getPrice` |
| `p -> p.isInStock()` | `Product::isInStock` |
| `(a, b) -> a.add(b)` | `BigDecimal::add` |
| `p -> ProductResponse.from(p)` | `ProductResponse::from` |

Parantez yok: `Product::isInStock()` **yanlış**. Parantez "şimdi çağır" demek.

> `::` = "bu metodu sen çağır" diye adres vermek.

### Enum karşılaştırması: `==` kullan
```java
product.getCategory() == category        // ✅ tercih
product.getCategory().equals(category)   // çalışır ama
```
- Enum'un her değerinden **tek bir nesne** var (`Category.SPORTS` bir tane). Aynı nesne mi diye sormak için `==` yeter.
- `==` **null'da patlamaz**. `null.equals(...)` NPE atar.
- `==` **yanlış tipi derlemez**: `category == "SPORTS"` kırmızı olur, `equals` ise sessizce false döner.

> Enum → `==`. String, BigDecimal, Money gibi değer nesneleri → `equals`.

### DTO ve `from`: entity'yi müşteriye açmamak
**Benzetme:** `Product` = depodaki ürünün tam kartı (stok, açıklama, ileride maliyet).
`ProductResponse` = müşteriye gösterilen **etiket**. `from` = kartı okuyup etiketi basan **makine**.

```java
public record ProductResponse(String id, String name, Category category,
                              BigDecimal price, boolean inStock, double rating) {

    static ProductResponse from(Product product) {     // kart girer
        return new ProductResponse(                   // etiket çıkar
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.isInStock(),                  // stok sayısı değil, sadece var/yok
                product.getRating());
    }
}
```

**Neden `static`?** Elinde henüz bir etiket yok, onu üretiyorsun. Bu yüzden metot nesneye değil sınıfa ait:
`ProductResponse.from(product)`. `Money.of(...)` ile aynı fikir (static factory).

**Kullanımı:**
```java
ProductResponse.from(product)                    // tek ürün
products.stream().map(ProductResponse::from)     // liste: her ürün için from'u çağır
```

**Controller'da iki iş, iki yer:**
```
1. SEÇ   → List<Product> products = ...        (hangi ürünler?)
2. ÇEVİR → .map(ProductResponse::from)         (her birini etikete çevir)
```
`map`'in içine seçme işi girmez. Sadece "bir ürünü nasıl çeviririm?" sorusunun cevabı girer.

**Neden uğraşıyoruz?**
- Product'a yeni bir iç alan eklenince (ör. `costPrice`) müşteriye **sızmaz**.
- API'nin JSON şekli entity'ye bağlı kalmaz. Entity değişir, sözleşme değişmez.

**Spring Data JPA'da da aynı (Hafta 4):** Repository `@Entity Product` döner, sen yine `from` ile DTO'ya çevirirsin.
JPA'da bu daha da önemli:
- Entity'deki ilişkiler (ör. `Product ↔ Category`) JSON'da **sonsuz döngüye** girebilir.
- Lazy alanlar controller'da okununca `LazyInitializationException` atabilir.
- Veritabanı şeman API'ye sızar.

Büyük projelerde `from` yerine **MapStruct** (çeviri kodunu otomatik üretir) ya da JPA **projection**
(veritabanından direkt DTO çekmek) kullanılır. Ama mantık aynı: **entity içeride kalır, dışarıya DTO gider.**

> Entity depoda kalır, müşteriye etiket gider. `from` etiketi basar.

### AI Service: interface yaz, gerisini LangChain4j yapsın
```java
@AiService
public interface ShopAssistant {
    @SystemMessage("You are an e-commerce assistant...")
    String chat(String message);
}
```
Bu interface'in **implementasyonunu kimse yazmıyor.** LangChain4j açılışta onu kendisi üretiyor (dynamic proxy).
`assistant.chat("Merhaba")` çağrılınca arkada olanlar:
```
1. Prompt'u kur:  [system: persona] + [user: "Merhaba"]
2. JSON'a çevir, Ollama'ya HTTP isteği at
3. Cevabı oku, String olarak döndür
```

**Neden önemli?**
- **Sen sadece "ne istediğini" yazıyorsun.** HTTP, JSON, prompt formatı LangChain4j'de. Kodun kısa ve okunur kalır.
- **Model değiştirmek = config değiştirmek.** Ollama → OpenAI → Claude geçişinde interface ve controller değişmez,
  sadece `application.yml` ve bağımlılık değişir. Interface + DI fikrinin aynısı (Cart ↔ ShippingPolicy).
- **Test edilebilir.** Controller testinde `ShopAssistant`'ı `@MockitoBean` ile mock'larsın, gerçek LLM'e gitmezsin.
- **Spring'in kendisi de böyle çalışır.** Spring Data JPA'da da sadece `interface ProductRepository extends JpaRepository`
  yazarsın, implementasyonu Spring üretir. Aynı sihir: **proxy** (Ders 02).
- **İşteki asistan muhtemelen tam olarak bu yapıyla yazılmış.** Ekip kodunda `@AiService` / `AiServices.builder(...)` göreceksin.

> Interface = ne istiyorum. Proxy = nasıl yapılır. LangChain4j proxy'yi senin yerine yazar.

### Katmanlar: Controller ince, iş Service'te
**Benzetme:** Controller = restoranın **garsonu**. Siparişi alır, tabağı getirir. Yemeği **mutfak** (Service) yapar.

| Katman | İşi | Örnek |
|---|---|---|
| Controller | **HTTP**: JSON al, doğrula, JSON ver | `AskController`: `ChatRequest` → `ChatResponse` |
| Service | **İş mantığı**: kararlar, hesaplar, akış | `AskService`: kataloğu metne çevir, modele sor |
| Repository | **Veri**: sakla, getir | `ProductRepository` |

```java
// Controller: sadece HTTP ile iş arasında köprü
@PostMapping("/ask")
public ChatResponse ask(@RequestBody ChatRequest request) {
    return new ChatResponse(askService.ask(request.message()));
}
```

**Neden iş mantığı controller'da olmaz?**
- **Tekrar kullanım:** Yarın aynı işi bir Slack botu, zamanlanmış bir görev ya da başka bir endpoint de yapmak isterse
  service'i çağırır. Controller'a bağlı kalmaz.
- **Test:** Service'i HTTP olmadan, düz unit test ile test edersin (`ProductServiceTest` gibi). Controller testinde
  service'i mock'larsın (`ProductControllerTest` gibi). Her katman kendi testine sahip.
- **Okunurluk:** Controller'a bakan "hangi URL ne yapıyor"u, service'e bakan "iş nasıl yapılıyor"u görür.

> Garson sipariş alır, mutfak pişirir. Controller HTTP konuşur, service iş yapar.

### İlkel RAG'in sınırı: 100.000 ürün olsaydı?
Bugün `/ask` tüm kataloğu (16 ürün) prompt'a koydu ve hallucination azaldı. 100.000 üründe 4 şey kırılır:

| Sorun | Ne olur | Bugünkü sayılarla |
|---|---|---|
| **Context window** | Modelin bir seferde okuyabileceği token sınırı var. Katalog **sığmaz** | 1 satır ≈ 30 token → 100.000 ürün ≈ 3 milyon token. llama3.2 sınırı 128.000 |
| **Maliyet** | Ücretli modelde her soruda tüm katalog için para ödenir | 3M token × $3 / 1M ≈ **soru başına 9 $** |
| **Gecikme** | Model cevaplamadan önce tüm prompt'u okumak zorunda | Prompt 6.000 kat uzar |
| **Alakasız bilgi (gürültü)** | Model alakasız ürünlere takılır, yanlış ürün seçer, ortadaki bilgiyi kaçırır ("lost in the middle") | 16 üründe bile kamp sorusuna **Dumbbells** önerdi |

**Çözüm = gerçek RAG (Hafta 4):** Tüm kataloğu değil, sadece **soruyla ilgili 5 ürünü** getir.
```
soru → embedding (soruyu sayı vektörüne çevir) → vektör DB'de en benzer 5 ürünü bul → sadece onları prompt'a koy
```
Bu dört sorunun dördünü birden çözer: daha az token = sığar, ucuz, hızlı, gürültüsüz.

**Eval bağlantısı:** "Getirilen 5 ürün doğru mu?" ayrı bir soru. DeepEval'de **contextual precision / recall** metrikleri
bunu ölçer. RAG'de iki şeyi ayrı ölçersin: **retrieval** (doğru bilgiyi getirdi mi?) ve **generation** (getirileni doğru kullandı mı?).

**Gözlem:** `/chat` 1,66 sn, `/ask` 0,46 sn sürdü. Uzun prompt'a rağmen `/ask` daha hızlı, çünkü süreyi asıl
**cevabın uzunluğu** belirliyor. Model prompt'u hızlı okur ama cevabı kelime kelime üretir. `/chat` daha uzun cevap verdi.

> Her şeyi gönderme, ilgili olanı gönder. RAG = doğru 5 ürünü bulma sanatı.

### Interface vs abstract class
- **Interface = sözleşme.** "Bu metotlar olmalı", nasıl yapılacağını söylemez. Alan tutmaz. Bir sınıf **birden fazla** interface'i implement eder.
- **Abstract class = yarım şablon.** Ortak alan + ortak kod içerir. Sadece **bir** tanesinden `extends` edilir.

Projede hep interface: `ShippingPolicy`, `ProductRepository`, `ShopAssistant`.
`ShopAssistant` interface **olmak zorunda**: Java'nın dynamic proxy'si sadece interface'leri implement edebilir.

> Önce interface. Ortak **alan** gerekirse abstract class.

### List ve Set türleri
| Tür | Tekrar | Sıra | Ne zaman |
|---|---|---|---|
| `ArrayList` | ✅ var | ekleme sırası | varsayılan liste |
| `HashSet` | ❌ yok | **garanti yok** | sadece "var mı?" önemliyse, en hızlı |
| `LinkedHashSet` | ❌ yok | ekleme sırası | tekrarsız + sıra korunsun (ör. sepetteki SKU'lar) |
| `TreeSet` | ❌ yok | sıralı (alfabetik / küçükten büyüğe) | sıralı olsun |

**Tuzak:** JShell'de 5 isimle HashSet ve LinkedHashSet **aynı sırayı** verdi, ama bu tesadüf.
8 isimle denediğimde HashSet sırayı karıştırdı:
```
HashSet:       [Tent, Headphones, Mat, Dumbbells, Watch, Bag, Shoes, Lamp]
LinkedHashSet: [Tent, Mat, Bag, Shoes, Headphones, Watch, Lamp, Dumbbells]
```
Bir testte bu tesadüfe güvenirsen test bazen geçer, bazen kırılır (**flaky test**).

> Sıra önemliyse "çalışıyor" yetmez, **garanti** gerekir: LinkedHashSet veya TreeSet.

### Proxy: araya giren nesne (Ders 02)
**Benzetme:** Proxy = sekreter. Patrona (asıl işe) giden her çağrıyı önce o karşılar, bir şey ekler, sonra iletir.

```java
ShopAssistant assistant = ...;          // implementasyonunu kimse yazmadı
assistant.getClass().getName();         // → $Proxy0  (Java çalışma anında üretti)
```

**3 kural:**
1. **Proxy sadece interface'leri implement edebilir** (Java'nın `Proxy.newProxyInstance`'ı). Bu yüzden
   `ShopAssistant` abstract class olamaz, interface olmak zorunda.
2. **Kendi üstünden geçen her çağrıyı yakalar, istisnasız.** `toString()` bile handler'a düşer.
   ProxyDemo'da handler `args[0]`'ı aradı, `toString()`'in parametresi yoktu → `args == null` → NPE.
   Gerçek framework'ler `method.getDeclaringClass() == Object.class` kontrolüyle bunu ayırır.
3. **Üstünden geçmeyen çağrıyı göremez.** Meşhur bug:
   ```java
   public void placeOrder() { saveOrder(); }   // aynı sınıfın içinden çağrı → proxy'den geçmez
   @Transactional public void saveOrder() {}   // transaction AÇILMAZ
   ```

**Nerede var?** `@AiService` (LangChain4j), `@Transactional`, `@Async`, Spring Data repository'leri.
**Annotation tek başına bir şey yapmaz:** sadece etiket. Proxy onu reflection ile okuyup işi yapar.

> Proxy kendi kapısından geçen herkesi görür, yan kapıdan geçeni hiç görmez.

### Optional: "boş olabilir" demenin dürüst yolu
**Benzetme:** Optional = bir **kutu**. İçinde ya bir ürün var ya da boş. Kutuyu açmadan önce bakmak zorundasın.

**Problem:** Metot `null` dönerse çağıran bunu bilmez, kontrol etmeyi unutur → `NullPointerException`.
```java
Product p = repository.findById("P999");   // null dönebilir mi? İmzadan anlaşılmıyor
p.getName();                                // 💥 NPE
```
**Çözüm:** Dönüş tipi "boş olabilir" diye **bağırır**. Derleyici seni kutuyu açmaya zorlar.
```java
Optional<Product> findById(String id);      // imza: "bulamayabilirim"
```

**Projede kullandıkların:**
| Yer | Ne yaptın |
|---|---|
| `ProductRepository.findById` | Optional döner: ürün olmayabilir |
| `ProductService.getById` | `.orElseThrow(() -> new ProductNotFoundException(id))` → boşsa exception |
| `cheapestInStock` | `.min(...)` Optional döner: stokta ürün olmayabilir |
| Kata 5 | `.average().orElse(0.0)` → boşsa varsayılan değer |

**Kutuyu açma yolları:**
- `orElseThrow(...)` → boşsa exception (ör. 404)
- `orElse(x)` → boşsa varsayılan değer
- `isPresent()` / `isEmpty()` → sadece bak

**Nerede KULLANILMAZ?**
- **Alan olarak** (`private Optional<String> name`) → alan null olmasın, constructor'da kontrol et.
- **Parametre olarak** → overload ya da null kontrolü yeterli.
- **Liste yerine** → `Optional<List<...>>` değil, **boş liste** dön.

> Optional sadece **dönüş tipi** için: "bulamayabilirim" diye dürüstçe söylemek.

## Hafta 3

### T3 annotation'ları: kim ne iş yapıyor?
**Benzetme:** Kurallar = kapıdaki tabela ("boş giremezsin"). `@Valid` / `@Validated` = tabelayı okuyan **görevli**.
Görevli yoksa tabela asılı durur ama herkes girer.

**1. Kurallar (tabela)**
| Annotation | Sorduğu soru | Nereye konur |
|---|---|---|
| `@NotNull` | Var mı? | Her tipe |
| `@NotBlank` | Var mı ve boşluk dışında karakter içeriyor mu? | Sadece metne |
| `@Size(max = 1000)` | Uzunluğu sınırda mı? | Metin, liste, map (null'ı **geçirir**) |

**2. Kuralları çalıştıranlar (görevli)**
| Annotation | Nerede kullandım | Ne yapar |
|---|---|---|
| `@Valid` | Controller'da `@RequestBody` yanında | Gelen isteği kontrol et → hata varsa 400 |
| `@Valid` | `PkaProperties`'te `Catalog`'un önünde | Nesnenin **içindeki** kurallara da bak |
| `@Validated` | `PkaProperties`'in üstünde | Ayarları açılışta kontrol et → hata varsa uygulama açılmaz |

**3. Diğerleri**
- `@ConfigurationProperties("pka")`: `application.yml`'daki `pka` ayarlarını record'a doldurur.
- `@RestControllerAdvice`: tüm controller'ların ortak şikayet masası.
- `@ExceptionHandler(X.class)`: X hatası gelirse bu metot cevap verir. En özel eşleşme kazanır.

**Düştüğüm hata:** `@NotBlank Catalog catalog` yazdım. Derlendi ama açılışta patladı, çünkü `Catalog` metin değil, nesne.

> Nesneye `@NotNull`, metne `@NotBlank`. Kuralı yazmak yetmez, `@Valid` onu çalıştırır.

### Format hatası ve içerik hatası: `/recommend` prompt deneyi
**Benzetme:** Format = formun eksiksiz doldurulması. İçerik = forma yazılanın doğru olması.

| Hata | Örnek | Kim yakalar? |
|---|---|---|
| Format | Katalogda olmayan ürün, yanlış fiyat | Kod (`filter`, `map`) + unit test |
| İçerik | Drone sorusuna çadır önermek | Eval |

**Deney (llama3.2, soru başına 5 deneme):** Aynı soruları üç farklı son kuralla sordum.
| Son kural | Drone (doğrusu boş) | Kamp | Evde spor | Kahve |
|---|---|---|---|---|
| "directly match, yoksa boş dön" | boş ✅ | boş ❌ | boş ❌ | çoğunlukla boş ❌ |
| "hiç ilgili ürün yoksa boş dön" | boş ✅ | boş ❌ | boş ❌ | boş ❌ |
| "**özel bir ürün** sorulur ve yoksa boş dön" | boş ✅ | çadır, tulum + ağırlık ⚠️ | ayakkabı + çadır, tulum ❌ | lamba, 1/5 espresso ❌ |

**Ne öğrendim?**
1. "Boş liste dön" talimatı küçük modele çok baskın geliyor. Koşulu dar yazmak gerekiyor.
2. Bir soruyu düzelten prompt başka soruyu bozabilir → her değişiklikte **aynı soru seti**.
3. En iyi kural bile kahve sorusunu çözmedi. Sıradaki çözüm prompt değil: daha iyi model ya da gerçek retrieval (Hafta 4).

> Kod ürünün **var** olduğunu bilir, **uygun** olduğunu bilmez. Onu eval ölçer.

### `@Service` ve `@Bean`: Spring'e nesne vermenin iki yolu
**Benzetme:** Spring = depo. `@Service` = "bu tarifle ürünü **sen üret**, sakla". `@Bean` = "ürünü **ben hazırladım**, sen sakla".

| | `@Service` / `@Component` | `@Bean` |
|---|---|---|
| Nereye yazılır? | Kendi **sınıfımın** üstüne | `@Configuration` sınıfındaki bir **metodun** üstüne |
| Nesneyi kim oluşturur? | Spring, constructor'ı çağırarak | Ben, metodun içinde |
| Ne zaman? | Sınıfı ben yazdım | Sınıf kütüphanenin ya da özel ayar gerekiyor |
| Projemde | `AskService`, `ProductService` | `chatMemoryProvider()` |

`MessageWindowChatMemory` LangChain4j'nin sınıfı. Dosyasını açıp üstüne `@Service` yazamam, ayrıca "10 mesaj" ayarını da vermem lazım. O yüzden `@Bean`.

> Sınıf benimse `@Service`, kütüphaneninse `@Bean`. Sonuç aynı: ikisi de Spring'in sakladığı bir bean.

### Sohbet hafızası: parçalar nasıl buluşuyor?
**Açılışta (bir kez):** LangChain4j `@AiService`'in proxy'sini üretirken Spring'e sorar: "`ChatMemoryProvider` tipinde bean var mı?" Varsa takar. **Tipe göre** bulur, metodun adına göre değil.

**Her istekte:**
1. Controller `X-Session-Id` header'ını okur → `"ege-1"`
2. Proxy, `@MemoryId` parametresini alır → "hangi defter?"
3. Provider o kimliğin defterini verir (yoksa yeni açar)
4. Proxy eski mesajları + yeni soruyu modele gönderir, cevabı deftere yazar

| Parça | Görevi |
|---|---|
| `ChatMemoryProvider` | Defter dolabı: her kimliğe ayrı defter, son 10 mesaj |
| `@MemoryId` | Defterin üstündeki isim |

> Hatırlayan model değil, bizim uygulama. Model her seferinde defteri baştan okur.
