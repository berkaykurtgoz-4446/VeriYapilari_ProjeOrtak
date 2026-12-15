package ui;

import java.io.IOException;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import managers.ButceYoneticisi;
import managers.IslemGecmisi;
import javafx.scene.control.ListCell;
import managers.OturumYonetimi;

// butce sekmesindeki form, filtre, siralama ve silme islerini topluyorum
public class ButceController {

	private String limitDosyasiYolu() {
	    if (OturumYonetimi.getAktifKullanici() == null) {
	        OturumYonetimi.baslat();
	        String[] hesaplar = OturumYonetimi.kayitliHesaplariGetir();
	        if (hesaplar.length > 0) {
	            OturumYonetimi.girisYap(hesaplar[0]);
	        }
	    }
		return OturumYonetimi.getDosyaYolu("butce_limitleri.btc");
	}

	@FXML private ComboBox<String> kategoriKutusu;
	@FXML private TextField limitAlani;
	@FXML private Label durumMesajiEtiketi;
	@FXML private Label toplamLimitEtiketi;
	@FXML private Label toplamHarcananEtiketi;
	@FXML private Label kalanButceEtiketi;
	@FXML private VBox butceKartlariKutusu;

	private ButceYoneticisi butceYoneticisi;
	private IslemGecmisi islemGecmisi; // kategori silerken islem var mi bakmak icin
	private boolean sadeceAsanlar = false; // sadece limit asanlari gosterme bayragi
	private boolean harcamayaGoreSirala = false; // coktan aza siralama bayragi

	// acilista hazir kategorileri kutuya dolduruyorum
	@FXML
	public void initialize() {
		kategoriKutusu.getItems().addAll(Kategoriler.GIDER);
		kategoriKutusuIkonlariniBagla();
	}

	// yoneticisi baglayip kayitli limitleri cekiyorum
	public void yoneticideBagla(ButceYoneticisi yoneticisi) {
		this.butceYoneticisi = yoneticisi;
		try {
			this.butceYoneticisi.limitleriYukle(limitDosyasiYolu());
		} catch (IOException ignored) {
		}
		kutudakiKategorileriSenkronizeEt();
		kartlariYenile();
	}

	// silme kontrolu icin islem gecmisini disaridan aliyorum
	public void gecmisiBagla(IslemGecmisi gecmis) {
		this.islemGecmisi = gecmis;
	}

