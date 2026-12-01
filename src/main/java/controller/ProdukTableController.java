package main.java.controller;

import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import main.java.database.ProdukDAO;
import main.java.model.Beverage;
import main.java.model.Food;
import main.java.model.Merchandise;
import main.java.model.ProdukRR;

public class ProdukTableController {

    @FXML
    private TextField kodeField;

    @FXML
    private TextField namaField;

    @FXML
    private ComboBox<String> kategoriCombo;

    @FXML
    private TextField hargaField;

    @FXML
    private TextField stokField;

    @FXML
    private VBox beverageBox;

    @FXML
    private ComboBox<String> sizeCombo;

    @FXML
    private ComboBox<String> iceCombo;

    @FXML
    private ComboBox<String> sugarCombo;

    @FXML
    private VBox foodBox;

    @FXML
    private CheckBox warmedCheck;

    @FXML
    private TextField kaloriField;

    @FXML
    private VBox merchBox;

    @FXML
    private TextField warnaField;

    @FXML
    private TextField bahanField;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<ProdukRR> produkTable;

    @FXML
    private TableColumn<ProdukRR, Integer> idCol;

    @FXML
    private TableColumn<ProdukRR, String> kodeCol;

    @FXML
    private TableColumn<ProdukRR, String> namaCol;

    @FXML
    private TableColumn<ProdukRR, String> kategoriCol;

    @FXML
    private TableColumn<ProdukRR, Integer> hargaCol;

    @FXML
    private TableColumn<ProdukRR, Integer> stokCol;

    @FXML
    private TableColumn<ProdukRR, String> detailCol;

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final ObservableList<ProdukRR> masterList = FXCollections.observableArrayList();
    private ProdukRR selectedProduk;

