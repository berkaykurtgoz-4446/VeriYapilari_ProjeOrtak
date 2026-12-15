# Ortaklar — Kişisel Bütçe ve Harcama Yönetimi Uygulaması

**Kısa Tanım:** Kullanıcı/hesap bazlı gelir-gider kaydı, kategori bütçe takibi, kumbara yönetimi ve finansal raporlama sunan JavaFX masaüstü uygulaması.  
**Ekip Üyeleri:** Mahmut Berkay Kurtgöz, Hakan Yılmaz  
**Teknolojiler:** Java 21, JavaFX (FXML, Scene Builder, Canvas, CSS), özel metin tabanlı dosya formatları (`.btc`, `.txt`, `.cfg`)

---

## Temel İşlevler

1. **Hesap ve Oturum Yönetimi:** Çoklu kullanıcı klasörleri (`veriler/<hesap>/`), hesap oluşturma, hesap değiştirme ve eski verilerin `Ortak_Hesap` klasörüne taşınması.
2. **İşlem CRUD, Arama ve Sıralama:** Gelir/gider ekleme, güncelleme, silme, ID ile arama, çoklu filtreleme (açıklama, tür, kategori, tarih, tutar aralığı) ve kararlı Merge Sort sıralama.
3. **Geri Al / İleri Al (Undo / Redo):** Son ekleme, silme ve güncelleme işlemlerini `islemler.btc` ile senkron geri alma ve tekrar uygulama.
4. **Bütçe ve Limit Takibi:** Kategori bazlı aylık limit belirleme, doluluk/aşım kontrolü, işlemi olmayan kategoriyi silme ve `butce_limitleri.txt` kalıcılığı.
5. **Kumbara Yönetimi:** 1–1000 TL kupür sayımı, kavanoz çizimi, toplamın genel bakiyeden düşülmesi ve kırma sırasında sıralı sayım.
6. **Raporlama ve Bildirimler:** Toplam gelir/gider, net bakiye, tasarruf oranı, en yüksek 5 gider, aylık kategori karşılaştırması ve mükerrer engelli bildirim kuyruğu.

---

## Kurulum ve Çalıştırma

- **JDK:** Java 21
- **Arayüz SDK:** JavaFX 21 (`javafx.controls`, `javafx.fxml`, `javafx.graphics`)
- **Giriş Sınıfı:** `ui.Uygulama` (önce `LoginView.fxml`, ardından `kbhts.fxml`)

### Komut Satırı

