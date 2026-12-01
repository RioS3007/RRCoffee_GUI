package main.java.controller;

import java.time.LocalDate;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import main.java.database.PersonDAO;
import main.java.model.Kasir;
import main.java.model.Pelanggan;
import main.java.model.Person;

public class PersonTableController {

    @FXML
    private TextField nameField;

    @FXML
    private ComboBox<String> roleCombo;

    @FXML
    private RadioButton maleRadio;

    @FXML
    private RadioButton femaleRadio;

    @FXML
    private ToggleGroup genderGroup;

    @FXML
    private DatePicker birthdayPicker;

    @FXML
    private CheckBox subscribedCheck;

    @FXML
    private VBox kasirBox;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private VBox pelangganBox;

    @FXML
    private TextField noHpField;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Person> personTable;

    @FXML
    private TableColumn<Person, Integer> idCol;

    @FXML
    private TableColumn<Person, String> nameCol;

    @FXML
    private TableColumn<Person, String> roleCol;

    @FXML
    private TableColumn<Person, String> genderCol;

    @FXML
    private TableColumn<Person, LocalDate> birthdayCol;

    @FXML
    private TableColumn<Person, Boolean> subscribedCol;

    @FXML
    private TableColumn<Person, String> infoCol;

    private final PersonDAO personDAO = new PersonDAO();
    private final ObservableList<Person> masterList = FXCollections.observableArrayList();
    private Person selectedPerson;