    @FXML
    public void initialize() {
        kategoriCombo.setItems(FXCollections.observableArrayList("Beverage", "Food", "Merchandise"));
        kategoriCombo.setValue("Beverage");

        sizeCombo.setItems(FXCollections.observableArrayList("Regular", "Large"));
        sizeCombo.setValue("Regular");

        iceCombo.setItems(FXCollections.observableArrayList("Normal Ice", "Less Ice", "No Ice", "Hot"));
        iceCombo.setValue("Normal Ice");

        sugarCombo.setItems(FXCollections.observableArrayList("Normal Sugar", "Less Sugar", "No Sugar"));
        sugarCombo.setValue("Normal Sugar");

        toggleKategoriFields("Beverage");

        kategoriCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                toggleKategoriFields(newVal);
            }
        });

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        kodeCol.setCellValueFactory(new PropertyValueFactory<>("kode"));
        namaCol.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kategoriCol.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        hargaCol.setCellValueFactory(new PropertyValueFactory<>("harga"));
        stokCol.setCellValueFactory(new PropertyValueFactory<>("stok"));
        detailCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetailInfo()));

        setupSearchAndLoad();

        produkTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                populateForm(newSel);
            }
        });
    }

    private void setupSearchAndLoad() {
        masterList.setAll(produkDAO.getAllProduk());
        FilteredList<ProdukRR> filteredData = new FilteredList<>(masterList, p -> true);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                String keyword = (newVal == null) ? "" : newVal.toLowerCase().trim();
                filteredData.setPredicate(produk -> {
                    if (keyword.isEmpty()) return true;
                    if (produk.getKode().toLowerCase().contains(keyword)) return true;
                    if (produk.getNama().toLowerCase().contains(keyword)) return true;
                    if (produk.getKategori().toLowerCase().contains(keyword)) return true;
                    if (produk.getDetailInfo().toLowerCase().contains(keyword)) return true;
                    return false;
                });
            });
        }

        produkTable.setItems(filteredData);
    }

    private void refreshTable() {
        masterList.setAll(produkDAO.getAllProduk());
    }

    private void toggleKategoriFields(String kategori) {
        boolean isBev = "Beverage".equalsIgnoreCase(kategori);
        boolean isFood = "Food".equalsIgnoreCase(kategori);
        boolean isMerch = "Merchandise".equalsIgnoreCase(kategori);

        if (beverageBox != null) {
            beverageBox.setVisible(isBev);
            beverageBox.setManaged(isBev);
        }
        if (foodBox != null) {
            foodBox.setVisible(isFood);
            foodBox.setManaged(isFood);
        }
        if (merchBox != null) {
            merchBox.setVisible(isMerch);
            merchBox.setManaged(isMerch);
        }
    }

    private void populateForm(ProdukRR produk) {
        selectedProduk = produk;
        kodeField.setText(produk.getKode());
        namaField.setText(produk.getNama());
        kategoriCombo.setValue(produk.getKategori());
        kategoriCombo.setDisable(true);
        hargaField.setText(String.valueOf(produk.getHarga()));
        stokField.setText(String.valueOf(produk.getStok()));

        if (produk instanceof Beverage) {
            Beverage bev = (Beverage) produk;
            sizeCombo.setValue(bev.getSize());
            iceCombo.setValue(bev.getIceLevel());
            sugarCombo.setValue(bev.getSugarLevel());
        } else if (produk instanceof Food) {
            Food food = (Food) produk;
            warmedCheck.setSelected(food.isWarmed());
            kaloriField.setText(String.valueOf(food.getKalori()));
        } else if (produk instanceof Merchandise) {
            Merchandise merch = (Merchandise) produk;
            warnaField.setText(merch.getWarna());
            bahanField.setText(merch.getBahan());
        }
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        String kode = kodeField.getText() != null ? kodeField.getText().trim() : "";
        String nama = namaField.getText() != null ? namaField.getText().trim() : "";
        String kategori = kategoriCombo.getValue();
        String hargaText = hargaField.getText() != null ? hargaField.getText().trim() : "";
        String stokText = stokField.getText() != null ? stokField.getText().trim() : "";

        if (kode.isEmpty() || nama.isEmpty() || kategori == null || hargaText.isEmpty() || stokText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Kode, Nama, Kategori, Harga, dan Stok wajib diisi!");
            return;
        }

        int harga;
        int stok;
        try {
            harga = Integer.parseInt(hargaText);
            stok = Integer.parseInt(stokText);
            if (harga < 0 || stok < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Harga dan Stok tidak boleh bernilai negatif!");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Harga dan Stok harus berupa angka!");
            return;
        }

        ProdukRR newProduk;
        if ("Beverage".equalsIgnoreCase(kategori)) {
            String size = sizeCombo.getValue();
            String ice = iceCombo.getValue();
            String sugar = sugarCombo.getValue();
            if (size == null || ice == null || sugar == null) {
                showAlert(Alert.AlertType.WARNING, "Validasi Beverage", "Size, Ice Level, dan Sugar Level wajib dipilih!");
                return;
            }
            newProduk = new Beverage(kode, nama, kategori, harga, stok, size, ice, sugar);
        } else if ("Food".equalsIgnoreCase(kategori)) {
            boolean isWarmed = warmedCheck.isSelected();
            String kaloriText = kaloriField.getText() != null ? kaloriField.getText().trim() : "";
            int kalori;
            try {
                kalori = Integer.parseInt(kaloriText);
                if (kalori < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validasi Food", "Kalori tidak boleh negatif!");
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Validasi Food", "Kalori harus berupa angka!");
                return;
            }
            newProduk = new Food(kode, nama, kategori, harga, stok, isWarmed, kalori);
        } else {
            String warna = warnaField.getText() != null ? warnaField.getText().trim() : "";
            String bahan = bahanField.getText() != null ? bahanField.getText().trim() : "";
            if (warna.isEmpty() || bahan.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Merchandise", "Warna dan Bahan wajib diisi!");
                return;
            }
            newProduk = new Merchandise(kode, nama, kategori, harga, stok, warna, bahan);
        }

        if (produkDAO.insertProduk(newProduk)) {
            refreshTable();
            handleClear(null);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Produk " + nama + " berhasil ditambahkan!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan produk (pastikan kode produk belum dipakai).");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (selectedProduk == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih produk pada tabel terlebih dahulu!");
            return;
        }

        String kode = kodeField.getText() != null ? kodeField.getText().trim() : "";
        String nama = namaField.getText() != null ? namaField.getText().trim() : "";
        String hargaText = hargaField.getText() != null ? hargaField.getText().trim() : "";
        String stokText = stokField.getText() != null ? stokField.getText().trim() : "";

        if (kode.isEmpty() || nama.isEmpty() || hargaText.isEmpty() || stokText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Kode, Nama, Harga, dan Stok tidak boleh kosong!");
            return;
        }

        int harga;
        int stok;
        try {
            harga = Integer.parseInt(hargaText);
            stok = Integer.parseInt(stokText);
            if (harga < 0 || stok < 0) {
                showAlert(Alert.AlertType.WARNING, "Validasi", "Harga dan Stok tidak boleh negatif!");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Harga dan Stok harus berupa angka!");
            return;
        }

        selectedProduk.setKode(kode);
        selectedProduk.setNama(nama);
        selectedProduk.setHarga(harga);
        selectedProduk.setStok(stok);

        if (selectedProduk instanceof Beverage) {
            Beverage bev = (Beverage) selectedProduk;
            bev.setSize(sizeCombo.getValue());
            bev.setIceLevel(iceCombo.getValue());
            bev.setSugarLevel(sugarCombo.getValue());
        } else if (selectedProduk instanceof Food) {
            Food food = (Food) selectedProduk;
            String kaloriText = kaloriField.getText() != null ? kaloriField.getText().trim() : "";
            try {
                int kalori = Integer.parseInt(kaloriText);
                if (kalori < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validasi Food", "Kalori tidak boleh negatif!");
                    return;
                }
                food.setWarmed(warmedCheck.isSelected());
                food.setKalori(kalori);
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Validasi Food", "Kalori harus berupa angka!");
                return;
            }
        } else if (selectedProduk instanceof Merchandise) {
            Merchandise merch = (Merchandise) selectedProduk;
            String warna = warnaField.getText() != null ? warnaField.getText().trim() : "";
            String bahan = bahanField.getText() != null ? bahanField.getText().trim() : "";
            if (warna.isEmpty() || bahan.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Merchandise", "Warna dan Bahan wajib diisi!");
                return;
            }
            merch.setWarna(warna);
            merch.setBahan(bahan);
        }

        if (produkDAO.updateProduk(selectedProduk)) {
            refreshTable();
            handleClear(null);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Produk berhasil diperbarui!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memperbarui produk.");
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        if (selectedProduk == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih produk yang ingin dihapus!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus produk " + selectedProduk.getNama() + "?");
        confirm.setContentText("Data produk yang dihapus tidak bisa dikembalikan.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (produkDAO.deleteProduk(selectedProduk.getId())) {
                refreshTable();
                handleClear(null);
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Produk berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus produk.");
            }
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        selectedProduk = null;
        kodeField.clear();
        namaField.clear();
        kategoriCombo.setDisable(false);
        kategoriCombo.setValue("Beverage");
        hargaField.clear();
        stokField.clear();
        sizeCombo.setValue("Regular");
        iceCombo.setValue("Normal Ice");
        sugarCombo.setValue("Normal Sugar");
        warmedCheck.setSelected(false);
        kaloriField.clear();
        warnaField.clear();
        bahanField.clear();
        produkTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}