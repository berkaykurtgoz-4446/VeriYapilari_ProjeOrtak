package ui;

import java.io.IOException;
import java.util.Locale;
import javafx.util.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;
import javafx.scene.control.DateCell;
import javafx.scene.control.skin.DatePickerSkin;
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
    @FXML private TextField aramaAlani;
    @FXML private Button siralamaButonu;
    @FXML private Label bilgiEtiketi;
    @FXML private VBox islemSatirlari;
    @FXML private VBox genelBakisSayfasi;
    @FXML private VBox islemlerSayfasi;
    @FXML private Button genelBakisMenu;
    @FXML private Button islemlerMenu;
    @FXML private VBox sonIslemSatirlari;
    @FXML private Label bakiyeEtiketi;
    @FXML private Label toplamGelirEtiketi;
    @FXML private Label toplamGiderEtiketi;
    @FXML private AreaChart<String, Number> harcamaGrafigi;
    @FXML private ComboBox<String> grafikTuru;

    // liste hangi yonde gosteriliyor
    private boolean yenidenEskiye = false;

    private IslemGecmisiYoneticisi yonetici;

    // ekran acilinca bir kere calisir
    @FXML
    public void initialize() throws IOException {
        yonetici = new IslemGecmisiYoneticisi("islemler.btc");
        turKutusu.getItems().addAll("GELIR", "GIDER");
        turKutusu.setValue("GIDER");
        grafikTuru.getItems().addAll("Giderler", "Gelirler");
        grafikTuru.setValue("Giderler");
        grafikTuru.setOnAction(olay -> grafigiGuncelle());
        tarihSecici.setValue(LocalDate.now());
        // takvimdeki her gun kutusunun gorunumu
        tarihSecici.setDayCellFactory(takvim -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                if(bos || gun == null) return;

                String temel = "-fx-background-radius: 8; -fx-alignment: center; -fx-padding: 4; -fx-pref-width: 36; -fx-min-width: 36; -fx-pref-height: 32;";
                if(gun.equals(tarihSecici.getValue())) {
                    // secili gunL: mor zemin, beyaz yazi
                    setStyle(temel+"-fx-background-color: #4318FF; -fx-text-fill: white; -fx-font-weight: bold;");
                }else if(gun.equals(LocalDate.now())) {
                    // bugun: mor cerceve
                    setStyle(temel+"-fx-background-color: white; -fx-text-fill: #4318FF; -fx-border-color: #4318FF; -fx-border-radius: 8;");
                }else if(getStyleClass().contains("previous-month") || getStyleClass().contains("next-month")) {
                    // onceki veya sonraki aya ait gun: soluk gri yapiyoruz
                    setStyle(temel+"-fx-background-color: white; -fx-text-fill: #B0B7C3;");
                }else {
                    // diger gunler: beyaz zemin, koyu yazi
                    setStyle(temel+"-fx-background-color: white; -fx-text-fill: #1B2559;");
                }
            }
        });

        // takvim acilinca ust kismi (ay ve yil) ve gun adlarini sade yap
        tarihSecici.setOnShown(olay -> {
            Node takvim = ((DatePickerSkin) tarihSecici.getSkin()).getPopupContent();
            takvim.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 8;");
            for(Node n : takvim.lookupAll(".month-year-pane"))
                n.setStyle("-fx-background-color: white;");
            for(Node n : takvim.lookupAll(".spinner-label"))
                n.setStyle("-fx-text-fill: #1B2559; -fx-font-weight: bold; -fx-font-size: 13px;");
            for(Node n : takvim.lookupAll(".left-arrow"))
                n.setStyle("-fx-background-color: #1B2559;");
            for(Node n : takvim.lookupAll(".right-arrow"))
                n.setStyle("-fx-background-color: #1B2559;");
            for(Node n : takvim.lookupAll(".day-name-cell"))
                n.setStyle("-fx-background-color: white; -fx-text-fill: #A3AED0;");
        });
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
        islemSatirlari.getChildren().clear();
        IslemGecmisi gecmis = yonetici.gecmisiGetir();

        if(gecmis.bosMu()) islemSatirlari.getChildren().add(new Label("Henüz işlem yok"));

        Islem[] islemler;
        if(yenidenEskiye) islemler = gecmis.tersDiziyeCevir(); //sondan basa gezer
        else islemler = gecmis.diziyeCevir(); //bastan sona gezer

        for(Islem islem : islemler) {
            islemSatirlari.getChildren().add(satirOlustur(islem));
        }

        String bilgi = "Toplam islem: "+gecmis.boyut() + " | Geri alinabilecek islem: "+ yonetici.geriAlinabilecekSayi();

        Islem siradaki = yonetici.siradakiGeriAlinacak();

        if(siradaki != null) bilgi+= " Siradaki geri alinacak: #"+siradaki.idGetir();
        bilgiEtiketi.setText(bilgi);

        geriAlButonu.setDisable(!yonetici.geriAlinabilirMi());

        // genel bakistaki son islemler karti: listeyi sondan basa gezip ilk 5 islemi alir
        sonIslemSatirlari.getChildren().clear();
        if(gecmis.bosMu()) sonIslemSatirlari.getChildren().add(new Label("Henüz işlem yok"));
        Islem[] tersten = gecmis.tersDiziyeCevir();
        for(int i=0; i<tersten.length && i<5; i++) {
            sonIslemSatirlari.getChildren().add(satirOlustur(tersten[i]));
        }

        // bakiye karti: tum islemleri bastan sona gezip gelir ve gideri ayri toplar
        double toplamGelir = 0;
        double toplamGider = 0;
        for(Islem islem : gecmis.diziyeCevir()) {
            if(islem.turGetir().equals("GELIR")) toplamGelir += islem.tutarGetir();
            else toplamGider += islem.tutarGetir();
        }

        Locale tr = Locale.forLanguageTag("tr-TR");
        toplamGelirEtiketi.setText(String.format(tr, "%,.2f ₺", toplamGelir));
        toplamGiderEtiketi.setText(String.format(tr, "%,.2f ₺", toplamGider));
        bakiyeEtiketi.setText(String.format(tr, "%,.2f ₺", toplamGelir - toplamGider));
        grafigiGuncelle();
    }

    // bir islemi tablo satiri gibi gorunen yatay bir kutuya cevirir
    private HBox satirOlustur(Islem islem) {
        boolean gelir = islem.turGetir().equals("GELIR");
        String renk = gelir ? "#067647" : "#D92D20"; // gelir yesil, gider kirmizi
        String yaziStili = "-fx-text-fill: #1B2559; -fx-font-weight: bold;"; // koyu lacivert ve kalin

        Region kare = new Region(); // satirin basindaki renkli kare
        kare.setMinSize(12, 12);
        kare.setMaxSize(12, 12);
        kare.setStyle("-fx-background-color: " + renk + "; -fx-background-radius: 3;");

        Label no = new Label("#" + islem.idGetir());
        no.setStyle(yaziStili);
        HBox noKutusu = new HBox(8, kare, no);
        noKutusu.setAlignment(Pos.CENTER_LEFT);
        noKutusu.setPrefWidth(90);

        Label tarih = new Label(islem.tarihGetir().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        tarih.setPrefWidth(110);
        tarih.setStyle(yaziStili);

        Label tur = new Label(gelir ? "GELİR" : "GİDER");
        tur.setPrefWidth(90);
        tur.setStyle("-fx-text-fill: "+renk+"; -fx-font-weight: bold;");

        Label aciklama = new Label(islem.aciklamaGetir());
        aciklama.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(aciklama, Priority.ALWAYS); // aciklama kalan butun genisligi kaplar
        aciklama.setStyle(yaziStili);

        Label tutar = new Label((gelir ? "+" : "-") + String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", islem.tutarGetir()));
        tutar.setPrefWidth(150);
        tutar.setStyle("-fx-text-fill: " + renk + "; -fx-font-weight: bold;");

        HBox satir = new HBox(10, noKutusu, tarih, tur, aciklama, tutar);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.setStyle("-fx-padding: 12; -fx-background-color: white; -fx-border-color: transparent transparent #F1F3F7 transparent;");
        return satir;
    }

    // menudeki Genel Bakis butonuna basinca calisir
    @FXML
    public void genelBakisSekmesineGec() {
        sayfaGoster(genelBakisSayfasi, genelBakisMenu);
    }

    // menudeki Islemler butonuna basinca calisir
    @FXML
    public void islemlerSekmesineGec() {
        sayfaGoster(islemlerSayfasi, islemlerMenu);
    }

    // tum sayfalari gizler, sadece verilen sayfayi gosterir ve menude onu secili yapar
    private void sayfaGoster(VBox sayfa, Button menu) {
        genelBakisSayfasi.setVisible(false);
        genelBakisSayfasi.setManaged(false);
        islemlerSayfasi.setVisible(false);
        islemlerSayfasi.setManaged(false);
        sayfa.setVisible(true);
        sayfa.setManaged(true);

        String normal = "-fx-background-color: transparent; -fx-text-fill: #A3AED0; -fx-background-radius: 10;";
        String secili = "-fx-background-color: #EEF2FF; -fx-text-fill: #4318FF; -fx-background-radius: 10;";
        genelBakisMenu.setStyle(normal);
        islemlerMenu.setStyle(normal);
        menu.setStyle(secili);
    }

    // bu yilin islemlerini ay ay toplayip grafige cizer
    private void grafigiGuncelle() {
        boolean gelirMi = grafikTuru.getValue().equals("Gelirler");
        String aranan = gelirMi ? "GELIR" : "GIDER";
        int yil = LocalDate.now().getYear();

        // 12 elemanli dizi: 0. eleman ocak, 11. eleman aralik
        double[] aylik = new double[12];
        for(Islem islem : yonetici.gecmisiGetir().diziyeCevir()) {
            if(islem.turGetir().equals(aranan) && islem.tarihGetir().getYear() == yil) {
                int ay = islem.tarihGetir().getMonthValue() - 1;
                aylik[ay] += islem.tutarGetir();
            }
        }

        // seri ilk seferde bir kere olusturulur, sonra sadece degerleri degisir
        // (seriyi silip yeniden eklemek javafx'te aylarin kaymasina yol aciyor)
        String[] ayAdlari = {"Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"};
        if(harcamaGrafigi.getData().isEmpty()) {
            XYChart.Series<String, Number> yeniSeri = new XYChart.Series<>();
            for(int i = 0; i < 12; i++) {
                yeniSeri.getData().add(new XYChart.Data<>(ayAdlari[i], 0));
            }
            harcamaGrafigi.getData().add(yeniSeri);
        }
        XYChart.Series<String, Number> seri = harcamaGrafigi.getData().get(0);

        // renkler: gider mor, gelir yesil
        String renk = gelirMi ? "#067647" : "#4318FF";
        seri.getNode().lookup(".chart-series-area-line").setStyle("-fx-stroke: " + renk + "; -fx-stroke-width: 2px;");
        seri.getNode().lookup(".chart-series-area-fill").setStyle("-fx-fill: " + renk + "22;");

        // her noktanin degerini, rengini ve ustune gelince cikan kutusunu ayarlar
        Locale tr = Locale.forLanguageTag("tr-TR");
        for(int i = 0; i < 12; i++) {
            XYChart.Data<String, Number> nokta = seri.getData().get(i);
            nokta.setYValue(aylik[i]);
            nokta.getNode().setStyle("-fx-background-color: " + renk + ", white;");
            Tooltip kutu = new Tooltip(ayAdlari[i] + ": " + String.format(tr, "%,.2f ₺", aylik[i]));
            kutu.setShowDelay(Duration.millis(100));
            Tooltip.install(nokta.getNode(), kutu);
        }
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
            islemSatirlari.getChildren().clear();
            if(bulunan == null) islemSatirlari.getChildren().add(new Label(id + " numaralı işlem bulunamadı"));
            else islemSatirlari.getChildren().add(satirOlustur(bulunan));
        }catch(NumberFormatException e) {
            islemSatirlari.getChildren().clear();
            islemSatirlari.getChildren().add(new Label("Lütfen işlem numarası girin"));
        }
    }

}
