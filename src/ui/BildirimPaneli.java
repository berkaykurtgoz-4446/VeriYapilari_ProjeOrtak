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
        setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 16; -fx-border-color: #E5E7EB; -fx-border-radius: 16;");

        HBox ust = new HBox(8.0);
        ust.setAlignment(Pos.CENTER_LEFT);
        baslikEtiketi.setStyle("-fx-text-fill: #1B2559; -fx-font-weight: bold; -fx-font-size: 15px;");
        okunmamisEtiketi.setStyle("-fx-text-fill: #4318FF; -fx-font-weight: bold; -fx-font-size: 12px;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button temizle = new Button("Okundu");
        temizle.setOnAction(e -> {
            okunmamis = 0;
            okunmamisEtiketi.setText("0 okunmamış");
        });

        temizle.setStyle("-fx-background-color: #EEF2FF; -fx-text-fill: #4318FF; -fx-background-radius: 8;");

        ust.getChildren().addAll(baslikEtiketi, okunmamisEtiketi, bosluk, temizle);
        getChildren().addAll(ust, listeKutusu);
    }

    // kuyruktan gelen yeni bildirimleri listeye alip okunmamis sayisini gunceller
    public void kuyruguBagla(BildirimKuyrugu kuyruk) {
        this.kuyruk = kuyruk;
        kuyruktakiBildirimleriCek();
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
            satir.setStyle("-fx-background-color: #F4F7FE; -fx-text-fill: #1B2559; -fx-background-radius: 10; -fx-padding: 10;");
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