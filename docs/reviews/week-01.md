# Hafta 1 — Code Review

**Kapsam:** `katas/week01-core` + `app/` (T1.2–T1.6) · **Karar:** ✅ Approve with changes

Kod çalışıyor, testler yeşil, temel kararlar doğru. Aşağıdakiler "senior bir PR'da yorum olarak yazılacak" şeyler.
🔴 = bug, 🟡 = idiom / tasarım, ⚪ = küçük. Düzeltmeleri **sen yapacaksın** → Hafta 2, T2.0.

---

## İyi olanlar (bunları korumaya devam et)
1. **Validation hep constructor'da.** Geçersiz `Money` ya da `Product` hiç oluşamıyor.
2. **Eşitlik doğru:** `Money` tüm alanlara, `Product` sadece id'ye bakıyor.
3. **Snapshot dönüyorsun:** `List.copyOf`, `unmodifiableMap`. İç koleksiyon dışarı sızmıyor.
4. **Her yerde constructor injection + `final` alan.** Spring'siz test edilebiliyor.
5. **Cause korunuyor:** `new CatalogLoadException("Line 3: ...", e)`.
6. **`catch (IllegalArgumentException e)` akıllıca:** `NumberFormatException` onun alt sınıfı, yani tek catch hem
   bozuk sayıyı hem bilinmeyen kategoriyi hem geçersiz ürünü yakalıyor.
7. **Controller ince:** sadece service'e devrediyor, mantık yok.

---

## 🔴 R1 — Ödenmiş sepetten ürün silinebiliyor
`Cart.remove` durumu kontrol etmiyor. `checkout()` sonrası `remove("A")` çalışıyor → ödenmiş sepet değişiyor.
- **Neden önemli:** `add` bu kuralı koruyor, `remove` korumuyor. Kural yarım uygulanmış.
- **Düzeltme:** Önce **kırmızı test** yaz (`removeAfterCheckoutFails`), sonra düzelt.
- **Senior dokunuşu:** Kontrolü `private void requireOpen()` metoduna çıkar, `add` ve `remove` onu çağırsın.
  Aynı kural bir yerde yazılırsa unutulamaz.

## 🟡 R2 — Aynı SKU farklı fiyatla eklenince ikinci fiyat sessizce yok sayılıyor
`add("A", 10 TRY, 1)` sonra `add("A", 12 TRY, 1)` → adet 2, fiyat hâlâ 10.
- **Karar senin:** (a) farklı fiyata `IllegalArgumentException` at, ya da (b) javadoc'a "ilk fiyat geçerli" yaz.
- Sessiz davranış en kötüsü: kimse ne olduğunu bilmiyor.

## 🟡 R3 — Para birimi kontrolü iki yerde tekrar ediyor
`Money.add` ve `Money.compareTo` aynı `if` bloğunu içeriyor → `private void requireSameCurrency(Money other)`.

## 🟡 R4 — BigDecimal idiomları
| Şimdi | Olmalı | Neden |
|---|---|---|
| `new BigDecimal(0)` | `BigDecimal.ZERO` | Hazır sabit |
| `new BigDecimal(quantity)` | `BigDecimal.valueOf(quantity)` | int/long için önerilen yol, cache kullanır |
| `throw new IllegalArgumentException()` | mesajlı: `"Quantity must not be negative"` | Mesajsız exception log'da hiçbir şey söylemez |
| `Objects.requireNonNull(amount)` | `Objects.requireNonNull(amount, "amount")` | NPE'de hangi alan null, görünsün |

## 🟡 R5 — `getById` → `orElseThrow`
`isEmpty()` + `get()` iki adım. Tek satır: `repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id))`.
T2.1'de (stream refactor) yap, bu haftanın konusu.

## 🟡 R6 — Artık yalan söyleyen yorumlar
`TODO (T1.2)`, `TODO (T1.3)`... ve `Money`'deki `// TODO: add the fields`. İş bitti ama yorumlar "yapılacak" diyor.
- Javadoc'taki **kuralları** tut (sınıfın sözleşmesi), sadece `TODO` satırlarını ve "Hints" bloklarını sil.

## ⚪ R7 — Format
`if(` / `if (`, `}}`, `e);        }`, `Cart.Line` girintisi. Elle düzeltme: **IntelliJ → Code → Reformat Code (⌥⌘L)**,
proje ağacında `app` ve `katas/week01-core`'a sağ tık → Reformat Code. Ekip kodunda format tartışması PR'da zaman kaybıdır.

## ⚪ R8 — Wildcard import
`import java.util.*;` (Cart, InMemoryProductRepository, InMemoryRepository). Açık import'lar hangi sınıfın nereden
geldiğini gösterir. IntelliJ: *Settings → Editor → Code Style → Java → Imports → Class count to use import with '\*'* = 99.

## ⚪ R9 — Commit mesajı
`71cdb8f username` hiçbir şey anlatmıyor. Kural: **İngilizce, emir kipi, ne değişti:** `Set repo-local git author`.
Push edildiği için değiştirmiyoruz, sonrakiler için.

---

## Şimdilik dokunma (ileride gelecek)
- **Cart.subtotal hep TRY:** EUR'lu sepet `CurrencyMismatchException` atar. Kata kuralı böyleydi, gerçek sistemde
  sepetin para birimi constructor'dan gelirdi. Düşün, değiştirme.
- **`InMemoryProductRepository` thread-safe değil** (`LinkedHashMap`). Singleton bean + paralel istek → Hafta 3 konusu.

## Kontrol soruları
1. R1'deki bug'ı hangi test yakalardı? Neden mevcut testler yakalamadı?
2. `requireOpen()` gibi bir yardımcı metot çıkarmanın test edilebilirliğe etkisi ne?
3. `catch (IllegalArgumentException e)` `NumberFormatException`'ı neden yakalıyor? (Exception hiyerarşisi)
