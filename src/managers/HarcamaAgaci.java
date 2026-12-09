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
			dugum.sol = ekleRec(dugum.sag, islem);
		} else {
			dugum.sag = ekleRec(dugum.sol, islem);
		}
		return dugum;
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
