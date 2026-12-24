# Ortaklar — Kişisel Bütçe ve Harcama Yönetimi Uygulaması

**Ortaklar**, kullanıcıların günlük gelir ve giderlerini kolayca kaydetmelerini, kategori bazlı harcama limitleri belirlemelerini ve kumbara hedefleri oluşturarak birikimlerini takip etmelerini sağlayan JavaFX tabanlı bir masaüstü finans uygulamasıdır.

---

## Ekip Üyeleri ve İş Bölümü

| Ekip Üyesi | GitHub | Sorumluluk Alanları ve Geliştirilen Dosyalar |
| :--- | :--- | :--- |
| **Hakan Yılmaz** | `@hakany225` | **Veri Yapıları ve İşlem/Kumbara Yönetimi:** `Islem`, `IslemDosyasi`, `ListeDugumu`, `IslemGecmisi`, `YiginDugumu`, `GeriAlmaYigini`, `IslemGecmisiYoneticisi`, `Siralayici`, `OnekDugumu`, `OnekAgaci`, `Kumbara`, `KumbaraYoneticisi`, `TestYapilari`<br>**Arayüz ve Stil:** `Uygulama`, `ArayuzController`, `kbhts.fxml`, `AylikGrafik`, `Kavanoz`, `Kategoriler`, `PencereStili`, `tema.css` |
| **Mahmut Berkay Kurtgöz** | `@berkaykurtgoz-4446` | **Ağaç/Tablo/Kuyruk Yapıları, Bütçe ve Raporlama Mantığı:** `AgacDugumu`, `HarcamaAgaci`, `KategoriTablosu`, `ButceYoneticisi`, `OturumYonetimi`, `OzelDinamikDizi`, `BildirimKuyrugu`, `OncelikKuyrugu`, `Rapor`, `BildirimPaneli`<br>**Controller, FXML ve Dokümantasyon:** `ButceController`, `RaporController`, `AyarlarController`, `LoginController`, `butce.fxml`, `raporlar.fxml`, `ayarlar.fxml`, `LoginView.fxml`, `README.md` |

---

## Kullanılan Teknolojiler ve Mimari/Kod Düzeni

- **Dil ve Arayüz Teknolojisi:** Java 21, JavaFX ve Scene Builder (FXML arayüz dosyaları ve `tema.css` ile özel görsel stil)
- **Geliştirme Ortamları (IDE):** IntelliJ IDEA, Eclipse ve Git&Github
- **Paket ve Dizin Düzeni:**
  - `src/managers`: İşlem, bütçe, kumbara, oturum ve veri yapısı yöneticileri (`Islem`, `IslemDosyasi`, `ButceYoneticisi`, `KumbaraYoneticisi`, `OturumYonetimi`, `IslemGecmisi`, `GeriAlmaYigini`, `HarcamaAgaci`, `KategoriTablosu`, `OnekAgaci`, `Siralayici`, `TestYapilari` vb.)
  - `src/models`: Temel/özel veri yapıları (`OzelDinamikDizi`)
  - `src/reports`: Raporlama ve kuyruk yapıları (`Rapor`, `BildirimKuyrugu`, `OncelikKuyrugu`)
  - `src/ui`: JavaFX başlangıç ve kontrol sınıfları (`Uygulama`, `ArayuzController`, `ButceController`, `RaporController`, `AyarlarController`, `LoginController`), görsel bileşenler (`AylikGrafik`, `Kavanoz`, `Kategoriler`, `BildirimPaneli`, `PencereStili`), `.fxml` ekranları, `tema.css` ve `images/` klasörü
  - `veriler/Ortak_Hesap/`: Hesap verilerinin tutulduğu dosyalar (`islemler.btc`, `kumbaralar.btc`, `butce_limitleri.btc`)
  - Kök dizin: `ayarlar.cfg`, `.gitignore`, `README.md`
- **Kod Düzeni Yaklaşımı:** Arayüz (`ui`), iş mantığı/yöneticiler (`managers`), rapor/kuyruk yapısı (`reports`) ve veri yapıları ayrı paketlerde toplanarak sorumluluk ayrımı sağlanmıştır.

