package ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.layout.Region;
import javafx.stage.StageStyle;

// butce ve ayarlar sekmelerindeki uyari/onay pencerelerini genel bakistaki pencerelerle ayni gorunume getirir
public final class PencereStili {

    private PencereStili() {
    }

    // pencereyi krem, yuvarlak koseli kart yapar; basina yuvarlak ikon koyar ("!" uyari, "?" soru)
    public static void susle(Dialog<?> pencere, Node sahip, String isaret, String renkSinifi) {
        DialogPane panel = pencere.getDialogPane();
        panel.getStylesheets().add(PencereStili.class.getResource("tema.css").toExternalForm()); // pencere ayri sahne, tema ayrica eklenir
        panel.getStyleClass().add("ozel-pencere");
        panel.setPrefWidth(460); // uzun mesajlar tek satira sigsin, "..." ile kesilmesin
        panel.setMinHeight(Region.USE_PREF_SIZE); // mesaj iki satira inerse pencere uzasin

        Label ikon = new Label(isaret);
        ikon.getStyleClass().addAll("pencere-ikon", renkSinifi);
        pencere.setGraphic(ikon);

        Node tamam = panel.lookupButton(ButtonType.OK);
        if (tamam instanceof Button) ((Button) tamam).setText("Tamam");

        if (sahip != null && sahip.getScene() != null) {
            pencere.initOwner(sahip.getScene().getWindow()); // uygulamanin ortasinda acilsin
        }
        pencere.initStyle(StageStyle.TRANSPARENT); // windows baslik cubugu olmaz
        if (panel.getScene() != null) panel.getScene().setFill(Color.TRANSPARENT); // yuvarlak koselerin disi saydam kalsin
    }
}