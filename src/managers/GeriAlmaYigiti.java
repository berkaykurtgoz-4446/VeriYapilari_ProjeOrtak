package managers;

// son islemi geri almak icin kullanilan yigit kullanilir tabak sirasi gibi LIFO
public class GeriAlmaYigiti {
    private YigitDugumu ust; //yigitin tepesi, en son eklenen islem
    private int boyut;

    //push islemi yigitin en ustune koyar
    public void ekle(Islem islem) {
        YigitDugumu yeni = new YigitDugumu(islem);
        yeni.alt = ust;
        ust = yeni;
        boyut++;
    }

    //pop yigittan en ustteki islemi cikarip dondurur, yigit bossa null dondurur
    public Islem cikar() {
        if(ust == null) return null;
        Islem islem = ust.islem;
        ust = ust.alt;
        boyut--;
        return islem;
    }

    //peek en ustteki islemi cikarmadan sadece gosterir, yigit bossa null doner
    public Islem ustuGor() {
        return ust == null ? null : ust.islem;
    }

    // yigit bos mu diye kontrol eder
    public boolean bosMu() {
        return ust == null;
    }

    // yigittaki islem sayisini dondurur
    public int boyut() {
        return boyut;
    }
}