---

## Kurulum ve Çalıştırma Adımları

1. **Gereksinimler:**
   - **JDK 21** (Java 21)
   - **JavaFX 21 SDK** (`javafx-sdk-21.0.2` ve istenirse FXML düzenleme için Scene Builder)
   - **IDE:** Eclipse veya IntelliJ IDEA
2. **Projeyi Alma:**
   - Depoyu klonlayın veya ZIP olarak indirip IDE'ye aktarın.
   - `src` klasörünün kaynak (source) klasörü olarak tanımlı olduğundan emin olun.
3. **JavaFX SDK ve VM Options Ayarı:**
   - JavaFX SDK'nın `lib` klasör yolunu kendi sisteminizdeki yola göre düzenleyerek IDE'deki çalıştırma ayarlarında **VM options** alanına şu satırı ekleyin:
     ```text
     --module-path "C:\Java\javafx-sdk-21.0.2\lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics
     ```
4. **Çalıştırma:**
   - Ayrı bir başlatıcı sınıf bulunmamaktadır; uygulama doğrudan **`ui.Uygulama`** sınıfı üzerinden başlatılır (`main` metodu `Uygulama` içerisindedir).

---

## Temel İşlevler, CRUD İşlemleri ve İşlem Kısıtları 

### Temel İşlevler
- **Gelir-Gider ve İşlem Yönetimi:** Gelir/gider kayıtlarının oluşturulması, listelenmesi, düzenlenmesi, silinmesi ve son işlemlerin geri alınması (`Islem`, `IslemGecmisi`, `IslemGecmisiYoneticisi`, `GeriAlmaYigini`, `ArayuzController`).
- **Bütçe Limitleri:** Kategori bazlı bütçe limitlerinin tanımlanması, takibi ve kontrolü (`ButceYoneticisi`, `ButceController`, `butce.fxml`).
- **Kumbara Takibi:** Birikim kumbaralarının oluşturulması, hedef/bakiye takibi ve para yatırma/çekme işlemleri (`Kumbara`, `KumbaraYoneticisi`, `Kavanoz`).
- **Aylık Grafik ve Raporlama:** Aylık harcama/finansal grafikler ile özet raporların oluşturulması ve görüntülenmesi (`AylikGrafik`, `Rapor`, `RaporController`, `raporlar.fxml`).
- **Bildirimler:** Önemli uyarı ve bilgilendirmelerin kuyruk mantığıyla yönetilmesi ve arayüzde gösterilmesi (`BildirimKuyrugu`, `OncelikKuyrugu`, `BildirimPaneli`).
- **Oturum ve Ayarlar:** Kullanıcı oturumu ve uygulama tercihlerinin yönetilmesi (`OturumYonetimi`, `AyarlarController`, `ayarlar.fxml`, `LoginController`, `LoginView.fxml`, `ayarlar.cfg`).

### CRUD İşlemleri
- **İşlem Kayıtları:** Yeni işlem ekleme (Create), işlem geçmişini/kayıtları okuma ve listeleme (Read), mevcut işlemi güncelleme (Update) ve işlem silme / geri alma (Delete).
- **Bütçe Limitleri:** Yeni bütçe limiti oluşturma (Create), tanımlı limitleri görüntüleme (Read), limit tutarını güncelleme (Update) ve limiti silme/kaldırma (Delete).
- **Kumbaralar:** Yeni kumbara oluşturma (Create), kumbara bilgilerini ve bakiyesini görüntüleme (Read), para ekleme/çekme ile bakiyeyi güncelleme (Update) ve kumbarayı silme (Delete).

### Validation ve İşlem Kısıtları
- **Tutar Doğrulaması:** Sıfır veya negatif tutar girişlerinin engellenmesi; geçerli sayısal tutar kontrolü.
- **Zorunlu Alan Kontrolleri:** Gerekli metin, kategori veya tutar alanlarının boş bırakılmasının önlenmesi.
- **Kumbara Bakiye Kısıtı:** Kumbara bakiyesinin yetersiz olduğu durumlarda fazla tutarda çekim/işlem yapılmasının engellenmesi.
- **Bütçe Limit Kontrolü:** Kategori bazlı harcamalarda doluluk oranı `(harcanan / limit) * 100` formülüyle hesaplanır; oran **%80'in üzerine çıktığında** bütçe limit barı **turuncu** uyarı rengine döner ve **%100'ün üzerine çıktığında** limit aşımı göstergesi olarak bar **kırmızı** olur diğer tüm durumlarda bar **yeşil** olur.
---

