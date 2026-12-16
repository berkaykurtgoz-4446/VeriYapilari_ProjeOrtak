package managers;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

// Kullanıcı oturumunu ve hesap bazlı veri klasörlerini yöneten sınıf
public class OturumYonetimi {

    // Tüm kullanıcı klasörlerinin tutulacağı ana dizin adı
    private static final String ANA_KLASOR = "veriler";

    // O an oturum açmış kullanıcının adı (oturum yoksa null)
    private static String aktifKullanici = null;

    // Hazır veri yapısı yerine kullanılan özel bağlı liste düğümü
    private static class HesapDugumu {
        String hesapAdi;
        HesapDugumu sonraki;

        HesapDugumu(String hesapAdi, HesapDugumu sonraki) {
            this.hesapAdi = hesapAdi;
            this.sonraki = sonraki;
        }
    }

    // Uygulama açılışında ana klasörü oluşturur ve eski dosyaları taşır
    public static void baslat() {
        // Ana veri klasörü nesnesini hazırla
        File klasor = new File(ANA_KLASOR);
        if (!klasor.exists()) {
            // Klasör yoksa oluştur
            klasor.mkdirs();
        }
        // Kök dizinde kalan eski veri dosyalarını varsayılan hesaba aktar
        eskiVerileriTasi();
    }

    // Eski tekil veri dosyalarını "Ortak_Hesap" klasörüne taşır
    private static void eskiVerileriTasi() {
        // Taşınacak veri dosyalarının sabit dizisi
        String[] dosyalar = {"islemler.btc", "kumbaralar.btc", "butce_limitleri.btc"};
        boolean eskiVeriVar = false;

        // Kök dizinde en az bir eski dosyanın olup olmadığını kontrol et
        for (String d : dosyalar) {
            if (new File(d).exists()) {
                eskiVeriVar = true;
                break;
            }
        }

        // Eski veri bulunduysa ortak hesabı aç ve dosyaları taşı
        if (eskiVeriVar) {
            hesapOlustur("Ortak_Hesap");
            for (String d : dosyalar) {
                File kaynak = new File(d);
                if (kaynak.exists()) {
                    try {
                        // Mevcut dosyayı hedef klasörün içine taşı (varsa üzerine yaz)
                        Files.move(
                                kaynak.toPath(),
                                Paths.get(ANA_KLASOR, "Ortak_Hesap", d),
                                StandardCopyOption.REPLACE_EXISTING
                        );
                    } catch (IOException e) {
                        // Taşıma sırasında oluşan hatayı yazdır
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // Kayıtlı kullanıcı hesaplarını özel bağlı liste üzerinden okuyup diziye çevirir
    public static String[] kayitliHesaplariGetir() {
        // Bağlı listenin başı ve eleman sayacı
        HesapDugumu bas = null;
        int adet = 0;

        File klasor = new File(ANA_KLASOR);
        File[] altKlasorler = klasor.listFiles(File::isDirectory);

        if (altKlasorler != null) {
            // Her klasör adını bağlı listenin başına ekle
            for (File f : altKlasorler) {
                bas = new HesapDugumu(f.getName(), bas);
                adet++;
            }
        }

        // Bağlı listedeki düğümleri sırayla sabit boyutlu String dizisine aktar
        String[] hesaplar = new String[adet];
        HesapDugumu gezgin = bas;
        int i = adet - 1;
        while (gezgin != null) {
            hesaplar[i] = gezgin.hesapAdi;
            gezgin = gezgin.sonraki;
            i--;
        }

        return hesaplar;
    }

    // Yeni kullanıcı hesabı ve boş veri dosyalarını oluşturur
    public static boolean hesapOlustur(String kullaniciAdi) {
        // Geçersiz karakterleri temizleyerek güvenli klasör adı üret
        String temizAd = kullaniciAdi.trim().replaceAll("[^a-zA-Z0-9_çğıöşüÇĞİÖŞÜ]", "_");
        if (temizAd.isEmpty()) {
            return false;
        }

        File hesapKlasoru = new File(ANA_KLASOR, temizAd);
        if (!hesapKlasoru.exists()) {
            // Kullanıcı klasörünü oluştur
            hesapKlasoru.mkdirs();
            try {
                // Kullanıcıya ait boş veri dosyalarını aç
                new File(hesapKlasoru, "islemler.btc").createNewFile();
                new File(hesapKlasoru, "kumbaralar.btc").createNewFile();
                new File(hesapKlasoru, "butce_limitleri.btc").createNewFile();
                return true;
            } catch (IOException e) {
                // Dosya oluşturma hatasını yazdır
                e.printStackTrace();
                return false;
            }
        }
        // Aynı isimde hesap zaten varsa false döndür
        return false;
    }

    // Seçilen kullanıcıyı aktif oturum olarak kaydeder
    public static void girisYap(String kullaniciAdi) {
        aktifKullanici = kullaniciAdi;
    }

    // Aktif oturumu kapatır
    public static void cikisYap() {
        aktifKullanici = null;
    }

    // O an giriş yapmış kullanıcı adını döndürür
    public static String getAktifKullanici() {
        return aktifKullanici;
    }

    // Aktif kullanıcıya göre ilgili veri dosyasının tam yolunu üretir
    public static String getDosyaYolu(String dosyaAdi) {
        // Oturum açılmadıysa doğrudan dosya adını döndür
        if (aktifKullanici == null) {
            return dosyaAdi;
        }
        // Örn: veriler/kullaniciAdi/islemler.btc
        return ANA_KLASOR + File.separator + aktifKullanici + File.separator + dosyaAdi;
    }
    
    public static boolean profilAdiGuncelle(String yeniKullaniciAdi) {
        if (aktifKullanici == null || yeniKullaniciAdi == null) {
            return false;
        }

        String temizAd = yeniKullaniciAdi.trim().replaceAll("[^a-zA-Z0-9_çğıöşüÇĞİÖŞÜ]", "_");
        if (temizAd.isEmpty()) {
            return false;
        }

        // Aynı isim girildiyse değişiklik gerekmez
        if (temizAd.equals(aktifKullanici)) {
            return true;
        }

        File eskiKlasor = new File(ANA_KLASOR, aktifKullanici);
        File yeniKlasor = new File(ANA_KLASOR, temizAd);

        // Hedef hesap klasörü zaten varsa çakışmayı önle
        if (yeniKlasor.exists()) {
            return false;
        }

        if (eskiKlasor.exists()) {
            try {
                Files.move(eskiKlasor.toPath(), yeniKlasor.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        } else {
            // Eski klasör yoksa yeni hesap klasörü ve dosyalarını oluştur
            if (!hesapOlustur(temizAd)) {
                return false;
            }
        }

        aktifKullanici = temizAd;
        return true;
    }
}