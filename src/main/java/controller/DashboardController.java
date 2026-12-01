package main.java.controller;

import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import main.java.model.Kasir;

public class DashboardController {

    @FXML
    private StackPane contentArea;

    @FXML
    private Label kasirNameLabel;

    @FXML
    private Button btnTransaksi;

    @FXML
    private Button btnProduk;

    @FXML
    private Button btnPersons;

    @FXML
    public void initialize() {
        Kasir activeKasir = LoginController.getCurrentKasir();
        if (kasirNameLabel != null) {
            kasirNameLabel.setText(activeKasir != null ? activeKasir.getName() : "Kasir RR Coffee");
        }
        loadPage("/main/resources/transaksi_table.fxml", btnTransaksi);
    }

    @FXML
    private void showTransaksi(ActionEvent event) {
        loadPage("/main/resources/transaksi_table.fxml", btnTransaksi);
    }

    @FXML
    private void showProduk(ActionEvent event) {
        loadPage("/main/resources/produk_table.fxml", btnProduk);
    }

    @FXML
    private void showPersons(ActionEvent event) {
        loadPage("/main/resources/person_table.fxml", btnPersons);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        LoginController.setCurrentKasir(null);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/login_form.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/main/resources/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setTitle("RR Coffee - Login");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadPage(String fxmlPath, Button activeButton) {
        setActiveButton(activeButton);
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.err.println("File FXML belum tersedia: " + fxmlPath);
                return;
            }
            Parent view = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button activeButton) {
        Button[] navButtons = { btnTransaksi, btnProduk, btnPersons };
        for (Button btn : navButtons) {
            if (btn != null) {
                btn.getStyleClass().remove("nav-btn-active");
            }
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-btn-active")) {
            activeButton.getStyleClass().add("nav-btn-active");
        }
    }
}