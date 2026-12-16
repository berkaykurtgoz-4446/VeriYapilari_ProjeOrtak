package ui;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import managers.OturumYonetimi;

// ayarlar ekranini ve cikis onayini yoneten sinif
public class AyarlarController {

    private static final String AYAR_DOSYASI = "ayarlar.cfg";
    
    @FXML private TextField limitDosyasiAlani;
    @FXML private TextField limitEsigiAlani;
    @FXML private TextField tasarrufHedefiAlani;
    @FXML private CheckBox cikistaKaydetKutusu;
    @FXML private Label durumEtiketi;
    @FXML private Label aktifKullaniciEtiketi;
    @FXML private TextField kullaniciAdiAlani;
    @FXML private Label hesapDurumEtiketi;
    
    private Runnable cikisOncesiKaydet;
    private Runnable onHesapDegistir;

    // ekran acilinca varsayilanlari koyup varsa dosyadan okuyorum
    @FXML
    public void initialize() {
        limitDosyasiAlani.setText("butce_limitleri.btc");
        limitEsigiAlani.setText("80");
        tasarrufHedefiAlani.setText("10");
        ayarlariYukle();
    
        // giris yapilan hesabin adi hesap bilgileri kartinda gorunsun ve kutuya gelsin
        String aktif = OturumYonetimi.getAktifKullanici();
        if (aktif != null) {
            aktifKullaniciEtiketi.setText("Aktif Hesap: " + aktif);
            if (kullaniciAdiAlani != null && kullaniciAdiAlani.getText().isEmpty()) {
                kullaniciAdiAlani.setText(aktif);
            }
        } 
    }
    
    //giriş ekranına dönüş ve hesap değiştirme akışı 
    public void hesapDegistirKancasiBagla(Runnable kanca) {
        this.onHesapDegistir = kanca;
    }
    
    private java.util.function.Consumer<String> onProfilGuncellendi;

    public void profilGuncellendiKancasiBagla(java.util.function.Consumer<String> kanca) {
        this.onProfilGuncellendi = kanca;
    }

    // ana pencere isterse cikista kendi kaydetme metodunu baglayabilir
    public void cikisKancasiBagla(Runnable kaydetMetodu) {
        this.cikisOncesiKaydet = kaydetMetodu;
    }

