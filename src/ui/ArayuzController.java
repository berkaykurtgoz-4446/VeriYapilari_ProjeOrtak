package ui;

import java.io.IOException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import managers.Islem;
import managers.IslemGecmisiYoneticisi;
import managers.IslemGecmisi;

// kbhts.fxml ekranini islem gecmisi yoneticisine baglayan sinif
public class ArayuzController {
    @FXML private ComboBox<String> turKutusu;
    @FXML private TextField tutarAlani;
    @FXML private DatePicker tarihSecici;
    @FXML private TextField aciklamaAlani;
    @FXML private Button geriAlButonu;
    @FXML private ListView<String> islemListesi;
    @FXML private TextField aramaAlani;
    @FXML private Button siralamaButonu;
    @FXML private Label bilgiEtiketi;

    // liste hangi yonde gosteriliyor
    private boolean yenidenEskiye = false;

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

    // listeyi secilen yone gore bastan doldurur, alttaki bilgileri gunceller
    private void listeyiGuncelle() {
        islemListesi.getItems().clear();
        IslemGecmisi gecmis = yonetici.gecmisiGetir();

        if(gecmis.bosMu()) {
            islemListesi.getItems().add("Henuz islem yok");
        }

        Islem[] islemler;
        if(yenidenEskiye) islemler = gecmis.tersDiziyeCevir(); //sondan basa gezer
        else islemler = gecmis.diziyeCevir(); //bastan sona gezer

        for(Islem islem : islemler) {
            islemListesi.getItems().add(islem.toString());
        }

        String bilgi = "Toplam islem: "+gecmis.boyut() + " | Geri alinabilecek islem: "+ yonetici.geriAlinabilecekSayi();

        Islem siradaki = yonetici.siradakiGeriAlinacak();

        if(siradaki != null) bilgi+= " Siradaki geri alinacak: #"+siradaki.idGetir();
        bilgiEtiketi.setText(bilgi);

        geriAlButonu.setDisable(!yonetici.geriAlinabilirMi());
    }

    //siralama butonuna basinca listenin yonunu degistirir
    @FXML
    public void siralamaDegistir() {
        yenidenEskiye = !yenidenEskiye;
        if(yenidenEskiye) siralamaButonu.setText("Eskiden Yeniye");
        else siralamaButonu.setText("Yeniden Eskiye");
        listeyiGuncelle();
    }

    // arama kutusunda enter'a basinca id ile islemi bulur, kutu bossa tum listeyi gosterir
    @FXML
    public void araTiklandi() {
        String metin = aramaAlani.getText().trim();
        if(metin.isEmpty()) {
            listeyiGuncelle();
            return;
        }

        try {
            int id = Integer.parseInt(metin);
            Islem bulunan = yonetici.gecmisiGetir().bul(id);
            islemListesi.getItems().clear();
            if(bulunan == null) islemListesi.getItems().add(id+" numarali islem bulunamadi");
            else islemListesi.getItems().add(bulunan.toString());
        }catch(NumberFormatException e) {
            islemListesi.getItems().clear();
            islemListesi.getItems().add("Lutfen islem numarasi girin");
        }
    }

}
