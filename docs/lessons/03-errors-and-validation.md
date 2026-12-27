# Ders 03 — Hatalar ve doğrulama: exception'dan HTTP cevabına
**Ne zaman okunur:** Hafta 3, Oturum 1 · **Süre:** ~30 dk

## Neden bu ders?
Hafta 2'de iki şey gördün:
- `GET /products/P999` → 404 geldi ama gövdede **"Product not found: P999" mesajı yoktu**.
- `POST /chat` boş mesajla da çalışıyor: model boş bir prompt alıyor, sen de boşuna token ödüyorsun.

Bu derste Spring'in bir exception'ı nasıl HTTP cevabına çevirdiğini ve hatalı isteği **kapıda** nasıl durduracağını göreceksin.
Exceptions iki sınavdır eksik kalıyor. Bu hafta onları **uygulayarak** oturtacağız.

---

## 1. Önce tekrar: exception hiyerarşisi (2 dakika)
```
Throwable
├── Error                    ← JVM sorunları (OutOfMemoryError). Yakalanmaz.
└── Exception                ← CHECKED: derleyici "catch et ya da throws yaz" diye zorlar
    ├── IOException
    └── RuntimeException     ← UNCHECKED: derleyici zorlamaz
        ├── IllegalArgumentException
        ├── NullPointerException
        └── ProductNotFoundException   ← bizim exception'ımız
```
**Kural:** Kendi exception'larımızı `RuntimeException`'dan türetiyoruz. Neden? Çağıran her katmanı `throws` yazmaya
zorlamamak için. `IOException` gibi checked olanları yakalayıp kendi unchecked exception'ımıza **cause ile** sarıyoruz
(Hafta 1, `CatalogLoadException`). Bu hafta `CatalogInitializer`'da aynısını tekrar yapacaksın.

---

## 2. Spring bir exception'ı nasıl HTTP cevabına çevirir?
Controller'dan bir exception fırladığında Spring onu yutmaz, bir **zincire** sorar: "Bunu kim cevaplar?"
```
Controller → ProductNotFoundException fırladı
   ↓
DispatcherServlet: "Bu exception için bir handler var mı?"
   1. @ControllerAdvice içinde @ExceptionHandler(ProductNotFoundException.class) var mı?  ← en güçlüsü
   2. Exception sınıfının üstünde @ResponseStatus var mı?                                 ← Hafta 2'de bunu kullandık
   3. Hiçbiri yoksa → 500
```
Hafta 2'de 2. yolu kullandık: `@ResponseStatus(NOT_FOUND)`. Kolay ama **gövdeyi kontrol edemiyorsun**. Bu yüzden mesaj yoktu.

### `@RestControllerAdvice`: tüm controller'lar için tek hata merkezi
```java
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    ProblemDetail handleNotFound(ProductNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Product not found");
        return problem;
    }
}
```
- **"Advice"** = Spring'in her controller'a uyguladığı ortak davranış. Controller'larda tek bir `try/catch` yazmıyorsun.
- Bu sınıf da bir bean. `@RestControllerAdvice` annotation'ını Spring component scan ile buluyor (Ders 01).
- **Hangi handler seçilir?** Exception tipine **en yakın** olan. `ProductNotFoundException` için kendi handler'ı,
  geri kalan her şey için `@ExceptionHandler(Exception.class)`.

### `ProblemDetail`: hata gövdesinin standardı (RFC 9457)
Herkes kendi hata formatını uydurmasın diye bir standart var. Spring bunu hazır veriyor:
```json
{
  "type": "about:blank",
  "title": "Product not found",
  "status": 404,
  "detail": "Product not found: P999",
  "instance": "/products/P999"
}
```
Content type: `application/problem+json`. RestAssured testlerinde `$.title`, `$.detail` diye assert edeceğin alanlar bunlar.
Kendi alanını da ekleyebilirsin: `problem.setProperty("errors", Map.of(...))`.

### Neden `ResponseEntityExceptionHandler`'dan türetiyoruz?
Spring'in **kendi** hataları da var: bozuk JSON, yanlış HTTP metodu, olmayan URL.
Bu sınıf onları zaten doğru cevaplıyor (400, 405, 404). Türetmezsen ve `@ExceptionHandler(Exception.class)` yazarsan,
bozuk JSON gönderen istemci **500** alır. Yani sunucu hatası gibi görünür, oysa hata istemcide.

