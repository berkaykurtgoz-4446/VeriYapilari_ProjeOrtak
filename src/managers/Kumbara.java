package managers;

// icine para atilip kirilinca toplami gorulen kumbara
// paralar her para degeri icin bir sayac tutan dizide saklanir (dogrudan adresli tablo)
public class Kumbara {
    // kumbaraya atilabilecek paralar (TL), kucukten buyuge: ilk 3'u madeni, gerisi kagit
    // bir degerin bu dizideki sirasi, sayac dizisinde o degerin kutusunun numarasidir
    public static final int[] DEGERLER={1, 5, 10, 20, 50, 100, 200, 500, 1000};

    private String ad;
    private int[] adetler=new int[DEGERLER.length]; // her paradan kac tane var: 0. kutu 1 TL, 8.kutu 1000 TL

    // verilen adla bos bir kumbara olusturur
    public Kumbara(String ad) {
        this.ad=ad;
    }

    // kumbaranin adi
    public String adGetir() {
        return ad;
    }

    // verilen siradaki para madeni mi (1, 5, 10 TL), degilse kagit para
    public static boolean madeniMi(int sira) {
        return DEGERLER[sira] <= 10;
    }

    // kumbaraya verilen siradaki paradan bir tane atar, o paranin sayacini bir arttirir
    public void paraAt(int sira) {
        adetler[sira]++;
    }

    // verilen siradaki paradan kac tane oldugunu dondurur (kavanoz cizimi ve dosya kaydi icin)
    public int adetGetir(int sira) {
        return adetler[sira];
    }

    // dosyadan okurken sayaclari dogrudan yerine koymak icin
    public void adetAyarla(int sira, int adet) {
        adetler[sira] = adet;
    }

    // kumbaradaki toplam parayi TL olarak dondurur
    public int toplam() {
        int toplam = 0;
        for(int i=0; i<DEGERLER.length; i++) {
            toplam += adetler[i] * DEGERLER[i];
        }

        return toplam;
    }

    // kumbaradaki madeni ve kagit paralarin toplam sayisi (kavanozda kac parca gorunecegi)
    public int paraSayisi() {
        int sayi=0;
        for(int adet:adetler) {
            sayi += adet;
        }
        return sayi;
    }
}
