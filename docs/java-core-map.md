# Java Core Kavram Haritası

Spring Boot ve LangChain4j'yi rahat okuyup yazabilmek için bilmen gereken Java kavramları.
Bir kavramı "**Kendini test et**" sorusunu kendi cümlelerinle cevaplayabildiğinde işaretle.

**İşaretler:** ☑ oturdu · 🟡 kodda kullandın ama tekrar gerekli (LEARNING_LOG'a bak) · ☐ henüz çalışılmadı

⭐ = Spring/LangChain4j'de doğrudan karşına çıkar, mutlaka oturmalı.

---

## Hafta 1 — Java Core I

### 1. Dil temelleri ve JVM
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | JDK / JRE / JVM, bytecode, classpath | Maven ve Spring Boot "fat jar" mantığı bunun üstüne kurulu | `java -jar app.jar` çalıştığında JVM sınıfları nereden buluyor? |
| ☐ | Package, import, access modifier (`public`, `protected`, package-private, `private`) | Katmanlı mimaride neyin dışarı açılacağına karar verirsin | Package-private ne işe yarar? Bir repository'yi neden package-private yapmak isteyebilirsin? |
| 🟡 | `static` vs instance | Spring bean'leri instance'tır. `static` state test edilebilirliği öldürür | Neden her şeyi `static` yapmıyoruz? |
| 🟡 | Primitive vs reference, autoboxing | `Integer == Integer` tuzağı, `null` unboxing → NPE | `Integer a = 1000, b = 1000; a == b` neden `false` olabilir? |
| ☐ | Java her zaman pass-by-value | Metoda gelen nesnenin "referansının kopyası" gelir | Metotta `list = new ArrayList<>()` yapmak çağıranın listesini değiştirir mi? Peki `list.add(x)`? |
| 🟡 | String immutability, StringBuilder | Döngüde `+=` ile String birleştirme maliyeti | String neden immutable tasarlanmış? |
| ☐ | Stack vs heap, garbage collection (fikir düzeyinde) | Memory leak ve OOM hatalarını okuyabilmek | Bir nesne ne zaman GC'ye uygun hale gelir? |

### 2. OOP ve tasarım ⭐
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☑ | Encapsulation, constructor, overloading | Geçersiz nesne oluşturulamamalı | Validation'ı constructor'da yapmanın faydası ne? |
| 🟡 | Inheritance, `super`, override, polymorphism (dynamic dispatch) | Spring'in hemen her yerinde interface + implementasyon var | Derleme zamanı tipi ile çalışma zamanı tipi farkı ne? |
| ☐ | ⭐ Interface vs abstract class, default method | `Repository`, `ChatModel` gibi her şey interface | Ne zaman abstract class, ne zaman interface? |
| 🟡 | ⭐ Composition over inheritance | Spring tamamen composition: bean'ler birbirine enjekte edilir | Kalıtım hangi durumda kırılgan hale gelir? Bir örnek ver |
| 🟡 | ⭐ Programming to an interface | Constructor injection + interface = test edilebilir kod | `Cart` neden `StandardShipping` değil de `ShippingPolicy` alıyor? |
| 🟡 | ⭐ `equals` / `hashCode` sözleşmesi | HashMap/HashSet, JPA entity'leri, test assertion'ları | `equals`'ı override edip `hashCode`'u etmezsen ne bozulur? |
| ☑ | `toString` | Log ve debug okunabilirliği | – |
| 🟡 | ⭐ Immutability (`final` field, defensive copy) | Thread-safety, Spring singleton bean'leri, value object'ler | Immutable bir sınıfı nasıl yazarsın? 4 kural say |
| 🟡 | Enum (field ve metotlu) | Status, kategori, durum makinesi | Enum neden `String` sabitlerinden daha iyi? |
| 🟡 | Nested static class, inner class, anonymous class | Anonymous class → lambda'nın atası (Hafta 2'ye köprü) | Static nested ile inner class farkı ne? |

### 3. Collections ⭐
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | List: `ArrayList` vs `LinkedList` | %99 `ArrayList` kullanılır. Nedenini bil | Hangi durumda LinkedList mantıklı (ve neden pratikte nadiren)? |
| ☐ | Set: `HashSet`, `LinkedHashSet`, `TreeSet` | Tekrarsızlık, sıra ihtiyacı | Üçünün sıralama davranışı nasıl? |
| 🟡 | Map: `HashMap`, `LinkedHashMap`, `TreeMap`, `ConcurrentHashMap` | Cache, gruplama, in-memory repository | HashMap içeride nasıl çalışır (bucket, hash, equals)? |
| 🟡 | `Comparable` vs `Comparator` | Sıralama, `TreeMap`, stream `sorted` | Bir sınıfın "doğal sırası" ne demek? |
| 🟡 | Immutable/unmodifiable koleksiyonlar: `List.of`, `List.copyOf`, `Collections.unmodifiableList` | Getter'dan iç listeyi sızdırmamak | `unmodifiableList` ile `List.copyOf` farkı ne? |
| ☐ | `ConcurrentModificationException` | Döngüde listeden eleman silme hatası | Bu hata neden oluşur, nasıl önlenir? |

