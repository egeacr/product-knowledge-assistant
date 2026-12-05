# Ders 02 — Annotation, reflection, dynamic proxy: Spring ve LangChain4j'nin "sihri"
**Ne zaman okunur:** Hafta 2, Oturum 3 · **Süre:** ~45 dk + 15 dk demo

## Neden bu ders?
Ekibinin kodunda şuna benzer bir şey göreceksin:
```java
interface Assistant {
    @SystemMessage("You are a helpful e-commerce assistant.")
    String chat(String userMessage);
}

Assistant assistant = AiServices.create(Assistant.class, chatModel);
assistant.chat("Which tent do you have?");   // çalışıyor!
```
`Assistant`'ı implemente eden bir sınıf **hiç yazılmadı**, ama `chat` çağrılınca LLM'den cevap geliyor. Nasıl?
Cevap üç Java özelliğinde: **annotation**, **reflection**, **dynamic proxy**. Spring'in `@Service`, `@Transactional`,
`@Async` gibi özellikleri de aynı üçlüye dayanıyor. Bu dersten sonra bu "sihir" senin için sıradan bir mekanizma olacak.

---

## 1. Annotation: sadece bir etiket
```java
@Retention(RetentionPolicy.RUNTIME)   // program çalışırken de okunabilsin
@Target(ElementType.METHOD)           // sadece metotlara takılabilsin
@interface SystemPrompt {
    String value();
}
```
**En önemli nokta:** Annotation tek başına hiçbir şey yapmaz. `@Service` yazmak sınıfının davranışını değiştirmez.
Sadece bir etikettir. Asıl işi o etiketi **okuyan kod** yapar (Spring, LangChain4j, JUnit).
`@Test` de böyle çalışıyor: JUnit sınıfındaki `@Test` etiketli metotları bulup çağırıyor.

`@Retention` önemli: `RUNTIME` değilse etiket derleme sonrası silinir ve çalışma zamanında okunamaz.

## 2. Reflection: kodun kendini sorgulaması
Reflection, çalışma zamanında bir sınıfın constructor'larını, metotlarını, alanlarını ve annotation'larını sorgulayıp
kullanabilmek demek:
```java
Class<?> type = ProductService.class;

Constructor<?> constructor = type.getConstructors()[0];
Class<?>[] needs = constructor.getParameterTypes();        // [ProductRepository.class]

boolean isService = type.isAnnotationPresent(Service.class);  // true
Object service = constructor.newInstance(repository);       // new ProductService(repository) ile aynı
```
**Ders 01'deki 4. adım ("OLUŞTURMA") tam olarak bu.** Spring her bean için constructor'ı buluyor, parametre tiplerine
bakıyor, o tiplerdeki bean'leri bulup `newInstance` ile nesneyi oluşturuyor.

Kavramsal olarak mini bir Spring şöyle olurdu (gerçek Spring çok daha fazlasını yapar):
```java
Object create(Class<?> type) {
    if (singletons.containsKey(type)) return singletons.get(type);       // singleton: bir kere oluştur

    Constructor<?> ctor = type.getConstructors()[0];
    Object[] args = new Object[ctor.getParameterCount()];
    for (int i = 0; i < args.length; i++) {
        Class<?> needed = ctor.getParameterTypes()[i];
        args[i] = create(implementationOf(needed));                       // bağımlılığı önce oluştur (recursive)
    }
    Object bean = ctor.newInstance(args);
    singletons.put(type, bean);
    return bean;
}
```

> Reflection güçlüdür ama yavaştır ve derleyici kontrolünü atlar. Uygulama kodunda nadiren kullanılır.
> Framework'lerin ise temel aracıdır (Effective Java, Item 65).

## 3. Dynamic proxy: interface'i çalışma zamanında implemente etmek
`java.lang.reflect.Proxy`, verdiğin interface'i **çalışma zamanında** implemente eden bir nesne üretir.
O nesnenin her metot çağrısı senin yazdığın tek bir metoda düşer: `InvocationHandler.invoke`.

