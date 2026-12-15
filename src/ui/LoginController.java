package ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import managers.OturumYonetimi;

import java.io.IOException;

public class LoginController {

    @FXML private ComboBox<String> hesapComboBox;
    @FXML private TextField yeniHesapField;
    @FXML private Label durumLabel;

    @FXML
    public void initialize() {
        OturumYonetimi.baslat();
        hesaplariYenile();
    }

    private void hesaplariYenile() {
        String[] hesaplar = OturumYonetimi.kayitliHesaplariGetir();
        hesapComboBox.getItems().setAll(hesaplar);
        if (hesaplar.length > 0) {
            hesapComboBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleGirisYap() {
        String secilen = hesapComboBox.getValue();
        if (secilen == null || secilen.isEmpty()) {
            durumLabel.setStyle("-fx-text-fill: #D92D20;");
            durumLabel.setText("Lütfen bir hesap seçin veya yeni hesap oluşturun.");
            return;
        }
        OturumYonetimi.girisYap(secilen);
        anaEkranaGec();
    }

    @FXML
    private void handleHesapOlustur() {
        String ad = yeniHesapField.getText();
        if (ad == null || ad.trim().isEmpty()) {
            durumLabel.setStyle("-fx-text-fill: #D92D20;");
            durumLabel.setText("Kullanıcı adı boş bırakılamaz.");
            return;
        }

        // OturumYonetimi ile aynı temizleme kuralını uygula ki ComboBox seçimi eşleşsin
        String temizAd = ad.trim().replaceAll("[^a-zA-Z0-9_çğıöşüÇĞİÖŞÜ]", "_");

        if (OturumYonetimi.hesapOlustur(ad)) {
            yeniHesapField.clear();
            hesaplariYenile();
            hesapComboBox.getSelectionModel().select(temizAd);
            durumLabel.setStyle("-fx-text-fill: #067647;");
            durumLabel.setText("Hesap oluşturuldu! Giriş yapabilirsiniz.");
        } else {
            durumLabel.setStyle("-fx-text-fill: #D92D20;");
            durumLabel.setText("Bu isimde bir hesap zaten mevcut veya geçersiz.");
        }
    }

    private void anaEkranaGec() {
        try {
            var url = getClass().getResource("/ui/kbhts.fxml");
            if (url == null) {
                durumLabel.setStyle("-fx-text-fill: #D92D20;");
                durumLabel.setText("kbhts.fxml bulunamadı.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();

            Stage stage = (Stage) hesapComboBox.getScene().getWindow();
            boolean tamEkran = stage.isMaximized();
            stage.setScene(new Scene(root, stage.getWidth(), stage.getHeight()));
            stage.setTitle("Ortaklar Bütçe - " + OturumYonetimi.getAktifKullanici());
            stage.setMaximized(tamEkran);
        } catch (Exception e) {
            e.printStackTrace();
            durumLabel.setStyle("-fx-text-fill: #D92D20;");
            durumLabel.setText("Hata: " + e.getMessage());
        }
    }
}