package managers;

// cift yonlu bagli listenin dugumu onceki, sonraki ve islemi tutacak
public class ListeDugumu {
    Islem islem;
    ListeDugumu onceki;
    ListeDugumu sonraki;

    // verilen islemi tasiyan henuz bir yere baglanmamis yeni bir dugum olusturuyoruz
    ListeDugumu(Islem islem) {
        this.islem = islem;
        onceki = null;
        sonraki = null;
    }
}
