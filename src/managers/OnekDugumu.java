package managers;

// onek agacinin (trie) her dugumu: bir harf, ilk cocugu ve yanindaki kardesi
// cocuklar "ilk cocuk - kardes" baglantisiyla tutulur, boylece her dugum icin butun harfleri tutan buyuk bir dizi acmaya gerek kalmaz
public class OnekDugumu {
    char harf;
    OnekDugumu ilkCocuk;
    OnekDugumu kardes;
    boolean kelimeSonu; // kokten buraya kadar olan harfler kayitli bir aciklama mi
    String aciklama; // kelime sonuysa aciklamanin orjinal hali (buyuk kucuk harfleriyle)
    int kullanim; // bu aciklama kac kez kullanildi, oneriler buna gore siralanir

    // verilen harfi tasiyan, henuz bir yere baglanmamis dugum olusturur
    OnekDugumu(char harf) {
        this.harf=harf;
    }
}
