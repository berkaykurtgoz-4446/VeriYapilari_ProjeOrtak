package managers;

import java.util.Locale;

// aciklamalari harf harf saklayan onek agaci
// "ma" yazilinca agacta m -> a yolunu izleyip sadece o dalin altindaki aciklamalara bakar
public class OnekAgaci {
    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private OnekDugumu kok = new OnekDugumu(' '); // kok bir harf tasimaz, agacin baslangic noktasi
    private int aciklamaSayisi; // agacta kac farkli aciklama var

    // bir dugumun cocuklari arasinda verilen harfi arar, yoksa null dondurur
    private OnekDugumu cocukBul(OnekDugumu dugum, char harf) {
        for(OnekDugumu cocuk = dugum.ilkCocuk; cocuk!= null; cocuk=cocuk.kardes) {
            if(cocuk.harf == harf) return cocuk;
        }
        return null;
    }

    // aciklamayi agaca ekler, ayni aciklama daha once eklendiyse sadece kullanim sayisi artar
    public void ekle(String aciklama) {
        String metin=aciklama.trim();
        if(metin.isEmpty()) return;

        String anahtar = metin.toLowerCase(TR); // buyuk kucuk harf duyarsiz arama icin kucuk harfle saklanir

        OnekDugumu dugum = kok;
        for(int i=0; i<anahtar.length(); i++) {
            char harf=anahtar.charAt(i);

            OnekDugumu cocuk=cocukBul(dugum, harf);

            if(cocuk==null) {
                // bu harf yoksa yeni dugum acilir ve cocuk listesinin basina eklenir
                cocuk=new OnekDugumu(harf);
                cocuk.kardes=dugum.ilkCocuk;
                dugum.ilkCocuk=cocuk;
            }

            dugum=cocuk;
        }

        if(!dugum.kelimeSonu) {
            dugum.kelimeSonu=true;
            dugum.aciklama=metin;
            aciklamaSayisi++;
        }

        dugum.kullanim++;
    }

    // verilen onekle baslayan aciklamalardan en cok kullanilan en fazla 'adet' tanesini dondurur
    public String[] oneriler(String onek, int adet) {
        String anahtar = onek.trim().toLowerCase(TR);
        if(anahtar.isEmpty()) return new String[0];

        // onekin harflerini izleyerek agacta asagi in
        OnekDugumu dugum=kok;
        for(int i=0; i<anahtar.length() && dugum != null; i++) {
            dugum=cocukBul(dugum, anahtar.charAt(i));
        }

        if(dugum == null) return new String[0]; // bu onekle baslayan aciklama yok

        // onekin altindaki butun aciklamalari topla
        OnekDugumu[] bulunanlar=new OnekDugumu[aciklamaSayisi];
        int bulunanSayisi = topla(dugum, bulunanlar, 0);

        // en cok kullanilanlari sec: her turda kalanlar arasindan en buyugu bulup one alir
        int sonucSayisi = Math.min(adet, bulunanSayisi);
        String[] sonuc=new String[sonucSayisi];
        for(int s=0; s<sonucSayisi; s++) {
            int enCok=s;

            for(int i=s+1; i<bulunanSayisi; i++) {
                if(bulunanlar[i].kullanim>bulunanlar[enCok].kullanim) enCok=i;
            }

            OnekDugumu gecici=bulunanlar[s];
            bulunanlar[s]=bulunanlar[enCok];
            bulunanlar[enCok]=gecici;
            sonuc[s]=bulunanlar[s].aciklama;
        }

        return sonuc;
    }

    // dugumun altindaki butun aciklama sonlarini diziye ekler (derinlik oncelikli gezinme), yeni eleman sayisini dondurur
    private int topla(OnekDugumu dugum, OnekDugumu[] dizi, int sayi) {
        if(dugum.kelimeSonu) {
            dizi[sayi]=dugum;
            sayi++;
        }

        for(OnekDugumu cocuk=dugum.ilkCocuk; cocuk!=null; cocuk=cocuk.kardes) {
            sayi=topla(cocuk, dizi, sayi);
        }

        return sayi;
    }
}
