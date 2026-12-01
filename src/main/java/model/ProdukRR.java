package main.java.model;

public abstract class ProdukRR {
    private int id;
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;

    public ProdukRR(int id, String kode, String nama, String kategori, int harga, int stok) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
    }

    public ProdukRR(String kode, String nama, String kategori, int harga, int stok) {
        this(0, kode, nama, kategori, harga, stok);
    }

    public abstract String getDetailInfo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getHarga() { return harga; }
    public void setHarga(int harga) { this.harga = harga; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    @Override
    public String toString() {
        return kode + " - " + nama + " (Rp " + harga + ")";
    }
}