```java
InvocationHandler handler = (proxy, method, args) -> {
    // method = çağrılan metot (ör. ask), args = argümanlar
    SystemPrompt annotation = method.getAnnotation(SystemPrompt.class);   // 1. etiketi oku (reflection)
    String systemPrompt = annotation != null ? annotation.value() : "";
    return llm.chat(systemPrompt, (String) args[0]);                      // 2. asıl işi yap
};

ShopAssistant assistant = (ShopAssistant) Proxy.newProxyInstance(
        ShopAssistant.class.getClassLoader(),
        new Class<?>[] {ShopAssistant.class},
        handler);
```
**LangChain4j'nin `AiServices.create(...)` metodu prensipte tam olarak bunu yapıyor:**
1. Interface için bir proxy oluşturuyor
2. Metot çağrılınca `@SystemMessage`, `@UserMessage` gibi annotation'ları okuyor
3. Parametrelerden prompt'u kuruyor, gerekirse chat memory'yi, RAG'den gelen bilgileri ve tool'ları ekliyor
4. `ChatModel`'i çağırıyor
5. Cevabı metodun dönüş tipine çeviriyor (String, record... = structured output)

### ▶️ Demoyu çalıştır (15 dk)
`docs/lessons/examples/ProxyDemo.java` dosyası, yukarıdaki mekanizmanın çalışan 40 satırlık hali. Maven gerekmiyor:
```bash
cd docs/lessons/examples
```
```bash
java ProxyDemo.java
```
Dosyanın başındaki 3 deneyi yap. Özellikle 3. deney (`toString()` neden patlıyor?) proxy'nin **her** metodu
yakaladığını gösteriyor. Gerçek kütüphaneler `toString`, `equals` ve `hashCode`'u ayrıca ele alır.

## 4. Spring'de proxy: `@Transactional` nasıl çalışır?
Spring, bir bean'in metotlarına ortak davranış eklemek gerektiğinde (transaction, cache, güvenlik, async) bean'i bir
proxy ile sarar. Ders 01'deki 6. adım ("SARMALAMA") buydu.
```
Controller  ──►  [ Proxy: transaction başlat ]  ──►  OrderService.placeOrder()  ──►  [ commit / rollback ]
```
Controller'a enjekte edilen nesne aslında gerçek `OrderService` değil, **onu saran proxy**. Bunun önemli bir sonucu var:

### ⚠️ Self-invocation tuzağı (mülakatlarda çok sorulur)
```java
@Service
public class OrderService {
    public void placeOrders(List<Order> orders) {
        for (Order o : orders) {
            placeOrder(o);          // ❌ this.placeOrder(): proxy'den GEÇMEZ → transaction AÇILMAZ
        }
    }

    @Transactional
    public void placeOrder(Order order) { ... }
}
```
Sınıf kendi metodunu `this` üzerinden çağırdığında proxy devreye girmez, `@Transactional` sessizce çalışmaz.
Hafta 6'da bunu gerçek kodda göreceksin. (Not: Spring sınıflar için interface'e gerek duymayan CGLIB proxy kullanır,
ama fikir aynı.)

## 5. Özet
| Kavram | Ne yapar | Nerede görürsün |
|---|---|---|
| Annotation | Koda etiket koyar, kendi başına bir şey yapmaz | `@Service`, `@SystemMessage`, `@Test` |
| Reflection | Çalışma zamanında sınıfı sorgular ve kullanır | Spring bean oluşturma, Jackson JSON dönüşümü |
| Dynamic proxy | Interface'i çalışma zamanında implemente eder, çağrıları yakalar | LangChain4j `AiServices`, Spring `@Transactional` |

## Kontrol soruları
1. `@Service` annotation'ını sınıftan silersen sınıfın Java olarak davranışı değişir mi? Uygulamada ne değişir?
2. `@Retention(RUNTIME)` olmasaydı LangChain4j `@SystemMessage`'ı okuyabilir miydi?
3. Sadece interface yazdığın halde LangChain4j sana nasıl çalışan bir nesne verebiliyor? Adım adım anlat.
4. `@Transactional` bir metodu aynı sınıfın başka bir metodundan çağırınca neden çalışmaz?
5. Reflection bu kadar güçlüyse uygulama kodunda neden nadiren kullanıyoruz?
