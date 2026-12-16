package ui;

import java.time.LocalDate;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import managers.Islem;
import managers.IslemGecmisi;
import models.OzelDinamikDizi;
import reports.BildirimKuyrugu;
import reports.Rapor;

// raporlar.fxml ekranindaki etiket ve listeleri doldurmak icin yazdim
public class RaporController {

    @FXML private ComboBox<String> aySecici;
    @FXML private Label toplamGelirEtiketi;
    @FXML private Label toplamGiderEtiketi;
    @FXML private Label bakiyeEtiketi;
    @FXML private Label tasarrufOraniEtiketi;
    @FXML private VBox enYuksekHarcamalarKutusu;
    @FXML private VBox kategoriKarsilastirmaKutusu;

    // rapor hesaplamalarini mevcut Rapor sinifina yaptiriyorum
    private final Rapor rapor = new Rapor();
    private IslemGecmisi mevcutGecmis;
    private BildirimKuyrugu bildirimKuyrugu;
    private int seciliYil = LocalDate.now().getYear();
    private int seciliAy = LocalDate.now().getMonthValue();

    // fxml yuklenince ay kutusunu doldurup secim degisince ekrani yeniliyorum
    @FXML
    public void initialize() {
        if (aySecici != null) {
        	aySecici.getItems().addAll(
        	        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        	        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
        	);
            aySecici.getSelectionModel().select(seciliAy - 1);
            aySecici.setOnAction(e -> {
                seciliAy = aySecici.getSelectionModel().getSelectedIndex() + 1;
                ekraniCiz();
            });
        }
    }

    // disaridan islem gecmisi ve bildirim kuyrugunu alip ekranı ilk kez ciziyorum
    public void verileriBagla(IslemGecmisi gecmis, BildirimKuyrugu bildirimler) {
        this.mevcutGecmis = gecmis;
        this.bildirimKuyrugu = bildirimler;
        ekraniCiz();
    }

    // yenile butonuna basilinca calisir
    @FXML
    public void yenileTiklandi() {
        ekraniCiz();
    }

    // kartlardaki sayilari ve alttaki iki listeyi gunceller
    private void ekraniCiz() {
        if (mevcutGecmis == null) {
            return;
        }

        rapor.raporuHesapla(mevcutGecmis);
        // uyari kontrolunu buradan da tetiklemeye calistim kuyruk ayni uyariyi yutuyor
        if (bildirimKuyrugu != null) {
            rapor.finansalUyariKontrolu(bildirimKuyrugu);
            bildirimKuyrugu.tasarrufKontrolu(rapor.toplamGelirGetir(), rapor.tasarrufOraniGetir(), 10.0);
        }

        Locale tr = Locale.forLanguageTag("tr-TR");
        toplamGelirEtiketi.setText(String.format(tr, "%,.2f ₺", rapor.toplamGelirGetir()));
        toplamGiderEtiketi.setText(String.format(tr, "%,.2f ₺", rapor.toplamGiderGetir()));
        bakiyeEtiketi.setText(String.format(tr, "%,.2f ₺", rapor.bakiyeGetir()));
        tasarrufOraniEtiketi.setText(String.format(tr, "%%%.1f", rapor.tasarrufOraniGetir()));

        enYuksekHarcamalariDoldur(tr);
        kategoriKarsilastirmasiniDoldur(tr);
    }

