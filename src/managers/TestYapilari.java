package managers;

public class TestYapilari {

    public static void main(String[] args) {
        TransactionHistory gecmis = new TransactionHistory();
        UndoStack geriAlYigiti = new UndoStack();

        int[] degerler = {30, 10, 20, 5};
        for(int x:degerler) {
            gecmis.siraliEkle(x);
            geriAlYigiti.ekle(x);
        }

        gecmis.basaDogruYazdir();
        System.out.println("--------------------------------------");
        gecmis.sondanBasaYazdir();
        System.out.println("--------------------------------------");

        int geriAlinan = geriAlYigiti.cikar();
        gecmis.sil(geriAlinan);

        gecmis.basaDogruYazdir();
        System.out.println("--------------------------------------");
    }
}
