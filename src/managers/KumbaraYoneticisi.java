package managers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

// butun kumbaralari bir arada tutan ve kumbaralar.btc dosyasina kaydeden sinif
public class KumbaraYoneticisi {
    private Kumbara[] kumbaralar = new Kumbara[4]; // dolunca 2 katina buyur
    private int sayi; // kac kumbara var
    private File dosya;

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
        Kumbara kumbara = new Kumbara(ad);
        diziyeEkle(kumbara);
        kaydet();
        return kumbara;
    }

    // verilen kumbaraya verilen siradaki paradan bir tane atar ve dosyaya kaydeder
    public void paraAt(Kumbara kumbara, int sira) throws IOException {
        kumbara.paraAt(sira);
        kaydet();
    }

    // kumbarayi kirar: listeden cikarir, dosyayi gunceller ve icinden cikan toplami dondurur
    public int kir(Kumbara kumbara) throws IOException {
        int toplam = kumbara.toplam();
        for(int i = 0; i < sayi; i++) {
            if(kumbaralar[i] == kumbara) {
                // kirilan kumbaranin sagindakileri bir sola kaydirip boslugu kapatiyoruz
                for(int j = i; j < sayi - 1; j++) {
                    kumbaralar[j] = kumbaralar[j + 1];
                }
                sayi--;
                kumbaralar[sayi] = null;
                break;
            }
        }
        kaydet();
        return toplam;
    }

    // butun kumbaralardaki toplam para, bakiyeden dusmek icin
    public int toplamPara() {
        int toplam = 0;
        for(int i = 0; i < sayi; i++) {
            toplam += kumbaralar[i].toplam();
        }
        return toplam;
    }

    // kumbarayi dizinin sonuna ekler, dizi doluysa once 2 katina buyutur
    private void diziyeEkle(Kumbara kumbara) {
        if(sayi==kumbaralar.length) {
            Kumbara[] yeniDizi=new Kumbara[kumbaralar.length * 2];

            for(int i=0; i<sayi; i++) {
                yeniDizi[i]=kumbaralar[i];
            }

            kumbaralar=yeniDizi;
        }

        kumbaralar[sayi]=kumbara;
        sayi++;
    }

    // her kumbarayi bir satir olarak dosyaya bastan yazar: ad;1TL adedi;5TL adedi;...;1000TL adedi
    private void kaydet() throws IOException {
        try(BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
            for(int i=0; i<sayi; i++) {
                String satir = kumbaralar[i].adGetir();
                for(int s=0; s<Kumbara.DEGERLER.length; s++) {
                    satir += ";" + kumbaralar[i].adetGetir(s);
                }

                yazici.write(satir);
                yazici.newLine();
            }
        }
    }

    // program acilirken dosyadaki kumbaralari okur, dosya yoksa hicbir sey yapmaz
    private void yukle() throws IOException {
        if(!dosya.exists()) return;

        try(BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while((satir = okuyucu.readLine()) != null) {
                if(satir.isBlank()) continue;
                String[] parcalar = satir.split(";");
                Kumbara kumbara = new Kumbara(parcalar[0]);
                for(int s = 0; s < Kumbara.DEGERLER.length; s++) {
                    kumbara.adetAyarla(s, Integer.parseInt(parcalar[s + 1]));
                }
                diziyeEkle(kumbara); // okurken kaydet cagrilmiyor, yoksa okunan dosyanin ustune yazilirdi
            }
        }
    }
}
