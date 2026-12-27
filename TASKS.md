# Task list

Takvim yok, sıra var: **en üstteki açık görevi al, bitir, işaretle, sonrakine geç.**
Bir görev bitince Claude'a "W2-05 bitti" yaz → review + sonraki görevin yönlendirmesi gelir.
Tarihler sadece en geç bitiş. Öne geçmek serbest.

`[x]` bitti · `[ ]` açık · **M** Must · **S** Should · **C** Could

---

## Hafta 1 — Java Core I + domain ✅
- [x] Money / Shipping / Cart kata · generic repository + GenericUtils
- [x] T1.2–T1.6: Product, repository, service, CSV loader, Spring bağlantısı, `GET /products`
- [x] Sınav (🟡 kısmen) · java-core-map · retro
- [x] T2.0 review düzeltmeleri (R1–R8)

## Hafta 2 — Java Core II + REST + ilk LLM (en geç 20 Ara)
### Java
- [x] W2-01 **M** Stream kata 1–8 (filter, map, sorted, reduce, Optional, groupingBy, counting)
- [x] W2-02 **M** Stream kata 9–11 (toMap, flatMap, anyMatch)
- [x] W2-03 **M** Stream kata 12–15 (partitioningBy, joining, averagingDouble, skip/limit)
- [x] W2-04 **M** Discount kata (record, compact constructor, sealed interface, switch pattern matching)
- [x] W2-05 **M** 🔁 Telafi: interface vs abstract, List/Set türleri (brief Oturum 2)
- [x] W2-06 **M** Ders 02: annotation, reflection, dynamic proxy + 🔁 telafi (type erasure, access, exception hiyerarşisi)
- [x] W2-07 **M** ProxyDemo'yu çalıştır, 3 deneyi yap
- [x] W2-08 **M** Hafta 2 sınavı (7 soru)
### Proje
- [x] W2-09 **M** Ollama kur + model indir (llama3.2)
- [x] W2-10 **M** 🔁 Telafi: JVM, classpath, Maven lifecycle → `java -jar` ile çalıştır _(atlandı, özeti sohbette verildi)_
- [x] W2-11 **M** T2.1 Stream refactor: ProductService + CsvProductLoader, `orElseThrow` (R5)
- [x] W2-12 **M** T2.2 REST API: `ProductResponse` record, `?q=&category=`, `/products/{id}`, 404
- [x] W2-13 **S** T2.3 Controller testi: `@WebMvcTest` + MockMvc
- [x] W2-14 **M** T2.4 LangChain4j + Ollama: `ShopAssistant` + `POST /chat`
- [x] W2-15 **S** T2.5 "İlkel RAG" `POST /ask` (text block prompt + tüm katalog)
- [ ] W2-16 **C** T2.6 Virtual threads deneyi
- [ ] W2-17 **M** ADR-0001: Product record mı class mı? (İngilizce)
- [ ] W2-18 **M** Retro: LEARNING_LOG, java-core-map Bölüm 7–11, ROADMAP tablosu, push

## Hafta 3 — Spring + LangChain4j derinleşme (en geç 27 Ara)
Brief: `docs/briefs/week-03.md` · Dersler: `docs/lessons/03-*`, `04-*` · Başlangıç: 46 testin 20'si kırmızı
- [ ] W3-01 **M** Hafta 2 kapanışı: ADR-0001 + retro (W2-17, W2-18)
- [x] W3-02 **M** T3.1 Validation + `@RestControllerAdvice` + `ProblemDetail` (5 test)
- [x] W3-03 **M** T3.2 `@ConfigurationProperties` + `@Validated` + `ResourceLoader` (5 test) · *Should:* dev profili
- [x] W3-04 **M** T3.3 Thread-safe repository, seçimin gerekçesi javadoc'ta (7 test)
- [ ] W3-05 **M** Hafta 3 sınavı (7 soru)
- [x] W3-06 **M** T3.4 Structured output `/recommend` + LLM çıktısını doğrulama (5 test)
- [x] W3-07 **M** T3.5 ChatMemory + `@MemoryId` + explicit wiring tuzağı (3 test)
- [x] W3-08 **M** T3.6 `AskEndpointTest`: /ask sahte modelle test edildi (3 test)
- [ ] W3-08b **M** ADR-0002: LLM kodu nasıl test edilir? _(ertelendi, ADR-0001 ile birlikte yazılabilir)_
- [ ] W3-09 **S** T3.7 İş köprüsü: ekip kodunda controller → LLM akış diyagramı
- [ ] W3-10 **C** T3.8 Streaming (`TokenStream` + SSE)
- [ ] W3-11 **M** Retro + ROADMAP tablosu

## Hafta 4 — Veri + RAG + eval baseline (en geç 3 Oca)
- [ ] W4-01 SQL temelleri + PostgreSQL (docker-compose) + Flyway
- [ ] W4-02 Spring Data JPA: `JpaProductRepository`, service değişmeden geçiş
- [ ] W4-03 Testcontainers ile repository testi
- [ ] W4-04 Embedding, cosine similarity, chunking + pgvector + `ContentRetriever`
- [ ] W4-05 Gerçek RAG ile `/ask`
- [ ] W4-06 **Golden dataset** (20–30 soru) + DeepEval baseline
- [ ] W4-07 Chunk 200 / 500 / 1000 deneyi, eval skorlarıyla karşılaştırma
- [ ] W4-08 İş köprüsü: ilk küçük backend ticket'ı
- [ ] W4-09 Sınav + retro

## Hafta 5 — Langfuse + OpenTelemetry (en geç 10 Oca)
- [ ] W5-01 Langfuse self-host (docker-compose)
- [ ] W5-02 Actuator + Micrometer + OpenTelemetry, structured logging
- [ ] W5-03 `/ask` trace + span'leri Langfuse'da (token, latency, maliyet)
- [ ] W5-04 Prompt versiyonlama
- [ ] W5-05 Eval sonuçlarını Langfuse'a score olarak yaz + feedback endpoint'i
- [ ] W5-06 Sınav + retro

## Hafta 6 — Tools + Agent + ileri RAG (en geç 17 Oca)
- [ ] W6-01 Tool calling: `ProductTool`, `OrderTool`
- [ ] W6-02 Router agent (RAG mı tool mu?)
- [ ] W6-03 Metadata filtering, query transformation, reranking (her biri eval ile ölçülür)
- [ ] W6-04 Guardrail'ler
- [ ] W6-05 `@Transactional` (self-invocation tuzağı), N+1 problemi
- [ ] W6-06 İş köprüsü: kendi mimarin vs ekibinki, 3 soru
- [ ] W6-07 Sınav + retro

## Hafta 7 — Production + CI quality gate (en geç 24 Oca)
- [ ] W7-01 GitHub Actions: build → test → eval, eşik altı build kırılır
- [ ] W7-02 Dockerfile + config/secret yönetimi
- [ ] W7-03 Spring Security giriş (API key)
- [ ] W7-04 İngilizce README + mimari doküman + 3 dk demo videosu
- [ ] W7-05 Ekibe sunum: "Eval as a CI quality gate + Langfuse"
- [ ] W7-06 Sınav + retro

## Hafta 8 — Tampon (en geç 31 Oca)
- [ ] W8-01 Yetişmeyen Must/Should görevler
- [ ] W8-02 Minimal chat arayüzü (streaming)
- [ ] W8-03 Genel sınav
