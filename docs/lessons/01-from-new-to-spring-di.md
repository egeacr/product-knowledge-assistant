# Ders 01 — `new`'den Spring'e: Dependency Injection neden var?
**Ne zaman okunur:** Hafta 1, Cumartesi akşamı (T1.5'ten önce) · **Süre:** ~45 dk

## Kısa cevap
Bir uygulama, birbirine ihtiyaç duyan nesnelerden oluşur: `CatalogInitializer` bir `CsvProductLoader`'a ve bir
`ProductRepository`'ye ihtiyaç duyar, `ProductService` bir `ProductRepository`'ye. Bu nesneleri **kim oluşturacak
ve birbirine kim bağlayacak?**

- Spring olmadan: sen, `new` ile, elle.
- Spring ile: Spring. Sen sadece "bu sınıf bir bileşen" ve "bana şu lazım" dersin.

Bu derste önce elle bağlamanın nasıl göründüğünü, sonra uygulama büyüdükçe neden çıkmaza girdiğini, en sonda da
Spring'in perde arkasında tam olarak ne yaptığını göreceğiz. **Projede `new` ile uğraşmamamızın sebebi bu.**

---

## 1. Spring olmasaydı: elle bağlama
Bizim projeyi Spring'siz yazsaydık `main` metodu şöyle olurdu:

```java
public static void main(String[] args) {
    // 1. Bağımlılığı olmayanlar önce
    ProductRepository repository = new InMemoryProductRepository();
    CsvProductLoader loader = new CsvProductLoader();

    // 2. Onlara ihtiyaç duyanlar sonra
    ProductService productService = new ProductService(repository);
    CatalogInitializer initializer = new CatalogInitializer(loader, repository);

    // 3. Başlangıç işi
    initializer.run(null);

    // 4. Web sunucusu, JSON dönüşümü, controller'lar... hepsini de burada elle kurman gerekirdi
}
```
Bu kodun adı **composition root**: tüm nesnelerin oluşturulup birbirine bağlandığı tek yer.
4 sınıf için gayet okunaklı. Peki 200 sınıf olunca?

## 2. Uygulama büyüyünce elle bağlama neden çıkmaza girer?
Ekibinin projesinde muhtemelen yüzlerce sınıf var. Elle bağlamada şunlar oluyor:

| Problem | Örnek |
|---|---|
| **Sıra derdi** | `ProductService`'i oluşturmadan önce `repository` hazır olmalı. 200 sınıfın doğru sırasını elle takip etmek zorundasın. |
| **Paylaşım derdi** | Tüm uygulamada **tek bir** `repository` olmalı (yoksa her servis farklı veri görür). Bu tek nesneyi her yere elle taşıman gerekir. |
| **Değiştirme derdi** | Hafta 4'te `InMemoryProductRepository` yerine `PostgresProductRepository` gelecek. Elle bağlamada `new InMemory...` yazan her yeri bulup değiştirmen gerekir. |
| **Konfigürasyon derdi** | DB URL'si, LLM model adı, timeout... Her nesneye config'i elle geçirmen gerekir. Dev/prod ortamları için ayrı ayrı. |
| **Ortak davranış derdi** | "Her servis metodunda transaction aç", "her LLM çağrısını logla". Elle yaparsan her sınıfı bir sarmalayıcıyla sarman gerekir. |
| **Yaşam döngüsü derdi** | "Uygulama açılınca kataloğu yükle", "kapanırken bağlantıları kapat". Bunları da elle çağırman gerekir. |

Bunların hiçbiri iş mantığı değil, hepsi "tesisat". **Spring bu tesisatı senin yerine yapan bir framework.**

## 3. Aynı uygulama Spring ile
```java
@Repository
public class InMemoryProductRepository implements ProductRepository { ... }

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {   // "Bana bir ProductRepository lazım"
        this.repository = repository;
    }
}

@Component
public class CatalogInitializer implements ApplicationRunner {
    private final CsvProductLoader loader;
    private final ProductRepository repository;

    public CatalogInitializer(CsvProductLoader loader, ProductRepository repository) { ... }

    @Override
    public void run(ApplicationArguments args) { ... }    // Spring açılışta bunu kendisi çağırır
}
```
Fark ettin mi? **Hiçbir yerde `new` yok, `main` metodunda da tek satır var.** Sınıflar sadece neye ihtiyaç duyduklarını
constructor'da söylüyor. Kimin, ne zaman, hangi sırayla oluşturulacağına Spring karar veriyor.

## 4. Perde arkasında Spring ne yapıyor?
`SpringApplication.run(PkaApplication.class, args)` çağrıldığında sırayla şunlar oluyor:

```
1. TARAMA        dev.pka paketini ve alt paketlerini tara.
                 @Component, @Service, @Repository, @Controller ile işaretli sınıfları bul.

2. KAYIT         Her biri için bir "bean tanımı" oluştur: hangi sınıf, constructor'ı ne istiyor?

3. GRAF          Bağımlılık grafiğini çıkar:
                 CatalogInitializer → CsvProductLoader, ProductRepository
                 ProductService     → ProductRepository
                 ProductRepository  → (InMemoryProductRepository, bağımlılığı yok)

4. OLUŞTURMA     Grafiği doğru sırayla gez. Her sınıfın constructor'ını REFLECTION ile çağır
                 ve parametrelerine daha önce oluşturduğu bean'leri ver.
                 (Senin 1. bölümde elle yaptığın işin aynısı, ama otomatik.)

5. SAKLAMA       Her bean'den varsayılan olarak TEK bir tane oluştur (singleton) ve sakla.
                 ProductService ve CatalogInitializer AYNI repository nesnesini alır.

6. SARMALAMA     Gerekirse bean'i bir PROXY ile sarmala (@Transactional, @Async, güvenlik...).
                 Bunu Ders 02'de göreceksin.

7. BAŞLATMA      Gömülü Tomcat'i başlat. ApplicationRunner'ları çağır → CatalogInitializer.run()
```
Bu nesnelerin tutulduğu yapının adı **ApplicationContext** (ya da "IoC container").
"IoC" (Inversion of Control) şu demek: nesneleri oluşturma kontrolü **senden framework'e geçti**.

> 💡 **Kendin gör:** `ProductService` constructor'ına bir breakpoint koy ve uygulamayı debug modda başlat.
> Call stack'te kendi kodun yok, `org.springframework...` sınıfları var. Constructor'ını Spring çağırıyor.

## 5. Bizim projede hangi sınıf neyle işaretleniyor?
| Sınıf | Annotation | Neden |
|---|---|---|
| `InMemoryProductRepository` | `@Repository` | Veri erişim katmanı. Bonus: Spring veri erişim hatalarını kendi exception tiplerine çevirebilir. |
| `ProductService` | `@Service` | İş mantığı katmanı. Teknik olarak `@Component` ile aynı, ama niyeti anlatıyor. |
| `CsvProductLoader` | `@Component` | Genel amaçlı bir bileşen. |
| `CatalogInitializer` | `@Component` | `ApplicationRunner` olduğu için Spring açılışta `run()`'ı çağırır. |
| `ProductController` (Hafta 2) | `@RestController` | HTTP isteklerini karşılar. |

`@Repository`, `@Service` ve `@Controller` aslında `@Component`'in "özel isimli" halleri.
Hepsi Spring'e aynı şeyi söylüyor: "Bunu sen oluştur ve yönet."

## 6. Neden constructor injection?
Spring bağımlılıkları üç yolla verebilir. **Sadece constructor injection kullanıyoruz:**

```java
// ✅ Constructor injection: tercih ettiğimiz yol
@Service
public class ProductService {
    private final ProductRepository repository;              // final → sonradan değişemez
    public ProductService(ProductRepository repository) { this.repository = repository; }
}

// ❌ Field injection: eski kodlarda görürsün, yeni kodda kullanma
@Service
public class ProductService {
    @Autowired private ProductRepository repository;          // final olamaz, test etmek zor
}
```
Constructor injection'ın faydaları:
1. **Alanlar `final` olur.** Nesne oluştuktan sonra bağımlılıkları değişemez. Hafta 1'deki immutability fikri.
2. **Bağımlılıklar açıkça görünür.** Constructor'a 7 parametre geliyorsa bu sınıf çok fazla iş yapıyor demektir. Tasarım kokusu.
3. **Spring olmadan test edilebilir.** `ProductServiceTest`'e bak: Spring yok, nesneyi **`new` ile kendimiz** oluşturuyoruz.
   ```java
   service = new ProductService(new InMemoryProductRepository());
   ```
   Yani `new`'i tamamen unutmuyoruz: **uygulama kodunda Spring yapar, unit test'te sen yaparsın.**
   Testte istediğin implementasyonu (sahte, in-memory) verebilmen constructor injection sayesinde.
4. Tek constructor varsa `@Autowired` yazmana bile gerek yok. Spring o constructor'ı kullanır.

## 7. Interface'e bağımlı olmanın karşılığı
`ProductService`, `InMemoryProductRepository`'yi değil `ProductRepository` interface'ini istiyor.
Hafta 4'te `PostgresProductRepository` yazıp `InMemory`'nin `@Repository`'sini kaldırdığında **`ProductService`'te tek
satır değişmeyecek.** Spring yeni implementasyonu bulup enjekte edecek.

Aynı interface'in iki implementasyonu aynı anda bean olursa Spring hangisini vereceğini bilemez
(`NoUniqueBeanDefinitionException`). Çözüm: birini `@Primary` ile işaretlemek ya da `@Qualifier` ile isim vermek.

## 8. Sık görülen hatalar ve anlamları
| Hata | Anlamı | Çözüm |
|---|---|---|
| `NoSuchBeanDefinitionException` / "required a bean of type ... that could not be found" | İstenen tipte bean yok | Sınıfa annotation eklemeyi unuttun ya da sınıf `dev.pka` paketinin dışında |
| `NoUniqueBeanDefinitionException` | Aynı tipte birden fazla bean var | `@Primary` ya da `@Qualifier` |
| "The dependencies of some of the beans form a cycle" | A, B'yi istiyor, B de A'yı | Tasarım hatası: sorumlulukları ayır |
| İki istek birbirinin verisini bozuyor | Singleton bean'de mutable alan var | Service'lerde istek verisini alanda tutma. Gerekiyorsa thread-safe yapı kullan |

## 9. Özet: elle bağlama ve Spring
| | Elle (`new`) | Spring |
|---|---|---|
| Nesneleri kim oluşturur? | Sen | Spring (reflection ile) |
| Oluşturma sırası | Sen takip edersin | Bağımlılık grafiğinden otomatik |
| Tek örnek (singleton) | Sen taşırsın | Varsayılan davranış |
| Implementasyon değiştirme | Her `new`'i bul, değiştir | Bean'i değiştir, kullananlar etkilenmez |
| Ortak davranış (transaction, log) | Elle sarmala | Proxy ile otomatik (Ders 02) |
| Unit test | – | Yine `new` ile, Spring'siz |

## Kontrol soruları
1. "Inversion of Control" ne demek? Kontrolün kimden kime geçtiğini anlat.
2. Spring bir sınıfın constructor'ının hangi parametreleri istediğini nasıl öğreniyor? (İpucu: Ders 02, reflection)
3. Neden field injection değil constructor injection kullanıyoruz? 3 sebep say.
4. `ProductServiceTest`'te neden Spring kullanmadık? Bu bir eksiklik mi, avantaj mı?
5. Spring bean'leri neden varsayılan olarak singleton? Bunun bir service sınıfı yazarken sana getirdiği sorumluluk ne?
