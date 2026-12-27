# Hafta 3 Brief — Spring + LangChain4j derinleşme: "çalışıyor"dan "production'a yakın"a
**Tarih:** 21–27 Aralık 2026 · **Süre:** hafta içi ~5 saat + haftasonu 8 saat

## Bu haftanın sonunda
- Hatalı istekler kapıda duruyor, her hata standart bir JSON gövdesiyle dönüyor (`ProblemDetail`).
  **Exceptions bu hafta uygulamayla oturuyor.**
- Ayarlar tipli bir record'da, yanlış ayarla uygulama hiç açılmıyor.
- Repository aynı anda gelen isteklerde bozulmuyor (thread-safety).
- `/recommend` düz metin değil, **record** dönüyor. Uydurulan ürünler kodla eleniyor.
- `/chat` konuşmayı hatırlıyor, ama `/ask` hatırlamıyor (bilerek).
- LLM kullanan kodu **gerçek modeli çağırmadan** test edebiliyorsun.

## Çalışma yöntemi (değişmedi)
1. **Kısa teori** (mentor notu + ders notu). 2. **İskelet hazır**, kurallar javadoc'ta `TODO (T3.x)` olarak yazılı.
3. **Hazır testler kırmızı**, sen yazarsın, yeşile döner. 4. Takılırsan: "T3.1 ipucu 1".

**Başlangıç durumu:** `./mvnw -pl app test` → 46 test, **20'si kırmızı**. Hepsi bu haftanın görevleri.
Eski 21 test yeşil. Her ticket bittiğinde kırmızı sayısı düşecek.

## Haftanın akışı
| Oturum | Süre | Konu | Çıktı |
|---|---|---|---|
| 0 | 50 dk | Hafta 2 kapanışı | ADR-0001 + retro |
| 1 | 1,5 sa | Exceptions, `@RestControllerAdvice`, `ProblemDetail`, Bean Validation | T3.1 |
| 2 | 1 sa | `@ConfigurationProperties`, `@Validated`, `ResourceLoader`, profiller | T3.2 |
| 3 | 1 sa | Singleton + thread-safety, `synchronized` vs `ConcurrentHashMap` | T3.3 |
| Sınav | 30 dk | "Hafta 3 sınavı" | 5 soru + 2 tekrar (Optional, exceptions) |
| Cmt | 4 sa | Structured output + LLM çıktısını doğrulamak | T3.4 |
| Pzr | 4 sa | ChatMemory + LLM testleri + ADR-0002 + iş köprüsü | T3.5 – T3.7 + retro |

---

## Oturum 0 — Hafta 2 kapanışı (50 dk)
1. **W2-17 ADR-0001** (30 dk): "Should `Product` be a record or a class?" Şablon: `docs/adr/0000-template.md`.
2. **W2-18 Retro** (20 dk): LEARNING_LOG'a 3 satır (iyi giden / zorlanan / değişecek), `ROADMAP.md` ilerleme tablosu, push.

---

## Oturum 1 — Hatalar ve doğrulama (1,5 sa) · T3.1 [Must]

### Oku (30 dk)
| Kaynak | Süre | Neye odaklan |
|---|---|---|
| ⭐ [docs/lessons/03-errors-and-validation.md](../lessons/03-errors-and-validation.md) | 20 dk | Tamamı. Exception zinciri, `ProblemDetail`, `@Valid` |
| [Spring: Error Responses](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html) | 10 dk | `ProblemDetail` ve `ResponseEntityExceptionHandler` bölümleri |

### Mentor notu
- **Bir hata, üç adres:** Kapıda yakala (`@Valid`), merkezde cevapla (`@RestControllerAdvice`), detayı log'a yaz.
- RestAssured'da `.body("title", equalTo(...))` diye assert ettiğin hata gövdelerini bu hafta **sen üretiyorsun**.
  Bir API'nin hata sözleşmesi de en az başarılı cevabı kadar önemli. QA olarak bunu hep test ettin, şimdi tasarlıyorsun.

### Yaz: T3.1 — adım adım
**Testler:** `web/ApiErrorHandlingTest` (2), `assistant/ChatControllerTest` (3)

1. **`ChatRequest`'e kurallar** (validation):
   ```java
   public record ChatRequest(
           // TODO: sen yaz: boş olamaz → mesaj "message must not be blank"
           // TODO: sen yaz: en fazla 1000 karakter → mesaj "message must be at most 1000 characters"
           String message) { }
   ```
