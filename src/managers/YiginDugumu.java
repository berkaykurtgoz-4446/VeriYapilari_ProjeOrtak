package managers;

// geri alma yigininin her bir elemani
//islem = bu dugumde saklanan gelir gider
//alt = yiginda kendisinin altindaki dugum, en alttaysa null
public class YiginDugumu {
    Islem islem; // geri alinacak veya ileri alinacak islem
    String islemTuru; // "EKLEME", "SILME" veya "GUNCELLEME", geri alirken ne yapilacagini belirler
    YiginDugumu alt; // bir alttaki dugum; yigin sadece asagi dogru baglidir, ust baglantisi yok

    // verilen islemi tasiyan yeni bir dugum olusturur
    YiginDugumu(Islem islem, String islemTuru) {
        this.islem = islem; // islemi dugume koyar
        this.islemTuru=islemTuru; // islemin turunu dugume koyar
        alt = null; // henuz yigina konmadi, alt baglantisini GeriAlmaYigini.ekle kurar
    }
}