javac --module-path /path/to/javafx-sdk-21/lib --add-modules javafx.controls,javafx.fxml -d out $(find src -name "*.java")
cp -r src/ui/*.fxml src/ui/tema.css src/ui/images out/ui/

java --module-path /path/to/javafx-sdk-21/lib \
     --add-modules javafx.controls,javafx.fxml \
     -cp out \
     ui.Uygulama

### IDE VM Options (Eclipse / IntelliJ IDEA / VS Code)

--module-path "PATH_TO_JAVAFX_SDK_21\lib" --add-modules javafx.controls,javafx.fxml

### Konsol Testi

java -cp out managers.TestYapilari

---

## Depo ve Paket Yapısı

src/
├── managers/
│   ├── AgacDugumu.java
│   ├── ButceYoneticisi.java
│   ├── GeriAlmaYigini.java
│   ├── HarcamaAgaci.java
│   ├── Islem.java
│   ├── IslemDosyasi.java
│   ├── IslemGecmisi.java
│   ├── IslemGecmisiYoneticisi.java
│   ├── KategoriTablosu.java
│   ├── Kumbara.java
│   ├── KumbaraYoneticisi.java
│   ├── ListeDugumu.java
│   ├── OnekAgaci.java
│   ├── OnekDugumu.java
│   ├── OturumYonetimi.java
│   ├── Siralayici.java
│   ├── TestYapilari.java
│   └── YiginDugumu.java
├── models/
│   └── OzelDinamikDizi.java
├── reports/
│   ├── BildirimKuyrugu.java
│   ├── OncelikKuyrugu.java
│   └── Rapor.java
└── ui/
    ├── Uygulama.java
    ├── LoginController.java
    ├── ArayuzController.java
    ├── ButceController.java
    ├── RaporController.java
    ├── AyarlarController.java
    ├── AylikGrafik.java
    ├── BildirimPaneli.java
    ├── Kategoriler.java
    ├── Kavanoz.java
    ├── LoginView.fxml
    ├── kbhts.fxml
    ├── butce.fxml
    ├── raporlar.fxml
    ├── ayarlar.fxml
    ├── tema.css
    └── images/

---

## Veri Yapıları ve Algoritmalar

| İşlev | Kullanılan Yapı / Düğüm | Tercih Nedeni |
| :--- | :--- | :--- |
| İşlem geçmişi ve tarih sırası | Çift Yönlü Bağlı Liste (`IslemGecmisi`, `ListeDugumu`) | `bas`/`son` üzerinden ileri-geri tarama ve tarihe göre sıralı ekleme. |
| Geri al / ileri al | Yığın / LIFO (`GeriAlmaYigini`, `YiginDugumu`) | Son işlemi `O(1)` çıkarıp ikinci yığınla Redo zinciri kurma. |
| Tutar aralığı filtreleme | İkili Arama Ağacı (`HarcamaAgaci`, `AgacDugumu`) | `min–max` aralığındaki kayıtları inorder mantığıyla toplama. |
| Açıklama önerileri | Önek Ağacı / Trie (`OnekAgaci`, `OnekDugumu`) | Ön eke göre sık kullanılan açıklamaları harf bazlı daraltma. |
| Kategori limit/harcama/silme | Özel Hash Tablosu (`KategoriTablosu`) | Türkçe normalize anahtar, ayrı zincirleme ve `0.75` yük faktöründe yeniden hashleme. |
| Aylık karşılaştırma ve kumbara listesi | Dinamik Dizi (`OzelDinamikDizi`, `KumbaraYoneticisi`) | Eleman sayısı dinamik artarken 2 kat büyüyen dizi. |
| Kupür sayımı ve kırma sayacı | Doğrudan Adresli Dizi (`Kumbara.adetler`) | 9 sabit kupür için `O(1)` sayaç ve sıralı sayım. |
| En yüksek 5 harcama | Max-Heap (`OncelikKuyrugu` -> `Rapor`) | En büyük giderleri `O(log n)` ile çekme. |
| Uyarı akışı | FIFO Kuyruk + Tekrar Tamponu (`BildirimKuyrugu`) | Sıralı bildirim tüketimi ve mükerrer uyarı engeli. |
| Tutar ve açıklama sıralama | Merge Sort (`Siralayici`) | Her durumda `O(n log n)` ve kararlı (Türkçe `Collator`) sıralama. |

---

## Örnek Veri Dosyaları ve Biçimleri

Açılışta `veriler/` oluşturulur; kök dizinde eski dosyalar varsa `veriler/Ortak_Hesap/` altına taşınır. Kullanıcı verileri `veriler/<kullaniciAdi>/` altında, ayarlar kök dizinde `ayarlar.cfg` içinde saklanır.

### `islemler.btc` (`id;tur;tutar;tarih;kategori;aciklama`)

1;GELIR;25000.0;2026-12-01;Maaş;Aylık maaş
2;GIDER;1250.5;2026-12-05;Market;Haftalık alışveriş
3;GIDER;8500.0;2026-12-02;Kira;Ev kirası

### `kumbaralar.btc` (`ad;1TL;5TL;10TL;20TL;50TL;100TL;200TL;500TL;1000TL`)

Tatil;2;1;3;0;2;1;0;0;0
Acil;0;0;0;1;1;2;0;0;0

### `butce_limitleri.txt` (`kategori;limit`)

Kira;10000.0
Market;4000.0
Yeme-içme;2000.0

### `ayarlar.cfg`

limitDosyasi=butce_limitleri.txt
limitEsigi=80
tasarrufHedefi=10
cikistaKaydet=true

---

## Temel Sınıf ve Düğüm Taslağı (UML)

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
