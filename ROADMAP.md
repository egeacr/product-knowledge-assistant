# Fullstack AI Dönüşüm Yol Haritası — v4

> Projenin "tek gerçek kaynağı" bu dosya. Her Pazar ilerleme tablosunu güncelle.
> Yeni bir Claude oturumu bu klasörde açılırsa `CLAUDE.md` sayesinde bağlamı kendisi okur.

## Profil
- Senior SDET (Trendyol). Playwright'ı TypeScript ile yazıyor. Selenium, RestAssured ve POM biliyor.
- AI eval tecrübesi var: DeepEval, GEval, multi-agent test (Python).
- İşteki stack: Java 25, Spring Boot, LangChain4j, RAG.
- Eksikler: Modern Java (stream vb. unutuldu), Spring/Spring Boot, LangChain4j, Langfuse.
- Uzun vade hedefi: Ekim 2027'de Hollanda'da yüksek lisans, ardından orada iş.

## Hedef (8 haftanın sonunda gerçekçi beklenti, 7 hafta + 1 tampon)
**Yapabiliyor olacaksın:**
- Ekibin Spring Boot + LangChain4j kodunu okuyup anlamak ve küçük/orta ticket'ları almak
- RAG, tool, agent, tracing ve eval katmanlarını tasarlayıp gerekçesiyle anlatmak
- Public, İngilizce dokümante edilmiş, CI'da eval quality gate'i olan bir portföy projesi göstermek

**Henüz olmayacak (ve bu normal):** Spring Security, JPA performansı ve concurrency'de derin uzmanlık.
Bunlar gerçek ticket'larla aylar içinde gelir. Plan, bu derinliğe ulaşmak için temel atar.

## Zaman bütçesi ve tempo
| Ne zaman | Süre | Ne için |
|---|---|---|
| Hafta içi | toplam ~5 saat | Kavram öğrenme (3 saat) + Java kata (1,5 saat) + sınav (30 dk) |
| Cumartesi (kütüphane) | 4 saat | Proje ticket'ları |
| Pazar (kütüphane) | 4 saat | Proje ticket'ları + son 30 dk retro |
| **Toplam** | **~13 saat/hafta** | |

**Esnek tempo (MoSCoW):** Her haftanın ticket'ları 3 seviyeli:
- **Must:** Haftanın geçmesi için şart. Kötü bir haftada sadece bunları yap.
- **Should:** Normal bir haftanın hedefi.
- **Could:** Fazla zaman çıkarsa yap. Daha da fazla zaman varsa sonraki haftadan iş çek.

## Yöntem: Haftalık öğrenme döngüsü
```
1. BRIEF  (Pzt)        → docs/briefs/week-NN.md hazır olur. Yoksa Claude'dan iste.
2. ÖĞREN  (Hafta içi)  → Video/doküman. Takıldığın yerde Claude'a sor.
3. KATA   (Hafta içi)  → katas/ altında TEST'LERİ HAZIR alıştırmalar. Sen kodu yazarsın,
                         testler yeşile döner (kırmızı → yeşil, TDD). Test tarafı zaten senin alanın.
4. SINAV  (Cuma)       → Claude haftanın 5 sorusunu + önceki haftalardan 2 soru sorar (aralıklı tekrar).
                         Kendi cümlelerinle anlatamıyorsan önce o eksiği kapat.
5. İNŞA   (Haftasonu)  → Proje ticket'larını SEN yazarsın. Claude kademeli ipucu verir ve PR review yapar.
6. RETRO  (Pazar)      → LEARNING_LOG.md'ye 5 madde, 1 ADR ve ilerleme tablosu güncellemesi.
```

### Temel kurallar
1. **Kod elle yazılır.** IDE'deki AI tamamlamayı (Full Line Completion, Copilot, AI Assistant)
   kata ve ticket'larda **kapat**. AI'ı sadece soru sormak ve review için kullan.
2. **Debugger ile öğren.** Spring'in "sihrini" anlamanın en hızlı yolu breakpoint koyup içine girmek.
3. **Ölçmeden iyileştirme yok.** 3. haftadan itibaren her RAG/prompt değişikliği eval skoruyla ölçülür.
   Gözle "daha iyi oldu" demek yok. Senin uzmanlık alanın burada devreye giriyor.
