package ui;

import java.io.IOException;
import java.util.Locale;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.control.DateCell;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import managers.Islem;
import managers.IslemGecmisiYoneticisi;
import managers.IslemGecmisi;
import managers.Kumbara;
import managers.KumbaraYoneticisi;
import managers.OnekAgaci;
import managers.HarcamaAgaci;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.geometry.Side;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.StageStyle;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.Alert;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import java.util.Optional;
import managers.Siralayici;
import javafx.application.Platform;
import javafx.stage.Popup;
import javafx.geometry.Bounds;
import javafx.scene.image.ImageView;
import managers.ButceYoneticisi;
import reports.BildirimKuyrugu;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import managers.OturumYonetimi;

// kbhts.fxml ekranini islem gecmisi yoneticisine baglayan sinif
public class ArayuzController {
    @FXML private ComboBox<String> turKutusu;
    @FXML private ComboBox<String> kategoriKutusu;
    @FXML private TextField tutarAlani;
    @FXML private DatePicker tarihSecici;
    @FXML private TextField aciklamaAlani;
    @FXML private Button geriAlButonu;
    @FXML private Button ileriAlButonu;
    @FXML private Button ekleButonu;
    @FXML private Button vazgecButonu;
    @FXML private TextField aramaAlani;
    @FXML private TextField aciklamaFiltresi;
    @FXML private ComboBox<String> turFiltresi;
    @FXML private ComboBox<String> kategoriFiltresi;
    @FXML private DatePicker baslangicFiltresi;
    @FXML private DatePicker bitisFiltresi;
    @FXML private TextField enAzFiltresi;
    @FXML private TextField enCokFiltresi;
    @FXML private ComboBox<String> siralamaKutusu;
    @FXML private VBox islemSatirlari;
    @FXML private VBox genelBakisSayfasi;
    @FXML private VBox islemlerSayfasi;
    @FXML private Button genelBakisMenu;
    @FXML private Button islemlerMenu;
    @FXML private Button butceMenu;
    @FXML private Button raporlarMenu;
    @FXML private Label hosGeldinEtiketi;
    @FXML private VBox baslikKutusu; // ust satirdaki "Genel Bakis" basligi, sadece genel bakista gorunur
    @FXML private HBox profilHapi; // sag ustteki profil kutusu, menu bunun altinda acilir
    @FXML private Label profilBasHarf;
    @FXML private Label profilAdi;
    @FXML private Region zilNoktasi; // zilin ustundeki kirmizi nokta
    @FXML private VBox butceSayfasi;   // fx:include ile gelen sayfalarin kok kutusu
    @FXML private VBox raporlarSayfasi;
    @FXML private VBox ayarlarSayfasi;
    @FXML private ButceController butceSayfasiController;    // fx:id + "Controller": include edilen sayfanin controller'i
    @FXML private RaporController raporlarSayfasiController;
    @FXML private ImageView zilIkonu;
    @FXML private VBox sonIslemSatirlari;
    @FXML private VBox kategoriSatirlari;
    @FXML private Label bakiyeEtiketi;
    @FXML private Label toplamGelirEtiketi;
    @FXML private Label toplamGiderEtiketi;
    @FXML private AylikGrafik harcamaGrafigi;
    @FXML private ComboBox<String> grafikTuru;
    @FXML private Label buAyGiderEtiketi;
    @FXML private Label buAyIslemEtiketi;
    @FXML private Label gecenAyEtiketi;
    @FXML private Label netTasarrufEtiketi;
    @FXML private Label tasarrufOraniEtiketi;
    @FXML private Label durumBaslikEtiketi;
    @FXML private Label harcamaOraniEtiketi;
    @FXML private ProgressBar harcamaCubugu;
    @FXML private Label ozetIslemSayisi;
    @FXML private Label ozetToplamGelir;
    @FXML private Label ozetToplamGider;
    @FXML private Label ozetNet;
    @FXML private HBox aramaKutusu;
    @FXML private HBox kumbaraSatiri;
    @FXML private AyarlarController ayarlarSayfasiController;


    private IslemGecmisiYoneticisi yonetici;
    private KumbaraYoneticisi kumbaraYonetici;
    private OnekAgaci onekAgaci = new OnekAgaci(); // aciklama onerileri icin
    private ContextMenu oneriMenusu = new ContextMenu(); // aciklama kutusunun altinda acilan oneri listesi
    private BildirimKuyrugu bildirimler = new BildirimKuyrugu(); // butce ve rapor uyarilari bu kuyruga duser
    private ButceYoneticisi butceYoneticisi = new ButceYoneticisi(); // kategori limitleri ve harcanan tutarlar
    private BildirimPaneli bildirimPaneli = new BildirimPaneli();
    private Popup bildirimPenceresi = new Popup(); // zilin altinda acilan kucuk pencere
    private Islem duzenlenen = null; // kalemle secilen islem, null ise form yeni islem ekler
    private boolean[] aralikta = null; // tutar araligina uyan islemlerin id'leri true, null ise tutar filtresi yok