    // alanlari basit bir key=value(anahtar=deger) dosyasina yaziyorum
    @FXML
    public void kaydetTiklandi() {
        File dosya = new File(AYAR_DOSYASI);
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
            yazici.write("limitDosyasi=" + limitDosyasiAlani.getText().trim());
            yazici.newLine();
            yazici.write("limitEsigi=" + limitEsigiAlani.getText().trim());
            yazici.newLine();
            yazici.write("tasarrufHedefi=" + tasarrufHedefiAlani.getText().trim());
            yazici.newLine();
            yazici.write("cikistaKaydet=" + cikistaKaydetKutusu.isSelected());
            yazici.newLine();
            durumEtiketi.setStyle("-fx-text-fill: #067647;");
            durumEtiketi.setText("Ayarlar kaydedildi.");
        } catch (IOException e) {
            durumEtiketi.setStyle("-fx-text-fill: #D92D20;");
            durumEtiketi.setText("Kaydedilemedi: " + e.getMessage());
        }
    }
    // kodda 80 sabit kalmasin diye ayarlar ekranindan oran cekiyorum
    public double limitEsigiOraniGetir() {
        try {
            double deger = Double.parseDouble(limitEsigiAlani.getText().trim().replace(',', '.'));
            return Math.max(0.0, Math.min(1.0, deger / 100.0));
        } catch (Exception e) {
            return 0.80; // gecersiz giriste varsayilan esik
        }
    }

    // tasarruf hedefini de sabit 10 yerine buradan aliyorum
    public double tasarrufHedefiGetir() {
        try {
            return Double.parseDouble(tasarrufHedefiAlani.getText().trim().replace(',', '.'));
        } catch (Exception e) {
            return 10.0; // gecersiz giriste varsayilan hedef
        }
    }

    // ayarlar kaydedilince butce yoneticisinin esigini aninda guncelliyorum
    public void esigiButceyeUygula(managers.ButceYoneticisi butceYoneticisi) {
        if (butceYoneticisi != null) {
            butceYoneticisi.uyariEsigiAyarla(limitEsigiOraniGetir());
        }
    }

    // cikis butonuna basilinca onay alip uygulamayi kapatir
    @FXML
    public void cikisTiklandi() {
        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("Çıkış");
        onay.setHeaderText("Uygulamadan çıkmak istiyor musun?");
        onay.setContentText(cikistaKaydetKutusu.isSelected()
                ? "Çıkmadan önce kayıt işlemi çalıştırılacak."
                : "Kaydedilmemiş değişiklikler kalabilir.");
        PencereStili.susle(onay, durumEtiketi, "?", "pencere-ikon-soru"); // genel bakistaki pencerelerle ayni gorunum
        ((javafx.scene.control.Button) onay.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Vazgeç");

        Optional<ButtonType> secim = onay.showAndWait();
        if (secim.isPresent() && secim.get() == ButtonType.OK) {
            if (cikistaKaydetKutusu.isSelected() && cikisOncesiKaydet != null) {
                cikisOncesiKaydet.run();
            }
            if (durumEtiketi != null && durumEtiketi.getScene() != null
                    && durumEtiketi.getScene().getWindow() instanceof Stage) {
                ((Stage) durumEtiketi.getScene().getWindow()).close();
            } else {
                Platform.exit();
            }
        }
    }

    // daha once kaydedilen ayarlar varsa geri yukler
    private void ayarlariYukle() {
        File dosya = new File(AYAR_DOSYASI);
        if (!dosya.exists()) {
            return;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                int esit = satir.indexOf('=');
                if (esit <= 0) {
                    continue;
                }
                String anahtar = satir.substring(0, esit).trim();
                String deger = satir.substring(esit + 1).trim();

                if ("limitDosyasi".equals(anahtar)) {
                	if ("limitDosyasi".equals(anahtar)) {
                	    if (deger.endsWith(".txt")) {
                	        deger = deger.substring(0, deger.length() - 4) + ".btc";
                	    }
                	    limitDosyasiAlani.setText(deger);
                	}
                } else if ("limitEsigi".equals(anahtar)) {
                    limitEsigiAlani.setText(deger);
                } else if ("tasarrufHedefi".equals(anahtar)) {
                    tasarrufHedefiAlani.setText(deger);
                } else if ("cikistaKaydet".equals(anahtar)) {
                    cikistaKaydetKutusu.setSelected("true".equals(deger));
                }
            }
        } catch (IOException ignored) {
            // dosya okunamazsa varsayilan degerler kalir
        }
    }
    
    @FXML
    private void profilGuncelleTiklandi() {
        String ad = kullaniciAdiAlani == null ? "" : kullaniciAdiAlani.getText().trim();
        if (ad.isEmpty()) {
            hesapDurumEtiketi.setStyle("-fx-text-fill: #D92D20;");
            hesapDurumEtiketi.setText("Kullanıcı adı boş olamaz.");
            return;
        }

        boolean guncellendi = OturumYonetimi.profilAdiGuncelle(ad);
        if (!guncellendi) {
            hesapDurumEtiketi.setStyle("-fx-text-fill: #D92D20;");
            hesapDurumEtiketi.setText("Profil güncellenemedi (isim geçersiz veya zaten kullanımda).");
            return;
        }

        String guncelAd = OturumYonetimi.getAktifKullanici();
        if (aktifKullaniciEtiketi != null) {
            aktifKullaniciEtiketi.setText("Aktif Hesap: " + guncelAd);
        }
        if (onProfilGuncellendi != null) {
            onProfilGuncellendi.accept(guncelAd);
        }

        hesapDurumEtiketi.setStyle("-fx-text-fill: #067647;");
        hesapDurumEtiketi.setText("Profil güncellendi.");
    }

    @FXML
    private void hesapDegistirTiklandi() {
        if (onHesapDegistir != null) {
            onHesapDegistir.run();
        }
    }
}
