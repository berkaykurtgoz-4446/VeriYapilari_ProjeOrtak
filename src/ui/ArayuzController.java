package ui;

import java.io.IOException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import managers.Islem;
import managers.IslemGecmisiYoneticisi;

// kbhts.fxml ekranini islem gecmisi yoneticisine baglayan sinif
public class ArayuzController {
    @FXML private ComboBox<String> turKutusu;
    @FXML private TextField tutarAlani;
    @FXML private DatePicker tarihSecici;
    @FXML private TextField aciklamaAlani;
    @FXML private Button geriAlButonu;
    @FXML private ListView<String> islemListesi;

    private IslemGecmisiYoneticisi yonetici;

    // ekran acilinca bir kere calisir
    @FXML
    public void initialize() throws IOException {
        yonetici = new IslemGecmisiYoneticisi("islemler.btc");
        turKutusu.getItems().addAll("GELIR", "GIDER");
        turKutusu.setValue("GIDER");
        tarihSecici.setValue(LocalDate.now());
        listeyiGuncelle();
    }

    // ekle butonuna basinca calisir
    @FXML
    public void ekleTiklandi() throws IOException {
        if(tutarAlani.getText().isBlank() || tarihSecici.getValue() == null) return;
        double tutar = Double.parseDouble(tutarAlani.getText());
        yonetici.islemEkle(turKutusu.getValue(), tutar, tarihSecici.getValue(), aciklamaAlani.getText());
        tutarAlani.clear();
        aciklamaAlani.clear();
        listeyiGuncelle();
    }

    // geri al butonuna basinca calisir
    @FXML
    public void geriAlTiklandi() throws IOException {
        yonetici.geriAl();
        listeyiGuncelle();
    }

    // listeyi bastan doldurur, geri alinacak islem yoksa butonu pasif yapar
    private void listeyiGuncelle() {
        islemListesi.getItems().clear();
        for(Islem islem : yonetici.gecmisiGetir().diziyeCevir()) {
            islemListesi.getItems().add(islem.toString());
        }
        geriAlButonu.setDisable(!yonetici.geriAlinabilirMi());
    }
}
