package managers;

// geri alma yigininin her bir elemani
//islem = bu dugumde saklanan gelir gider
//alt = yiginda kendisinin altindaki dugum, en alttaysa null
public class YiginDugumu {
    Islem islem;
    String islemTuru; // "EKLEME" veya "SILME", geri alirken ne yapilacagini belirler
    YiginDugumu alt;

    // verilen islemi tasiyan yeni bir dugum olusturur
    YiginDugumu(Islem islem, String islemTuru) {
        this.islem = islem;
        this.islemTuru=islemTuru;
        alt = null;
    }
}
