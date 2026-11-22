package managers;

// geri alma yigininin her bir elemani
//islem = bu dugumde saklanan gelir gider
//alt = yiginda kendisinin altindaki dugum, en alttaysa null
public class YiginDugumu {
    Islem islem;
    YiginDugumu alt;

    // verilen islemi tasiyan yeni bir dugum olusturur
    YiginDugumu(Islem islem) {
        this.islem = islem;
        alt = null;
    }
}
