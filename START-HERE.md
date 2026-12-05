# Buradan başla

Bu klasör **tek proje**. Sıfırdan bir şey açmana gerek yok: iskelet, ayarlar, testler ve dokümanlar hazır.

## Ne nerede?
| Klasör / dosya | Ne var | Sen ne yapıyorsun |
|---|---|---|
| `ROADMAP.md` | 8 haftalık plan ve ilerleme tablosu | Her Pazar tabloyu güncelle |
| `docs/briefs/week-NN.md` | **Haftalık yol haritan:** hangi gün ne okunacak, ne yazılacak, sınav soruları | Pazartesi aç, sırayla ilerle |
| `docs/lessons/` | **Ders notları:** framework'ün perde arkası, "neden böyle yapıyoruz" | Brief sana ne zaman okuyacağını söyler |
| `docs/java-core-map.md` | Java kavram kontrol listesi | Öğrendikçe işaretle |
| `katas/weekNN-*` | Hafta içi Java alıştırmaları. Testler hazır, kod senin | Testleri yeşile çevir |
| `app/` | **Asıl proje:** Spring Boot uygulaması. İskelet hazır, sınıfların içi `TODO` | Haftasonu görevlerini burada yaparsın |
| `CLAUDE.md` | Claude için mentor kuralları | Dokunma. Claude bu klasörde her oturumda bunu okur |
| `pom.xml` (kökte) | Tüm alt projeleri tek seferde açar | IntelliJ'de bunu aç |

## İlk gün (Oturum 0, ~45 dk)
1. IntelliJ → *File → Open →* bu klasördeki **`pom.xml`** → "Open as Project"
2. JDK 25'i indir ve seç: *File → Project Structure → SDKs → + → Download JDK → 25*
3. `app/src/main/java/dev/pka/PkaApplication.java` → yeşil ▶️ → `http://localhost:8080/actuator/health` → `UP`
4. `docs/briefs/week-01.md`'yi aç ve oradan devam et

## Takıldığında
Bu klasörde Claude ile bir oturum aç ve sor: "Hafta 1, T1.3'te takıldım", "Hafta 1 sınavı", "Hafta 1 review".
Claude `CLAUDE.md` sayesinde planı, kuralları ve nerede olduğunu bilir. Çözüm değil ipucu verir, yolu gösterir.
