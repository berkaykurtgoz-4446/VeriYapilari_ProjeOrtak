package ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

// uygulamadaki sabit kategori listesi, her kategorinin ikonu ve renkleri
public class Kategoriler {
    // tur secimine gore kutuda gosterilecek kategoriler
    public static final String[] GIDER = {"Kira", "Market", "Fatura", "Ulaşım", "Yeme-içme", "Alışveriş", "Sağlık", "Eğlence", "Eğitim", "Diğer"};
    public static final String[] GELIR = {"Maaş", "Diğer"};

    // her satir: kategori adi, ikon dosyasinin adi, ikon rengi, ikonun arkasindaki acik renk
    private static final String[][] BILGILER = {
            {"Kira", "kira", "#4318FF", "#E8E3FF"},
            {"Market", "market", "#F79009", "#FEF2E1"},
            {"Fatura", "fatura", "#CA8504", "#F9F0E1"},
            {"Ulaşım", "ulasim", "#1570EF", "#E3EEFD"},
            {"Yeme-içme", "yeme-icme", "#D92D20", "#FAE6E4"},
            {"Alışveriş", "alisveris", "#DD2590", "#FBE5F2"},
            {"Sağlık", "saglik", "#0E9384", "#E2F2F0"},
            {"Eğlence", "eglence", "#7A5AF8", "#EFEBFE"},
            {"Eğitim", "egitim", "#088AB2", "#E1F1F6"},
            {"Maaş", "maas", "#9E3D8F", "#F3E8F2"},
            {"Diğer", "diger", "#667085", "#EDEEF0"}
    };

    // kategorinin bilgi satirini bulur, listede olmayan bir kategori gelirse "Diğer" satirini dondurur
    private static String[] bilgiBul(String kategori) {
        for(String[] satir : BILGILER) {
            if(satir[0].equals(kategori)) return satir;
        }
        return BILGILER[BILGILER.length - 1];
    }

    // kategorinin ana rengini dondurur (yuzde yazisi gibi yerlerde kullanilir)
    public static String renkGetir(String kategori) {
        return bilgiBul(kategori)[2];
    }

    // acik renkli yuvarlak koseli kutunun ortasina kategori ikonunu koyar
    public static StackPane ikonKutusu(String kategori, double boyut) {
        String[] bilgi = bilgiBul(kategori);
        Image resim = new Image(Kategoriler.class.getResource("images/kategori/" + bilgi[1] + ".png").toExternalForm());
        ImageView ikon = new ImageView(resim);
        ikon.setFitWidth(boyut * 0.7);
        ikon.setFitHeight(boyut * 0.7);

        StackPane kutu = new StackPane(ikon);
        kutu.setMinSize(boyut, boyut);
        kutu.setMaxSize(boyut, boyut);
        kutu.setStyle("-fx-background-color: " + bilgi[3] + "; -fx-background-radius: " + (boyut * 0.3) + ";");
        return kutu;
    }
}
