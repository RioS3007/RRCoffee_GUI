package main.java.controller;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.web.WebView;
import main.java.database.PersonDAO;
import main.java.database.ProdukDAO;
import main.java.database.TransaksiDAO;
import main.java.model.Kasir;
import main.java.model.Pelanggan;
import main.java.model.ProdukRR;
import main.java.model.Transaksi;

public class TransaksiTableController implements CetakStruk {

    @FXML
    private TextField kodeTransaksiField;

    @FXML
    private ComboBox<Pelanggan> pelangganCombo;

    @FXML
    private ComboBox<ProdukRR> produkCombo;

    @FXML
    private ListView<ProdukRR> cartListView;

    @FXML
    private Label totalHargaLabel;

    @FXML
    private TextField bayarField;

    @FXML
    private Label kembalianLabel;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Transaksi> transaksiTable;

    @FXML
    private TableColumn<Transaksi, String> kodeCol;

    @FXML
    private TableColumn<Transaksi, String> waktuCol;

    @FXML
    private TableColumn<Transaksi, String> kasirCol;

    @FXML
    private TableColumn<Transaksi, String> pelangganCol;

    @FXML
    private TableColumn<Transaksi, String> itemCol;

    @FXML
    private TableColumn<Transaksi, Integer> totalCol;

    @FXML
    private WebView strukWebView;

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final PersonDAO personDAO = new PersonDAO();

    private final ObservableList<ProdukRR> cartList = FXCollections.observableArrayList();
    private final ObservableList<Transaksi> masterTransaksiList = FXCollections.observableArrayList();

    private Transaksi activeStrukTransaksi;
    private int lastBayar = 0;
    private int lastKembalian = 0;

