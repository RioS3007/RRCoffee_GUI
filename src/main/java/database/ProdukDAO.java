package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.model.Beverage;
import main.java.model.Food;
import main.java.model.Merchandise;
import main.java.model.ProdukRR;

public class ProdukDAO {

    public ObservableList<ProdukRR> getAllProduk() {
        ObservableList<ProdukRR> list = FXCollections.observableArrayList();
        String sql = "SELECT p.id, p.kode, p.nama, p.kategori, p.harga, p.stok, " +
                     "b.size, b.ice_level, b.sugar_level, " +
                     "f.is_warmed, f.kalori, " +
                     "m.warna, m.bahan " +
                     "FROM produk p " +
                     "LEFT JOIN beverage b ON p.id = b.beverage_id " +
                     "LEFT JOIN food f ON p.id = f.food_id " +
                     "LEFT JOIN merchandise m ON p.id = m.merch_id " +
                     "ORDER BY p.id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProdukRR produk = mapResultSetToProduk(rs);
                if (produk != null) {
                    list.add(produk);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ProdukRR getProdukById(int id) {
        String sql = "SELECT p.id, p.kode, p.nama, p.kategori, p.harga, p.stok, " +
                     "b.size, b.ice_level, b.sugar_level, " +
                     "f.is_warmed, f.kalori, " +
                     "m.warna, m.bahan " +
                     "FROM produk p " +
                     "LEFT JOIN beverage b ON p.id = b.beverage_id " +
                     "LEFT JOIN food f ON p.id = f.food_id " +
                     "LEFT JOIN merchandise m ON p.id = m.merch_id " +
                     "WHERE p.id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduk(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insertProduk(ProdukRR produk) {
        String sqlProduk = "INSERT INTO produk (kode, nama, kategori, harga, stok) VALUES (?, ?, ?, ?, ?)";
        String sqlBeverage = "INSERT INTO beverage (beverage_id, size, ice_level, sugar_level) VALUES (?, ?, ?, ?)";
        String sqlFood = "INSERT INTO food (food_id, is_warmed, kalori) VALUES (?, ?, ?)";
        String sqlMerch = "INSERT INTO merchandise (merch_id, warna, bahan) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = PostgreSQLConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedId = -1;
            try (PreparedStatement psProduk = conn.prepareStatement(sqlProduk, Statement.RETURN_GENERATED_KEYS)) {
                psProduk.setString(1, produk.getKode());
                psProduk.setString(2, produk.getNama());
                psProduk.setString(3, produk.getKategori());
                psProduk.setInt(4, produk.getHarga());
                psProduk.setInt(5, produk.getStok());
                psProduk.executeUpdate();

                try (ResultSet keys = psProduk.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                        produk.setId(generatedId);
                    }
                }
            }

            if (generatedId == -1) {
                conn.rollback();
                return false;
            }

            if (produk instanceof Beverage) {
                Beverage bev = (Beverage) produk;
                try (PreparedStatement psBev = conn.prepareStatement(sqlBeverage)) {
                    psBev.setInt(1, generatedId);
                    psBev.setString(2, bev.getSize());
                    psBev.setString(3, bev.getIceLevel());
                    psBev.setString(4, bev.getSugarLevel());
                    psBev.executeUpdate();
                }
            } else if (produk instanceof Food) {
                Food food = (Food) produk;
                try (PreparedStatement psFood = conn.prepareStatement(sqlFood)) {
                    psFood.setInt(1, generatedId);
                    psFood.setBoolean(2, food.isWarmed());
                    psFood.setInt(3, food.getKalori());
                    psFood.executeUpdate();
                }
            } else if (produk instanceof Merchandise) {
                Merchandise merch = (Merchandise) produk;
                try (PreparedStatement psMerch = conn.prepareStatement(sqlMerch)) {
                    psMerch.setInt(1, generatedId);
                    psMerch.setString(2, merch.getWarna());
                    psMerch.setString(3, merch.getBahan());
                    psMerch.executeUpdate();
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

    public boolean updateProduk(ProdukRR produk) {
        String sqlProduk = "UPDATE produk SET kode = ?, nama = ?, kategori = ?, harga = ?, stok = ? WHERE id = ?";
        String sqlBeverage = "UPDATE beverage SET size = ?, ice_level = ?, sugar_level = ? WHERE beverage_id = ?";
        String sqlFood = "UPDATE food SET is_warmed = ?, kalori = ? WHERE food_id = ?";
        String sqlMerch = "UPDATE merchandise SET warna = ?, bahan = ? WHERE merch_id = ?";

        Connection conn = null;
        try {
            conn = PostgreSQLConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psProduk = conn.prepareStatement(sqlProduk)) {
                psProduk.setString(1, produk.getKode());
                psProduk.setString(2, produk.getNama());
                psProduk.setString(3, produk.getKategori());
                psProduk.setInt(4, produk.getHarga());
                psProduk.setInt(5, produk.getStok());
                psProduk.setInt(6, produk.getId());
                psProduk.executeUpdate();
            }

            if (produk instanceof Beverage) {
                Beverage bev = (Beverage) produk;
                try (PreparedStatement psBev = conn.prepareStatement(sqlBeverage)) {
                    psBev.setString(1, bev.getSize());
                    psBev.setString(2, bev.getIceLevel());
                    psBev.setString(3, bev.getSugarLevel());
                    psBev.setInt(4, bev.getId());
                    psBev.executeUpdate();
                }
            } else if (produk instanceof Food) {
                Food food = (Food) produk;
                try (PreparedStatement psFood = conn.prepareStatement(sqlFood)) {
                    psFood.setBoolean(1, food.isWarmed());
                    psFood.setInt(2, food.getKalori());
                    psFood.setInt(3, food.getId());
                    psFood.executeUpdate();
                }
            } else if (produk instanceof Merchandise) {
                Merchandise merch = (Merchandise) produk;
                try (PreparedStatement psMerch = conn.prepareStatement(sqlMerch)) {
                    psMerch.setString(1, merch.getWarna());
                    psMerch.setString(2, merch.getBahan());
                    psMerch.setInt(3, merch.getId());
                    psMerch.executeUpdate();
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

    public boolean kurangiStok(int produkId, int jumlah) {
        String sql = "UPDATE produk SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jumlah);
            ps.setInt(2, produkId);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduk(int id) {
        String sql = "DELETE FROM produk WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private ProdukRR mapResultSetToProduk(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String kategori = rs.getString("kategori");
        int harga = rs.getInt("harga");
        int stok = rs.getInt("stok");

        if ("Beverage".equalsIgnoreCase(kategori)) {
            return new Beverage(
                    id, kode, nama, kategori, harga, stok,
                    rs.getString("size"),
                    rs.getString("ice_level"),
                    rs.getString("sugar_level")
            );
        } else if ("Food".equalsIgnoreCase(kategori)) {
            return new Food(
                    id, kode, nama, kategori, harga, stok,
                    rs.getBoolean("is_warmed"),
                    rs.getInt("kalori")
            );
        } else if ("Merchandise".equalsIgnoreCase(kategori)) {
            return new Merchandise(
                    id, kode, nama, kategori, harga, stok,
                    rs.getString("warna"),
                    rs.getString("bahan")
            );
        }
        return null;
    }
}