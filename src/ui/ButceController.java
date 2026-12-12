package ui;

import java.io.IOException;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import managers.ButceYoneticisi;

// butce ekranindaki limit formunu ve ilerleme cubuklarini yonetir.
public class ButceController {

    private static final String LIMIT_DOSYASI = "butce_limitleri.txt";

    @FXML private ComboBox<String> kategoriKutusu;
    @FXML private TextField limitAlani;
    @FXML private Label durumMesajiEtiketi;
    @FXML private Label toplamLimitEtiketi;
    @FXML private Label toplamHarcananEtiketi;
    @FXML private Label kalanButceEtiketi;
    @FXML private VBox butceKartlariKutusu;

    private ButceYoneticisi butceYoneticisi;
    private final String[] varsayilanKategoriler = new String[] { "Yemek", "Alışveriş", "Seyahat", "Sağlık" };

    // acilista hazir kategorileri kutuya ekler.
    @FXML
    public void initialize() {
        kategoriKutusu.getItems().addAll(varsayilanKategoriler);
    }

    // disaridan yoneticisi baglayip acilista limitleri okumaya calisiyorum
    public void yoneticideBagla(ButceYoneticisi yoneticisi) {
        this.butceYoneticisi = yoneticisi;
        try {
            this.butceYoneticisi.limitleriYukle(LIMIT_DOSYASI);
        } catch (IOException ignored) {
            // dosya yoksa ilk acilista bos devam etsin
        }
        kartlariYenile();
    }

    // formdan girilen kategori limitini gunceller
    @FXML
    public void limitKaydetTiklandi() {
        if (butceYoneticisi == null) {
            return;
        }
        String kategori = kategoriKutusu.getEditor() != null
                ? kategoriKutusu.getEditor().getText().trim()
                : (kategoriKutusu.getValue() == null ? "" : kategoriKutusu.getValue().trim());
        String limitMetni = limitAlani.getText().trim().replace(',', '.');

        if (kategori.isEmpty() || limitMetni.isEmpty()) {
            durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
            durumMesajiEtiketi.setText("Kategori ve limit gir.");
            return;
        }

        try {
            double limit = Double.parseDouble(limitMetni);
            if (limit < 0) {
                durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
                durumMesajiEtiketi.setText("Limit negatif olamaz.");
                return;
            }
            butceYoneticisi.limitBelirle(kategori, limit);
            if (!kategoriKutusu.getItems().contains(kategori)) {
                kategoriKutusu.getItems().add(kategori);
            }
            limitAlani.clear();
            durumMesajiEtiketi.setStyle("-fx-text-fill: #067647;");
            durumMesajiEtiketi.setText(kategori + " limiti güncellendi.");
            kartlariYenile();
        } catch (NumberFormatException ex) {
            durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
            durumMesajiEtiketi.setText("Geçerli bir sayı gir.");
        }
    }

    // mevcut limitleri dosyaya yazar
    @FXML
    public void dosyayaKaydetTiklandi() {
        if (butceYoneticisi == null) {
            return;
        }
        try {
            butceYoneticisi.limitleriKaydet(LIMIT_DOSYASI);
            durumMesajiEtiketi.setStyle("-fx-text-fill: #067647;");
            durumMesajiEtiketi.setText("Limitler kaydedildi.");
        } catch (IOException ex) {
            durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
            durumMesajiEtiketi.setText("Kayıt hatası: " + ex.getMessage());
        }
    }

    // ozet kartlarini ve kategori cubuklarini yeniden cizer
    public void kartlariYenile() {
        if (butceYoneticisi == null || butceKartlariKutusu == null) {
            return;
        }
        butceKartlariKutusu.getChildren().clear();
        Locale tr = Locale.forLanguageTag("tr-TR");

        double toplamLimit = 0.0;
        double toplamHarcanan = 0.0;

        String[] kategoriler = kategoriListesiniTopla();
        for (String kategori : kategoriler) {
            ButceYoneticisi.KategoriDurum durum = butceYoneticisi.kategoriDurumuGetir(kategori);
            toplamLimit += durum.limit;
            toplamHarcanan += durum.harcanan;
            butceKartlariKutusu.getChildren().add(kategoriKartiOlustur(durum, tr));
        }

        double kalan = toplamLimit - toplamHarcanan;
        toplamLimitEtiketi.setText(String.format(tr, "%,.2f ₺", toplamLimit));
        toplamHarcananEtiketi.setText(String.format(tr, "%,.2f ₺", toplamHarcanan));
        kalanButceEtiketi.setText(String.format(tr, "%,.2f ₺", kalan));
        kalanButceEtiketi.setStyle(kalan < 0
                ? "-fx-text-fill: #D92D20; -fx-font-size: 22px; -fx-font-weight: bold;"
                : "-fx-text-fill: #067647; -fx-font-size: 22px; -fx-font-weight: bold;");
    }

    // varsayilanlarla kullanicinin eklediklerini tekrarsiz birlestiriyorum
    private String[] kategoriListesiniTopla() {
        String[] gecici = new String[varsayilanKategoriler.length + kategoriKutusu.getItems().size()];
        int sayac = 0;

        for (String k : varsayilanKategoriler) {
            gecici[sayac++] = k;
        }
        for (String k : kategoriKutusu.getItems()) {
            boolean var = false;
            for (int i = 0; i < sayac; i++) {
                if (gecici[i].equalsIgnoreCase(k)) {
                    var = true;
                    break;
                }
            }
            if (!var) {
                gecici[sayac++] = k;
            }
        }

        String[] sonuc = new String[sayac];
        for (int i = 0; i < sayac; i++) {
            sonuc[i] = gecici[i];
        }
        return sonuc;
    }

    // kategori basina yesil/turuncu/kirmizi ilerleme cubugu karti olusturur
    private VBox kategoriKartiOlustur(ButceYoneticisi.KategoriDurum durum, Locale tr) {
        VBox kart = new VBox(8.0);
        kart.setStyle("-fx-background-color: #F4F7FE; -fx-background-radius: 14; -fx-padding: 14 18 14 18;");

        HBox ust = new HBox(10.0);
        ust.setAlignment(Pos.CENTER_LEFT);

        Label ad = new Label(durum.kategori);
        ad.setStyle("-fx-text-fill: #1B2559; -fx-font-weight: bold; -fx-font-size: 14px;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        String tutarMetni = durum.limit > 0
                ? String.format(tr, "%,.2f ₺ / %,.2f ₺", durum.harcanan, durum.limit)
                : String.format(tr, "%,.2f ₺ / Limit yok", durum.harcanan);

        Label tutarlar = new Label(tutarMetni);
        tutarlar.setStyle("-fx-text-fill: #1B2559; -fx-font-weight: bold;");

        ust.getChildren().addAll(Kategoriler.ikonKutusu(durum.kategori, 24), ad, bosluk, tutarlar);

        ProgressBar cubuk = new ProgressBar();
        cubuk.setMaxWidth(Double.MAX_VALUE);
        cubuk.setPrefHeight(10.0);

        if (durum.limit > 0) {
            double oran = durum.dolulukYuzdesi / 100.0;
            cubuk.setProgress(Math.min(1.0, oran));
            // %80 ustu turuncu, %100 ustu kirmizi ve alti ise yesil
            String renk = oran > 1.0 ? "#D92D20" : (oran >= 0.8 ? "#F79009" : "#067647");
            cubuk.setStyle("-fx-accent: " + renk + ";");
        } else {
            cubuk.setProgress(0.0);
            cubuk.setStyle("-fx-accent: #A3AED0;");
        }

        kart.getChildren().addAll(ust, cubuk);
        return kart;
    }
}