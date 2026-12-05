# Kata — Hafta 2: Streams + Records + Pattern Matching

Testler hazır, implementasyon senin. Toplam 22 test var, hepsi kırmızı başlıyor.

## Nasıl çalışılır
1. Proje kökünü IntelliJ'de açtıysan bu kata zaten projede görünüyor (kök `pom.xml` tüm alt projeleri açar). SDK: **JDK 25**.
2. `StreamKataTest`'i çalıştır, hepsinin kırmızı olduğunu gör.
3. `StreamKata.java`'da sırayla 1'den 15'e kadar ilerle. Her metottan sonra ilgili testi çalıştır.
4. Sonra `DiscountKata` + `Discount.Percentage` compact constructor'ı.
5. Hepsi yeşil olunca **refactor**: lambda yerine method reference kullanabileceğin yerler var mı?

Terminalden çalıştırmak için (proje kökünde):
```bash
./mvnw -pl katas/week02-streams test
```

## Kurallar
- Döngü yok, her metot tek bir stream pipeline ile çözülür.
- AI tamamlama kapalı. Takılırsan önce dokümana bak, sonra Claude'dan **ipucu** iste, çözüm değil.
- İlk 3 metotta TypeScript ipucu var, sonrasında ipucu yok. Bilerek böyle.
- Bir metodu 15 dakikadan fazla çözemezsen not al, sonrakine geç, sonra geri dön.

## Bitirince
- Hangi 3 metot seni en çok zorladı? `LEARNING_LOG.md`'ye yaz.
- `Discount`'a yeni bir record ekle (ör. `BuyOneGetOne`). `DiscountKata` derlenmiyor değil mi? Neden? (Sınavda sorulabilir.)
- Kodu Claude'a göster: "Hafta 2 kata review".
