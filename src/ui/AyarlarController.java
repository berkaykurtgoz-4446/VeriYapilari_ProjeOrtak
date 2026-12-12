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

// ayarlar ekranini ve cikis onayini yoneten sinif
public class AyarlarController {

    private static final String AYAR_DOSYASI = "ayarlar.cfg";

    @FXML private TextField islemDosyasiAlani;
    @FXML private TextField limitDosyasiAlani;
    @FXML private TextField limitEsigiAlani;
    @FXML private TextField tasarrufHedefiAlani;
    @FXML private CheckBox cikistaKaydetKutusu;
    @FXML private Label durumEtiketi;

    private Runnable cikisOncesiKaydet;

    // ekran acilinca varsayilanlari koyup varsa dosyadan okuyorum
    @FXML
    public void initialize() {
        islemDosyasiAlani.setText("islemler.btc");
        limitDosyasiAlani.setText("butce_limitleri.txt");
        limitEsigiAlani.setText("80");
        tasarrufHedefiAlani.setText("10");
        ayarlariYukle();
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
            yazici.write("islemDosyasi=" + islemDosyasiAlani.getText().trim());
            yazici.newLine();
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

    // cikis butonuna basilinca onay alip uygulamayi kapatir
    @FXML
    public void cikisTiklandi() {
        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("Çıkış");
        onay.setHeaderText("Uygulamadan çıkmak istiyor musun?");
        onay.setContentText(cikistaKaydetKutusu.isSelected()
                ? "Çıkmadan önce kayıt işlemi çalıştırılacak."
                : "Kaydedilmemiş değişiklikler kalabilir.");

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

                if ("islemDosyasi".equals(anahtar)) {
                    islemDosyasiAlani.setText(deger);
                } else if ("limitDosyasi".equals(anahtar)) {
                    limitDosyasiAlani.setText(deger);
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
}