## Veri Yapıları Tablosu ve Tercih Gerekçeleri

| Veri Yapısı | Projede Kullanılan Sınıflar | Kullanıldığı İşlem / Modül | Neden Tercih Edildi? |
| :--- | :--- | :--- | :--- |
| **Çift Yönlü Bağlı Liste** | `IslemGecmisi`, `ListeDugumu` | Gelir ve gider işlem kayıtlarının tutulması | Sürekli ekleme ve silme işlemlerinde sabit dizi kapasitesine takılmadan dinamik düğüm bağlantılarıyla esnek yönetim sağlaması |
| **Yığın (Stack — LIFO)** | `GeriAlmaYigini`, `YiginDugumu` | Son yapılan işlemin geri alınması (*Undo*) | En son gerçekleştirilen işlemin en önce geri alınabilmesi için *Son Giren İlk Çıkar (LIFO)* prensibinin doğrudan çözüm sunması |
| **Kuyruk (Queue — FIFO)** | `BildirimKuyrugu` | Genel uygulama bildirimlerinin sıralı gösterimi | Bildirimlerin oluşturulma sırasını koruyarak *İlk Giren İlk Çıkar (FIFO)* düzeninde kullanıcıya sunulması |
| **Öncelik Kuyruğu (Priority Queue)** | `OncelikKuyrugu` | Kritik bütçe limiti ve acil uyarıların yönetimi | Yüksek öncelikli uyarıların (ör. %80 turuncu ve %100 kırmızı bütçe aşımı) normal bildirimlerin önüne geçerek anında ele alınması |
| **Ağaç Yapısı (Tree)** | `HarcamaAgaci`, `AgacDugumu` | Kategori ve alt kırılım bazlı harcama organizasyonu | Harcamaların hiyerarşik düzende gruplanması, toplamların kategori bazında izlenmesi ve raporlanması |
| **Önek Ağacı (Trie)** | `OnekAgaci`, `OnekDugumu` | Kategori veya kayıt isimlerinde hızlı önek araması | Yazılan ilk harflere göre eşleşen kayıt ve kategorilere hızlı erişim ve otomatik tamamlama/filtreleme kolaylığı |
| **Özel Tablo / Eşleme Yapısı** | `KategoriTablosu` | Kategori bazlı veri ve limit eşleştirmeleri | Kategori anahtarları üzerinden ilgili limit ve harcama değerlerine düzenli ve hızlı erişim sağlaması |
| **Doğrudan Adresli Sayıcı Dizisi** | `Kumbara` | Kumbaradaki madeni ve kâğıt para adetlerinin tutulması | `DEGERLER` dizisindeki sıralara karşılık gelen `adetler` kutularına doğrudan indis üzerinden `O(1)` erişimle para ekleme/sayma sağlaması |
| **Özel Dinamik Dizi** | `OzelDinamikDizi` | Boyutu çalışma zamanında değişen kayıt listeleri | Sabit boyutlu dizilerin kapasite sınırını aşmak ve gerektiğinde belleği otomatik genişleterek verileri saklamak |
| **Sıralama Yapısı / Algoritmaları** | `Siralayici` | İşlem kayıtlarının tarih, tutar veya kategoriye göre sıralanması | Kullanıcıya geçmiş kayıtları farklı ölçütlere göre düzenli ve okunabilir biçimde sunmak |

---

## Temel Sınıf ve Düğüm Yapıları (UML Taslağı)