2. `ChatController` ve `AskController`'da `@RequestBody`'nin önüne **`@Valid`** ekle.
3. **`web/ApiExceptionHandler`**: sınıf hazır, içi boş. Javadoc'taki 3 handler'ı yaz:
   ```java
   @ExceptionHandler(ProductNotFoundException.class)
   ProblemDetail handleNotFound(ProductNotFoundException ex) {
       // TODO: sen yaz: 404, title "Product not found", detail = ex.getMessage()
   }

   @Override
   protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
           HttpHeaders headers, HttpStatusCode status, WebRequest request) {
       // TODO: sen yaz: field → message map'i (ex.getBindingResult().getFieldErrors())
       // TODO: sen yaz: 400, title "Validation failed", property "errors" = map
       // return ResponseEntity.badRequest().body(problem);
   }

   @ExceptionHandler(Exception.class)
   ProblemDetail handleUnexpected(Exception ex) {
       // TODO: sen yaz: log.error(...), 500, title "Internal error", detail "Unexpected error"
   }
   ```
   İpucu: `ProblemDetail.forStatusAndDetail(HttpStatus.X, "...")` + `setTitle(...)` + `setProperty(...)`.
   Map için stream: `getFieldErrors()` → `Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage)`.
4. `ProductNotFoundException`'daki `@ResponseStatus`'u **sil**. Artık işi handler yapıyor. `ProductControllerTest` yeşil kalmalı.

**Kabul kriterleri**
- [ ] 5 yeni test yeşil, eski testler yeşil
- [ ] `curl -i localhost:8080/products/P999` → gövdede `"detail":"Product not found: P999"`
- [ ] `curl -i -X POST localhost:8080/chat -H "Content-Type: application/json" -d '{"message":""}'` → 400, `errors.message`
- [ ] Konsolda Ollama'ya istek **gitmedi** (log-requests açık, boş mesajda log yok)

### Kontrol soruları
1. Hafta 2'de 404 gövdesinde mesaj neden yoktu? Şimdi neden var?
2. `@Valid`'i unutsaydın ne olurdu? Neden?
3. Hazır test 500 cevabında `secret123` kelimesini neden arıyor?

---

## Oturum 2 — Tipli konfigürasyon (1 sa) · T3.2 [Must]

### Oku (15 dk)
- [Spring Boot: Type-safe Configuration Properties](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.typesafe-configuration-properties): "JavaBean binding" kısmını atla, **constructor binding** ve **validation** kısımları.
- Ders 03, bölüm 4.

### Mentor notu
- `application.yml` → record: Spring `pka.catalog.location` anahtarını okuyup `new PkaProperties(new Catalog("..."))` çağırıyor.
  Constructor injection'ın konfigürasyon versiyonu.
- **Fail fast:** Yanlış ayar → uygulama açılmaz. CI'da kırmızı build, production'da yarım çalışan uygulama değil.
- `ResourceLoader`: `classpath:...`, `file:...`, `https:...` adreslerini aynı arayüzle açar. Hafta 4'te dokümanları diskten okurken yine kullanacağız.

### Yaz: T3.2 — adım adım
**Testler:** `config/PkaPropertiesTest` (3), `catalog/CatalogInitializerTest` (2)

1. **`config/PkaProperties`**: Record hazır ve bağlanıyor. Javadoc'taki validation annotation'larını ekle (`@Validated`, `@NotNull @Valid`, `@NotBlank`).
2. **`catalog/CatalogInitializer`**: Constructor'a `PkaProperties` ve `ResourceLoader` ekledim. `run` metodunu değiştir:
   ```java
   String location = /* TODO: sen yaz: properties'ten */;
   Resource resource = resourceLoader.getResource(location);
   // TODO: sen yaz: resource.exists() false → CatalogLoadException (mesajda location olsun)
   try (InputStream input = resource.getInputStream()) {
       // TODO: sen yaz: yükle, repository'ye kaydet
   } catch (IOException e) {
       // TODO: sen yaz: CatalogLoadException ile sar, cause'u (e) kaybetme
   }
   ```
   Sonra `CATALOG_PATH` sabitini sil. **Hafta 1 sınavının 5. sorusunu burada kodla cevaplıyorsun.**
3. *(Should)* **Profil:** `application-dev.yml` oluştur ve `log-requests` / `log-responses: true` ayarlarını oraya taşı.
   Ana `application.yml`'da ikisini `false` yap. IntelliJ'de Run Configuration → Active profiles: `dev`.
   **Neden?** Production'da her prompt'u ve cevabı log'a yazmak hem maliyet hem gizlilik sorunu.

**Kabul kriterleri**
- [ ] 5 yeni test yeşil
- [ ] `application.yml`'da `location`'ı geçici olarak sil → uygulama **açılmıyor**, hata mesajı hangi ayarın eksik olduğunu söylüyor. Sonra geri al.

