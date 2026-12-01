package main.java.controller;

import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import main.java.database.PersonDAO;
import main.java.model.Kasir;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final PersonDAO personDAO = new PersonDAO();
    private static Kasir currentKasir;

    public static Kasir getCurrentKasir() {
        return currentKasir;
    }

    public static void setCurrentKasir(Kasir kasir) {
        currentKasir = kasir;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email dan password wajib diisi!");
            return;
        }

        Kasir kasir = personDAO.authenticateKasir(username, password);
        if (kasir != null) {
            currentKasir = kasir;
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
                Parent root = loader.load();

                Scene scene = new Scene(root);
                URL cssUrl = getClass().getResource("/main/resources/css/style.css");
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                }

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setTitle("RR Coffee - Point of Sale & Management");
                stage.setScene(scene);
                stage.centerOnScreen();
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Gagal memuat halaman dashboard.");
            }
        } else {
            errorLabel.setText("Email atau password kasir salah!");
        }
    }
}