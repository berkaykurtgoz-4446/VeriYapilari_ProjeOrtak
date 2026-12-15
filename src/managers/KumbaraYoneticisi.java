package managers;

import java.io.BufferedReader; // dosyayi satir satir okumak icin
import java.io.BufferedWriter; // dosyaya satir satir yazmak icin
import java.io.File; // dosyanin yolunu ve var olup olmadigini tutar
import java.io.FileReader; // dosyadan karakter okur, BufferedReader bunun ustune kurulur
import java.io.FileWriter; // dosyaya karakter yazar, BufferedWriter bunun ustune kurulur
import java.io.IOException; // dosya okunamaz veya yazilamazsa firlatilan hata

// butun kumbaralari bir arada tutan ve kumbaralar.btc dosyasina kaydeden sinif
public class KumbaraYoneticisi { // dinamik dizi: kumbaralar bu sinifin icindeki dizide durur
    private Kumbara[] kumbaralar = new Kumbara[4]; // dolunca 2 katina buyur
    private int sayi; // kac kumbara var
    private File dosya; // kumbaralar.btc dosyasi, her degisiklikte bastan yazilir

    // yoneticiyi olusturur ve daha once kaydedilmis kumbaralari dosyadan okur
    public KumbaraYoneticisi(String dosyaYolu) throws IOException {
        dosya = new File(dosyaYolu);
        yukle();
    }

    // kumbara sayisini dondurur
    public int sayi() {
        return sayi;
    }

    // verilen siradaki kumbarayi dondurur
    public Kumbara getir(int sira) {
        return kumbaralar[sira];
    }

    // verilen adla yeni bos bir kumbara olusturur ve dosyaya kaydeder
    public Kumbara kumbaraEkle(String ad) throws IOException {
        Kumbara kumbara = new Kumbara(ad); // sayaclari 0 olan yeni kumbara
        diziyeEkle(kumbara); // dizinin sonuna eklenir, doluysa dizi buyutulur
        kaydet(); // dosya bastan yazilir
        return kumbara;
    }

    // verilen kumbaraya verilen siradaki paradan bir tane atar ve dosyaya kaydeder
    public void paraAt(Kumbara kumbara, int sira) throws IOException {
        kumbara.paraAt(sira);
        kaydet(); // her paradan sonra dosya guncellenir, program kapanirsa kaybolmaz
    }

    // kumbarayi kirar: diziden cikarir, dosyayi gunceller ve icinden cikan toplami dondurur
    public int kir(Kumbara kumbara) throws IOException {
        int toplam = kumbara.toplam(); // kumbara silinmeden once icindeki para hesaplanir
        for(int i = 0; i < sayi; i++) { // dizide kirilacak kumbarayi bastan sona ara
            if(kumbaralar[i] == kumbara) {
                // kirilan kumbaranin sagindakileri bir sola kaydirip boslugu kapatiyoruz
                for(int j = i; j < sayi - 1; j++) {
                    kumbaralar[j] = kumbaralar[j + 1]; // sagdaki kutu bir sola gelir
                }
                sayi--; // bir kumbara eksildi
                kumbaralar[sayi] = null; // sonda kalan eski kopya silinir
                break; // bulundu, aramaya devam etmeye gerek yok
            }
        }
        kaydet(); // kirilan kumbara dosyadan da gider
        return toplam; // sayim penceresi icin icinden cikan para
    }

    // butun kumbaralardaki toplam para, bakiyeden dusmek icin
    public int toplamPara() { // genel bakistaki bakiye karti bunu kullanir
        int toplam = 0;
        for(int i = 0; i < sayi; i++) {
            toplam += kumbaralar[i].toplam(); // her kumbaranin kendi toplami eklenir
        }
        return toplam; // butun kumbaralardaki para
    }

    // kumbarayi dizinin sonuna ekler, dizi doluysa once 2 katina buyutur
    private void diziyeEkle(Kumbara kumbara) {
        if(sayi==kumbaralar.length) { // dolu kutu sayisi dizinin boyuna esitse yer kalmamis
            Kumbara[] yeniDizi=new Kumbara[kumbaralar.length * 2]; // 2 kat buyuk yeni dizi: 4 -> 8 -> 16

            for(int i=0; i<sayi; i++) { // eski dizideki her kumbara
                yeniDizi[i]=kumbaralar[i]; // ayni siraya yeni diziye kopyalanir
            }

            kumbaralar=yeniDizi; // artik yeni dizi kullanilir, eskisini java cop toplayicisi siler
        }

        kumbaralar[sayi]=kumbara; // ilk bos kutuya yerlestir
        sayi++; // bir kumbara artti
    }

    // her kumbarayi bir satir olarak dosyaya bastan yazar: ad;1TL adedi;5TL adedi;...;1000TL adedi
    private void kaydet() throws IOException { // dosya her seferinde komple yeniden yazilir (proje kurali)
        try(BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) { // false: dosyanin sonuna ekleme, ustune yaz
            for(int i=0; i<sayi; i++) { // her kumbara bir satir
                String satir = kumbaralar[i].adGetir(); // satir kumbaranin adiyla baslar
                for(int s=0; s<Kumbara.DEGERLER.length; s++) { // 9 para cesidi
                    satir += ";" + kumbaralar[i].adetGetir(s); // her sayac ; ile eklenir. ornek: Araba;3;0;2;1;0;0;0;0;1
                }

                yazici.write(satir); // satiri dosyaya yaz
                yazici.newLine(); // alt satira gec
            }
        }
    }

    // program acilirken dosyadaki kumbaralari okur, dosya yoksa hicbir sey yapmaz
    private void yukle() throws IOException {
        if(!dosya.exists()) return; // ilk acilista dosya yok, dizi bos kalir

        try(BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while((satir = okuyucu.readLine()) != null) { // dosya bitene kadar (null) satir satir oku
                if(satir.isBlank()) continue; // bos satiri atla
                String[] parcalar = satir.split(";"); // "Araba;3;0;2;..." -> ["Araba","3","0","2",...]
                Kumbara kumbara = new Kumbara(parcalar[0]); // ilk parca ad
                for(int s = 0; s < Kumbara.DEGERLER.length; s++) {
                    kumbara.adetAyarla(s, Integer.parseInt(parcalar[s + 1])); // s+1: 0. parca ad oldugu icin sayaclar 1'den baslar
                }
                diziyeEkle(kumbara); // okurken kaydet cagrilmiyor, yoksa okunan dosyanin ustune yazilirdi
            }
        }
    }
}