	// yeni veya guncel kategori limitini kaydedip dosyaya yaziyorum
	@FXML
	public void limitKaydetTiklandi() {
		if (butceYoneticisi == null) {
			return;
		}

		String kategori = kategoriKutusu.getValue() == null ? "" : kategoriKutusu.getValue().trim();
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
			butceYoneticisi.limitleriKaydet(limitDosyasiYolu()); // yeni kategoriyi de dosyaya isliyorum
			kutudakiKategorileriSenkronizeEt();
			kategoriKutusu.setValue(kategori);
			limitAlani.clear();

			durumMesajiEtiketi.setStyle("-fx-text-fill: #067647;");
			durumMesajiEtiketi.setText(kategori + " limiti kaydedildi.");
			kartlariYenile();
		} catch (NumberFormatException ex) {
			durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
			durumMesajiEtiketi.setText("Geçerli bir sayı gir.");
		} catch (IOException ex) {
			durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
			durumMesajiEtiketi.setText("Dosya kayıt hatası.");
		}
	}

	// ustteki kaydet butonuna basilinca mevcut limitleri dosyaya yazar
	@FXML
	public void dosyayaKaydetTiklandi() {
		if (butceYoneticisi == null) {
			return;
		}
		try {
			butceYoneticisi.limitleriKaydet(limitDosyasiYolu());
			durumMesajiEtiketi.setStyle("-fx-text-fill: #067647;");
			durumMesajiEtiketi.setText("Limitler kaydedildi.");
		} catch (IOException ex) {
			durumMesajiEtiketi.setStyle("-fx-text-fill: #D92D20;");
			durumMesajiEtiketi.setText("Kayıt hatası: " + ex.getMessage());
		}
	}

	
	// secili filtre durumunu ekranda net belli edeyim
	@FXML
	public void sadeceAsanlariDegistir() {
		sadeceAsanlar = !sadeceAsanlar;
		if (durumMesajiEtiketi != null) {
			durumMesajiEtiketi.setStyle("-fx-text-fill: #4B2A7A;");
			durumMesajiEtiketi.setText(sadeceAsanlar ? "Filtre: Bütçesini aşanlar" : "Filtre: Tüm kategoriler");
		}
		kartlariYenile();
	}
	

	// kategorileri toplam harcamaya gore coktan aza siralar
	@FXML
	public void harcamayaGoreSiralaTiklandi() {
		harcamayaGoreSirala = !harcamayaGoreSirala;
		kartlariYenile();
	}

	// ozet kartlarini ve kategori kartlarini yeniden cizer
	public void kartlariYenile() {
		if (butceYoneticisi == null || butceKartlariKutusu == null) {
			return;
		}

		kutudakiKategorileriSenkronizeEt();
		butceKartlariKutusu.getChildren().clear();
		Locale tr = Locale.forLanguageTag("tr-TR");

		String[] aktifKategoriler = butceYoneticisi.kategorileriGetir();
		ButceYoneticisi.KategoriDurum[] durumlar = new ButceYoneticisi.KategoriDurum[aktifKategoriler.length];

		double toplamLimit = 0.0;
		double toplamHarcanan = 0.0;

		for (int i = 0; i < aktifKategoriler.length; i++) {
			ButceYoneticisi.KategoriDurum durum = butceYoneticisi.kategoriDurumuGetir(aktifKategoriler[i]);
			durumlar[i] = durum;
			toplamLimit += durum.limit;
			toplamHarcanan += durum.harcanan;
		}

		// hazir koleksiyon yerine basit secim siralamasi ile coktan aza diziyorum
		if (harcamayaGoreSirala) {
			for (int i = 0; i < durumlar.length - 1; i++) {
				int enBuyuk = i;
				for (int j = i + 1; j < durumlar.length; j++) {
					if (durumlar[j].harcanan > durumlar[enBuyuk].harcanan) {
						enBuyuk = j;
					}
				}
				ButceYoneticisi.KategoriDurum gecici = durumlar[i];
				durumlar[i] = durumlar[enBuyuk];
				durumlar[enBuyuk] = gecici;
			}
		}

		int gorunen = 0;
		for (int i = 0; i < durumlar.length; i++) {
			ButceYoneticisi.KategoriDurum durum = durumlar[i];
			if (sadeceAsanlar && !(durum.limit > 0.0 && durum.harcanan > durum.limit)) {
				continue;
			}
			butceKartlariKutusu.getChildren().add(kategoriKartiOlustur(durum, tr));
			gorunen++;
		}

		if (gorunen == 0) {
			Label bos = new Label(sadeceAsanlar ? "Bütçesini aşan kategori yok." : "Gösterilecek kategori yok.");
			bos.setStyle("-fx-text-fill: #8A7F98;");
			butceKartlariKutusu.getChildren().add(bos);
		}

		double kalan = toplamLimit - toplamHarcanan;
		toplamLimitEtiketi.setText(String.format(tr, "%,.2f ₺", toplamLimit));
		toplamHarcananEtiketi.setText(String.format(tr, "%,.2f ₺", toplamHarcanan));
		kalanButceEtiketi.setText(String.format(tr, "%,.2f ₺", kalan));
		kalanButceEtiketi.setStyle(kalan < 0 ? "-fx-text-fill: #D92D20;" : "-fx-text-fill: #1C7048;"); // boyut tema.css'teki ozet-tutar'dan gelir
	}

	// silinenler disindaki kategorilerle combobox'i guncel tutuyorum
	private void kutudakiKategorileriSenkronizeEt() {
		if (butceYoneticisi == null || kategoriKutusu == null) {
			return;
		}
		String onceki = kategoriKutusu.getValue();
		String[] guncel = butceYoneticisi.kategorileriGetir();
		kategoriKutusu.getItems().setAll(guncel);
		if (onceki != null) {
			for (int i = 0; i < guncel.length; i++) {
				if (guncel[i].equalsIgnoreCase(onceki)) {
					kategoriKutusu.setValue(guncel[i]);
					return;
				}
			}
		}
		if (guncel.length > 0) {
			kategoriKutusu.setValue(guncel[0]);
		}
	}

	// kategori karti + sil butonu + yesil/turuncu/kirmizi ilerleme cubugu
	private VBox kategoriKartiOlustur(ButceYoneticisi.KategoriDurum durum, Locale tr) {
		VBox kart = new VBox(8.0);
		kart.getStyleClass().add("ic-satir"); // krem cerceveli beyaz satir (tema.css)

		HBox ust = new HBox(10.0);
		ust.setAlignment(Pos.CENTER_LEFT);

		Label ad = new Label(durum.kategori);
		ad.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold; -fx-font-size: 14px;");

		Region bosluk = new Region();
		HBox.setHgrow(bosluk, Priority.ALWAYS);

		String tutarMetni = durum.limit > 0
				? String.format(tr, "%,.2f ₺ / %,.2f ₺", durum.harcanan, durum.limit)
				: String.format(tr, "%,.2f ₺ / Limit yok", durum.harcanan);

		Label tutarlar = new Label(tutarMetni);
		tutarlar.setStyle("-fx-text-fill: #1E1B2E; -fx-font-weight: bold;");

		Button silButonu = new Button("Sil");
		silButonu.getStyleClass().add("tehlike-buton");
		silButonu.setStyle("-fx-padding: 4 14 4 14;");
		silButonu.setOnAction(e -> kategoriSilTiklandi(durum.kategori));

		ust.getChildren().addAll(Kategoriler.ikonKutusu(durum.kategori, 24), ad, bosluk, tutarlar, silButonu);

		ProgressBar cubuk = new ProgressBar();
		cubuk.setMaxWidth(Double.MAX_VALUE);
		cubuk.setPrefHeight(10.0);
		cubuk.getStyleClass().add("ilerleme-cubugu"); // genel bakistaki cubukla ayni gorunum

		if (durum.limit > 0) {
			double oran = durum.dolulukYuzdesi / 100.0;
			cubuk.setProgress(Math.min(1.0, oran));
			String renk = oran > 1.0 ? "#D92D20" : (oran >= 0.8 ? "#F79009" : "#2E9E71");
			cubuk.setStyle("-cubuk-rengi: " + renk + ";");
		} else {
			cubuk.setProgress(0.0);
			cubuk.setStyle("-cubuk-rengi: #D8CCBB;");
		}

		kart.getChildren().addAll(ust, cubuk);
		return kart;
	}

	// islemi olmayan kategoriyi siler, kaydi varsa uyari penceresi acar
	private void kategoriSilTiklandi(String kategori) {
		if (butceYoneticisi == null) {
			return;
		}
		boolean silindi = butceYoneticisi.kategoriSil(kategori, islemGecmisi);
		if (!silindi) {
			Alert uyari = new Alert(Alert.AlertType.WARNING, kategori + " kategorisine ait işlem bulunduğu için silinemez.");
			uyari.setHeaderText("Kategori silinemedi");
			PencereStili.susle(uyari, butceKartlariKutusu, "!", "pencere-ikon-uyari");
			uyari.showAndWait();
			return;
		}
		try {
			butceYoneticisi.limitleriKaydet(limitDosyasiYolu());
		} catch (IOException ignored) {
		}
		durumMesajiEtiketi.setStyle("-fx-text-fill: #067647;");
		durumMesajiEtiketi.setText(kategori + " silindi.");
		kartlariYenile();
	}
	
	private void kategoriKutusuIkonlariniBagla() {
	    kategoriKutusu.setCellFactory(lv -> kategoriHucreOlustur());
	    kategoriKutusu.setButtonCell(kategoriHucreOlustur());
	}

	private ListCell<String> kategoriHucreOlustur() {
	    return new ListCell<>() {
	        @Override
	        protected void updateItem(String kategori, boolean bos) {
	            super.updateItem(kategori, bos);
	            if (bos || kategori == null || kategori.isBlank()) {
	                setGraphic(null);
	                setText(kategoriKutusu != null ? kategoriKutusu.getPromptText() : null);
	                return;
	            }

	            setText(kategori);
	            setGraphic(Kategoriler.ikonKutusu(kategori, 18));
	            setStyle("-fx-padding: 3 6 3 6; -fx-font-size: 13px;");
	        }
	    };
	}
}