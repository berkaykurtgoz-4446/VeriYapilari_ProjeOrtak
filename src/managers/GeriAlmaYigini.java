package managers;

// son islemi geri almak icin kullanilan yigin kullanilir tabak sirasi gibi LIFO
public class GeriAlmaYigini {
    private YiginDugumu ust; //yiginin tepesi, en son eklenen islem
    private int boyut; // yiginda kac islem var

    //push islemi yiginin en ustune koyar
    public void ekle(Islem islem) {
        YiginDugumu yeni = new YiginDugumu(islem);
        yeni.alt = ust;
        ust = yeni;
        boyut++;
    }

    //pop yigindan en ustteki islemi cikarip dondurur, yigin bossa null dondurur
    public Islem cikar() {
        if(ust == null) return null;
        Islem islem = ust.islem;
        ust = ust.alt;
        boyut--;
        return islem;
    }

    //ustugor yani peek en ustteki islemi cikarmadan sadece gosterir, yigin bossa null doner
    public Islem ustuGor() {
        return ust == null ? null : ust.islem;
    }

    // yigin bos mu diye kontrol eder
    public boolean bosMu() {
        return ust == null;
    }

    // yigindaki islem sayisini dondurur
    public int boyut() {
        return boyut;
    }
}
