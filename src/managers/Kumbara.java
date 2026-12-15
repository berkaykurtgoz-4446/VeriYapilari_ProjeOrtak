package managers;

// icine para atilip kirilinca toplami gorulen kumbara
// paralar her para degeri icin bir sayac tutan dizide saklanir (dogrudan adresli tablo)
public class Kumbara { // her kumbara bu siniftan bir nesne
    // kumbaraya atilabilecek paralar (TL), kucukten buyuge: ilk 3'u madeni, gerisi kagit
    // bir degerin bu dizideki sirasi, sayac dizisinde o degerin kutusunun numarasidir
    public static final int[] DEGERLER={1, 5, 10, 20, 50, 100, 200, 500, 1000}; // static: butun kumbaralar ayni listeyi kullanir, final: degistirilemez

    private String ad; // kumbaranin adi (Araba, Telefon gibi)
    private int[] adetler=new int[DEGERLER.length]; // her paradan kac tane var: 0. kutu 1 TL, 8.kutu 1000 TL

    // verilen adla bos bir kumbara olusturur
    public Kumbara(String ad) { // sayaclar java tarafindan otomatik 0 ile baslar, kumbara bos acilir
        this.ad=ad;
    }

    // kumbaranin adi
    public String adGetir() {
        return ad;
    }

    // verilen siradaki para madeni mi (1, 5, 10 TL), degilse kagit para
    public static boolean madeniMi(int sira) {
        return DEGERLER[sira] <= 10; // 10 TL ve alti madeni, ustu kagit
    }

    // kumbaraya verilen siradaki paradan bir tane atar, o paranin sayacini bir arttirir
    public void paraAt(int sira) { // sira: atilan paranin DEGERLER dizisindeki yeri
        adetler[sira]++; // arama ve kaydirma yok, sira dogrudan kutunun adresi: O(1)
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
            toplam += adetler[i] * DEGERLER[i]; // o kutudaki adet x paranin degeri
        }

        return toplam; // TL olarak toplam
    }

    // kumbaradaki madeni ve kagit paralarin toplam sayisi (kavanoz cizimi ve kirilinca sayim dizisinin boyu icin)
    public int paraSayisi() {
        int sayi=0;
        for(int adet:adetler) {
            sayi += adet;
        }
        return sayi; // toplam parca sayisi
    }
}
