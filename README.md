# Ortaklar - Kişisel Bütçe ve Harcama Yönetimi Uygulaması

## Proje Tanımı
Bu proje, kullanıcıların gelir ve giderlerini takip edebilmelerini bütçelerini yönetebilmelerini ve harcama geçmişlerini analiz edebilmelerini sağlayan masaüstü tabanlı bir finansal yönetim uygulamasıdır.

## Ekip Üyeleri ve İş Bölümü 
- **Mahmut Berkay Kurtgöz**
- **Hakan Yılmaz**

Projemizde tüm ekip üyeleri Controller, Model ve Arayüz işlemlerinin tamamında ortak görev almaktadır. Görevler issues kısmında atanmıştır ve her bir ekip üyesine detaylı bir şekilde bilgilendirme yapılmıştır.

## Kullanılanlar
* **Dil:** Java
* **Arayüzü Programları:** JavaFX & Scene Builder
* **Veri Depolama:** Özelleştirilmiş Dosya Formatları
* **Geliştirme Araçları:** Eclipse, VS Code, Intellij İDEA, Git & GitHub

## Depo Klasör Yapısı
```text
PersonelBudget/
├── src/
│   ├── managers/        # İş mantığı, bağlı liste, yığın, ağaç ve bütçe yöneticisi sınıfları
│   ├── models/          # Kullanici, Kategori, Gelir, Gider ve OzelDinamikDizi sınıfları
│   ├── reports/         # Rapor, BildirimKuyrugu ve öncelik kuyruğu sınıfları
│   └── ui/              # JavaFX arayüz, AylikGrafik, FXML ve uygulama giriş sınıfları
│       └── images/      # Arayüz görselleri ve logolar
├── docs/                # Proje dokümantasyonu ve diyagramlar
└── README.md
```
## Temel Sınıf ve Düğüm Yapısı Taslağı

### Models
* `Kullanici` — `id`, `adSoyad`, `aylikButceLimiti`
* `Kategori` — `id`, `ad`, `tur`, `limitTutar`
* `Gelir` — `id`, `tutar`, `tarih`, `kategoriAdi`, `aciklama`
* `Gider` — `id`, `tutar`, `tarih`, `kategoriAdi`, `aciklama`
* `OzelDinamikDizi` — `dizi: Islem[]`, `elemanSayisi`, `ekle()`, `indekstenSil()`, `dosyayaKaydet()`, `dosyadanYukle()`

### Managers
* `Islem` — `id`, `tur`, `tutar`, `tarih`, `aciklama`
* `ListeDugumu` — `islem`, `onceki`, `sonraki`
* `IslemGecmisi` — `bas`, `son`, `boyut`, `siraliEkle()`, `sil()`, `bul()`, `diziyeCevir()`, `tersDiziyeCevir()`
* `YiginDugumu` — `islem`, `alt`
* `GeriAlmaYigini` — `ust`, `boyut`, `ekle()`, `cikar()`, `ustuGor()`, `bosMu()`
* `IslemGecmisiYoneticisi` — `gecmis`, `geriAlmaYigini`, `dosya`, `islemEkle()`, `geriAl()`
* `AgacDugumu` — `islem`, `sol`, `sag`
* `HarcamaAgaci` — `kok`, `ekle()`, `aralikFiltrele()`
* `ButceYoneticisi` — `kategoriLimitleri`, `kategoriHarcamalari`, `limitBelirle()`, `harcamaEkle()`, `harcamaCikar()`

### Reports
* `BildirimKuyrugu` — `front`, `rear`, `enqueue()`, `dequeue()`, `BildirimVarMi()`
* `Rapor` — `toplamGelir`, `toplamGider`, `bakiye`, `tasarrufOrani`, `enYuksekHarcamaKuyrugu`, `raporuHesapla()`, `enYuksek5HarcamayiGetir()`, `finansalUyariKontrolu()`

### UI
* `Uygulama` — JavaFX `Application` başlatıcı
* `ArayuzController` — FXML olay ve liste/grafik güncelleme yöneticisi
* `AylikGrafik` — 12 aylık gelir/gider eğri grafiği
* `Main` — Konsol menü ve test giriş noktası

```mermaid
classDiagram
    class Islem {
        -int id
        -String tur
        -double tutar
        -LocalDate tarih
        -String aciklama
        +idGetir() int
        +turGetir() String
        +tutarGetir() double
        +tarihGetir() LocalDate
        +aciklamaGetir() String
    }

    class ListeDugumu {
        +Islem islem
        +ListeDugumu onceki
        +ListeDugumu sonraki
    }

    class IslemGecmisi {
        -ListeDugumu bas
        -ListeDugumu son
        -int boyut
        +siraliEkle(Islem) void
        +sil(int) boolean
        +bul(int) Islem
        +diziyeCevir() Islem[]
        +tersDiziyeCevir() Islem[]
    }

    class YiginDugumu {
        +Islem islem
        +YiginDugumu alt
    }

    class GeriAlmaYigini {
        -YiginDugumu ust
        -int boyut
        +ekle(Islem) void
        +cikar() Islem
        +ustuGor() Islem
        +bosMu() boolean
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

    class ButceYoneticisi {
        -Map~String, Double~ kategoriLimitleri
        -Map~String, Double~ kategoriHarcamalari
        +limitBelirle(String, double) void
        +harcamaEkle(String, double, BildirimKuyrugu) void
        +harcamaCikar(String, double) void
    }

    class BildirimKuyrugu {
        +enqueue(String) void
        +dequeue() String
        +BildirimVarMi() boolean
    }

    class Rapor {
        -double toplamGelir
        -double toplamGider
        -double bakiye
        -double tasarrufOrani
        +raporuHesapla(IslemGecmisi) void
        +enYuksek5HarcamayiGetir() Islem[]
        +finansalUyariKontrolu(BildirimKuyrugu) void
    }

    ListeDugumu --> Islem
    IslemGecmisi --> ListeDugumu
    YiginDugumu --> Islem
    GeriAlmaYigini --> YiginDugumu
    AgacDugumu --> Islem
    HarcamaAgaci --> AgacDugumu
    ButceYoneticisi --> BildirimKuyrugu
    Rapor --> IslemGecmisi
    Rapor --> BildirimKuyrugu
```