    @FXML
    public void initialize() {
        setupComboBoxes();
        cartListView.setItems(cartList);

        kodeCol.setCellValueFactory(new PropertyValueFactory<>("kodeTransaksi"));
        waktuCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFormattedWaktu()));
        kasirCol.setCellValueFactory(cell -> {
            Kasir k = cell.getValue().getKasir();
            return new SimpleStringProperty(k != null ? k.getName() : "-");
        });
        pelangganCol.setCellValueFactory(cell -> {
            Pelanggan p = cell.getValue().getPelanggan();
            return new SimpleStringProperty(p != null ? p.getName() : "Guest");
        });
        itemCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRingkasanProduk()));
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));

        if (bayarField != null) {
            bayarField.textProperty().addListener((obs, oldVal, newVal) -> updateKembalian());
        }

        setupSearchAndLoad();
        refreshFormData();

        transaksiTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                activeStrukTransaksi = newSel;
                lastBayar = newSel.getTotalHarga();
                lastKembalian = 0;
                generateStruk();
            }
        });
    }

    private void setupComboBoxes() {
        pelangganCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Pelanggan item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("Walk-in Guest (Tanpa Member)");
                } else {
                    setText(item.getName() + " (" + item.getNoHP() + ")");
                }
            }
        });
        pelangganCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Pelanggan item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Walk-in Guest (Tanpa Member)");
                } else {
                    setText(item.getName() + " (" + item.getNoHP() + ")");
                }
            }
        });

        produkCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ProdukRR item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getKode() + " - " + item.getNama() + " | " + formatRupiah(item.getHarga()) + " (Stok: " + item.getStok() + ")");
                }
            }
        });
        produkCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(ProdukRR item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Pilih Menu / Produk...");
                } else {
                    setText(item.getKode() + " - " + item.getNama() + " (" + formatRupiah(item.getHarga()) + ")");
                }
            }
        });
    }

    private void setupSearchAndLoad() {
        masterTransaksiList.setAll(transaksiDAO.getAllTransaksi());
        FilteredList<Transaksi> filteredData = new FilteredList<>(masterTransaksiList, t -> true);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                String keyword = (newVal == null) ? "" : newVal.toLowerCase().trim();
                filteredData.setPredicate(trx -> {
                    if (keyword.isEmpty()) return true;
                    if (trx.getKodeTransaksi().toLowerCase().contains(keyword)) return true;
                    if (trx.getRingkasanProduk().toLowerCase().contains(keyword)) return true;
                    if (trx.getKasir() != null && trx.getKasir().getName().toLowerCase().contains(keyword)) return true;
                    if (trx.getPelanggan() != null && trx.getPelanggan().getName().toLowerCase().contains(keyword)) return true;
                    return false;
                });
            });
        }

        transaksiTable.setItems(filteredData);
    }

    private void refreshFormData() {
        if (kodeTransaksiField != null) {
            kodeTransaksiField.setText(transaksiDAO.generateNextKodeTransaksi());
        }

        ObservableList<Pelanggan> pelangganOptions = FXCollections.observableArrayList();
        pelangganOptions.add(null);
        pelangganOptions.addAll(personDAO.getAllPelanggan());
        pelangganCombo.setItems(pelangganOptions);
        pelangganCombo.setValue(null);

        ObservableList<ProdukRR> availableProduk = produkDAO.getAllProduk().stream()
                .filter(p -> p.getStok() > 0)
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
        produkCombo.setItems(availableProduk);
        produkCombo.setValue(null);
    }

    @FXML
    private void handleAddItem(ActionEvent event) {
        ProdukRR selected = produkCombo.getValue();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih Produk", "Pilih menu atau produk terlebih dahulu!");
            return;
        }

        long qtyInCart = cartList.stream().filter(p -> p.getId() == selected.getId()).count();
        if (qtyInCart >= selected.getStok()) {
            showAlert(Alert.AlertType.WARNING, "Stok Terbatas",
                    "Stok " + selected.getNama() + " hanya tersisa " + selected.getStok() + "!");
            return;
        }

        cartList.add(selected);
        updateTotal();
    }

    @FXML
    private void handleRemoveItem(ActionEvent event) {
        int selectedIndex = cartListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) {
            showAlert(Alert.AlertType.WARNING, "Pilih Item", "Pilih item di keranjang yang ingin dihapus!");
            return;
        }
        cartList.remove(selectedIndex);
        updateTotal();
    }

    @FXML
    private void handleSimpanTransaksi(ActionEvent event) {
        if (cartList.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Keranjang Kosong", "Tambahkan minimal 1 item ke keranjang!");
            return;
        }

        Kasir kasirAktif = LoginController.getCurrentKasir();
        if (kasirAktif == null) {
            showAlert(Alert.AlertType.ERROR, "Sesi Tidak Valid", "Silakan login ulang sebagai Kasir!");
            return;
        }

        int totalHarga = calculateCartTotal();
        int uangBayar = totalHarga;

        if (bayarField != null && !bayarField.getText().trim().isEmpty()) {
            try {
                uangBayar = Integer.parseInt(bayarField.getText().trim());
                if (uangBayar < totalHarga) {
                    showAlert(Alert.AlertType.WARNING, "Pembayaran Kurang",
                            "Nominal bayar kurang dari total belanja (" + formatRupiah(totalHarga) + ")!");
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Nominal bayar harus berupa angka!");
                return;
            }
        }

        String kodeTrx = kodeTransaksiField.getText().trim();
        Pelanggan pelanggan = pelangganCombo.getValue();
        ObservableList<ProdukRR> itemsSnapshot = FXCollections.observableArrayList(cartList);

        Transaksi transaksi = new Transaksi(kodeTrx, LocalDateTime.now(), kasirAktif, pelanggan, itemsSnapshot);

        if (transaksiDAO.insertTransaksi(transaksi)) {
            activeStrukTransaksi = transaksi;
            lastBayar = uangBayar;
            lastKembalian = uangBayar - totalHarga;

            generateStruk();
            masterTransaksiList.setAll(transaksiDAO.getAllTransaksi());
            handleClear(null);
            showAlert(Alert.AlertType.INFORMATION, "Transaksi Berhasil",
                    "Transaksi " + kodeTrx + " berhasil disimpan!\nKembalian: " + formatRupiah(lastKembalian));
        } else {
            showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal menyimpan transaksi ke database. Cek ketersediaan stok.");
        }
    }

    @FXML
    private void handleDeleteTransaksi(ActionEvent event) {
        Transaksi selected = transaksiTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih riwayat transaksi yang ingin dihapus!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus riwayat transaksi " + selected.getKodeTransaksi() + "?");
        confirm.setContentText("Data transaksi yang dihapus tidak dapat dikembalikan.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (transaksiDAO.deleteTransaksi(selected.getId())) {
                masterTransaksiList.setAll(transaksiDAO.getAllTransaksi());
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Riwayat transaksi berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus transaksi.");
            }
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        cartList.clear();
        if (bayarField != null) {
            bayarField.clear();
        }
        updateTotal();
        refreshFormData();
        transaksiTable.getSelectionModel().clearSelection();
    }

    @Override
    public void generateStruk() {
        if (activeStrukTransaksi == null) return;
        activeStrukTransaksi.generateStruk();

        if (strukWebView == null) return;

        String htmlTemplate = loadStrukTemplate();
        StringBuilder itemRows = new StringBuilder();
        for (ProdukRR item : activeStrukTransaksi.getListProduk()) {
            itemRows.append("<tr>")
                    .append("<td>").append(item.getNama()).append("<br><small>").append(item.getDetailInfo()).append("</small></td>")
                    .append("<td style='text-align:right;'>").append(formatRupiah(item.getHarga())).append("</td>")
                    .append("</tr>");
        }

        String namaKasir = activeStrukTransaksi.getKasir() != null ? activeStrukTransaksi.getKasir().getName() : "-";
        String namaPelanggan = activeStrukTransaksi.getPelanggan() != null ? activeStrukTransaksi.getPelanggan().getName() : "Walk-in Guest";

        String finalHtml = htmlTemplate
                .replace("{{KODE}}", activeStrukTransaksi.getKodeTransaksi())
                .replace("{{WAKTU}}", activeStrukTransaksi.getFormattedWaktu())
                .replace("{{KASIR}}", namaKasir)
                .replace("{{PELANGGAN}}", namaPelanggan)
                .replace("{{ITEMS}}", itemRows.toString())
                .replace("{{TOTAL}}", formatRupiah(activeStrukTransaksi.getTotalHarga()))
                .replace("{{BAYAR}}", formatRupiah(lastBayar))
                .replace("{{KEMBALIAN}}", formatRupiah(lastKembalian));

        strukWebView.getEngine().loadContent(finalHtml);
    }

    private String loadStrukTemplate() {
        try (InputStream is = getClass().getResourceAsStream("/main/resources/struk_rr.html")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    return reader.lines().collect(Collectors.joining("\n"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "<html><body style='font-family:monospace;padding:12px;'>"
                + "<h3 style='text-align:center;margin:0;'>RR COFFEE</h3>"
                + "<p style='text-align:center;font-size:11px;'>{{KODE}} | {{WAKTU}}</p><hr>"
                + "<p>Kasir: {{KASIR}}<br>Pelanggan: {{PELANGGAN}}</p><hr>"
                + "<table style='width:100%;font-size:12px;'>{{ITEMS}}</table><hr>"
                + "<p><b>Total: {{TOTAL}}</b><br>Bayar: {{BAYAR}}<br>Kembalian: {{KEMBALIAN}}</p>"
                + "</body></html>";
    }

    private int calculateCartTotal() {
        int total = 0;
        for (ProdukRR item : cartList) {
            total += item.getHarga();
        }
        return total;
    }

    private void updateTotal() {
        int total = calculateCartTotal();
        if (totalHargaLabel != null) {
            totalHargaLabel.setText(formatRupiah(total));
        }
        updateKembalian();
    }

    private void updateKembalian() {
        if (kembalianLabel == null) return;
        int total = calculateCartTotal();
        if (bayarField == null || bayarField.getText().trim().isEmpty()) {
            kembalianLabel.setText(formatRupiah(0));
            return;
        }
        try {
            int bayar = Integer.parseInt(bayarField.getText().trim());
            int kembalian = Math.max(0, bayar - total);
            kembalianLabel.setText(formatRupiah(kembalian));
        } catch (NumberFormatException e) {
            kembalianLabel.setText("Input tidak valid");
        }
    }

    private String formatRupiah(int amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}