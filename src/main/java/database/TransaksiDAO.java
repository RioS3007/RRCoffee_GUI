package main.java.database;

import java.sql.Array;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.model.Kasir;
import main.java.model.Pelanggan;
import main.java.model.ProdukRR;
import main.java.model.Transaksi;

public class TransaksiDAO {
    private final ProdukDAO produkDAO = new ProdukDAO();

    public ObservableList<Transaksi> getAllTransaksi() {
        ObservableList<Transaksi> list = FXCollections.observableArrayList();
        String sql = "SELECT t.id, t.kode_transaksi, t.tgl_waktu, t.list_produk, t.total_harga, " +
                     "t.kasir_id, pk.name AS kasir_name, pk.role AS kasir_role, pk.gender AS kasir_gender, " +
                     "pk.birthday AS kasir_birthday, pk.subscribed AS kasir_subscribed, " +
                     "k.username AS kasir_username, k.password AS kasir_password, " +
                     "t.pelanggan_id, pp.name AS pel_name, pp.role AS pel_role, pp.gender AS pel_gender, " +
                     "pp.birthday AS pel_birthday, pp.subscribed AS pel_subscribed, " +
                     "pl.nohp AS pel_nohp " +
                     "FROM transaksi t " +
                     "JOIN person pk ON t.kasir_id = pk.id " +
                     "JOIN kasir k ON pk.id = k.kasir_id " +
                     "LEFT JOIN person pp ON t.pelanggan_id = pp.id " +
                     "LEFT JOIN pelanggan pl ON pp.id = pl.pelanggan_id " +
                     "ORDER BY t.id DESC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String kodeTransaksi = rs.getString("kode_transaksi");
                Timestamp ts = rs.getTimestamp("tgl_waktu");
                LocalDateTime tglWaktu = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();
                int totalHarga = rs.getInt("total_harga");

                Date kasirSqlDate = rs.getDate("kasir_birthday");
                LocalDate kasirBirthday = (kasirSqlDate != null) ? kasirSqlDate.toLocalDate() : null;
                Kasir kasir = new Kasir(
                        rs.getInt("kasir_id"),
                        rs.getString("kasir_name"),
                        rs.getString("kasir_role"),
                        rs.getString("kasir_gender"),
                        kasirBirthday,
                        rs.getBoolean("kasir_subscribed"),
                        rs.getString("kasir_username"),
                        rs.getString("kasir_password")
                );

                Pelanggan pelanggan = null;
                int pelangganId = rs.getInt("pelanggan_id");
                if (!rs.wasNull() && pelangganId > 0) {
                    Date pelSqlDate = rs.getDate("pel_birthday");
                    LocalDate pelBirthday = (pelSqlDate != null) ? pelSqlDate.toLocalDate() : null;
                    pelanggan = new Pelanggan(
                            pelangganId,
                            rs.getString("pel_name"),
                            rs.getString("pel_role"),
                            rs.getString("pel_gender"),
                            pelBirthday,
                            rs.getBoolean("pel_subscribed"),
                            rs.getString("pel_nohp")
                    );
                }

                ObservableList<ProdukRR> listProduk = FXCollections.observableArrayList();
                Array sqlArray = rs.getArray("list_produk");
                if (sqlArray != null) {
                    Integer[] produkIds = (Integer[]) sqlArray.getArray();
                    for (Integer pid : produkIds) {
                        if (pid != null) {
                            ProdukRR produk = produkDAO.getProdukById(pid);
                            if (produk != null) {
                                listProduk.add(produk);
                            }
                        }
                    }
                }

                list.add(new Transaksi(id, kodeTransaksi, tglWaktu, kasir, pelanggan, listProduk, totalHarga));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertTransaksi(Transaksi transaksi) {
        String sqlInsert = "INSERT INTO transaksi (kode_transaksi, tgl_waktu, list_produk, total_harga, kasir_id, pelanggan_id) " +
                           "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE produk SET stok = stok - 1 WHERE id = ? AND stok >= 1";

        Connection conn = null;
        try {
            conn = PostgreSQLConnection.getConnection();
            conn.setAutoCommit(false);

            ObservableList<ProdukRR> items = transaksi.getListProduk();
            Integer[] produkIds = new Integer[items.size()];
            for (int i = 0; i < items.size(); i++) {
                produkIds[i] = items.get(i).getId();
            }

            Array sqlArray = conn.createArrayOf("integer", produkIds);

            int generatedId = -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, transaksi.getKodeTransaksi());
                ps.setTimestamp(2, Timestamp.valueOf(transaksi.getTglWaktu()));
                ps.setArray(3, sqlArray);
                ps.setInt(4, transaksi.getTotalHarga());
                ps.setInt(5, transaksi.getKasir().getId());

                if (transaksi.getPelanggan() != null) {
                    ps.setInt(6, transaksi.getPelanggan().getId());
                } else {
                    ps.setNull(6, Types.INTEGER);
                }

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        transaksi.setId(generatedId);
                    }
                }
            }

            if (generatedId == -1) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (ProdukRR item : items) {
                    psStok.setInt(1, item.getId());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        return false;
                    }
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

    public boolean deleteTransaksi(int id) {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String generateNextKodeTransaksi() {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM transaksi";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int nextId = rs.getInt("next_id");
                return String.format("TRX-%04d", nextId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "TRX-0001";
    }
}