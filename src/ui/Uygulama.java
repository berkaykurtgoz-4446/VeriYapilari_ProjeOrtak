package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// javafx penceresini acan sinif, kbhts.fxml tasarimini yukler
public class Uygulama extends Application {
    @Override
    public void start(Stage pencere) throws Exception {
        Parent ekran = FXMLLoader.load(getClass().getResource("kbhts.fxml"));
        pencere.setTitle("Ortaklar - Butce Takip");
        pencere.setScene(new Scene(ekran, 1200, 700));
        pencere.setMaximized(true);
        pencere.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