4. **Repo İngilizce.** README, ADR'ler, commit mesajları, kod yorumları İngilizce olacak (Hollanda için portföy).
   LEARNING_LOG ve brief'ler Türkçe olabilir.
5. **Şirket kodu ya da verisi asla repoya girmez.** Örnek veriler uydurma.
6. **Her hafta bir iş köprüsü.** Öğrendiğin konunun ekibin kodundaki karşılığını bul.

## Proje: `product-knowledge-assistant`
İşteki asistanın küçük ve sana ait versiyonu: e-ticaret ürün Q&A asistanı.

### Hedef mimari
```
            ┌──────────────────────── Spring Boot API (Java 25) ─────────────────────┐
 client ──► │ /chat  /ask  /ingest  /products                                         │
            │   │                                                                     │
            │   ▼                                                                     │
            │ LangChain4j AI Services ──► ChatModel (Ollama lokal / OpenAI vb.)      │
            │   ├── RAG: ContentRetriever ──► pgvector (PostgreSQL)                  │
            │   ├── Tools: ProductTool, OrderTool ──► Spring Data JPA ──► PostgreSQL │
            │   └── ChatMemory                                                       │
            └───────────────┬────────────────────────────────────────────────────────┘
                            │ OpenTelemetry traces
                            ▼
                        Langfuse ◄──── eval/ (DeepEval, Python) ──► GitHub Actions quality gate
```

### Repo yapısı
```
product-knowledge-assistant/
├── START-HERE.md            # Nereden başlarım? Klasör haritası
├── CLAUDE.md  ROADMAP.md    # Mentor kuralları + bu plan
├── pom.xml  mvnw            # Kök pom: IntelliJ'de her şeyi tek proje olarak açar
├── app/                     # Spring Boot uygulaması (iskelet hazır, içini sen dolduruyorsun)
├── katas/                   # Haftalık Java alıştırmaları (testler hazır)
├── docs/briefs/             # Haftalık brief'ler: ne okunacak, ne yazılacak (TR)
├── docs/lessons/            # Ders notları: "neden böyle yapıyoruz" (TR)
├── docs/java-core-map.md    # Java kavram kontrol listesi
├── docs/adr/                # Architecture Decision Records (EN, Hafta 2'den itibaren)
├── LEARNING_LOG.md          # Haftalık öğrendiklerin (ilk retro'da oluşturacaksın)
└── eval/                    # DeepEval + golden dataset (Hafta 4)
```

---

## Plan: Sağlam Java + hazır iskelet + ders notları (v4)
**Yaklaşım:**
- **Java çekirdeği 2 hafta** (hafta içi): Spring'in tamamı interface, generics, exception, annotation, reflection ve proxy
  üzerine kurulu. Bunlar oturmazsa Spring ezbere kalır. Kavram listesi: `docs/java-core-map.md`.
- **Tesisat hazır, iş mantığı senin:** Proje iskeletini, `pom.xml`'i, config'i ve testleri Claude hazırlıyor.
  Sen domain ve iş mantığını yazıyorsun. Kurulumla vakit kaybetmiyoruz.
- **"Neden böyle?" sorusu ders notlarında:** Framework'ün perde arkası (ör. neden `new` yazmıyoruz, LangChain4j
  interface'i nasıl çalıştırıyor) `docs/lessons/` altında anlatılıyor.

### Hafta 1 — Java Core I + Spring Boot projesinde domain katmanı (7–13 Ara)
- **Kavramlar:** JVM/classpath, static vs instance, primitive vs reference, encapsulation, interface vs abstract class,
  polymorphism, **composition over inheritance**, **equals/hashCode**, **immutability**, enum, Collections,
  **generics** (bounded, wildcard), **exceptions** (checked/unchecked, custom, try-with-resources)
- **Kata:** `katas/week01-core`: Money, Cart + ShippingPolicy, generic Repository (26 test)
- **Proje:** `Product`, `Category`, repository, service, CSV loader. Spring ile bağlama (17 test)
- **Ders:** `01-from-new-to-spring-di.md` (neden `new` yazmıyoruz, Spring perde arkasında ne yapıyor)
- **İş köprüsü:** Ekibin reposunu klonla, çalıştır, Spring Boot ve LangChain4j versiyonlarını not al