### 4. Generics ⭐
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| 🟡 | Generic class ve generic method | `Repository<T, ID>`, `ResponseEntity<T>`, `Optional<T>` | `List<Object>` ile `List<T>` farkı ne? |
| 🟡 | Bounded type: `<T extends Comparable<T>>` | Spring Data repository imzaları | `T extends X` derleyiciye ne söyler? |
| 🟡 | Wildcard: `? extends` / `? super` (PECS) | API imzalarını okuyabilmek | `List<Integer>` neden bir `List<Number>` değildir? |
| ☐ | Type erasure | Jackson'da `TypeReference`, Spring'de `ParameterizedTypeReference` neden var? | Çalışma zamanında `List<String>` ile `List<Integer>` ayırt edilebilir mi? |
| ☐ | Raw type'lardan kaçınmak | Uyarıları anlamak | Raw type neden tehlikeli? |

### 5. Exceptions ⭐
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | Hiyerarşi: `Throwable` → `Error` / `Exception` → `RuntimeException` | Hangi hataları yakalayacağını bilmek | `Error` neden genelde yakalanmaz? |
| 🟡 | ⭐ Checked vs unchecked | Spring neredeyse her yerde unchecked kullanır. `@Transactional` varsayılan olarak sadece unchecked'te rollback yapar | Spring neden checked exception'ları sevmez? |
| 🟡 | Custom exception, cause ile sarmalama | `ProductNotFoundException` → 404 eşlemesi (Hafta 3) | Exception'ı sarmalarken neden `cause`'u kaybetmemelisin? |
| 🟡 | try-with-resources, `AutoCloseable`, `finally` | Dosya, HTTP bağlantısı, DB bağlantısı | try-with-resources hangi problemi çözer? |
| ☐ | Exception yutmamak, doğru soyutlama seviyesi | Production'da kaybolan hatalar | Boş `catch` bloğu neden tehlikeli? |

### 6. Build ve test
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | Maven: `pom.xml`, dependency, scope (`compile`, `test`), lifecycle (`compile` → `test` → `package`) | Her Spring projesi böyle başlar | `mvn package` hangi aşamaları çalıştırır? |
| ☑ | JUnit 5 + AssertJ | Zaten biliyorsun, Java tarafını tazele | – |

---

## Hafta 2 — Java Core II

### 7. Functional Java ⭐
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | Functional interface: `Function`, `Predicate`, `Supplier`, `Consumer`, `BiFunction` | Lambda'nın gerçek tipi bunlar | Lambda aslında nedir? (İpucu: tek metotlu bir interface'in implementasyonu) |
| ☐ | Lambda, method reference (`Product::price`) | Her yerde | 4 çeşit method reference say |
| ☐ | Stream API: intermediate / terminal, lazy evaluation | Ekip kodunun her yerinde | Stream neden lazy? |
| ☐ | Collectors: `groupingBy`, `partitioningBy`, `toMap`, `joining` | Raporlama, gruplama | `toMap`'te aynı key iki kez gelirse ne olur? |
| ☐ | ⭐ Optional | Spring Data `findById` dönüş tipi | Optional neden field ya da parametre olarak kullanılmamalı? |

### 8. Modern Java (17–25)
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | `var` | Okunabilirlik | `var` ne zaman okunabilirliği bozar? |
| ☐ | ⭐ Record | DTO'lar, LangChain4j structured output | Record JPA entity olarak neden uygun değil? |
| ☐ | Sealed interface + pattern matching `switch`, record pattern | Durum modelleme, exhaustive switch | Sealed ile derleyici sana neyi garanti eder? |
| ☐ | ⭐ Text block (`"""`) | Prompt template'leri | – |

### 9. Annotation, reflection, proxy ⭐⭐ (Spring'in kalbi)
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | Annotation tanımlama, `@Retention`, `@Target` | `@Service`, `@AiService`, `@Transactional` sadece işaret. Asıl işi onları okuyan kod yapar | Annotation tek başına bir şey yapar mı? |
| ☐ | Reflection: `Class`, constructor, method, field | Spring bean'leri böyle oluşturur | Spring constructor parametrelerinin tipini nasıl öğreniyor? |
| ☐ | ⭐ Dynamic proxy (`java.lang.reflect.Proxy`) | LangChain4j `AiService`, Spring `@Transactional` / AOP | Sadece interface yazdığın halde nasıl çalışan bir nesne elde ediyorsun? |

### 10. Concurrency temelleri
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | Thread, `ExecutorService`, `Future` | Arka plan işleri | Thread havuzu neden var? |
| ☐ | `CompletableFuture` | Paralel LLM / HTTP çağrıları | `thenApply` ile `thenCompose` farkı ne? |
| ☐ | ⭐ Virtual threads (Java 21+) | LLM çağrıları I/O ağırlıklı, virtual thread'ler tam bunun için | Virtual thread hangi iş yükünde fayda sağlar, hangisinde sağlamaz? |
| ☐ | ⭐ Thread-safety, `synchronized`, `ConcurrentHashMap` | Spring bean'leri varsayılan olarak **singleton**. Aynı nesneyi tüm istekler paylaşır | Bir Spring service'inde neden mutable instance field tutmamalısın? |

### 11. I/O, HTTP, JSON
| ☐ | Kavram | Neden önemli | Kendini test et |
|---|---|---|---|
| ☐ | `java.nio.file` (`Path`, `Files`) | Doküman ingestion (Hafta 4) | – |
| ☐ | `java.net.http.HttpClient` | LLM API'sini framework'süz çağırmak | Sync ve async gönderim farkı ne? |
| ☐ | Jackson `ObjectMapper` | Spring'in JSON kütüphanesi | JSON ↔ record dönüşümü nasıl çalışır? |