    // ekran acilinca bir kere calisir
    @FXML
    public void initialize() throws IOException {
    	yonetici = new IslemGecmisiYoneticisi(OturumYonetimi.getDosyaYolu("islemler.btc"));
    	kumbaraYonetici = new KumbaraYoneticisi(OturumYonetimi.getDosyaYolu("kumbaralar.btc"));


        // sag ustteki profil kutusu ve hos geldin yazisi aktif hesaba gore doldurulur
        String ad = OturumYonetimi.getAktifKullanici();
        if(ad == null) ad = "Misafir";
        String[] parcalar = ad.split("[_ ]+"); // "Ortak_Hesap" -> "Ortak", "Hesap"
        String basHarf = "";
        for(int i=0; i<parcalar.length && basHarf.length()<2; i++) {
            if(!parcalar[i].isEmpty()) basHarf += parcalar[i].charAt(0);
        }
        Locale trDil = Locale.forLanguageTag("tr-TR");
        profilBasHarf.setText(basHarf.toUpperCase(trDil));
        profilAdi.setText(ad);
        hosGeldinEtiketi.setText("Hoş geldin, " + ad + " • " + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", trDil)));
        
    	if (ayarlarSayfasiController != null) {
    	    ayarlarSayfasiController.hesapDegistirKancasiBagla(() -> {
    	        OturumYonetimi.cikisYap();
    	        try {
    	            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/LoginView.fxml"));
    	            Parent root = loader.load();
    	            Stage stage = (Stage) genelBakisSayfasi.getScene().getWindow();
    	            stage.setScene(new Scene(root));
    	            stage.setTitle("Ortaklar Bütçe - Giriş");
    	            stage.centerOnScreen();
    	        } catch (IOException | NullPointerException e) {
    	            e.printStackTrace();
    	        }
    	    });
    	    
    	    ayarlarSayfasiController.profilGuncellendiKancasiBagla(yeniAd -> {
    	        if (yeniAd == null || yeniAd.isBlank()) {
    	            return;
    	        }

    	        String[] yeniParcalar = yeniAd.split("[_ ]+");
    	        String yeniBasHarf = "";
    	        for (int i = 0; i < yeniParcalar.length && yeniBasHarf.length() < 2; i++) {
    	            if (!yeniParcalar[i].isEmpty()) {
    	                yeniBasHarf += yeniParcalar[i].charAt(0);
    	            }
    	        }

    	        if (profilBasHarf != null) {
    	            profilBasHarf.setText(yeniBasHarf.toUpperCase(trDil));
    	        }
    	        if (profilAdi != null) {
    	            profilAdi.setText(yeniAd);
    	        }
    	        if (hosGeldinEtiketi != null) {
    	            hosGeldinEtiketi.setText("Hoş geldin, " + yeniAd + " • "
    	                    + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", trDil)));
    	        }
    	        if (genelBakisSayfasi != null && genelBakisSayfasi.getScene() != null
    	                && genelBakisSayfasi.getScene().getWindow() instanceof Stage) {
    	            Stage stage = (Stage) genelBakisSayfasi.getScene().getWindow();
    	            stage.setTitle("Ortaklar Bütçe - " + yeniAd);
    	        }
    	    });
    	}

        // program acilirken mevcut butun aciklamalar onek agacina eklenir, ayni aciklama tekrar gectikce kullanim sayisi artar
        for(Islem islem : yonetici.gecmisiGetir().diziyeCevir()) {
            onekAgaci.ekle(islem.aciklamaGetir());
        }


        // berkayin sayfalarina veri baglanir: butce sayfasina butce yoneticisi, raporlar sayfasina islem gecmisi ve bildirim kuyrugu
        butceSayfasiController.yoneticideBagla(butceYoneticisi); // kayitli limitler dosyadan okunur

        butceSayfasiController.gecmisiBagla(yonetici.gecmisiGetir()); // kategori silinirken o kategoride islem var mi diye bakilir

        for(Islem islem : yonetici.gecmisiGetir().diziyeCevir()) {
            // limitler aylik oldugu icin sadece bu ayin giderleri butceye eklenir
            LocalDate tarih = islem.tarihGetir();
            boolean buAy = tarih.getYear() == LocalDate.now().getYear() && tarih.getMonth() == LocalDate.now().getMonth();
            if(islem.turGetir().equals("GIDER") && buAy) butceYoneticisi.harcamaEkle(islem.kategoriGetir(), islem.tutarGetir(), bildirimler);
        }
        butceSayfasiController.kartlariYenile();
        raporlarSayfasiController.verileriBagla(yonetici.gecmisiGetir(), bildirimler);

        // bildirim paneli zile tiklaninca acilan kucuk pencerenin icine konur
        bildirimler.enqueue("Sisteme giriş yapıldı.");
        bildirimPaneli.kuyruguBagla(bildirimler);
        bildirimPenceresi.getContent().add(bildirimPaneli);
        bildirimPenceresi.setAutoHide(true); // disariya tiklaninca kapanir
        bildirimPenceresi.setOnHidden(olay -> zilNoktasiniGuncelle()); // panel kapaninca: okundu denmisse nokta kaybolur

        // aciklama kutusuna her harf yazildiginda oneriler yenilenir
        aciklamaAlani.textProperty().addListener((ozellik, eskiMetin, yeniMetin) -> onerileriGoster(yeniMetin));
        // oneri listesi: beyaz zemin, secili satir acik mor
        oneriMenusu.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #EFE6DA; -fx-border-radius: 8; -fx-accent: #F3ECFA; -fx-selection-bar: #F3ECFA; -fx-selection-bar-text: #4B2A7A;");

        turKutusu.getItems().addAll("GELIR", "GIDER");
        turKutusu.setValue("GIDER");
        kategorileriDoldur();
        turKutusu.setOnAction(olay -> kategorileriDoldur()); // tur degisince kategori listesi de degisir
        kategoriKutusu.setCellFactory(liste -> new KategoriHucresi()); // acilan listedeki satirlar
        kategoriKutusu.setButtonCell(new KategoriHucresi()); // kutunun kendisinde gorulen secili kategori
        grafikTuru.getItems().addAll("Giderler", "Gelirler");
        grafikTuru.setValue("Giderler");
        grafikTuru.setOnAction(olay -> grafigiGuncelle());
        tarihSecici.setValue(LocalDate.now());

        // uc tarih kutusunun takvimi de ayni gorunsun
        takvimiSusle(tarihSecici);
        takvimiSusle(baslangicFiltresi);
        takvimiSusle(bitisFiltresi);

        // kutulara tiklaninca cerceve mor, cikinca gri olsun
        // -fx-focus-color ve -fx-faint-focus-color: javafx'in kendi mavi odak cizgisini kapatir, sadece bizim mor cerceve gorunur
        String yaziStili="-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-border-color: ";
        odakRengiEkle(tutarAlani, tutarAlani, yaziStili+"#E4D6C3;", yaziStili+"#4B2A7A;");
        odakRengiEkle(aciklamaAlani, aciklamaAlani, yaziStili+"#E4D6C3;", yaziStili+"#4B2A7A;");
        odakRengiEkle(tarihSecici, tarihSecici, yaziStili+"#E4D6C3;", yaziStili+"#4B2A7A;");

        // -fx-accent ve -fx-selection-bar: acilan listede secili ve uzerine gelinen satirin zemini, -fx-selection-bar-text: o satirin yazi rengi
        String turStili="-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-accent: #F3ECFA; -fx-selection-bar: #F3ECFA; -fx-selection-bar-non-focused: #F3ECFA; -fx-selection-bar-text: #4B2A7A; -fx-border-color: ";

        odakRengiEkle(turKutusu, turKutusu, turStili+"#E4D6C3;", turStili+"#4B2A7A;");
        odakRengiEkle(kategoriKutusu, kategoriKutusu, turStili+"#E4D6C3;", turStili+"#4B2A7A;");

        String aramaStili="-fx-background-color: white; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 0 12 0 12; -fx-border-color: ";
        odakRengiEkle(aramaAlani, aramaKutusu, aramaStili+"#E4D6C3;", aramaStili+"#4B2A7A;");

        // filtre seridindeki kutular: beyaz zemin, tiklaninca mor cerceve
        String filtreStili = "-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-border-color: ";
        odakRengiEkle(aciklamaFiltresi, aciklamaFiltresi, filtreStili + "#E4D6C3;", filtreStili + "#4B2A7A;");
        aciklamaFiltresi.textProperty().addListener((ozellik, eskiMetin, yeniMetin) -> listeyiGuncelle()); // her harf yazildiginda liste yeniden suzulur

        // filtre seridindeki secim kutulari: beyaz zemin, acilan listede acik mor secim rengi
        String filtreSecimStili="-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-focus-color: transparent; -fx-faint-focus-color: transparent; -fx-accent: #F3ECFA; -fx-selection-bar: #F3ECFA; -fx-selection-bar-non-focused: #F3ECFA; -fx-selection-bar-text: #4B2A7A; -fx-border-color: ";
        odakRengiEkle(turFiltresi, turFiltresi, filtreSecimStili+"#E4D6C3;", filtreSecimStili+"#4B2A7A;");
        odakRengiEkle(kategoriFiltresi, kategoriFiltresi, filtreSecimStili+"#E4D6C3;", filtreSecimStili+"#4B2A7A;");
        odakRengiEkle(baslangicFiltresi, baslangicFiltresi, filtreSecimStili+"#E4D6C3;", filtreSecimStili+"#4B2A7A;");
        odakRengiEkle(bitisFiltresi, bitisFiltresi, filtreSecimStili+"#E4D6C3;", filtreSecimStili+"#4B2A7A;");


        // tutar araligi kutulari: aciklama filtresiyle ayni gorunum, her yazildiginda liste yeniden suzulur
        odakRengiEkle(enAzFiltresi, enAzFiltresi, filtreStili + "#E4D6C3;", filtreStili + "#4B2A7A;");
        odakRengiEkle(enCokFiltresi, enCokFiltresi, filtreStili + "#E4D6C3;", filtreStili + "#4B2A7A;");
        enAzFiltresi.textProperty().addListener((ozellik, eskiMetin, yeniMetin) -> listeyiGuncelle());
        enCokFiltresi.textProperty().addListener((ozellik, eskiMetin, yeniMetin) -> listeyiGuncelle());

        // once secenekler ve baslangic degerleri verilir, sonra degisince listeyi guncelleme baglanir
        turFiltresi.getItems().addAll("Tüm türler", "GELIR", "GIDER");
        turFiltresi.setValue("Tüm türler");

        kategoriFiltresiniDoldur();

        kategoriFiltresi.setCellFactory(liste -> new KategoriHucresi());
        kategoriFiltresi.setButtonCell(new KategoriHucresi());

        turFiltresi.setOnAction(olay -> listeyiGuncelle());
        kategoriFiltresi.setOnAction(olay -> listeyiGuncelle());
        baslangicFiltresi.valueProperty().addListener((ozellik, eskiTarih, yeniTarih) -> listeyiGuncelle());
        bitisFiltresi.valueProperty().addListener((ozellik, eskiTarih, yeniTarih) -> listeyiGuncelle());

        // siralama secenekleri, tarih secenekleri listeyi bastan/sondan gezer, digerleri merge sort ile siralanir
        siralamaKutusu.getItems().addAll("Tarih: yeniden eskiye", "Tarih: eskiden yeniye", "Tutar: çoktan aza", "Tutar: azdan çoğa", "Açıklama: A → Z");
        siralamaKutusu.setValue("Tarih: yeniden eskiye");
        odakRengiEkle(siralamaKutusu, siralamaKutusu, turStili+"#E4D6C3;", turStili+"#4B2A7A;"); // tur kutusuyla ayni gorunum
        siralamaKutusu.setOnAction(olay -> listeyiGuncelle());

        kumbaralariGoster();
        listeyiGuncelle();

        genelBakisSekmesineGec(); // acilista genel bakis secili gorunsun
    }

    // ekle butonuna basinca calisir, duzenleme modundaysa (buton "Kaydet" yaziyorsa) secili islemi gunceller
    @FXML
    public void ekleTiklandi() throws IOException {
        // tutar ve tarih kontrolu: hatali girisse uyari cikar ve islem yapilmaz
        if(tutarAlani.getText().isBlank()) {
            uyariGoster("Tutar boş bırakılamaz.");
            return;
        }
        if(tarihSecici.getValue() == null) {
            uyariGoster("Tarih seçilmeli.");
            return;
        }
        double tutar;
        try {
            // "99,90" yazilirsa da kabul edilsin diye virgul noktaya cevrilir
            tutar = Double.parseDouble(tutarAlani.getText().trim().replace(',', '.'));
        }catch(NumberFormatException e) {
            uyariGoster("Tutar sadece sayı olmalı (ör. 250 veya 99,90).");
            return;
        }
        if(tutar <= 0) {
            uyariGoster("Tutar sıfırdan büyük olmalı.");
            return;
        }

        if(duzenlenen != null) {
            // duzenleme modu: islemin numarasi ayni kalir, bilgileri degisir
            yonetici.islemGuncelle(duzenlenen.idGetir(), turKutusu.getValue(), tutar, tarihSecici.getValue(), kategoriKutusu.getValue(), aciklamaAlani.getText());
        }else {
            yonetici.islemEkle(turKutusu.getValue(), tutar, tarihSecici.getValue(), kategoriKutusu.getValue(), aciklamaAlani.getText());

            // gider ise butce yoneticisine de eklenir, kategori limiti asilirsa kuyruga bildirim duser
            LocalDate secilen = tarihSecici.getValue();
            boolean buAy = secilen.getYear() == LocalDate.now().getYear() && secilen.getMonth() == LocalDate.now().getMonth();
            if(turKutusu.getValue().equals("GIDER") && buAy) butceYoneticisi.harcamaEkle(kategoriKutusu.getValue(), tutar, bildirimler);
        }

        onekAgaci.ekle(aciklamaAlani.getText()); // yeni aciklama da onek agacina eklenir
        formuSifirla();
        listeyiGuncelle();
    }

    // satirdaki kalem butonuna basinca islemin bilgilerini forma doldurur ve formu duzenleme moduna alir
    private void duzenleTiklandi(Islem islem) {
        islemlerSekmesineGec(); // genel bakistaki son islemlerden basilirsa da form gorunsun
        duzenlenen = islem;

        turKutusu.setValue(islem.turGetir()); // tur degisince kategori listesi de ona gore dolar
        kategoriKutusu.setValue(islem.kategoriGetir());
        // tam sayi tutarlar "15000.0" yerine "15000" gorunsun
        double t = islem.tutarGetir();
        tutarAlani.setText(t == Math.floor(t) ? String.valueOf((long) t) : String.valueOf(t));
        tarihSecici.setValue(islem.tarihGetir());
        aciklamaAlani.setText(islem.aciklamaGetir());
        oneriMenusu.hide(); // aciklama yazilinca acilan oneri listesi kapansin

        ekleButonu.setText("Kaydet");
        vazgecButonu.setVisible(true);
        vazgecButonu.setManaged(true);
        tutarAlani.requestFocus();
    }

    // vazgec butonuna basinca duzenlemeden cikar, hicbir sey degismez
    @FXML
    public void vazgecTiklandi() {
        formuSifirla();
    }

    // formu bosaltir ve tekrar yeni islem ekleme moduna dondurur
    private void formuSifirla() {
        duzenlenen = null;
        tutarAlani.clear();
        aciklamaAlani.clear();
        ekleButonu.setText("Ekle");
        vazgecButonu.setVisible(false);
        vazgecButonu.setManaged(false);
    }

    // hatali giriste kullaniciya uyari penceresi gosterir
    private void uyariGoster(String mesaj) {
        Alert uyari = new Alert(Alert.AlertType.WARNING);
        uyari.setHeaderText("Hatalı giriş"); // baslik cubugu kalktigi icin baslik pencerenin icinde yazilir
        uyari.setContentText(mesaj);
        uyari.setGraphic(pencereIkonu("!", "pencere-ikon-uyari"));
        ((Button) uyari.getDialogPane().lookupButton(ButtonType.OK)).setText("Tamam");
        pencereyiSusle(uyari);
        uyari.showAndWait();
    }

    // pencereyi temaya uydurur: windows baslik cubugu kalkar, krem yuvarlak koseli kart olur, ana pencerenin ortasinda acilir
    private void pencereyiSusle(Dialog<?> pencere) {
        DialogPane panel = pencere.getDialogPane();
        panel.getStylesheets().add(getClass().getResource("tema.css").toExternalForm()); // pencere ayri sahne oldugu icin tema ayrica eklenir
        panel.getStyleClass().add("ozel-pencere");
        pencere.initOwner(genelBakisSayfasi.getScene().getWindow()); // uygulamanin ortasinda acilsin
        pencere.initStyle(StageStyle.TRANSPARENT); // baslik cubugu ve kenarlik olmaz
        if(panel.getScene() != null) panel.getScene().setFill(Color.TRANSPARENT); // yuvarlak koselerin disi saydam kalsin
    }

    // pencerelerin basindaki yuvarlak ikon: "!" uyari icin kirmizi, "?" soru icin mor
    private Label pencereIkonu(String isaret, String renkSinifi) {
        Label ikon = new Label(isaret);
        ikon.getStyleClass().addAll("pencere-ikon", renkSinifi);
        return ikon;
    }

    // ileri al butonuna basinca calisir
    @FXML
    public void ileriAlTiklandi() throws IOException {
        yonetici.ileriAl();
        listeyiGuncelle();
    }

    // satirdaki cop kutusuna basinca o islemi siler
    private void islemSilTiklandi(Islem islem) {
        try {
            yonetici.islemSil(islem.idGetir());
        }catch(IOException e) {
            e.printStackTrace();
        }

        listeyiGuncelle();
    }

    // geri al butonuna basinca calisir
    @FXML
    public void geriAlTiklandi() throws IOException {
        yonetici.geriAl();
        listeyiGuncelle();
    }

    // secili siralamaya gore islemleri dizi olarak dondurur
    // tarih siralamalarinda siralama yapilmaz, cift yonlu liste ya sondan ya bastan gezilir
    private Islem[] siraliDiziGetir(IslemGecmisi gecmis) {
        String secim = siralamaKutusu.getValue();
        if(secim.equals("Tarih: yeniden eskiye")) return gecmis.tersDiziyeCevir();
        if(secim.equals("Tarih: eskiden yeniye")) return gecmis.diziyeCevir();
        if(secim.equals("Tutar: çoktan aza")) return Siralayici.sirala(gecmis.diziyeCevir(), "TUTAR", false);
        if(secim.equals("Tutar: azdan çoğa")) return Siralayici.sirala(gecmis.diziyeCevir(), "TUTAR", true);
        return Siralayici.sirala(gecmis.diziyeCevir(), "ACIKLAMA", true);
    }

    // listeyi secilen siralamaya gore bastan doldurur, alttaki bilgileri gunceller
    private void listeyiGuncelle() {
        islemSatirlari.getChildren().clear();
        IslemGecmisi gecmis = yonetici.gecmisiGetir();

        if(gecmis.bosMu()) islemSatirlari.getChildren().add(bilgiYazisi("Henüz işlem yok"));

        Islem[] islemler = siraliDiziGetir(gecmis);

        tutarAraliginiHesapla(gecmis); // tutar filtresi doluysa agactan araliktaki islemler bulunur

        // sadeece filtreye uyan islemler listeye eklenir
        int listelenen = 0;
        double listelenenGelir=0;
        double listelenenGider=0;
        for(Islem islem : islemler) {
            if(filtreyeUyuyorMu(islem)) {
                islemSatirlari.getChildren().add(satirOlustur(islem, true));
                listelenen++;

                // ozet kartlari icin listede gorunen islemlerin toplami
                if(islem.turGetir().equals("GELIR")) listelenenGelir += islem.tutarGetir();
                else listelenenGider += islem.tutarGetir();
            }
        }

        if(!gecmis.bosMu() && listelenen == 0) islemSatirlari.getChildren().add(bilgiYazisi("Filtreye uyan işlem yok"));

        // geri al butonu: yigindaki islem sayisini yazar, ustune gelince siradaki islemi gosterir
        int geriAlinabilecek=yonetici.geriAlinabilecekSayi();
        Islem siradaki=yonetici.siradakiGeriAlinacak();
        if(geriAlinabilecek>0) geriAlButonu.setText("Geri Al ("+geriAlinabilecek+")");
        else geriAlButonu.setText("Geri Al");

        if(siradaki!=null) {
            // son yapilan ekleme ise geri alinca silinir, silme ise geri gelir
            String kayitTuru = yonetici.siradakiGeriAlmaTuru();
            String ne;
            if(kayitTuru.equals("EKLEME")) ne = "Eklenen silinecek: #";
            else if(kayitTuru.equals("SILME")) ne = "Silinen geri gelecek: #";
            else ne = "Eski haline dönecek: #";

            geriAlButonu.setTooltip(new Tooltip(ne + siradaki.idGetir() + " " + siradaki.aciklamaGetir()));
        }
        else geriAlButonu.setTooltip(null);

        geriAlButonu.setDisable(!yonetici.geriAlinabilirMi());

        // ileri al butonu: ikinci yigindaki kayit sayisini yazar, ustune gelince siradaki kaydi gosterir
        int ileriAlinabilecek = yonetici.ileriAlinabilecekSayi();
        Islem ileriSiradaki = yonetici.siradakiIleriAlinacak();
        if(ileriAlinabilecek > 0) ileriAlButonu.setText("İleri Al (" + ileriAlinabilecek + ")");
        else ileriAlButonu.setText("İleri Al");

        if(ileriSiradaki != null) {
            String kayitTuru = yonetici.siradakiIleriAlmaTuru();
            String ne;
            if(kayitTuru.equals("EKLEME")) ne = "Tekrar eklenecek: #";
            else if(kayitTuru.equals("SILME")) ne = "Tekrar silinecek: #";
            else ne = "Tekrar güncellenecek: #";

            ileriAlButonu.setTooltip(new Tooltip(ne + ileriSiradaki.idGetir() + " " + ileriSiradaki.aciklamaGetir()));
        }else ileriAlButonu.setTooltip(null);
        ileriAlButonu.setDisable(ileriAlinabilecek == 0);

        // genel bakistaki son islemler karti: listeyi sondan basa gezip ilk 5 islemi alir
        sonIslemSatirlari.getChildren().clear();
        if(gecmis.bosMu()) sonIslemSatirlari.getChildren().add(bilgiYazisi("Henüz işlem yok"));
        Islem[] tersten = gecmis.tersDiziyeCevir();
        for(int i=0; i<tersten.length && i<5; i++) {
            sonIslemSatirlari.getChildren().add(satirOlustur(tersten[i], false));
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
        // kumbaralara atilan para bakiyeden dusulur
        bakiyeEtiketi.setText(String.format(tr, "%,.2f ₺", toplamGelir - toplamGider - kumbaraYonetici.toplamPara()));

        // islemler sayfasindaki ozet kartlari: sadece listede gorunen (filtreye uyan) islemlerin toplamlari
        ozetIslemSayisi.setText(String.valueOf(listelenen));
        ozetToplamGelir.setText(String.format(tr, "%,.2f ₺", listelenenGelir));
        ozetToplamGider.setText(String.format(tr, "%,.2f ₺", listelenenGider));
        ozetNet.setText(String.format(tr, "%,.2f ₺", listelenenGelir - listelenenGider));

        ayOzetiniGuncelle(gecmis);
        kategoriKartiniGuncelle(gecmis);
        grafigiGuncelle();
        butceyiYenile(gecmis); // islem eklenince, silinince, guncellenince veya geri alininca butce de guncellenir
        zilNoktasiniGuncelle(); // butce uyarisi kuyruga dustuyse zilde kirmizi nokta cikar
    }

    // odaklanan kutuya tiklaninca boyanan kutuya oda k stilini verir, kutudan cikinca normal stile dondurur
    private void odakRengiEkle(Node odaklanan, Node boyanan, String normalStil, String odakStil) {
        boyanan.setStyle(normalStil);
        odaklanan.focusedProperty().addListener((ozellik, eskiDeger, odakli) -> {
            if(odakli) boyanan.setStyle(odakStil);
            else boyanan.setStyle(normalStil);
        });
    }

    // liste bos oldugunda veya arama sonucu yoksa gosterilen gri bilgi yazisini olusturur
    private Label bilgiYazisi(String metin) {
        Label yazi=new Label(metin);
        yazi.setStyle("-fx-text-fill: #8A7F98; -fx-padding: 16 12 16 12;");
        return yazi;
    }

    // bir islemi tablo satiri gibi gorunen yatay bir kutuya cevirir
    // butonlu false ise satirin sonuna duzenle ve sil butonlari konmaz (genel bakistaki son islemler icin)
    private HBox satirOlustur(Islem islem, boolean butonlu) {
        boolean gelir = islem.turGetir().equals("GELIR");
        String renk = gelir ? "#067647" : "#D92D20"; // gelir yesil, gider kirmizi
        String yaziStili = "-fx-text-fill: #1E1B2E; -fx-font-weight: bold;"; // koyu lacivert ve kalin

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

        Label kategori = new Label(islem.kategoriGetir());
        kategori.setGraphic(Kategoriler.ikonKutusu(islem.kategoriGetir(), 28)); // ismin soluna ikon
        kategori.setGraphicTextGap(8);
        kategori.setPrefWidth(150);
        kategori.setStyle(yaziStili);

        Label aciklama = new Label(islem.aciklamaGetir());
        aciklama.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(aciklama, Priority.ALWAYS); // aciklama kalan butun genisligi kaplar
        aciklama.setStyle(yaziStili);

        Label tutar = new Label((gelir ? "+" : "-") + String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", islem.tutarGetir()));
        tutar.setPrefWidth(150);
        tutar.setStyle("-fx-text-fill: " + renk + "; -fx-font-weight: bold;");

        // satirin sonundaki cop kutusu: ustune gelince kirmizi olur, basinca islemi siler
        SVGPath cop = new SVGPath();
        cop.setContent("M4 7h16 M10 11v6 M14 11v6 M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2 -2l1 -12 M9 7v-3a1 1 0 0 1 1 -1h4a1 1 0 0 1 1 1v3");
        cop.setFill(Color.TRANSPARENT);
        cop.setStroke(Color.web("#8A7F98"));
        cop.setStrokeWidth(1.8);
        Button sil = new Button();
        sil.setGraphic(cop);
        sil.setMinWidth(30);
        sil.setPrefWidth(30);
        sil.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        sil.setOnMouseEntered(olay -> cop.setStroke(Color.web("#D92D20")));
        sil.setOnMouseExited(olay -> cop.setStroke(Color.web("#8A7F98")));
        sil.setOnAction(olay -> islemSilTiklandi(islem));

        // cop kutusunun yanindaki kalem: ustune gelince mor olur, basinca islemin bilgilerini duzenlemek icin forma dolar
        SVGPath kalem=new SVGPath();
        kalem.setContent("M4 20h4L19 9l-4-4L4 16v4z M13 7l4 4");
        kalem.setFill(Color.TRANSPARENT);
        kalem.setStroke(Color.web("#8A7F98"));
        kalem.setStrokeWidth(1.8);
        Button duzenle = new Button();
        duzenle.setGraphic(kalem);
        duzenle.setMinWidth(30);
        duzenle.setPrefWidth(30);
        duzenle.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        duzenle.setOnMouseEntered(olay -> kalem.setStroke(Color.web("#4B2A7A")));
        duzenle.setOnMouseExited(olay -> kalem.setStroke(Color.web("#8A7F98")));
        duzenle.setOnAction(olay -> duzenleTiklandi(islem));

        HBox satir = new HBox(10, noKutusu, tarih, tur, kategori, aciklama, tutar);
        if(butonlu) satir.getChildren().addAll(duzenle, sil);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.setStyle("-fx-padding: 12; -fx-background-color: transparent; -fx-border-color: transparent transparent #EADBC4 transparent;"); // zemin seffaf: kartin rengi gorunur
        return satir;
    }

    // menudeki Genel Bakis butonuna basinca calisir
    @FXML
    public void genelBakisSekmesineGec() {
        sayfaGoster(genelBakisSayfasi, genelBakisMenu);
    }

    // sag ustteki "+ Yeni Islem" butonuna basinca calisir
    @FXML
    public void yeniIslemTiklandi() {
        islemlerSekmesineGec(); // islemler sayfasini acar ve menude secili yapar
        tutarAlani.requestFocus(); // imleci tutar kutusuna getirir, kullanici hemen yazabilir
    }

    // menudeki Islemler butonuna basinca calisir
    @FXML
    public void islemlerSekmesineGec() {
        // butce sayfasinda kategori eklenmis veya silinmis olabilir, listeler yenilenir
        kategorileriDoldur();
        kategoriFiltresiniDoldur();
        sayfaGoster(islemlerSayfasi, islemlerMenu);
    }


    // menudeki Butce butonuna basinca calisir, sayfa berkayin butce.fxml dosyasindan gelir
    @FXML
    public void butceSekmesineGec() {
        butceSayfasiController.kartlariYenile(); // limit cubuklari son harcamalara gore yeniden cizilir
        sayfaGoster(butceSayfasi, butceMenu);
    }

    // menudeki Raporlar butonuna basinca calisir, sayfa berkayin raporlar.fxml dosyasindan gelir
    @FXML
    public void raporlarSekmesineGec() {
        raporlarSayfasiController.yenileTiklandi(); // sayfa her acildiginda son islemlere gore yeniden hesaplanir
        sayfaGoster(raporlarSayfasi, raporlarMenu);
    }

    // menudeki Ayarlar butonuna basinca calisir, sayfa berkayin ayarlar.fxml dosyasindan gelir
    @FXML
    public void ayarlarSekmesineGec() {
        sayfaGoster(ayarlarSayfasi, null); // ayarlar artik profil menusunden acilir, sol menude secili bir sey olmaz
    }

    // menudeki Cikis butonuna basinca uygulamayi kapatir
    @FXML
    public void cikisMenusuTiklandi() {
        Platform.exit();
    }


    // zile tiklaninca bildirim panelini zilin hemen altinda acar, disari tiklaninca kapanir
    @FXML
    public void zilTiklandi() {
        bildirimPaneli.kuyruktakiBildirimleriCek(); // kuyrukta bekleyen yeni bildirimler panele alinir
        zilNoktasiniGuncelle(); // kuyruk bosaldi, nokta kaybolur
        Bounds zil = zilIkonu.localToScreen(zilIkonu.getBoundsInLocal());
        bildirimPenceresi.show(zilIkonu, zil.getMaxX() - 360, zil.getMaxY() + 8);
    }


    // gorulmemis bildirim varsa (kuyrukta veya panelde okunmamis) zilin ustundeki kirmizi noktayi gosterir
    private void zilNoktasiniGuncelle() {
        // kuyrukta bekleyen ya da panelde okunmamis bildirim varsa nokta gorunur
        zilNoktasi.setVisible(bildirimler.BildirimVarMi() || bildirimPaneli.okunmamisSayisi() > 0);
    }


    // kumbaralara atilan para dusulmus guncel bakiye: butun gelirler - butun giderler - kumbaralardaki para
    private double bakiyeHesapla() {
        double bakiye = 0;
        for(Islem islem : yonetici.gecmisiGetir().diziyeCevir()) {
            if(islem.turGetir().equals("GELIR")) bakiye += islem.tutarGetir();
            else bakiye -= islem.tutarGetir();
        }
        return bakiye - kumbaraYonetici.toplamPara();
    }


    // sag ustteki profil kutusuna tiklaninca altinda ayarlar ve cikis menusu acilir
    @FXML
    public void profilTiklandi() {
        ContextMenu menu = new ContextMenu();
        menu.getStyleClass().add("profil-menu"); // gorunum tema.css'teki .profil-menu sinifindan gelir

        MenuItem ayarlar = new MenuItem("Ayarlar");
        ayarlar.setOnAction(olay -> ayarlarSekmesineGec());
        MenuItem cikis = new MenuItem("Çıkış");
        cikis.getStyleClass().add("cikis-secenegi"); // kirmizi gorunsun
        cikis.setOnAction(olay -> ayarlarSayfasiController.cikisTiklandi()); // onay penceresi ayarlar sayfasindaki metottan gelir

        menu.getItems().addAll(ayarlar, cikis);
        menu.setMinWidth(profilHapi.getWidth()); // menu profil kutusuyla ayni genislikte olsun
        menu.show(profilHapi, Side.BOTTOM, 0, 8); // kutunun 8 piksel altinda acilir
    }

    // tum sayfalari gizler, sadece verilen sayfayi gosterir ve menude onu secili yapar
    private void sayfaGoster(VBox sayfa, Button menu) {
        VBox[] sayfalar = {genelBakisSayfasi, islemlerSayfasi, butceSayfasi, raporlarSayfasi, ayarlarSayfasi};
        for(VBox s : sayfalar) {
            s.setVisible(false);
            s.setManaged(false);
        }

        sayfa.setVisible(true);
        sayfa.setManaged(true);

        baslikKutusu.setVisible(sayfa == genelBakisSayfasi); // diger sayfalarin kendi basliklari var

        // renkler tema.css'te: once butun menulerden "menu-secili" sinifi kaldirilir, sonra sadece tiklanana eklenir
        Button[] menuler = {genelBakisMenu, butceMenu, raporlarMenu, islemlerMenu};
        for(Button m : menuler) m.getStyleClass().remove("menu-secili");
        if(menu != null) menu.getStyleClass().add("menu-secili");
    }

    // ustteki 3 karti bu ayin islemlerine gore doldurur
    private void ayOzetiniGuncelle(IslemGecmisi gecmis) {
        LocalDate bugun = LocalDate.now();
        LocalDate gecenAy = bugun.minusMonths(1);
        double buAyGelir = 0;
        double buAyGider = 0;
        double gecenAyGider = 0;
        int buAyIslemSayisi=0;

        // listeyi bastan sona gezip bu ayin ve gecen ayin tutarlarini ayri ayri toplar
        for(Islem islem : gecmis.diziyeCevir()) {
            LocalDate tarih = islem.tarihGetir();
            boolean gelir = islem.turGetir().equals("GELIR");
            if(tarih.getYear() == bugun.getYear() && tarih.getMonth() == bugun.getMonth()) {
                buAyIslemSayisi++;
                if(gelir) buAyGelir += islem.tutarGetir();
                else buAyGider += islem.tutarGetir();
            }else if(!gelir && tarih.getYear() == gecenAy.getYear() && tarih.getMonth() == gecenAy.getMonth()) {
                gecenAyGider += islem.tutarGetir();
            }
        }

        Locale tr = Locale.forLanguageTag("tr-TR");

        // mavi kart: bu ay harcanan ve gecen aya gore degisim
        buAyGiderEtiketi.setText(String.format(tr, "%,.2f ₺", buAyGider));
        buAyIslemEtiketi.setText(buAyIslemSayisi + " işlem");
        if(gecenAyGider == 0) {
            gecenAyEtiketi.setText("Geçen ay gider kaydı yok");
        }else {
            double degisim = (buAyGider - gecenAyGider) / gecenAyGider * 100; // yuzde degisim
            if(degisim<=0) gecenAyEtiketi.setText(String.format(tr, "Geçen aya göre %%%.0f az", -degisim));
            else gecenAyEtiketi.setText(String.format(tr, "Geçen aya göre %%%.0f fazla", degisim));
        }

        // yesil kart: bu ay gelir - gider ve tasarruf orani
        double net = buAyGelir-buAyGider;
        netTasarrufEtiketi.setText(String.format(tr, "%,.2f ₺", net));
        if(buAyGelir==0) tasarrufOraniEtiketi.setText("Bu ay gelir kaydı yok");
        else if(net<0) tasarrufOraniEtiketi.setText("Giderler geliri aştı");
        else tasarrufOraniEtiketi.setText(String.format(tr, "Tasarruf oranı: %%%.0f", net / buAyGelir * 100));

        // sagdaki kart: gelirin yuzde kaci harcandi, orana gore renk ve mesaj
        double oran;
        if(buAyGelir ==0) oran=(buAyGider > 0) ? 1.01 : 0; //gelir yoksa: gider varsa asilmis say
        else oran= buAyGider/buAyGelir;

        if(buAyGelir==0) harcamaOraniEtiketi.setText("-");
        else harcamaOraniEtiketi.setText(String.format(tr, "%%%.0f", oran * 100));
        harcamaCubugu.setProgress(Math.min(oran,1)); //cubuk en fazla tam dolar

        // orana gore: yazi rengi, kapsulun acik zemini ve cubugun gecisli rengi
        String renk;
        String zemin;
        String cubuk;
        String baslik;
        if(oran>1) {
            renk="#D92D20";
            zemin="#FEE4E2";
            cubuk="linear-gradient(to right, #F04438, #FDB022)"; // kirmizidan sariya
            baslik="Gelirini aştın";
        }else if(oran>=0.8) {
            renk="#B54708";
            zemin="#FEF0C7";
            cubuk="linear-gradient(to right, #F79009, #FDB022)";
            baslik="Dikkat";
        }else {
            renk="#067647";
            zemin="#DCFAE6";
            cubuk="linear-gradient(to right, #43C690, #067647)";
            baslik="Yolundasın";
        }

        durumBaslikEtiketi.setText(baslik);
        durumBaslikEtiketi.setStyle("-fx-background-color: "+zemin+"; -fx-text-fill: "+renk+"; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 14; -fx-padding: 4 14 4 14;");
        harcamaCubugu.setStyle("-cubuk-rengi: "+cubuk+";"); // tema.css'teki .bar bu rengi kullanir
    }

    // genel bakistaki kategoriler kartini bu ayin giderlerine gore doldurur, en cok harcanan 5 kategori gosterilir
    private void kategoriKartiniGuncelle(IslemGecmisi gecmis) {
        LocalDate bugun = LocalDate.now();
        String[] kategoriler = butceYoneticisi.kategorileriGetir(); // butce sayfasinda eklenen kategoriler de sayilir
        double[] toplamlar = new double[kategoriler.length]; // her kategorinin bu ayki toplami, sirasi kategoriler dizisiyle ayni
        double genelToplam = 0;

        // listeyi bastan sona gezip bu ayin giderlerini kategorisine gore toplar
        for(Islem islem : gecmis.diziyeCevir()) {
            LocalDate tarih = islem.tarihGetir();
            if(!islem.turGetir().equals("GIDER") || tarih.getYear() != bugun.getYear() || tarih.getMonth() != bugun.getMonth()) continue;
            for(int i=0; i<kategoriler.length; i++) {
                if(kategoriler[i].equals(islem.kategoriGetir())) {
                    toplamlar[i] += islem.tutarGetir();
                    break;
                }
            }

            genelToplam += islem.tutarGetir();
        }

        kategoriSatirlari.getChildren().clear();
        if(genelToplam == 0) {
            kategoriSatirlari.getChildren().add(bilgiYazisi("Bu ay gider kaydı yok"));
            return;
        }

        Locale tr = Locale.forLanguageTag("tr-TR");
        // her turda en buyuk toplami bulup satir yapar, sonra onu 0 yapar ki bir sonraki turda ikinci en buyuk bulunsun
        for(int adet=0; adet<5; adet++) {
            int enBuyuk=0;
            for(int i=1; i<toplamlar.length; i++) {
                if(toplamlar[i] > toplamlar[enBuyuk]) enBuyuk=i;
            }

            if(toplamlar[enBuyuk] == 0) break; // harcamasi olan kategori kalmadi

            String kategori = kategoriler[enBuyuk];
            Label ad = new Label(kategori);
            ad.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold;");
            Label tutar = new Label(String.format(tr, "%,.2f ₺", toplamlar[enBuyuk]));
            tutar.setStyle("-fx-text-fill: #8A7F98;");
            VBox yazilar=new VBox(2, ad, tutar);

            Region bosluk = new Region();
            HBox.setHgrow(bosluk, Priority.ALWAYS);
            Label yuzde = new Label(String.format(tr, "%%%.0f", toplamlar[enBuyuk] / genelToplam * 100));
            yuzde.setStyle("-fx-text-fill: "+Kategoriler.renkGetir(kategori) + "; -fx-font-weight: bold;");

            HBox satir=new HBox(10, Kategoriler.ikonKutusu(kategori, 40), yazilar, bosluk, yuzde);
            satir.setAlignment(Pos.CENTER_LEFT);
            kategoriSatirlari.getChildren().add(satir);
            toplamlar[enBuyuk] = 0;
        }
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

        // hesaplanan 12 aylik degerleri grafige verir, grafik kendini cizer
        if(gelirMi) harcamaGrafigi.veriVer(aylik, Color.web("#067647"), "Gelir");
        else harcamaGrafigi.veriVer(aylik, Color.web("#D92D20"), "Gider"); // gider kirmizi (listedeki ve kartlardaki renkle ayni)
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
            if(bulunan == null) islemSatirlari.getChildren().add(bilgiYazisi(id + " numaralı işlem bulunamadı"));
            else islemSatirlari.getChildren().add(satirOlustur(bulunan, true));
        }catch(NumberFormatException e) {
            islemSatirlari.getChildren().clear();
            islemSatirlari.getChildren().add(bilgiYazisi("Lütfen işlem numarası girin"));
        }
    }

    // aciklama kutusuna yazilan harflerle baslayan aciklamalari onek agacindan bulup kutunun altinda listeler
    private void onerileriGoster(String yazilan) {
        String[] oneriler = onekAgaci.oneriler(yazilan, 5);
        oneriMenusu.getItems().clear();
        for(String oneri : oneriler) {
            if(oneri.equalsIgnoreCase(yazilan.trim())) continue; // tamamen yazilmis olan aciklamayi tekrar onerme
            MenuItem secenek = new MenuItem(oneri);
            secenek.setOnAction(olay -> {
                aciklamaAlani.setText(oneri);
                aciklamaAlani.positionCaret(oneri.length()); // imleci metnin sonuna al
            });

            oneriMenusu.getItems().add(secenek);
        }

        if(oneriMenusu.getItems().isEmpty()) oneriMenusu.hide();
        else if(!oneriMenusu.isShowing()) oneriMenusu.show(aciklamaAlani, Side.BOTTOM, 0, 0); // kutunun hemen altinda ac
    }

    // islem filtre seridindeki kosullara uyuyor mu, uymuyorsa listede gosterilmez
    private boolean filtreyeUyuyorMu(Islem islem) {
        Locale tr = Locale.forLanguageTag("tr-TR");
        String aranan = aciklamaFiltresi.getText().trim().toLowerCase(tr);
        if(!aranan.isEmpty() && !islem.aciklamaGetir().toLowerCase(tr).contains(aranan)) return false;

        String tur = turFiltresi.getValue();
        if(!tur.equals("Tüm türler") && !islem.turGetir().equals(tur)) return false;

        String kategori = kategoriFiltresi.getValue();

        // liste yenilenirken kutunun degeri bir anligina null olabilir, o an kategori filtresi yok sayilir
        if(kategori != null && !kategori.equals("Tüm kategoriler") && !islem.kategoriGetir().equals(kategori)) return false;

        // tarih araligi: secilen gunler de dahil
        LocalDate baslangic = baslangicFiltresi.getValue();
        if(baslangic !=null && islem.tarihGetir().isBefore(baslangic)) return false;
        LocalDate bitis = bitisFiltresi.getValue();
        if(bitis !=null && islem.tarihGetir().isAfter(bitis)) return false;

        // tutar araligi: agactan bulunan islemlerden degilse gosterilmez
        if(aralikta != null && (islem.idGetir() >= aralikta.length || !aralikta[islem.idGetir()])) return false;

        return true;
    }


    // en az / en cok kutularina gore harcama agacini (BST) kurar, araliktaki islemleri agactan bulur ve id'lerini isaretler
    private void tutarAraliginiHesapla(IslemGecmisi gecmis) {
        double enAz = sayiyaCevir(enAzFiltresi.getText(), 0);
        double enCok = sayiyaCevir(enCokFiltresi.getText(), Double.MAX_VALUE);

        // iki kutu da bossa tutar filtresi yok
        if(enAz == 0 && enCok == Double.MAX_VALUE) {
            aralikta = null;
            return;
        }

        // butun islemler tutarina gore agaca eklenir, aralik sorgusu agacta yapilir
        HarcamaAgaci agac = new HarcamaAgaci();
        for(Islem islem : gecmis.diziyeCevir()) agac.ekle(islem);
        Islem[] sonuc = agac.aralikFiltrele(enAz, enCok);

        // araliktaki islemlerin id'si dizide true yapilir, listede sadece bunlar gosterilir
        int enBuyukId = 0;
        for(Islem islem : sonuc) {
            if(islem.idGetir() > enBuyukId) enBuyukId = islem.idGetir();
        }
        aralikta = new boolean[enBuyukId + 1];
        for(Islem islem : sonuc) aralikta[islem.idGetir()] = true;
    }

    // kutudaki yaziyi sayiya cevirir, bos veya sayi degilse verilen degeri dondurur
    private double sayiyaCevir(String metin, double bosIse) {
        try {
            return Double.parseDouble(metin.trim().replace(',', '.'));
        }catch(NumberFormatException e) {
            return bosIse;
        }
    }


    // butceyi islem listesine gore bastan hesaplar: harcananlar sifirlanir, bu ayin giderleri tekrar eklenir
    // boylece silme, guncelleme, geri alma ve ileri almadan sonra da butce dogru kalirr
    private void butceyiYenile(IslemGecmisi gecmis) {
        butceYoneticisi.harcamalariSifirla();
        BildirimKuyrugu gecici = new BildirimKuyrugu(); // her yenilemede ayni uyarilar zile tekrar tekrar dusmesin diye
        LocalDate bugun = LocalDate.now();
        for(Islem islem : gecmis.diziyeCevir()) {
            LocalDate tarih = islem.tarihGetir();
            boolean buAy = tarih.getYear() == bugun.getYear() && tarih.getMonth() == bugun.getMonth();
            if(islem.turGetir().equals("GIDER") && buAy) butceYoneticisi.harcamaEkle(islem.kategoriGetir(), islem.tutarGetir(), gecici);
        }
    }

    // filtre seridindeki kategori kutusunu doldurur, secili filtre listede hala varsa korunur
    private void kategoriFiltresiniDoldur() {
        String secili = kategoriFiltresi.getValue();
        kategoriFiltresi.setOnAction(null); // doldururken her setAll/setValue'da liste bastan cizilmesin (sekme gecisinde donma buydu)
        kategoriFiltresi.getItems().setAll("Tüm kategoriler", "Maaş");
        kategoriFiltresi.getItems().addAll(butceYoneticisi.kategorileriGetir());
        if(secili != null && kategoriFiltresi.getItems().contains(secili)) kategoriFiltresi.setValue(secili);
        else kategoriFiltresi.setValue("Tüm kategoriler");
        kategoriFiltresi.setButtonCell(new KategoriHucresi()); // liste yenilenince secili kategori kutuda tekrar gorunsun
        kategoriFiltresi.setOnAction(olay -> listeyiGuncelle()); // dinleyici geri takilir
        if(secili != null && !secili.equals(kategoriFiltresi.getValue())) listeyiGuncelle(); // secili kategori silinmisse liste bir kere yenilenir
    }

    // genel bakistaki kumbaralar kartini bastan doldurur: her kumbara icin kavanoz ve altinda adi
    private void kumbaralariGoster() {
        kumbaraSatiri.getChildren().clear();
        if(kumbaraYonetici.sayi() == 0) {
            kumbaraSatiri.getChildren().add(bilgiYazisi("Henüz kumbara yok, + Kumbara ile yeni bir tane aç"));
            return;
        }

        for(int i = 0; i < kumbaraYonetici.sayi(); i++) {
            Kumbara kumbara = kumbaraYonetici.getir(i);
            Kavanoz kavanoz = new Kavanoz(kumbara);

            kavanoz.setStyle("-fx-cursor: hand;");

            // fare basildigi yerden hic kipirdamadan birakildiysa gercek tiklamadir, surukleyip birakmaksa pencere acilmaz
            kavanoz.setOnMouseClicked(olay -> {
                if(olay.isStillSincePress()) paraAtmaPenceresi(kumbara, kavanoz);
            });


            Button kir = new Button("Kır");
            kir.getStyleClass().add("kir-butonu"); // gorunum tema.css'ten
            kir.setOnAction(olay -> kumbarayiKir(kumbara));

            VBox kutu = new VBox(10, kavanoz, kir); // altlik artik kavanozun icinde ciziliyor
            kutu.setAlignment(Pos.CENTER);
            kumbaraSatiri.getChildren().add(kutu);
        }
    }

    // kavanoza tiklaninca para secme penceresi acar, her butona basildikca o paradan bir tane kumbaraya atilir
    private void paraAtmaPenceresi(Kumbara kumbara, Kavanoz kavanoz) {
        Dialog<Void> pencere = new Dialog<>();
        pencere.setTitle(kumbara.adGetir() + " kumbarası");
        pencere.setHeaderText("Atmak istediğin paraya tıkla");
        pencere.getDialogPane().getButtonTypes().add(new ButtonType("Bitti", ButtonBar.ButtonData.OK_DONE));

        Label atilan = new Label("Bu seferde atılan: 0 ₺");
        atilan.setStyle("-fx-text-fill: #8A7F98;");
        int[] buSefer = {0}; // lambda icinden degistirebilmek icin tek elemanli dizi

        FlowPane paralar = new FlowPane(10, 10);
        paralar.setPrefWrapLength(340); // satira sigmayan butonlar alt satira gecer
        for(int s = 0; s < Kumbara.DEGERLER.length; s++) {
            int sira = s; // lambda icinde kullanmak icin degismeyen bir kopya
            Button para = new Button(Kumbara.DEGERLER[s] + " TL");
            // madeni paralar yuvarlak ve koyu yazili, kagit paralar dikdortgen ve beyaz yazili
            String sekil;
            if(Kumbara.madeniMi(s)) sekil = "-fx-background-radius: 30; -fx-min-width: 56; -fx-min-height: 56; -fx-text-fill: #1E1B2E;";
            else sekil = "-fx-background-radius: 6; -fx-min-width: 90; -fx-min-height: 44; -fx-text-fill: white;";
            para.setStyle("-fx-background-color: " + Kavanoz.RENKLER[s] + "; -fx-font-weight: bold; -fx-cursor: hand; " + sekil);

            para.setOnAction(olay -> {
                // bakiyede bu kadar para yoksa kumbaraya atilmaz, kirmizi uyari yazilir
                if(bakiyeHesapla() < Kumbara.DEGERLER[sira]) {
                    atilan.setText("Bakiye yetersiz! Kalan bakiye: " + String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", bakiyeHesapla()));
                    atilan.setStyle("-fx-text-fill: #D92D20; -fx-font-weight: bold;");
                    return;
                }
                atilan.setStyle("-fx-text-fill: #8A7F98;"); // onceki uyari kirmizisi silinir
                try {
                    kumbaraYonetici.paraAt(kumbara, sira);
                }catch(IOException e) {
                    e.printStackTrace();
                }
                buSefer[0] += Kumbara.DEGERLER[sira];
                atilan.setText("Bu seferde atılan: " + buSefer[0] + " ₺");
                kavanoz.yenile(); // kavanoz yeni parayla yeniden cizilir
                listeyiGuncelle(); // bakiye karti guncellensin
            });
            paralar.getChildren().add(para);
        }

        pencere.getDialogPane().setContent(new VBox(12, paralar, atilan));

        pencere.getDialogPane().setMinHeight(Region.USE_PREF_SIZE); // pencere icerigine gore uzasin, butonlar kesilmesin

        pencereyiSusle(pencere);

        pencere.showAndWait();
    }

    // kir butonuna basinca onay ister, kumbarayi kirar ve paralari kucukten buyuge sayarak toplami gosterir
    private void kumbarayiKir(Kumbara kumbara) {
        Alert onay=new Alert(Alert.AlertType.CONFIRMATION, kumbara.adGetir() + " kumbarasını kırmak istediğine emin misin?");
        onay.setHeaderText("Kumbarayı kır");
        onay.setGraphic(pencereIkonu("?", "pencere-ikon-soru"));
        pencereyiSusle(onay);

        onay.setTitle("Kumbarayı kır");
        ((Button) onay.getDialogPane().lookupButton(ButtonType.OK)).setText("Kır");
        ((Button) onay.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Vazgeç");

        if(onay.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // kumbara silinmeden once paralari kucukten buyuge bir diziye diz
        // sayac dizisini 0. kutudan (1 TL) 8. kutuya (1000 TL) gezmek paralari zaten sirali verir (sayarak siralama)
        int sayi=kumbara.paraSayisi();
        int[] paralar=new int[sayi];
        int k=0;
        for(int s=0; s<Kumbara.DEGERLER.length; s++) {
            for(int a=0; a<kumbara.adetGetir(s); a++) {
                paralar[k]=s;
                k++;
            }
        }

        try {
            kumbaraYonetici.kir(kumbara);
        }catch(IOException e) {
            e.printStackTrace();
        }

        kumbaralariGoster();
        listeyiGuncelle(); // kumbaradaki para bakiyeye geri doner

        // sayim penceresi: ustte siradaki para, ortada buyuk toplam, altta sonuc yazisi
        Locale tr = Locale.forLanguageTag("tr-TR");
        Label siradaki = new Label(" ");
        Label toplamYazi = new Label("0 ₺");
        toplamYazi.setStyle("-fx-text-fill: #1E1B2E; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label sonuc = new Label("Sayılıyor...");
        sonuc.setStyle("-fx-text-fill: #8A7F98; -fx-font-size: 14px;");
        VBox icerik = new VBox(14, siradaki, toplamYazi, sonuc);
        icerik.setAlignment(Pos.CENTER);
        icerik.setPrefWidth(340);

        Dialog<Void> pencere = new Dialog<>();
        pencere.setTitle(kumbara.adGetir() + " kumbarası");
        pencere.setHeaderText("Kumbara kırıldı!");
        pencere.getDialogPane().getButtonTypes().add(new ButtonType("Tamam", ButtonBar.ButtonData.OK_DONE));
        pencere.getDialogPane().setContent(icerik);

        pencere.getDialogPane().setPrefSize(380, 320); // pencerenin boyutunu sabitliyoruz, tamam butonu kesilmesin
        pencereyiSusle(pencere);

        // her adimda bir para cikar, toplam artar; butun sayim en fazla yaklasik 3 saniye surer
        int[] toplam = {0};
        int[] i = {0};
        double aralik = Math.min(120, 3000.0 / Math.max(sayi, 1));
        Timeline sayim = new Timeline(new KeyFrame(Duration.millis(aralik), olay -> {
            int s = paralar[i[0]];
            toplam[0] += Kumbara.DEGERLER[s];
            String yaziRengi = Kumbara.madeniMi(s) ? "#1E1B2E" : "white";
            String kose = Kumbara.madeniMi(s) ? "20" : "6";
            siradaki.setText("+" + Kumbara.DEGERLER[s] + " TL");
            siradaki.setStyle("-fx-background-color: " + Kavanoz.RENKLER[s] + "; -fx-text-fill: " + yaziRengi + "; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 6 16 6 16; -fx-background-radius: " + kose + ";");
            toplamYazi.setText(String.format(tr, "%,d ₺", toplam[0]));
            i[0]++;
        }));
        sayim.setCycleCount(sayi); // her para icin bir adim
        sayim.setOnFinished(olay -> sonuc.setText(kumbara.adGetir() + " kumbarasından " + String.format(tr, "%,d ₺", toplam[0]) + " çıktı!"));

        if(sayi == 0) sonuc.setText("Kumbara boşmuş!");
        else sayim.play();
        pencere.showAndWait();
    }

    // + Kumbara butonuna basinca ad sorar ve o adla bos bir kumbara acar
    @FXML
    public void yeniKumbaraTiklandi() throws IOException {
        TextInputDialog pencere = new TextInputDialog();
        pencere.setTitle("Yeni kumbara");
        pencere.setHeaderText("Kumbaranın adı ne olsun?");
        pencere.setContentText("Ad:");
        pencere.setGraphic(pencereIkonu("+", "pencere-ikon-soru"));
        pencereyiSusle(pencere);

        ((Button) pencere.getDialogPane().lookupButton(ButtonType.OK)).setText("Tamam");
        ((Button) pencere.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("İptal");

        Optional<String> sonuc = pencere.showAndWait(); // kullanici tamam veya iptal diyene kadar bekler
        if(sonuc.isEmpty() || sonuc.get().isBlank()) return; // iptal edildi veya bos birakildi
        String ad = sonuc.get().trim();

        // ; dosyada ayirici oldugu icin adda olursa kumbaralar.btc okunurken satir bozulur
        if(ad.contains(";")) {
            uyariGoster("Kumbara adında ; karakteri kullanılamaz.");
            return;
        }
        // uzun ad kavanozun etiketine sigmiyor
        if(ad.length() > 20) {
            uyariGoster("Kumbara adı en fazla 20 karakter olabilir.");
            return;
        }
        // ayni adla ikinci kumbara acilmaz, kavanozlar karisir
        for(int i = 0; i < kumbaraYonetici.sayi(); i++) {
            if(kumbaraYonetici.getir(i).adGetir().equalsIgnoreCase(ad)) {
                uyariGoster(ad + " adında bir kumbara zaten var.");
                return;
            }
        }

        kumbaraYonetici.kumbaraEkle(ad);
        kumbaralariGoster();
    }

    // filtre seridindeki temizle butonuna basinca butun filtreleri baslangic haline getirir
    @FXML
    public void filtreleriTemizle() {
        aciklamaFiltresi.clear();
        turFiltresi.setValue("Tüm türler");
        kategoriFiltresi.setValue("Tüm kategoriler");
        baslangicFiltresi.setValue(null);
        bitisFiltresi.setValue(null);

        enAzFiltresi.clear();
        enCokFiltresi.clear();
    }

    // takvimdeki gun kutularini ve ust kismi uygulamanin renklerine gore boyar
    private void takvimiSusle(DatePicker secici) {
        // takvimdeki her gun kutusunun gorunumu
        secici.setDayCellFactory(takvim -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                if(bos || gun == null) return;

                String temel = "-fx-background-radius: 8; -fx-alignment: center; -fx-padding: 4; -fx-pref-width: 36; -fx-min-weight: 36; -fx-pref-height: 32;";
                if(gun.equals(secici.getValue())) {
                    // secili gun: mor zemin, beyaz yazi
                    setStyle(temel + "-fx-background-color: #4B2A7A; -fx-text-fill: white; -fx-font-weight: bold;");
                }else if(gun.equals(LocalDate.now())) {
                    // bugun: mor cerceve
                    setStyle(temel + "-fx-background-color: white; -fx-background-insets: 2; -fx-text-fill: #4B2A7A; -fx-border-color: #4B2A7A; -fx-border-width: 1.5; -fx-border-insets: 2; -fx-border-radius: 8;"); // cerceve 2 piksel iceride: komsu gunler ustune binmesin
                }else if(getStyleClass().contains("previous-month") || getStyleClass().contains("next-month")) {
                    // onceki veya sonraki aya ait gun: soluk gri yapiyoruz
                    setStyle(temel + "-fx-background-color: white; -fx-text-fill: #B0B7C3;");
                }else {
                    // diger gunler: beyaz zemin, koyu yazi
                    setStyle(temel + "-fx-background-color: white; -fx-text-fill: #1E1B2E;");
                }
            }
        });

        // takvim acilinca ust kismi (ay ve yil) ve gun adlarini sade yap
        secici.setOnShown(olay -> {
            Node takvim = ((DatePickerSkin) secici.getSkin()).getPopupContent();
            takvim.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 8;");
            for(Node n : takvim.lookupAll(".month-year-pane"))
                n.setStyle("-fx-background-color: white;");
            for(Node n : takvim.lookupAll(".spinner-label"))
                n.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold; -fx-font-size: 13px;");
            for(Node n : takvim.lookupAll(".left-arrow"))
                n.setStyle("-fx-background-color: #1E1B2E;");
            for(Node n : takvim.lookupAll(".right-arrow"))
                n.setStyle("-fx-background-color: #1E1B2E;");
            for(Node n : takvim.lookupAll(".day-name-cell"))
                n.setStyle("-fx-background-color: white; -fx-text-fill: #8A7F98");
        });
    }

    // secili ture gore kategori kutusunu doldurur ve ilk kategoriyi secer
    private void kategorileriDoldur() {
        // gider kategorileri butce yoneticisinden gelir: varsayilanlar + butce sayfasinda eklenenler, silinenler haric
        String[] liste = turKutusu.getValue().equals("GELIR") ? Kategoriler.GELIR : butceYoneticisi.kategorileriGetir();
        String secili = kategoriKutusu.getValue();
        kategoriKutusu.getItems().setAll(liste);
        // onceki secim yeni listede hala varsa korunur, yoksa ilk kategori secilir
        if(secili != null && kategoriKutusu.getItems().contains(secili)) kategoriKutusu.setValue(secili);
        else kategoriKutusu.setValue(liste[0]);
    }

    // kategori kutusundaki her secenegi ikon ve isim olarak gosterir
    private static class KategoriHucresi extends ListCell<String> {
        @Override
        protected void updateItem(String kategori, boolean bos) {
            super.updateItem(kategori, bos);
            if(bos || kategori==null) {
                setText(null);
                setGraphic(null);
            }else {
                setText(kategori);

                // "Tüm kategoriler" secenegine ikon konmaz
                setGraphic(kategori.equals("Tüm kategoriler") ? null : Kategoriler.ikonKutusu(kategori, 24));
            }
        }
    }
}
