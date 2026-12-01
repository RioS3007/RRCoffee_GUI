package main.java.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.controller.CetakStruk;

public class Transaksi implements CetakStruk {
    private int id;
    private String kodeTransaksi;
    private LocalDateTime tglWaktu;
    private Kasir kasir;
    private Pelanggan pelanggan;
    private ObservableList<ProdukRR> listProduk;
    private int totalHarga;

    public Transaksi(int id, String kodeTransaksi, LocalDateTime tglWaktu, Kasir kasir,
                     Pelanggan pelanggan, ObservableList<ProdukRR> listProduk, int totalHarga) {
        this.id = id;
        this.kodeTransaksi = kodeTransaksi;
        this.tglWaktu = tglWaktu;
        this.kasir = kasir;
        this.pelanggan = pelanggan;
        this.listProduk = (listProduk != null) ? listProduk : FXCollections.observableArrayList();
        this.totalHarga = totalHarga;
    }

    public Transaksi(String kodeTransaksi, LocalDateTime tglWaktu, Kasir kasir,
                     Pelanggan pelanggan, ObservableList<ProdukRR> listProduk, int totalHarga) {
        this(0, kodeTransaksi, tglWaktu, kasir, pelanggan, listProduk, totalHarga);
    }

    public Transaksi(String kodeTransaksi, LocalDateTime tglWaktu, Kasir kasir,
                     Pelanggan pelanggan, ObservableList<ProdukRR> listProduk) {
        this(0, kodeTransaksi, tglWaktu, kasir, pelanggan, listProduk, 0);
        this.totalHarga = hitungTotalHarga();
    }

    public int hitungTotalHarga() {
        int total = 0;
        if (listProduk != null) {
            for (ProdukRR item : listProduk) {
                total += item.getHarga();
            }
        }
        return total;
    }

    public String getFormattedWaktu() {
        if (tglWaktu == null) return "-";
        return tglWaktu.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    public String getRingkasanProduk() {
        if (listProduk == null || listProduk.isEmpty()) return "-";
        return listProduk.stream()
                .map(ProdukRR::getNama)
                .collect(Collectors.joining(", "));
    }

    @Override
    public void generateStruk() {
        System.out.println("=== STRUK RR COFFEE ===");
        System.out.println("No. Order : " + kodeTransaksi);
        System.out.println("Waktu     : " + getFormattedWaktu());
        System.out.println("Kasir     : " + (kasir != null ? kasir.getName() : "-"));
        System.out.println("Pelanggan : " + (pelanggan != null ? pelanggan.getName() : "Guest"));
        System.out.println("Item      : " + getRingkasanProduk());
        System.out.println("Total     : Rp " + totalHarga);
        System.out.println("=======================");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKodeTransaksi() { return kodeTransaksi; }
    public void setKodeTransaksi(String kodeTransaksi) { this.kodeTransaksi = kodeTransaksi; }

    public LocalDateTime getTglWaktu() { return tglWaktu; }
    public void setTglWaktu(LocalDateTime tglWaktu) { this.tglWaktu = tglWaktu; }

    public Kasir getKasir() { return kasir; }
    public void setKasir(Kasir kasir) { this.kasir = kasir; }

    public Pelanggan getPelanggan() { return pelanggan; }
    public void setPelanggan(Pelanggan pelanggan) { this.pelanggan = pelanggan; }

    public ObservableList<ProdukRR> getListProduk() { return listProduk; }
    public void setListProduk(ObservableList<ProdukRR> listProduk) {
        this.listProduk = listProduk;
    }

    public int getTotalHarga() { return totalHarga; }
    public void setTotalHarga(int totalHarga) { this.totalHarga = totalHarga; }

    @Override
    public String toString() {
        return kodeTransaksi + " - Rp " + totalHarga;
    }
}