### Kontrol soruları
1. `@Value("${pka.catalog.location}")` de yazabilirdik. Record ile bağlamanın 2 avantajı ne?
2. `getInputStream()` neden try/catch istiyor? Bu exception checked mı unchecked mı?

---

## Oturum 3 — Singleton ve thread-safety (1 sa) · T3.3 [Must]

### Oku (15 dk)
- [Oracle: Synchronization](https://docs.oracle.com/javase/tutorial/essential/concurrency/sync.html): "Thread Interference", "Synchronized Methods" sayfaları.
- `docs/java-core-map.md` → Bölüm 10, son satır (thread-safety).

### Mentor notu
- Spring bean'leri **singleton**: `InMemoryProductRepository`'den **tek** nesne var ve her HTTP isteği kendi thread'inde onu kullanıyor.
  Hafta 1 sınavında "service'te neden mutable alan tutmayız?" diye sormuştum. Bu görev o sorunun canlı hali.
- `LinkedHashMap` aynı anda iki thread yazınca **kayıp kayıt** verir, biri okurken diğeri yazınca `ConcurrentModificationException` atar.
  Hazır test bunu 50 virtual thread ile gösteriyor. **Önce testi çalıştır ve kırmızıyı kendi gözünle gör.**
- **Mimar sorusu:** İlk akla gelen `ConcurrentHashMap`. Ama repository'nin sözleşmesi "ekleme sırasını koru" diyor
  ve `ConcurrentHashMap` sıra tutmuyor. Seçenekler: `synchronized` metotlar, `ReadWriteLock`, `Collections.synchronizedMap`.
  Her birinin trade-off'u ne? Hangisini seçtiğini ve **neden** seçtiğini sınıfın javadoc'una 2 cümleyle yaz.

### Yaz: T3.3
**Test:** `product/InMemoryProductRepositoryConcurrencyTest` (7)
- [ ] 7 test yeşil, `findAll` hâlâ ekleme sırasında
- [ ] Seçimin ve gerekçesi javadoc'ta

### Kontrol soruları
1. Test neden `@RepeatedTest(3)` kullanıyor? Concurrency bug'ları neden her seferinde görünmez?
2. `List.copyOf(...)` döndürmek, çağıranı nasıl koruyor?

---

## Sınav — "Hafta 3 sınavı"
1. Spring bir exception'ı nasıl HTTP cevabına çevirir? `@ResponseStatus` ile `@RestControllerAdvice` farkı ne?
2. `@Valid` olmadan `@NotBlank` neden çalışmaz?
3. Spring bean'leri neden singleton? Bunun repository'ye getirdiği risk neydi, nasıl çözdün?
4. LLM stateless ise sohbet hafızası nasıl çalışıyor? Maliyete etkisi ne?
5. LLM'in döndürdüğü bir fiyata neden güvenmiyoruz? Hangi katmanda düzelttin?
6. *(Hafta 2 tekrarı)* `Optional` ne için var? Nerede kullanılmaz?
7. *(Hafta 1 tekrarı)* Checked ve unchecked farkı ne? T3.2'de `IOException`'ı nasıl ele aldın?

---

## Haftasonu

### Cumartesi (4 sa) — T3.4 [Must] Structured output: `/recommend`
**Oku (35 dk):** ⭐ [docs/lessons/04-structured-output-and-memory.md](../lessons/04-structured-output-and-memory.md) bölüm 1–2 ·
[LangChain4j: Structured Outputs](https://docs.langchain4j.dev/tutorials/structured-outputs)

**Test:** `assistant/AskServiceTest` (5). Model **mock'lanmış**. Senin kodunu test ediyor, modeli değil.

1. **Prompt:** `ProductAdvisor.recommend`'in `@SystemMessage`'ındaki `TODO`'yu kendi kurallarınla değiştir
   (sadece katalog, en fazla 3, katalogdaki productId'yi aynen kullan, kısa gerekçe). Record'lar hazır: `Recommendation`, `Recommendations`.
2. **`AskService.recommend`**: Javadoc'taki 5 kural. Önce katalog metnini üreten kodu `ask`'tan bir private metoda çıkar,
   iki metot da kullansın (DRY).
   ```java
   public List<Recommendation> recommend(String question) {
       Recommendations answer = productAdvisor.recommend(catalogText(), question);
       // TODO: sen yaz: null / null items → List.of()
       // TODO: sen yaz: her item için katalogda productId'yi ara (productService.findAll() ya da bir Map)
       //   yoksa at, varsa katalogdaki isim + fiyat + modelin reason'ı ile yeni bir Recommendation
       // TODO: sen yaz: en fazla 3
   }
   ```
   İpucu: Önce `Map<String, Product> byId` kur (`Collectors.toMap(Product::getId, p -> p)`), sonra stream: `filter` → `map` → `limit`.
3. **`AskController`**: `POST /recommend` → `List<Recommendation>`. Gövde `ChatRequest` (validation dahil).
4. **Dene ve karşılaştır:**
   ```bash
   curl -s -X POST localhost:8080/recommend -H "Content-Type: application/json" -d '{"message":"Kamp için ne önerirsin?"}'
   ```
   "Drone satıyor musunuz?" sorusunu da dene. JSON düzgün mü? Öneriler **alakalı** mı? (Ben denediğimde Espresso Machine önerdi.)
   Gözlemini LEARNING_LOG'a yaz: **format hatası** ile **içerik hatası** farkı.

**Kabul kriterleri**
- [ ] 5 test yeşil
- [ ] `/recommend` geçerli JSON dönüyor, katalogda olmayan bir ürün asla dönmüyor
- [ ] Fiyatlar katalogdakiyle birebir aynı

### Pazar (4 sa)

**T3.5 [Must] ChatMemory (1,5 sa)**
Ders 04 bölüm 3. [LangChain4j: Chat Memory](https://docs.langchain4j.dev/tutorials/chat-memory).
**Test:** `assistant/ChatMemoryTest` (3). Tüm uygulama başlar, Ollama yerine sahte bir model kullanılır.
1. `assistant/AssistantConfig` (`@Configuration`): `ChatMemoryProvider` `@Bean`'i. Her id için son 10 mesaj.
2. `ShopAssistant.chat` → `chat(@MemoryId String sessionId, @UserMessage String message)`.
3. `ChatController`: `@RequestHeader(name = "X-Session-Id", defaultValue = "default") String sessionId` → asistana ver.
4. Testleri çalıştır. **`askHasNoMemory` kırmızı olacak.** Neden? Ders 04, "Tuzak" bölümü. Düzelt.
5. Dene: aynı `X-Session-Id` ile "Kamp çadırı arıyorum" → "Fiyatı ne?". Sonra başka bir id ile "Fiyatı ne?".
- [ ] 3 test yeşil · [ ] curl ile hafıza ve oturum ayrımı görüldü

**T3.6 [Must] LLM testleri + ADR-0002 (1,5 sa) — senin alanın**
1. `ChatMemoryTest.RecordingChatModel`'i incele. Sonra **kendin** yaz: `assistant/AskEndpointTest` (`@SpringBootTest` + aynı sahte model):
   `POST /ask` → modele giden mesajda katalog satırları **ve** soru var mı?
2. **ADR-0002 (İngilizce):** "How do we test LLM-backed code?" Seçenekler: gerçek modelle test / mock'la test / ikisi + eval.
   Ders 04 bölüm 4'teki tablo senin gerekçen. İşteki DeepEval katmanını da bağla: hangi soruyu unit test, hangisini eval cevaplar?

**T3.7 [Should] İş köprüsü (45 dk)**
Ekipteki asistan kodunda bir isteğin controller'dan LLM'e kadar yolunu çıkar ve diyagramını çiz.
Her kutunun yanına bu projede karşılığını yaz (`ChatController`, `@AiService`, prompt, `ChatMemory`...). Kod paylaşma, sadece yapı.

**T3.8 [Could] Streaming:** Cevap kelime kelime aksın (`TokenStream` + `SseEmitter`). Brief'te iskelet yok. İstersen "T3.8 başlayalım" de, birlikte kurarız.

**Retro:** LEARNING_LOG, `ROADMAP.md` ilerleme tablosu, push, "Hafta 3 review".

---

## İş köprüsü
- Ekip kodunda `@ControllerAdvice` / `ProblemDetail` var mı? Hata gövdeleri standart mı?
- LLM çağrılarının etrafında doğrulama var mı (model çıktısı kontrol ediliyor mu)?
- Unit testlerde model nasıl mock'lanıyor? Eval katmanı hangi soruları cevaplıyor?

## Bitti tanımı
- [ ] `./mvnw -pl app test` → **46/46 yeşil** (+ senin `AskEndpointTest`'in)
- [ ] T3.1 – T3.6 (Must) tamam
- [ ] Sınav geçildi (Optional ve exceptions dahil)
- [ ] ADR-0001 ve ADR-0002 yazıldı (İngilizce)
- [ ] LEARNING_LOG'da format hatası / içerik hatası gözlemi var
