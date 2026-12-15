package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Uygulama acilisinda once giris (login) ekranini yukler
public class Uygulama extends Application {
    @Override
    public void start(Stage pencere) throws Exception {
        Parent ekran = FXMLLoader.load(getClass().getResource("LoginView.fxml"));
        pencere.setTitle("Ortaklar - Giriş");
        pencere.setScene(new Scene(ekran, 1000, 650));
        pencere.setMaximized(true);
        pencere.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}