### Temel Sınıflar ve Düğümler
- **`Islem`:** `id`, `tur` (gelir/gider), `tutar`, `tarih`, `kategori`, `aciklama` alanlarını taşır; dosya kaydı için satır üretir.
- **`Kumbara`:** `ad` ve `DEGERLER` (`{1, 5, 10, 20, 50, 100, 200, 500, 1000}`) dizisine karşılık gelen `adetler` sayıcı dizisiyle madeni/kâğıt para adetlerini, toplam TL tutarını ve parça sayısını yönetir.
- **`Rapor`:** `toplamGelir`, `toplamGider`, `bakiye` ve `tasarrufOrani` alanlarıyla finansal özetleri ve en yüksek harcamaları üretir.
- **`ListeDugumu` (`IslemGecmisi`):** Çift yönlü bağlı liste düğümüdür (`islem`, `onceki`, `sonraki`).
- **`YiginDugumu` (`GeriAlmaYigini`):** LIFO geri alma/ileri alma işlemleri için düğümdür (`islem`, `islemTuru`, `alt`).
- **`AgacDugumu` (`HarcamaAgaci`):** Harcama ağacı düğümüdür (`islem`, `sol`, `sag`).
- **`OnekDugumu` (`OnekAgaci`):** İlk çocuk - kardeş bağlantılı önek ağacı düğümüdür (`harf`, `ilkCocuk`, `kardes`, `kelimeSonu`, `aciklama`, `kullanim`).

```mermaid
classDiagram
    class Islem {
        -int id
        -String tur
        -double tutar
        -LocalDate tarih
        -String kategori
        -String aciklama
        +dosyaSatirinaCevir() String
    }
    class Kumbara {
        +int[] DEGERLER
        -String ad
        -int[] adetler
        +adGetir() String
        +paraAt(int) void
        +toplam() int
        +paraSayisi() int
    }
    class ListeDugumu {
        +Islem islem
        +ListeDugumu onceki
        +ListeDugumu sonraki
    }
    class IslemGecmisi {
        -ListeDugumu bas
        -ListeDugumu son
        +siraliEkle(Islem) void
        +sil(int) boolean
        +bul(int) Islem
        +diziyeCevir() Islem[]
        +tersDiziyeCevir() Islem[]
    }
    class YiginDugumu {
        +Islem islem
        +String islemTuru
        +YiginDugumu alt
    }
    class GeriAlmaYigini {
        -YiginDugumu ust
        +ekle(Islem, String) void
        +cikar() Islem
        +ustuGor() Islem
    }
    class IslemGecmisiYoneticisi {
        +islemEkle() Islem
        +islemSil(int) Islem
        +islemGuncelle() Islem
        +geriAl() Islem
        +ileriAl() Islem
    }
    class AgacDugumu {
        +Islem islem
        +AgacDugumu sol
        +AgacDugumu sag
    }
    class HarcamaAgaci {
        -AgacDugumu kok
        +ekle(Islem) void
        +aralikFiltrele(double, double) Islem[]
    }
    class OnekDugumu {
        +char harf
        +OnekDugumu ilkCocuk
        +OnekDugumu kardes
        +boolean kelimeSonu
        +String aciklama
        +int kullanim
    }
    class OnekAgaci {
        -OnekDugumu kok
        +ekle(String) void
        +oneriler(String, int) String[]
    }
    class KategoriTablosu {
        +koy(String, double) void
        +getirVeyaVarsayilan(String, double) double
        +sil(String) boolean
    }
    class ButceYoneticisi {
        -KategoriTablosu kategoriLimitleri
        -KategoriTablosu kategoriHarcamalari
        -KategoriTablosu silinenKategoriler
        +limitBelirle(String, double) void
        +harcamaEkle(String, double, BildirimKuyrugu) void
    }
    class BildirimKuyrugu {
        -Dugum bas
        -Dugum son
        +enqueue(String) boolean
        +dequeue() String
    }
    class OncelikKuyrugu {
        +ekle(Islem) void
        +cikar() Islem
    }
    class Rapor {
        -double toplamGelir
        -double toplamGider
        -double bakiye
        -double tasarrufOrani
        -OncelikKuyrugu enYuksekHarcamaKuyrugu
        +raporuHesapla(IslemGecmisi) void
        +enYuksek5HarcamayiGetir() Islem[]
    }

    IslemGecmisiYoneticisi --> IslemGecmisi
    IslemGecmisiYoneticisi --> GeriAlmaYigini
    IslemGecmisi --> ListeDugumu
    ListeDugumu --> Islem
    GeriAlmaYigini --> YiginDugumu
    HarcamaAgaci --> AgacDugumu
    OnekAgaci --> OnekDugumu
    ButceYoneticisi --> KategoriTablosu
    ButceYoneticisi --> BildirimKuyrugu
    Rapor --> IslemGecmisi
    Rapor --> OncelikKuyrugu
    Rapor --> BildirimKuyrugu
```

