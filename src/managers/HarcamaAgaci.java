package managers;

// harcamalari tutarına gore BST de tutan ve  
// Inorder(Ara gezinti) ile tutar araligina gore filtreleme yapan sinif
public class HarcamaAgaci {
	private AgacDugumu kok;

	public HarcamaAgaci() {
		this.kok = null;
	}

	// yeni islemi BST kuralınma gore agaca ekler
	public void ekle(Islem islem) {
		if (islem == null) {
			return;
		}
		kok = ekleRec(kok, islem);
	}

	private AgacDugumu ekleRec(AgacDugumu dugum, Islem islem) {
		if (dugum == null) {
			return new AgacDugumu(islem);
		}

		if (islem.tutarGetir() < dugum.islem.tutarGetir()) {
			dugum.sol = ekleRec(dugum.sol, islem);
		} else {
			dugum.sag = ekleRec(dugum.sag, islem);
		}
		return dugum;
	}

	// yaprak dugum, tek cocuklu ve iki cocuklu dugumleri siler.
	public boolean sil(Islem islem) {
		// kok dugum yoksa veya verilen islem agacta yoksa
		if (islem == null || kok == null) {
			return false;
		}
		boolean[] silindi = { false };
		kok = silRec(kok, islem.idGetir(), islem.tutarGetir(), silindi);
		return silindi[0];
	}

	private AgacDugumu silRec(AgacDugumu dugum, int id, double tutar, boolean[] silindi) {
		// silinecek eleman yok
		if (dugum == null) {
			return null;
		}

		double dugumTutar = dugum.islem.tutarGetir();
		// aranan tutari dugumTutar yerine gelen tutar ile kiyasliyorum ki yanlis dala inmesin
		if (tutar < dugumTutar) {
			dugum.sol = silRec(dugum.sol, id, tutar, silindi);
		} else if (tutar > dugumTutar) {
			dugum.sag = silRec(dugum.sag, id, tutar, silindi);
		} else if (dugum.islem.idGetir() != id) {
			dugum.sol = silRec(dugum.sol, id, tutar, silindi);
			if (!silindi[0]) {
				dugum.sag = silRec(dugum.sag, id, tutar, silindi);
			}
		} else {
			silindi[0] = true;

			// 0 veya 1 cocuklu durumu
			if (dugum.sol == null) {
				return dugum.sag;
			}
			if (dugum.sag == null) {
				return dugum.sol;
			}

			// 2 cocuklu durmda
			AgacDugumu enKucuk = enKucukDugumuBul(dugum.sag); // buyugun en kucugu
			dugum.islem = enKucuk.islem;
			// yedek dugumu sag alt agactan siliyorum, kokun kendisini degil
			dugum.sag = silRec(dugum.sag, enKucuk.islem.idGetir(), enKucuk.islem.tutarGetir(), new boolean[1]);
		}
		return dugum;
	}
	
	private AgacDugumu enKucukDugumuBul(AgacDugumu dugum) {
		while (dugum.sol != null) {
			dugum = dugum.sol;
		}
		return dugum;
	}
	
	// Tutar araligindaki islemlerin saysını 0 ve toplamını 1 dondurur.
	public double[] aralikSayiVeToplam(double minTutar, double maxTutar) {
		if (minTutar > maxTutar || kok == null) {
			return new double[] { 0, 0.0 };
		}
		double[] sonuc = new double[2];
		aralikOzetRec(kok, minTutar, maxTutar, sonuc);
		return sonuc;
	}

	private void aralikOzetRec(AgacDugumu dugum, double minTutar, double maxTutar, double[] sonuc) {
		// dugum bossa
		if (dugum == null) {
			return;
		}

		double tutar = dugum.islem.tutarGetir();
		if (tutar > minTutar) {
			aralikOzetRec(dugum.sol, minTutar, maxTutar, sonuc);
		}
		if (tutar >= minTutar && tutar <= maxTutar) {
			sonuc[0] += 1;
			sonuc[1] += tutar;
		}
		if (tutar < maxTutar) {
			aralikOzetRec(dugum.sag, minTutar, maxTutar, sonuc);
		}
	}

	// en düşük tutar ve en yüksek tutar arasındaki islemleri aragezinti(inorder)
	// ile Islem[] dizisinde tutar
	public Islem[] aralikFiltrele(double minTutar, double maxTutar) {
		if (minTutar > maxTutar || kok == null) {
			return new Islem[0];
		}

		int eslesenSayi = aralikSayisiBul(kok, minTutar, maxTutar);
		Islem[] sonuclar = new Islem[eslesenSayi];
		int[] indeks = { 0 };

		inorderAralikDoldur(kok, minTutar, maxTutar, sonuclar, indeks);
		return sonuclar;
	}

	// Dizi boyutunu tam belirlemek için aralık içerisindeki dugum sayisini sayar.
	private int aralikSayisiBul(AgacDugumu dugum, double minTutar, double maxTutar) {
		if (dugum == null) {
			return 0;
		}

		int sayac = 0;
		double tutar = dugum.islem.tutarGetir();

		if (tutar > minTutar) {
			sayac += aralikSayisiBul(dugum.sol, minTutar, maxTutar);
		}
		if (tutar >= minTutar && tutar <= maxTutar) {
			sayac++;
		}
		if (tutar < maxTutar) {
			sayac += aralikSayisiBul(dugum.sag, minTutar, maxTutar);
		}
		return sayac;
	}

	// inorder sirasina gore uygun islemleri diziye yazar.
	private void inorderAralikDoldur(AgacDugumu dugum, double minTutar, double maxTutar, Islem[] sonuclar,
			int[] indeks) {
		// Agac bossa inorder yapamaz
		if (dugum == null) {
			return;
		}

		double tutar = dugum.islem.tutarGetir();

		if (tutar > minTutar) {
			inorderAralikDoldur(dugum.sol, minTutar, maxTutar, sonuclar, indeks);
		}
		if (tutar >= minTutar && tutar <= maxTutar) {
			sonuclar[indeks[0]++] = dugum.islem;
		}
		if (tutar < maxTutar) {
			inorderAralikDoldur(dugum.sag, minTutar, maxTutar, sonuclar, indeks);
		}
	}

	// kok yoksa agacta yoktur.
	public boolean bosMu() {
		return kok == null;
	}
}