### ⚠️ 500'de iç bilgiyi sızdırma
```java
@ExceptionHandler(Exception.class)
ProblemDetail handleUnexpected(Exception ex) {
    log.error("Unexpected error", ex);                       // detay LOG'a gider
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error"); // istemciye genel mesaj
    problem.setTitle("Internal error");
    return problem;
}
```
`ex.getMessage()` içinde SQL sorgusu, dosya yolu, hatta şifre olabilir. İstemciye **asla** gönderme.
Bu bir güvenlik kuralı. Hazır test bunu `secret123` ile kontrol ediyor.

---

## 3. Bean Validation: hatalı isteği kapıda durdur
**Fikir:** Kurallar alanın üstüne yazılır, kontrolü Spring yapar.
```java
public record ChatRequest(
        @NotBlank(message = "message must not be blank")
        @Size(max = 1000, message = "message must be at most 1000 characters")
        String message) {
}
```
```java
@PostMapping("/chat")
public ChatResponse chat(@Valid @RequestBody ChatRequest request) { ... }
```
- **`@Valid` olmadan hiçbir şey olmaz.** Annotation sadece etiket (Ders 02). `@Valid` Spring'e "bu etiketleri oku ve kontrol et" der.
- Kural bozulursa controller metodu **hiç çalışmaz**. Spring `MethodArgumentNotValidException` fırlatır.
  `ResponseEntityExceptionHandler`'daki `handleMethodArgumentNotValid` metodunu override ederek gövdeyi sen belirlersin.
- `@NotBlank` = null değil, boş değil, sadece boşluk değil. (`@NotNull` boşluğa izin verir, `@NotEmpty` `"   "`'e izin verir.)
- **Neden `message = "..."` yazıyoruz?** Varsayılan mesaj JVM'in diline göre değişir. Senin bilgisayarında Türkçe
  "boş olamaz" çıkabilir, CI'da İngilizce. Test kırılır. Mesajı sabitlemek testi deterministik yapar.

### Neden LLM endpoint'inde validation daha da önemli?
| Kural | Neyi önler |
|---|---|
| `@NotBlank` | Boş prompt'a token ödemek |
| `@Size(max = 1000)` | Çok uzun girdiyle maliyet saldırısı, context window taşması |

Validation, eval'den önceki **ilk kalite kapısı**: çöp girdi modele hiç ulaşmaz.

---

## 4. Aynı fikir: konfigürasyonda fail fast (T3.2)
`@Validated` bir `@ConfigurationProperties` record'una da takılabilir:
```java
@ConfigurationProperties("pka")
@Validated
public record PkaProperties(@NotNull @Valid Catalog catalog) {
    public record Catalog(@NotBlank String location) { }
}
```
`application.yml`'da `location` unutulursa uygulama **açılmaz** ve hangi ayarın eksik olduğunu söyler.
Alternatifi: uygulama açılır, ilk istek gelince `NullPointerException`. Hangisi daha iyi? **Erken ve yüksek sesle kırılmak.**

---

## 5. Özet
| Ne | Nasıl |
|---|---|
| Kendi exception'ın | `RuntimeException`'dan türet, checked olanları cause ile sar |
| Exception → HTTP | `@RestControllerAdvice` + `@ExceptionHandler`, gövde `ProblemDetail` |
| Spring'in kendi hataları | `ResponseEntityExceptionHandler`'dan türet |
| 500 | Genel mesaj istemciye, detay log'a |
| Girdi kontrolü | Record alanlarına `@NotBlank`/`@Size` + controller'da `@Valid` |
| Konfigürasyon | `@Validated` → hatalı ayarla uygulama açılmaz |

> Hatayı kapıda yakala, merkezde cevapla, detayı log'a yaz, istemciye standart bir gövde ver.

## Kontrol soruları
1. `@ResponseStatus` ile `@ExceptionHandler` arasındaki fark ne? Hafta 2'de neden 404 gövdesinde mesaj yoktu?
2. `@ExceptionHandler(Exception.class)` yazıp `ResponseEntityExceptionHandler`'dan türetmezsen bozuk JSON gönderen istemci ne alır? Neden yanlış?
3. 500 cevabında neden `ex.getMessage()` göndermiyoruz?
4. `ChatRequest`'e `@NotBlank` yazdın ama `@Valid` yazmayı unuttun. Ne olur? Neden? (İpucu: Ders 02, annotation)
5. Kendi exception'larımızı neden checked değil de unchecked yapıyoruz?
6. Yanlış bir ayarla uygulamanın **açılmaması** neden açılıp sonra hata vermesinden daha iyi?