    @FXML
    public void initialize() {
        roleCombo.setItems(FXCollections.observableArrayList("Kasir", "Pelanggan"));
        roleCombo.setValue("Pelanggan");
        toggleRoleFields("Pelanggan");

        roleCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                toggleRoleFields(newVal);
            }
        });

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(cell -> cell.getValue().nameProperty());
        roleCol.setCellValueFactory(cell -> cell.getValue().roleProperty());
        genderCol.setCellValueFactory(cell -> cell.getValue().genderProperty());
        birthdayCol.setCellValueFactory(cell -> cell.getValue().birthdayProperty());
        subscribedCol.setCellValueFactory(cell -> cell.getValue().subscribedProperty());
        infoCol.setCellValueFactory(cell -> {
            Person p = cell.getValue();
            if (p instanceof Kasir) {
                return new SimpleStringProperty(((Kasir) p).getUsername());
            } else if (p instanceof Pelanggan) {
                return new SimpleStringProperty(((Pelanggan) p).getNoHP());
            }
            return new SimpleStringProperty("-");
        });

        setupSearchAndLoad();

        personTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                populateForm(newSel);
            }
        });
    }

    private void setupSearchAndLoad() {
        masterList.setAll(personDAO.getAllPersons());
        FilteredList<Person> filteredData = new FilteredList<>(masterList, p -> true);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                String keyword = (newVal == null) ? "" : newVal.toLowerCase().trim();
                filteredData.setPredicate(person -> {
                    if (keyword.isEmpty()) return true;
                    if (person.getName().toLowerCase().contains(keyword)) return true;
                    if (person.getRole().toLowerCase().contains(keyword)) return true;
                    if (person instanceof Kasir && ((Kasir) person).getUsername().toLowerCase().contains(keyword)) {
                        return true;
                    }
                    if (person instanceof Pelanggan && ((Pelanggan) person).getNoHP().contains(keyword)) {
                        return true;
                    }
                    return false;
                });
            });
        }

        personTable.setItems(filteredData);
    }

    private void refreshTable() {
        masterList.setAll(personDAO.getAllPersons());
    }

    private void toggleRoleFields(String role) {
        boolean isKasir = "Kasir".equalsIgnoreCase(role);
        if (kasirBox != null) {
            kasirBox.setVisible(isKasir);
            kasirBox.setManaged(isKasir);
        }
        if (pelangganBox != null) {
            pelangganBox.setVisible(!isKasir);
            pelangganBox.setManaged(!isKasir);
        }
    }

    private void populateForm(Person person) {
        selectedPerson = person;
        nameField.setText(person.getName());
        roleCombo.setValue(person.getRole());
        roleCombo.setDisable(true);

        if ("Laki-laki".equalsIgnoreCase(person.getGender()) || "Male".equalsIgnoreCase(person.getGender())) {
            maleRadio.setSelected(true);
        } else {
            femaleRadio.setSelected(true);
        }

        birthdayPicker.setValue(person.getBirthday());
        subscribedCheck.setSelected(person.isSubscribed());

        if (person instanceof Kasir) {
            Kasir k = (Kasir) person;
            usernameField.setText(k.getUsername());
            passwordField.clear();
            passwordField.setPromptText("Isi hanya jika ingin ganti password");
            noHpField.clear();
        } else if (person instanceof Pelanggan) {
            Pelanggan pl = (Pelanggan) person;
            noHpField.setText(pl.getNoHP());
            usernameField.clear();
            passwordField.clear();
        }
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String role = roleCombo.getValue();
        String gender = maleRadio.isSelected() ? "Laki-laki" : (femaleRadio.isSelected() ? "Perempuan" : "");
        LocalDate birthday = birthdayPicker.getValue();
        boolean subscribed = subscribedCheck.isSelected();

        if (name.isEmpty() || role == null || gender.isEmpty() || birthday == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Nama, Role, Gender, dan Tanggal Lahir wajib diisi!");
            return;
        }

        Person newPerson;
        if ("Kasir".equalsIgnoreCase(role)) {
            String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
            String password = passwordField.getText() != null ? passwordField.getText() : "";
            Kasir kasir = new Kasir(name, role, gender, birthday, subscribed, username, password);
            if (!kasir.validate()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Kasir",
                        "Format email salah atau password kurang kuat (8-20 karakter, wajib huruf besar, kecil, angka, dan simbol).");
                return;
            }
            newPerson = kasir;
        } else {
            String noHp = noHpField.getText() != null ? noHpField.getText().trim() : "";
            Pelanggan pelanggan = new Pelanggan(name, role, gender, birthday, subscribed, noHp);
            if (!pelanggan.validate()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Pelanggan",
                        "No. HP wajib angka dan panjangnya 10-13 digit!");
                return;
            }
            newPerson = pelanggan;
        }

        if (personDAO.insertPerson(newPerson)) {
            refreshTable();
            handleClear(null);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data " + role + " berhasil ditambahkan!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan data ke database.");
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        if (selectedPerson == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        String name = nameField.getText() != null ? nameField.getText().trim() : "";
        String gender = maleRadio.isSelected() ? "Laki-laki" : (femaleRadio.isSelected() ? "Perempuan" : "");
        LocalDate birthday = birthdayPicker.getValue();
        boolean subscribed = subscribedCheck.isSelected();

        if (name.isEmpty() || gender.isEmpty() || birthday == null) {
            showAlert(Alert.AlertType.WARNING, "Validasi", "Nama, Gender, dan Tanggal Lahir tidak boleh kosong!");
            return;
        }

        selectedPerson.setName(name);
        selectedPerson.setGender(gender);
        selectedPerson.setBirthday(birthday);
        selectedPerson.setSubscribed(subscribed);

        if (selectedPerson instanceof Kasir) {
            Kasir kasir = (Kasir) selectedPerson;
            String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
            String newPassword = passwordField.getText() != null ? passwordField.getText() : "";
            kasir.setUsername(username);

            if (!newPassword.isEmpty()) {
                kasir.setPassword(newPassword);
                if (!kasir.validate()) {
                    showAlert(Alert.AlertType.WARNING, "Validasi Kasir",
                            "Format email salah atau password baru tidak memenuhi syarat (8-20 karakter, huruf besar, kecil, angka, simbol).");
                    return;
                }
            } else {
                Kasir tempCheck = new Kasir(name, "Kasir", gender, birthday, subscribed, username, "Valid@123");
                if (!tempCheck.validate()) {
                    showAlert(Alert.AlertType.WARNING, "Validasi Kasir", "Format email kasir tidak valid!");
                    return;
                }
            }
        } else if (selectedPerson instanceof Pelanggan) {
            Pelanggan pelanggan = (Pelanggan) selectedPerson;
            String noHp = noHpField.getText() != null ? noHpField.getText().trim() : "";
            pelanggan.setNoHP(noHp);
            if (!pelanggan.validate()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Pelanggan",
                        "No. HP wajib angka dan panjangnya 10-13 digit!");
                return;
            }
        }

        if (personDAO.updatePerson(selectedPerson)) {
            refreshTable();
            handleClear(null);
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil diperbarui!");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memperbarui data.");
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        if (selectedPerson == null) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data yang ingin dihapus!");
            return;
        }

        if (LoginController.getCurrentKasir() != null
                && selectedPerson.getId() == LoginController.getCurrentKasir().getId()) {
            showAlert(Alert.AlertType.WARNING, "Ditolak", "Tidak dapat menghapus akun kasir yang sedang login!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus data " + selectedPerson.getName() + "?");
        confirm.setContentText("Data yang dihapus tidak bisa dikembalikan.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (personDAO.deletePerson(selectedPerson.getId())) {
                refreshTable();
                handleClear(null);
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil dihapus!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal menghapus data (mungkin masih terkait dengan transaksi).");
            }
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        selectedPerson = null;
        nameField.clear();
        roleCombo.setDisable(false);
        roleCombo.setValue("Pelanggan");
        maleRadio.setSelected(true);
        birthdayPicker.setValue(null);
        subscribedCheck.setSelected(false);
        usernameField.clear();
        passwordField.clear();
        passwordField.setPromptText("Password (8-20 karakter)");
        noHpField.clear();
        personTable.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}