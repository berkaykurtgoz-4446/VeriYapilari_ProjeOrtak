package managers;

public class TransactionHistory {

    private class Dugum {
        int deger;
        Dugum onceki;
        Dugum sonraki;

        Dugum(int deger) {
            this.deger = deger;
        }
    }

    private Dugum bas;
    private Dugum son;
    private int boyut;

    public void siraliEkle(int deger) {
        Dugum yeni = new Dugum(deger);

        if(bas == null) {
            bas = son = yeni;
        }else if(deger < bas.deger) {
            yeni.sonraki = bas;
            bas.onceki = yeni;
            bas = yeni;
        }else {
            Dugum gecici = bas;
            while(gecici.sonraki != null && gecici.sonraki.deger <= deger) {
                gecici = gecici.sonraki;
            }

            yeni.onceki = gecici;
            yeni.sonraki = gecici.sonraki;

            if(gecici.sonraki != null) {
                gecici.sonraki.onceki = yeni;
            }else {
                son = yeni;
            }

            gecici.sonraki = yeni;
        }

        boyut++;
    }

    public boolean sil(int deger) {
        Dugum gecici = bas;
        while(gecici != null) {
            if(gecici.deger == deger) {
                if(gecici.onceki != null) gecici.onceki.sonraki = gecici.sonraki;
                else bas = gecici.sonraki;
                if(gecici.sonraki != null) gecici.sonraki.onceki = gecici.onceki;
                else son = gecici.onceki;
                boyut--;
                return true;
            }

            gecici = gecici.sonraki;
        }

        return false;
    }

    public int boyut() {
        return boyut;
    }

    public void basaDogruYazdir() {
        for(Dugum gecici=bas; gecici!=null; gecici=gecici.sonraki) {
            System.out.println(gecici.deger);
        }
    }

    public void sondanBasaYazdir() {
        for(Dugum gecici=son; gecici!=null; gecici=gecici.onceki) {
            System.out.println(gecici.deger);
        }
    }
}
