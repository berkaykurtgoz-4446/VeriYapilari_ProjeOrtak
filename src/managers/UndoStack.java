package managers;

public class UndoStack {

    private class Dugum {
        int deger;
        Dugum alt;

        Dugum(int deger) {
            this.deger = deger;
        }
    }

    private Dugum ust;
    private int boyut;

    public void ekle(int deger) {
        Dugum yeni = new Dugum(deger);
        yeni.alt = ust;
        ust = yeni;
        boyut++;
    }

    public int cikar() {
        if (ust == null) return -1;
        int deger = ust.deger;
        ust = ust.alt;
        boyut--;
        return deger;
    }

    public int ustuGor() {
        return ust == null ? -1 : ust.deger;
    }

    public boolean bosMu() {
        return ust == null;
    }

    public int boyut() {
        return boyut;
    }
}
