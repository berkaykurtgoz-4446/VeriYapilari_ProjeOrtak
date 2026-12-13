package managers;

// cift yonlu bagli listenin dugumu onceki, sonraki ve islemi tutacak
public class ListeDugumu {
    Islem islem; // dugumun tasidigi veri, yani bir gelir veya gider
    ListeDugumu onceki; // soldaki (daha eski tarihli) dugumu gosterir
    ListeDugumu sonraki; // sagdaki (daha yeni tarihli) dugumu gosterir

    // verilen islemi tasiyan henuz bir yere baglanmamis yeni bir dugum olusturuyoruz
    ListeDugumu(Islem islem) {
        this.islem = islem; // islemi dugume koyuyor
        onceki = null; // henuz kimseye bagli degil, baglantilari siraliEkle kurar
        sonraki = null; // henuz kimseye bagli degil, baglantilari siraliEkle kurar
    }
}