---

## Örnek Veri Dosyaları ve Dosya Biçimleri

Veri dosyaları varsayılan olarak `veriler/Ortak_Hesap/` dizini altında noktalı virgül (`;`) ayraçlı metin biçiminde tutulmaktadır.

### 1. `butce_limitleri.btc`
- **Biçim:** `Kategori;LimitTutari`
```text
Kira;15000.0
Market;8000.0
Fatura;9000.0
Ulaşım;9000.0
Yeme-içme;5000.0
Sağlık;0.0
Eğlence;9999.0
Eğitim;0.0
Diğer;0.0
```

### 2. `islemler.btc`
- **Biçim:** `Id;Tur;Tutar;Tarih;Kategori;Aciklama`
```text
1;GELIR;100000.0;2026-12-15;Maaş;
2;GIDER;20000.0;2026-12-15;Kira;
3;GIDER;5000.0;2026-12-15;Market;
4;GIDER;5000.0;2026-12-15;Fatura;
5;GIDER;8000.0;2026-12-15;Ulaşım;
6;GIDER;5000.0;2026-12-15;Yeme-içme;
8;GIDER;5000.0;2026-12-16;Eğlence;
9;GIDER;2000.0;2026-12-16;Eğlence;
10;GIDER;3000.0;2026-12-16;Eğlence;
7;GELIR;100000.0;2027-01-12;Maaş;
```

### 3. `kumbaralar.btc`
- **Biçim:** `KumbaraAdi;Adet_1TL;Adet_5TL;Adet_10TL;Adet_20TL;Adet_50TL;Adet_100TL;Adet_200TL;Adet_500TL;Adet_1000TL`
```text
Ev;2;1;2;2;2;3;1;3;9
Araba;0;0;0;0;3;3;5;6;10
Bilgisayar;3;3;3;3;2;3;3;3;3
Proje;1;1;1;1;1;1;1;1;1
```

---

## Yapay Zekâ Kullanım Beyanı

Geliştirme ve dokümantasyon sürecinde **Gemini** ve **Claude** araçlarından destek alınmıştır:
- **Kullanılan Araçlar:** Gemini ve Claude
- **Kullanım Amaçları:** Hata ayıklama, mimari/tasarım fikir alışverişi ve dokümantasyon düzenleme
- **Kullanıldığı Bölümler:** Kod geliştirme sırasındaki hata analizleri, özellik/veri yapısı kurgularına dair fikir alışverişi ve bu `README.md` dokümanının yapılandırılması

## Ortaklar Bütçe - Arayüz Görselleri

<img width="1917" height="1013" alt="Ekran görüntüsü 2026-12-24 185713" src="https://github.com/user-attachments/assets/8084a6ff-04d8-4e68-9cda-1d0afccc8ba6" />
<img width="1917" height="1017" alt="Ekran görüntüsü 2026-12-24 185735" src="https://github.com/user-attachments/assets/f61c110c-f687-4946-9b04-ab40bf4a8eab" />
<img width="1917" height="1016" alt="Ekran görüntüsü 2026-12-24 185745" src="https://github.com/user-attachments/assets/f226c059-306b-4350-832f-7de49d83c274" />
<img width="1917" height="1020" alt="Ekran görüntüsü 2026-12-24 185753" src="https://github.com/user-attachments/assets/5d627b82-5f3f-45c4-b117-719e982fe503" />
<img width="1917" height="1018" alt="Ekran görüntüsü 2026-12-24 185802" src="https://github.com/user-attachments/assets/a2be3d9e-f54f-47bb-b1a4-33d50c1689bd" />





