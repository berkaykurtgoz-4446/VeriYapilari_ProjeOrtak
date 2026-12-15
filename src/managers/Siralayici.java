package managers;

import java.text.Collator; // metinleri dile gore karsilastiran hazir java sinifi
import java.util.Locale; // hangi dilin kurallari kullanilacak

// islem dizisini birlestirerek siralama (merge sort) ile siralar
// dizi ikiye bolunur, her yari kendi icinde siralanir, sonra iki sirali yari tek bir sirali dizide birlestirilir
// her durumda O(n log n) calisir ve kararlidir: esit olanlarin onceki sirasi (tarih sirasi) bozulmaz

public class Siralayici {
    private static final Collator TURKCE = Collator.getInstance(Locale.forLanguageTag("tr-TR")); // turkce alfabe sirasi: c, ç, d ...

    // dizinin siralanmis bir kopyasini dondurur, asil diziye dokunmaz
    // olcut: "TUTAR" veya "ACIKLAMA", artan false ise buyukten kucuge (Z'den A'ya)
    public static Islem[] sirala(Islem[] dizi, String olcut, boolean artan) {
        Islem[] kopya=new Islem[dizi.length]; // ayni boyda yeni dizi
        for(int i=0; i<dizi.length; i++) {
            kopya[i]=dizi[i]; // elemanlari tek tek kopyala, gelen dizi bozulmasin
        }

        if(kopya.length > 1) { // 0 veya 1 elemanli dizi zaten sirali
            birlestirerekSirala(kopya, new Islem[kopya.length], 0, kopya.length-1, olcut, artan); // yardimci dizi bir kere acilir, butun birlestirmelerde ayni dizi kullanilir
        }

        return kopya; // sirali kopya
    }

    // dizinin bas-son arasini ikiye boler, iki yariyi ayri ayri siralar ve birlestirir
    private static void birlestirerekSirala(Islem[] dizi, Islem[] yardimci, int bas, int son, String olcut, boolean artan) {
        if(bas >= son) return; // tek elemanli parca zaten siralidir
        int orta=(bas+son)/2; // parcanin ortasi, tam sayi bolme oldugu icin asagi yuvarlanir
        birlestirerekSirala(dizi, yardimci, bas, orta, olcut, artan); // sol yari
        birlestirerekSirala(dizi, yardimci, orta+1, son, olcut, artan); // sag yari
        birlestir(dizi, yardimci, bas, orta, son, olcut, artan); // iki yari artik sirali, birlestir
    }

    // bas-orta ve orta+1-son araligindaki iki sirali yariyi tek sirali parcada birlestirir
    private static void birlestir(Islem[] dizi, Islem[] yardimci, int bas, int orta, int son, String olcut, boolean artan) {
        // iki yariyi yardimci diziye kopyala, birlestirirken asil diziye geri yazilacak
        for(int k=bas; k<=son; k++) {
            yardimci[k]=dizi[k]; // sadece bu parca kopyalanir
        }

        int sol=bas; // sol yarida siradaki eleman
        int sag=orta+1; //sag yarida siradaki eleman

        for(int k=bas; k<=son; k++) { // asil dizinin bu parcasini bastan doldur
            if(sol>orta) {
                // sol yari bitti, sagdan devam
                dizi[k]=yardimci[sag];
                sag++;
            }else if(sag>son) {
                // sag yari bitti, soldan devam
                dizi[k]=yardimci[sol];
                sol++;
            }else if(karsilastir(yardimci[sag], yardimci[sol], olcut, artan) < 0) {
                // sagdaki daha once gelmeli
                dizi[k]=yardimci[sag];
                sag++;
            }else {
                // soldaki once gelmeli ya da ikisi esit: esitse soldan alinir, boylece esitlerin sirasi bozulmaz
                dizi[k]=yardimci[sol];
                sol++;
            }
        }
    }

    // a, b'den once gelmeliyse negatif, sonra gelmeliyse pozitif, esitse 0 dondurur
    private static int karsilastir(Islem a, Islem b, String olcut, boolean artan) {
        int sonuc; // artan siraya gore karsilastirma sonucu
        if(olcut.equals("TUTAR")) sonuc=Double.compare(a.tutarGetir(), b.tutarGetir()); // a kucukse negatif, buyukse pozitif, esitse 0
        else sonuc=TURKCE.compare(a.aciklamaGetir(), b.aciklamaGetir()); // turk alfabesine gore karsilastirir (c, ç, d ...); normal compareTo harf kodlarina baktigi icin ç, ş ile baslayanlari en sona atardi
        return artan ? sonuc : -sonuc; // azalan siralamada sonuc ters cevrilir
    }
}
