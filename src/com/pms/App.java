package com.pms;

import com.pms.db.Database;
import com.pms.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        Database.init(); // creates DB + tables

        Scene scene = new Scene(new LoginView().getRoot(), 450, 550);
        scene.getStylesheets().add("styles.css");

        stage.setTitle("PMS — Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