### Hafta 2 — Java Core II + REST API + ilk LLM entegrasyonu (14–20 Ara)
- **Kavramlar:** lambda, functional interface, Stream API, Collectors, Optional, record, sealed, pattern matching,
  text block, **annotation + reflection + dynamic proxy**, virtual threads
- **Kata:** `katas/week02-streams` (22 test)
- **Proje:** stream refactor, `GET /products` (record DTO), controller testi, LangChain4j ile `POST /chat`,
  tüm kataloğu prompt'a koyan "ilkel RAG" `POST /ask`
- **Ders:** `02-annotations-reflection-proxy.md` (LangChain4j `AiServices` ve Spring `@Transactional` nasıl çalışır)
- **ADR-0001:** Product record mu class mı?

### Hafta 3 — Spring + LangChain4j derinleşme (21–27 Ara)
- **Spring:** Bean Validation, `@ControllerAdvice` ile hata yönetimi, `@ConfigurationProperties`, profiller, bean scope, test dilimleri
- **AI:** prompt template'leri, **structured output** (LLM'den record dönmesi), ChatMemory, streaming (SSE)
- **Test:** ChatModel'i mock'layarak test. **ADR:** LLM çağrıları nasıl test edilir?
- **İş köprüsü:** Ekip kodunda bir isteğin controller'dan LLM'e kadar akışını çıkar ve diyagramını çiz

### Hafta 4 — Veri katmanı + RAG 1 + eval baseline (28 Ara – 3 Oca)
- **Veri:** SQL temelleri (join, index), PostgreSQL, Spring Data JPA, Flyway, Testcontainers
- **AI:** embedding ve cosine similarity, loader/splitter, chunk stratejisi, pgvector, `ContentRetriever`.
  Hafta 2'deki "ilkel RAG"ın neden ölçeklenmediğini burada görüyorsun
- **Eval (senin farkın, erken başlıyor):** 20–30 soruluk **golden dataset**. DeepEval ile `/ask`'a karşı baseline
- **Deney:** chunk 200 / 500 / 1000 karşılaştırması → **eval skorlarıyla** ölçülür
- **İş köprüsü:** Bir backend geliştiriciyle eşleşip **ilk küçük ticket'ı** al
- ⚠️ Yılbaşı haftası. Tampon haftası bu yüzden var

### Hafta 5 — Observability: Langfuse + OpenTelemetry (4–10 Oca)
- **Neden bu sırada:** Tool ve agent eklemeden önce sistemin içini görebilmek gerekiyor
- **Kavramlar:** trace / span / generation, token maliyeti, latency, prompt versiyonlama, score
- **Spring:** Actuator, Micrometer, OpenTelemetry, structured logging
- **Ticket'lar:** Langfuse'u docker-compose ile self-host et, `/ask` span'leri, eval sonuçlarını score olarak yaz, feedback endpoint'i
- ⚠️ **Risk:** Langfuse'un hazır SDK'ları Python ve JS için. Java'da OpenTelemetry ile ilerleyeceğiz.
  Takılırsan Must'ı "trace'ler Langfuse'da görünüyor" seviyesinde tut

### Hafta 6 — Tools + Agent + ileri RAG (11–17 Oca)
- **AI:** tool calling, agent yönlendirme (RAG mı tool mu?), metadata filtering, query transformation, reranking, guardrail'ler
- **Spring:** `@Transactional` (self-invocation tuzağı dahil), N+1 problemi, DTO ↔ entity
- **Ticket'lar:** `ProductTool`, `OrderTool`, router agent. **Her değişiklik eval ile ölçülür ve Langfuse'da izlenir**
- **İş köprüsü:** Kendi tasarımını ekibin mimarisiyle karşılaştır, 3 soru çıkar ve ekibe sor

### Hafta 7 — Production'a hazırlık + CI quality gate + paylaşım (18–24 Oca)
- **CI:** GitHub Actions: build → test → eval. Skor eşiğin altındaysa build kırılsın
- **Prod temelleri:** Dockerfile, Spring Security'ye giriş (API key), config/secret yönetimi
- **Portföy:** İngilizce README, mimari doküman, 3 dakikalık demo videosu
- **Senior katkı:** Ekibe 20–30 dakikalık sunum: "LLM eval'i CI'da quality gate yapmak + Langfuse ile izleme"

