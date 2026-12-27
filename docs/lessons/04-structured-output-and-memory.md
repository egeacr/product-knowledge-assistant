# Ders 04 — Structured output, sohbet hafızası ve LLM kodunu test etmek
**Ne zaman okunur:** Hafta 3, haftasonu · **Süre:** ~35 dk

## Neden bu ders?
Hafta 2'de `/ask` ve `/chat`'i yazdın. Üç sorun gördün:
1. `/ask` **düz metin** dönüyor. İçinden ürün adını ve fiyatı programla ayıklayamazsın. Bazen ham katalog satırı sızdı.
2. Model katalogda olmayan `P017 | Drone` satırını **uydurdu**.
3. `/chat` bir önceki mesajı **hatırlamıyor**.

Bu ders üçünün çözümünü ve "LLM her seferinde farklı cevap verirken nasıl test yazılır?" sorusunu anlatıyor.

---

## 1. Structured output: LLM'den String değil, record almak
```java
Recommendations recommend(@V("catalog") String catalog, @V("question") String question);
```
Dönüş tipi `String` değil, bir record. Perde arkasında LangChain4j şunları yapıyor:
```
1. Reflection ile record'un alanlarını okur → JSON schema üretir
     {"items": [{"productId": string, "productName": string, "price": number, "reason": string}]}
2. Schema'yı modele gönderir: "Cevabını bu şekilde ver"
3. Modelin JSON cevabını Jackson ile record'a çevirir
```
Yine Ders 02: **reflection** (record'u okumak) + **proxy** (metodu yakalamak). Yeni bir sihir yok.

### `supported-capabilities: RESPONSE_FORMAT_JSON_SCHEMA`
Bu ayar olmadan schema sadece prompt'a **metin olarak** eklenir. Model "lütfen bu formatta cevap ver" ricasını bazen dinlemez.
Denedik: llama3.2 bozuk JSON döndü → `OutputParsingException` → 500.
Ayar açıkken Ollama modelin üretimini schema'ya **zorlar**. Bu yüzden `application.yml`'a ekledim.

### ⚠️ Structured output formatı düzeltir, doğruluğu değil
"Drone satıyor musunuz?" sorusuna model şunu döndü:
```json
[{"productId": "P014", "productName": "Espresso Machine", "reason": "Güzel kahve tadları sunar"}]
```
JSON **mükemmel**. Ama cevap **alakasız**. Format bir şey, içerik başka bir şey. İçerik kalitesini eval ölçer (Hafta 4).

---

## 2. LLM çıktısı güvenilmez girdidir
Bir REST API'ye dışarıdan gelen JSON'a nasıl güvenmiyorsan, LLM'in JSON'una da güvenmezsin:

| Model ne der | Biz ne yaparız |
|---|---|
| `productId: "P017"` (katalogda yok) | **At.** Hallucination guard |
| `price: 99.99` (gerçek fiyat 4200) | **Kataloğun fiyatını koy.** Kaynak bizim veritabanımız |
| `items: null` | Boş liste dön, exception atma |
| 5 ürün önerdi | İlk 3'ü al |

**Kural:** Model **seçer ve açıklar**. Fiyat, stok, isim gibi gerçekler **bizim verimizden** gelir.
Bu, Hafta 2'de `/ask`'ta gördüğün uydurma fiyat ve ürün sorununun kod tarafındaki kalıcı çözümü.
`AskService.recommend` tam olarak bunu yapıyor ve `AskServiceTest` her kuralı ayrı test ediyor.

---

## 3. Sohbet hafızası: LLM hatırlamaz, biz hatırlatırız
**En önemli gerçek:** LLM **stateless**. Her istek sıfırdan başlar. ChatGPT'nin "hatırlaması" bir illüzyon:
her yeni mesajda **önceki konuşmanın tamamı** tekrar gönderiliyor.
```
1. istek: [system] [user: Çadır var mı?]
2. istek: [system] [user: Çadır var mı?] [ai: Evet, Camping Tent...] [user: Fiyatı ne?]
                    └──────── hafıza: önceki mesajlar tekrar gönderiliyor ────────┘
```
Sonuç: Konuşma uzadıkça her istek **pahalanır** ve yavaşlar. Bu yüzden pencere kullanılır:
```java
MessageWindowChatMemory.withMaxMessages(10)   // sadece son 10 mesajı tut
```

### Her kullanıcının kendi hafızası: `@MemoryId`
```java
String chat(@MemoryId String sessionId, @UserMessage String message);
```
- `sessionId` hangi konuşma olduğunu söyler. Aynı id → aynı hafıza, farklı id → ayrı hafıza.
- Hafızayı `ChatMemoryProvider` üretir: "bu id için bir hafıza ver". Bunu bir `@Bean` olarak tanımlayacaksın.

### `@Bean` ile `@Component` farkı
| | `@Component` / `@Service` | `@Bean` |
|---|---|---|
| Nereye yazılır? | **Kendi** sınıfının üstüne | `@Configuration` sınıfındaki bir **metoda** |
| Ne zaman? | Sınıfı sen yazdın | Sınıf bir kütüphanenin (LangChain4j'nin), üstüne annotation koyamazsın |
```java
@Configuration
public class AssistantConfig {
    @Bean
    ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.withMaxMessages(10);
    }
}
```
Lambda burada da var: `ChatMemoryProvider` tek metotlu bir interface (Hafta 2 sınavı, Soru 1).

### ⚠️ Tuzak: global bean her yere uygulanır
`@AiService` varsayılan olarak **AUTOMATIC** modda çalışır: context'te bir `ChatMemoryProvider` bean'i görürse onu
**tüm** AI Service'lere takar. Yani `/ask`'ı kullanan `ProductAdvisor` da hafıza kazanır:
- Herkesin sorusu tek bir ortak hafızada (`"default"` id) birikir → kullanıcılar birbirinin sorusunu görür.
- Her `/ask` isteği önceki tüm soruları da taşır → prompt sürekli büyür.

Bunu ben de doğrularken yakaladım. `ChatMemoryTest.askHasNoMemory` testi tam bunu kontrol ediyor.
Çözüm: hafıza istemeyen servisi **EXPLICIT** moda al ve sadece ihtiyacı olanı ver:
```java
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT, chatModel = "ollamaChatModel")
public interface ProductAdvisor { ... }
```
Hafta 1'deki singleton sorusunun LLM versiyonu: **paylaşılan bir nesnede kullanıcıya özel durum tutma**.

---

## 4. LLM kodunu nasıl test edersin?
Gerçek model unit testte kullanılmaz: **yavaş**, **para tutar**, **her seferinde farklı cevap verir** (flaky).
İki katmanda test edersin:

| Katman | Ne test edilir | Nasıl | Örnek |
|---|---|---|---|
| **Kod** (bu hafta) | Modelin **etrafındaki** kod doğru mu? | Model mock'lanır, cevabı biz belirleriz | `AskServiceTest`, `ChatMemoryTest` |
| **Kalite** (Hafta 4) | Modelin cevabı iyi mi? | Gerçek model + eval metrikleri | DeepEval: faithfulness, relevancy |

İki araç:
- **Mockito** (`mock(ProductAdvisor.class)`): AI Service bir interface olduğu için kolayca mock'lanır. "Model P017 döndürürse kodum ne yapar?"
- **Sahte `ChatModel`** (`ChatMemoryTest.RecordingChatModel`): Tüm uygulama çalışır, sadece model sahte.
  Modele **ne gönderildiğini** kaydeder. "İkinci istekte ilk mesaj var mı?" sorusunu böyle cevaplıyoruz.

Bu ayrımı bir ADR'de yazacaksın (T3.6). İşteki eval katmanının neden ayrı bir katman olduğunun gerekçesi de bu.

---

## 5. Özet
> Model seçer ve açıklar, gerçekler bizim verimizden gelir. LLM hatırlamaz, hafızayı biz göndeririz.
> Kodu sahte modelle test et, kaliteyi gerçek modelle ölç.

## Kontrol soruları
1. Dönüş tipini `String`'den `Recommendations`'a çevirince LangChain4j perde arkasında ne yapıyor? Hangi iki Java mekanizmasını kullanıyor?
2. Structured output açıkken model alakasız bir ürün önerdi. Bu bir format hatası mı, içerik hatası mı? Hangisini kod, hangisini eval yakalar?
3. Model `price: 99.99` dedi, katalogda 4200. Hangisini dönüyoruz, neden?
4. LLM stateless ise `/chat` önceki mesajı nasıl "hatırlıyor"? Konuşma uzadıkça maliyet neden artıyor?
5. `ChatMemoryProvider`'ı `@Bean` ile tanımladın. Neden `@Component` değil?
6. Global hafıza bean'i `/ask`'a da takılırsa iki kötü sonuç ne olur?
7. LLM'i kullanan bir servisi unit test ederken gerçek modeli neden çağırmıyoruz?
