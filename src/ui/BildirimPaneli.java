package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import reports.BildirimKuyrugu;

// zil ikonuna baglanabilecek ayri bildirim paneli sinifi
public class BildirimPaneli extends VBox {

    private final Label baslikEtiketi = new Label("Bildirimler");
    private final Label okunmamisEtiketi = new Label("0 okunmamış");
    private final VBox listeKutusu = new VBox(8.0);
    private BildirimKuyrugu kuyruk;

    private int okunmamis = 0; // panele gelip henuz okundu denmemis bildirim sayisi

    public BildirimPaneli() {
        setSpacing(12.0);
        setPadding(new Insets(16.0));
        setPrefWidth(360.0);
        setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 18; -fx-border-color: #EFE6DA; -fx-border-radius: 18; -fx-effect: dropshadow(gaussian, rgba(60,40,90,0.18), 18, 0, 0, 6);");

        HBox ust = new HBox(8.0);
        ust.setAlignment(Pos.CENTER_LEFT);
        baslikEtiketi.setStyle("-fx-text-fill: #1B2559; -fx-font-weight: bold; -fx-font-size: 15px;");
        okunmamisEtiketi.setStyle("-fx-background-color: #FBF1D9; -fx-text-fill: #9A6B00; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 10; -fx-padding: 2 8 2 8;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button temizle = new Button("Okundu");
        temizle.setOnAction(e -> {
            okunmamis = 0;
            okunmamisEtiketi.setText("0 okunmamış");
        });

        temizle.setStyle("-fx-background-color: #F3ECFA; -fx-text-fill: #3B2160; -fx-font-weight: bold; -fx-background-radius: 14; -fx-padding: 5 12 5 12; -fx-cursor: hand;");

        ust.getChildren().addAll(baslikEtiketi, okunmamisEtiketi, bosluk, temizle);
        getChildren().addAll(ust, listeKutusu);
    }

    // kuyruktan gelen yeni bildirimleri listeye alip okunmamis sayisini gunceller
    public void kuyruguBagla(BildirimKuyrugu kuyruk) {
        this.kuyruk = kuyruk;
        kuyruktakiBildirimleriCek();
    }


    // okunmamis bildirim sayisi, zildeki kirmizi nokta icin
    public int okunmamisSayisi() {
        return okunmamis;
    }

    // kuyruktaki bildirimleri bosaltip kart olarak gosterir
    public void kuyruktakiBildirimleriCek() {
        if (kuyruk == null) {
            return;
        }

        while (kuyruk.BildirimVarMi()) {
            String mesaj = kuyruk.dequeue();
            if (mesaj == null) {
                break;
            }
            Label satir = new Label(mesaj);
            satir.setWrapText(true);
            satir.setStyle("-fx-background-color: #FAF6F0; -fx-text-fill: #1E1B2E; -fx-background-radius: 12; -fx-padding: 10 12 10 12; -fx-border-color: transparent transparent transparent #E8B931; -fx-border-width: 0 0 0 3; -fx-border-radius: 12;");
            listeKutusu.getChildren().add(0, satir);
            okunmamis++;
        }

        okunmamisEtiketi.setText(okunmamis + " okunmamış");

        if (listeKutusu.getChildren().isEmpty()) {
            Label bos = new Label("Yeni bildirim yok.");
            bos.setStyle("-fx-text-fill: #A3AED0;");
            listeKutusu.getChildren().add(bos);
        }
    }
}