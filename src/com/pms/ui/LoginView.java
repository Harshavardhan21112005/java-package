package com.pms.ui;

import com.pms.dao.UserDao;
import com.pms.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private final VBox root = new VBox(12);

    public LoginView() {
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("Project Management System");
        title.setStyle("-fx-font-size:18px; -fx-font-weight:bold;");

        TextField email = new TextField("admin@example.com");
        email.setPromptText("Email");

        PasswordField pass = new PasswordField();
        pass.setText("admin123");
        pass.setPromptText("Password");

        Button login = new Button("Login");
        Label msg = new Label();
        msg.setStyle("-fx-text-fill:red;");

        login.setOnAction(e -> {
            UserDao dao = new UserDao();
            User user = dao.authenticate(email.getText().trim(), pass.getText());

            if (user != null) {
                Stage stage = (Stage)((Node)e.getSource()).getScene().getWindow();
                stage.setTitle("PMS — " + user.getName());
                Scene mainScene = new Scene(new MainView(user).getRoot(), 1600, 900);

                mainScene.getStylesheets().add("styles.css");
                stage.setScene(mainScene);


            } else {
                msg.setText("Invalid email or password");
            }
        });

        root.getChildren().addAll(title, email, pass, login, msg);
    }

    public VBox getRoot() { return root; }
}
