package main.java.model;

public class Food extends ProdukRR {
    private boolean isWarmed;
    private int kalori;

    public Food(int id, String kode, String nama, String kategori, int harga, int stok,
                boolean isWarmed, int kalori) {
        super(id, kode, nama, kategori, harga, stok);
        this.isWarmed = isWarmed;
        this.kalori = kalori;
    }

    public Food(String kode, String nama, String kategori, int harga, int stok,
                boolean isWarmed, int kalori) {
        this(0, kode, nama, kategori, harga, stok, isWarmed, kalori);
    }

    public boolean isWarmed() { return isWarmed; }
    public boolean getIsWarmed() { return isWarmed; }
    public void setWarmed(boolean isWarmed) { this.isWarmed = isWarmed; }

    public int getKalori() { return kalori; }
    public void setKalori(int kalori) { this.kalori = kalori; }

    @Override
    public String getDetailInfo() {
        return (isWarmed ? "Warmed" : "Normal") + " | " + kalori + " kkal";
    }

    @Override
    public String toString() {
        return super.toString() + " [" + (isWarmed ? "Warmed" : "Normal") + ", " + kalori + " kkal]";
    }
}