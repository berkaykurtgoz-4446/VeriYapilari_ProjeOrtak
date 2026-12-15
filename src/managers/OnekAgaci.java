package managers;

import java.util.Locale;

// aciklamalari harf harf saklayan onek agaci
// "ma" yazilinca agacta m -> a yolunu izleyip sadece o dalin altindaki aciklamalara bakar
public class OnekAgaci {
    private static final Locale TR = Locale.forLanguageTag("tr-TR"); // turkce dil kurallari
    private OnekDugumu kok = new OnekDugumu(' '); // kok bir harf tasimaz, agacin baslangic noktasi
    private int aciklamaSayisi; // agacta kac farkli aciklama var

    // bir dugumun cocuklari arasinda verilen harfi arar, yoksa null dondurur
    private OnekDugumu cocukBul(OnekDugumu dugum, char harf) {
        for(OnekDugumu cocuk = dugum.ilkCocuk; cocuk!= null; cocuk=cocuk.kardes) { // ilk cocuktan basla, kardes baglantisiyla yana dogru gez
            if(cocuk.harf == harf) return cocuk; // aranan harf bulundu
        }
        return null; // bu harfle devam eden dal yok
    }

    // aciklamayi agaca ekler, ayni aciklama daha once eklendiyse sadece kullanim sayisi artar
    public void ekle(String aciklama) {
        String metin=aciklama.trim(); // bastaki ve sondaki bosluklar silinir
        if(metin.isEmpty()) return; // bos aciklama agaca eklenmez

        String anahtar = metin.toLowerCase(TR); // buyuk kucuk harf duyarsiz arama icin kucuk harfle saklanir

        OnekDugumu dugum = kok; // kokten basla
        for(int i=0; i<anahtar.length(); i++) { // aciklamanin her harfi icin bir seviye asagi in
            char harf=anahtar.charAt(i); // siradaki harf

            OnekDugumu cocuk=cocukBul(dugum, harf); // bu harf zaten var mi

            if(cocuk==null) {
                // bu harf yoksa yeni dugum acilir ve cocuk listesinin basina eklenir
                cocuk=new OnekDugumu(harf);
                cocuk.kardes=dugum.ilkCocuk; // yeni dugumun kardesi eski ilk cocuk olur
                dugum.ilkCocuk=cocuk; // artik ilk cocuk yeni dugum
            }

            dugum=cocuk; // bir alt seviyeye in
        } // dongu bitince dugum, aciklamanin son harfinde

        if(!dugum.kelimeSonu) { // bu dugumde daha once bir aciklama bitmemisse, yani bu aciklama ilk kez ekleniyorsa
            dugum.kelimeSonu=true; // burasi bir aciklamanin sonu olarak isaretlenir
            dugum.aciklama=metin; // orjinal hali saklanir
            aciklamaSayisi++; // farkli aciklama sayisi artar
        }

        dugum.kullanim++; // her eklemede (tekrar olsa da) kullanim bir artar
    } // aciklama uzunlugu kadar adim: O(uzunluk)

    // verilen onekle baslayan aciklamalardan en cok kullanilan en fazla 'adet' tanesini dondurur
    public String[] oneriler(String onek, int adet) {
        String anahtar = onek.trim().toLowerCase(TR); // bastaki ve sondaki bosluklar silinir, sonra kucuk harfe cevrilir ki "Ma" ile "ma" ayni olsun
        if(anahtar.isEmpty()) return new String[0]; // bir sey yazilmadiysa oneri yok

        // onekin harflerini izleyerek agacta asagi in
        OnekDugumu dugum=kok;
        for(int i=0; i<anahtar.length() && dugum != null; i++) { // harf bulunamazsa dugum null olur ve dongu durur
            dugum=cocukBul(dugum, anahtar.charAt(i));
        }

        if(dugum == null) return new String[0]; // bu onekle baslayan aciklama yok

        // onekin altindaki butun aciklamalari topla
        OnekDugumu[] bulunanlar=new OnekDugumu[aciklamaSayisi]; // en fazla agactaki aciklama sayisi kadar sonuc olabilir, o boyda acilir
        int bulunanSayisi = topla(dugum, bulunanlar, 0); // gercekte kac tane bulundugu

        // en cok kullanilanlari sec: her turda kalanlar arasindan en buyugu bulup one alir
        int sonucSayisi = Math.min(adet, bulunanSayisi); // 5 istendi ama 3 bulunduysa 3 dondurulur
        String[] sonuc=new String[sonucSayisi];
        for(int s=0; s<sonucSayisi; s++) {
            int enCok=s; // simdilik en cok kullanilan s. eleman

            for(int i=s+1; i<bulunanSayisi; i++) { // kalanlarin icinde daha cok kullanilan var mi
                if(bulunanlar[i].kullanim>bulunanlar[enCok].kullanim) enCok=i;
            }

            OnekDugumu gecici=bulunanlar[s]; // en cok kullanilani s. siraya al (yer degistir)
            bulunanlar[s]=bulunanlar[enCok];
            bulunanlar[enCok]=gecici;
            sonuc[s]=bulunanlar[s].aciklama; // sonuca orjinal yazilisi eklenir
        }

        return sonuc;
    }

    // dugumun altindaki butun aciklama sonlarini diziye ekler (derinlik oncelikli gezinme), yeni eleman sayisini dondurur
    private int topla(OnekDugumu dugum, OnekDugumu[] dizi, int sayi) {
        if(dugum.kelimeSonu) { // bu dugum bir aciklamanin sonuysa
            dizi[sayi]=dugum; // diziye ekle
            sayi++;
        }

        for(OnekDugumu cocuk=dugum.ilkCocuk; cocuk!=null; cocuk=cocuk.kardes) { // butun cocuklar icin
            sayi=topla(cocuk, dizi, sayi); // ozyineleme: cocugun altini da topla, guncel sayiyi geri al
        }

        return sayi; // bu dalda toplanan sonrasi toplam sayi
    }
}
