package main.java.model;

public class Merchandise extends ProdukRR {
    private String warna;
    private String bahan;

    public Merchandise(int id, String kode, String nama, String kategori, int harga, int stok,
                       String warna, String bahan) {
        super(id, kode, nama, kategori, harga, stok);
        this.warna = warna;
        this.bahan = bahan;
    }

    public Merchandise(String kode, String nama, String kategori, int harga, int stok,
                       String warna, String bahan) {
        this(0, kode, nama, kategori, harga, stok, warna, bahan);
    }

    public String getWarna() { return warna; }
    public void setWarna(String warna) { this.warna = warna; }

    public String getBahan() { return bahan; }
    public void setBahan(String bahan) { this.bahan = bahan; }

    @Override
    public String getDetailInfo() {
        return warna + " | " + bahan;
    }

    @Override
    public String toString() {
        return super.toString() + " [" + warna + ", " + bahan + "]";
    }
}