### Hafta 8 — Tampon + pekiştirme (25–31 Oca)
- Yetişmeyen Must/Should ticket'ları
- Genel sınav (Claude her haftadan sorar)
- Claude ile birlikte minimal chat arayüzü (streaming), yaptıklarını uçtan uca denemek için

---

## Sonraki aşamalar (Hollanda hazırlığıyla uyumlu)
| Aşama | Süre | İçerik | Neden |
|---|---|---|---|
| 2 | ~4 hafta | Frontend: TypeScript + React/Next.js | Fullstack dönüşümün eksik ayağı |
| 3 | ~4 hafta | Python: LangGraph, FastAPI. Aynı asistanın Python versiyonu | Hollanda'da AI rolleri Python ağırlıklı |
| 4 | ~4 hafta | Cloud + Kubernetes temelleri (Azure veya AWS), Docker derinlik | Hollanda ilanlarında standart beklenti |
| 5 | sürekli | System design, İngilizce mülakat pratiği, CV/LinkedIn | Başvuru dönemi (2027 yazı) |

## Riskler ve önlemler
| Risk | Önlem |
|---|---|
| Hafta çok yoğun gelir | MoSCoW: kötü haftada sadece Must. Tampon haftası var. |
| Yılbaşı/iş yoğunluğu | Hafta 4 kaydırılabilir, plan esnek |
| Lokal model zayıf kalır (özellikle tool calling) | Tool calling destekleyen 7B+ model ya da düşük maliyetli bir API key |
| Langfuse Java entegrasyonu uğraştırır | OTel ile minimal hedef. Gerekirse Claude ile birlikte çözeriz. |
| AI'a kod yazdırma alışkanlığı | IDE AI tamamlama kapalı, CLAUDE.md'de mentor kuralı |
| Spring Boot 4.2 ile LangChain4j uyumsuzluğu | Hafta 2'de bağımlılıkları Claude ile birlikte ekle. Gerekirse ekibin Boot versiyonuna geç |
| Motivasyon düşüşü | Her hafta çalışan bir demo. 1. haftadan itibaren LLM cevap veriyor. |

## Kaynaklar (az ama öz)
- **Java:** dev.java/learn (resmi öğretici), **"Effective Java" (Joshua Bloch, 3. baskı)**: senior Java'nın klasiği, haftalık hangi bölümlerin okunacağı brief'lerde yazıyor. "Modern Java in Action" (stream bölümleri)
- **Spring:** spring.io/guides, Spring Academy (ücretsiz "Building a REST API with Spring Boot"), Dan Vega YouTube, Baeldung (başvuru)
- **LangChain4j:** docs.langchain4j.dev + GitHub `langchain4j/langchain4j-examples` (spring-boot örnekleri)
- **Langfuse:** langfuse.com/docs (OpenTelemetry, Datasets, Scores)
- **DeepEval:** deepeval.com/docs

## İlerleme tablosu
| Hafta | Konu | Kata | Sınav | Must | Should | ADR | Durum |
|---|---|---|---|---|---|---|---|
| 1 | Java Core I + domain katmanı | ☑ 26/26 | 🟡 kısmen (tekrar: LEARNING_LOG) | ☑ 17/17 | ☑ T1.6 | – | ✅ 13 Ara |
| 2 | Java Core II + REST + ilk LLM | ☐ | ☐ | ☐ | ☐ | ☐ | ⏳ |
| 3 | Spring + LangChain4j derinleşme | ☐ | ☐ | ☐ | ☐ | ☐ | |
| 4 | Veri + RAG 1 + eval baseline | ☐ | ☐ | ☐ | ☐ | ☐ | |
| 5 | Langfuse + OTel | ☐ | ☐ | ☐ | ☐ | ☐ | |
| 6 | Tools + Agent + ileri RAG | ☐ | ☐ | ☐ | ☐ | ☐ | |
| 7 | Prod + CI gate + sunum | ☐ | ☐ | ☐ | ☐ | ☐ | |
| 8 | Tampon + pekiştirme | – | ☐ | – | – | – | |
