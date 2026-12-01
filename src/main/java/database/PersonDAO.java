package main.java.database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.model.Kasir;
import main.java.model.Pelanggan;
import main.java.model.Person;
import org.mindrot.jbcrypt.BCrypt;

public class PersonDAO {

    public ObservableList<Person> getAllPersons() {
        ObservableList<Person> list = FXCollections.observableArrayList();
        String sql = "SELECT p.id, p.name, p.role, p.gender, p.birthday, p.subscribed, " +
                     "k.username, k.password, pl.nohp " +
                     "FROM person p " +
                     "LEFT JOIN kasir k ON p.id = k.kasir_id " +
                     "LEFT JOIN pelanggan pl ON p.id = pl.pelanggan_id " +
                     "ORDER BY p.id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String role = rs.getString("role");
                String gender = rs.getString("gender");
                Date sqlDate = rs.getDate("birthday");
                LocalDate birthday = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                boolean subscribed = rs.getBoolean("subscribed");

                if ("Kasir".equalsIgnoreCase(role)) {
                    String username = rs.getString("username");
                    String password = rs.getString("password");
                    list.add(new Kasir(id, name, role, gender, birthday, subscribed, username, password));
                } else if ("Pelanggan".equalsIgnoreCase(role)) {
                    String noHP = rs.getString("nohp");
                    list.add(new Pelanggan(id, name, role, gender, birthday, subscribed, noHP));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ObservableList<Pelanggan> getAllPelanggan() {
        ObservableList<Pelanggan> list = FXCollections.observableArrayList();
        String sql = "SELECT p.id, p.name, p.role, p.gender, p.birthday, p.subscribed, pl.nohp " +
                     "FROM person p " +
                     "JOIN pelanggan pl ON p.id = pl.pelanggan_id " +
                     "ORDER BY p.name ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date sqlDate = rs.getDate("birthday");
                LocalDate birthday = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                list.add(new Pelanggan(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("role"),
                        rs.getString("gender"),
                        birthday,
                        rs.getBoolean("subscribed"),
                        rs.getString("nohp")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Kasir authenticateKasir(String username, String plainPassword) {
        String sql = "SELECT p.id, p.name, p.role, p.gender, p.birthday, p.subscribed, " +
                     "k.username, k.password " +
                     "FROM person p " +
                     "JOIN kasir k ON p.id = k.kasir_id " +
                     "WHERE k.username = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    boolean isMatch;

                    if (storedPassword != null && isBcryptHash(storedPassword)) {
                        isMatch = BCrypt.checkpw(plainPassword, storedPassword);
                    } else {
                        isMatch = storedPassword != null && storedPassword.equals(plainPassword);
                    }

                    if (isMatch) {
                        Date sqlDate = rs.getDate("birthday");
                        LocalDate birthday = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                        return new Kasir(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("role"),
                                rs.getString("gender"),
                                birthday,
                                rs.getBoolean("subscribed"),
                                rs.getString("username"),
                                storedPassword
                        );
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insertPerson(Person person) {
        String sqlPerson = "INSERT INTO person (name, role, gender, birthday, subscribed) VALUES (?, ?, ?, ?, ?)";
        String sqlKasir = "INSERT INTO kasir (kasir_id, username, password) VALUES (?, ?, ?)";
        String sqlPelanggan = "INSERT INTO pelanggan (pelanggan_id, nohp) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = PostgreSQLConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedId = -1;
            try (PreparedStatement psPerson = conn.prepareStatement(sqlPerson, Statement.RETURN_GENERATED_KEYS)) {
                psPerson.setString(1, person.getName());
                psPerson.setString(2, person.getRole());
                psPerson.setString(3, person.getGender());
                if (person.getBirthday() != null) {
                    psPerson.setDate(4, Date.valueOf(person.getBirthday()));
                } else {
                    psPerson.setNull(4, Types.DATE);
                }
                psPerson.setBoolean(5, person.isSubscribed());
                psPerson.executeUpdate();

                try (ResultSet keys = psPerson.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        person.setId(generatedId);
                    }
                }
            }

            if (generatedId == -1) {
                conn.rollback();
                return false;
            }

            if (person instanceof Kasir) {
                Kasir kasir = (Kasir) person;
                String hashedPassword = isBcryptHash(kasir.getPassword())
                        ? kasir.getPassword()
                        : BCrypt.hashpw(kasir.getPassword(), BCrypt.gensalt());

                try (PreparedStatement psKasir = conn.prepareStatement(sqlKasir)) {
                    psKasir.setInt(1, generatedId);
                    psKasir.setString(2, kasir.getUsername());
                    psKasir.setString(3, hashedPassword);
                    psKasir.executeUpdate();
                }
            } else if (person instanceof Pelanggan) {
                Pelanggan pelanggan = (Pelanggan) person;
                try (PreparedStatement psPelanggan = conn.prepareStatement(sqlPelanggan)) {
                    psPelanggan.setInt(1, generatedId);
                    psPelanggan.setString(2, pelanggan.getNoHP());
                    psPelanggan.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean updatePerson(Person person) {
        String sqlPerson = "UPDATE person SET name = ?, role = ?, gender = ?, birthday = ?, subscribed = ? WHERE id = ?";
        String sqlKasir = "UPDATE kasir SET username = ?, password = ? WHERE kasir_id = ?";
        String sqlPelanggan = "UPDATE pelanggan SET nohp = ? WHERE pelanggan_id = ?";

        Connection conn = null;
        try {
            conn = PostgreSQLConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psPerson = conn.prepareStatement(sqlPerson)) {
                psPerson.setString(1, person.getName());
                psPerson.setString(2, person.getRole());
                psPerson.setString(3, person.getGender());
                if (person.getBirthday() != null) {
                    psPerson.setDate(4, Date.valueOf(person.getBirthday()));
                } else {
                    psPerson.setNull(4, Types.DATE);
                }
                psPerson.setBoolean(5, person.isSubscribed());
                psPerson.setInt(6, person.getId());
                psPerson.executeUpdate();
            }

            if (person instanceof Kasir) {
                Kasir kasir = (Kasir) person;
                String hashedPassword = isBcryptHash(kasir.getPassword())
                        ? kasir.getPassword()
                        : BCrypt.hashpw(kasir.getPassword(), BCrypt.gensalt());

                try (PreparedStatement psKasir = conn.prepareStatement(sqlKasir)) {
                    psKasir.setString(1, kasir.getUsername());
                    psKasir.setString(2, hashedPassword);
                    psKasir.setInt(3, kasir.getId());
                    psKasir.executeUpdate();
                }
            } else if (person instanceof Pelanggan) {
                Pelanggan pelanggan = (Pelanggan) person;
                try (PreparedStatement psPelanggan = conn.prepareStatement(sqlPelanggan)) {
                    psPelanggan.setString(1, pelanggan.getNoHP());
                    psPelanggan.setInt(2, pelanggan.getId());
                    psPelanggan.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean deletePerson(int id) {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isBcryptHash(String text) {
        return text != null && (text.startsWith("$2a$") || text.startsWith("$2b$") || text.startsWith("$2y$"));
    }
}