    // max-heapden gelen en yuksek 5 gideri satir satir kutuya ekler
    private void enYuksekHarcamalariDoldur(Locale tr) {
        enYuksekHarcamalarKutusu.getChildren().clear();
        Islem[] enYuksekler = rapor.enYuksek5HarcamayiGetir();

        if (enYuksekler.length == 0) {
            Label bos = new Label("Henüz gider kaydı yok.");
            bos.setStyle("-fx-text-fill: #8A7F98;");
            enYuksekHarcamalarKutusu.getChildren().add(bos);
            return;
        }

        for (int i = 0; i < enYuksekler.length; i++) {
            Islem islem = enYuksekler[i];
            String kategori = islem.kategoriGetir();

            HBox satir = new HBox(10.0);
            satir.setAlignment(Pos.CENTER_LEFT);
            satir.getStyleClass().add("ic-satir"); // krem cerceveli beyaz satir (tema.css)

            Label sira = new Label((i + 1) + ".");
            sira.setStyle("-fx-text-fill: #4B2A7A; -fx-font-weight: bold;");

            Label ad = new Label(kategori);
            ad.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold;");

            Region bosluk = new Region();
            HBox.setHgrow(bosluk, Priority.ALWAYS);

            Label tutar = new Label(String.format(tr, "-%,.2f ₺", islem.tutarGetir()));
            tutar.setStyle("-fx-text-fill: #D92D20; -fx-font-weight: bold;");

            // ikon kutusu icin arkadasin verdigi yardimciyi kullaniyorum
            satir.getChildren().addAll(sira, Kategoriler.ikonKutusu(kategori, 22), ad, bosluk, tutar);
            enYuksekHarcamalarKutusu.getChildren().add(satir);
        }
    }

    // secilen ay ile onceki ayin kategori farklarini listeler
    private void kategoriKarsilastirmasiniDoldur(Locale tr) {
        kategoriKarsilastirmaKutusu.getChildren().clear();

        // gecmisi kopyalayip ozel dinamik dizinin karsilastirma metodunu cagiriyorum
        OzelDinamikDizi dizi = new OzelDinamikDizi();
        for (Islem islem : mevcutGecmis.diziyeCevir()) {
            dizi.ekle(islem);
        }

        OzelDinamikDizi.KategoriKarsilastirma[] liste = dizi.aylikKategoriKarsilastir(seciliYil, seciliAy);
        if (liste.length == 0) {
            Label bos = new Label("Bu ay için karşılaştırma verisi yok.");
            bos.setStyle("-fx-text-fill: #8A7F98;");
            kategoriKarsilastirmaKutusu.getChildren().add(bos);
            return;
        }

        for (OzelDinamikDizi.KategoriKarsilastirma item : liste) {
            HBox satir = new HBox(10.0);
            satir.setAlignment(Pos.CENTER_LEFT);
            satir.getStyleClass().add("ic-satir"); // krem cerceveli beyaz satir (tema.css)

            Label kategori = new Label(item.kategori);
            kategori.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold;");

            Region bosluk = new Region();
            HBox.setHgrow(bosluk, Priority.ALWAYS);

            // artis kirmizi azalis yesil gorunsun diye renk ayari
            String farkMetni;
            String renk;
            if (item.fark > 0) {
                farkMetni = String.format(tr, "-%,.2f ₺", item.fark);
                renk = "#D92D20";
            } else if (item.fark < 0) {
                farkMetni = String.format(tr, "-%,.2f ₺", Math.abs(item.fark));
                renk = "#067647";
            } else {
                farkMetni = "0,00 ₺";
                renk = "#8A7F98";
            }

            Label buAyBaslik = new Label("Bu ay");
            buAyBaslik.setStyle("-fx-text-fill: #8A7F98; -fx-font-size: 12px;");

            Label buAyTutar = new Label(String.format(tr, "%,.2f ₺", item.buAyToplam));
            buAyTutar.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold; -fx-font-size: 13px;");

            HBox buAyKutusu = new HBox(5.0, buAyBaslik, buAyTutar);
            buAyKutusu.setAlignment(Pos.CENTER_LEFT);

            Label fark = new Label(farkMetni);
            fark.setStyle("-fx-text-fill: " + renk + "; -fx-font-weight: bold; -fx-font-size: 13px;");

            satir.getChildren().addAll(
                    Kategoriler.ikonKutusu(item.kategori, 22),
                    kategori,
                    bosluk,
                    buAyKutusu,
                    fark
            );
            kategoriKarsilastirmaKutusu.getChildren().add(satir);
        }
    }
}