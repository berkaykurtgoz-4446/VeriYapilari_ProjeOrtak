package managers;

// geri alma yigitinin her bir elemani
//islem = bu dugumde saklanan gelir gider
//alt = yigitta kendisinin altindaki dugum, en alttaysa null
public class YigitDugumu {
    Islem islem;
    YigitDugumu alt;

    // verilen islemi tasiyan yeni bir dugum olusturur
    YigitDugumu(Islem islem) {
        this.islem = islem;
    }
}
