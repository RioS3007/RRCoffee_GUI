package main.java.model;

public class Beverage extends ProdukRR {
    private String size;
    private String iceLevel;
    private String sugarLevel;

    public Beverage(int id, String kode, String nama, String kategori, int harga, int stok,
                    String size, String iceLevel, String sugarLevel) {
        super(id, kode, nama, kategori, harga, stok);
        this.size = size;
        this.iceLevel = iceLevel;
        this.sugarLevel = sugarLevel;
    }

    public Beverage(String kode, String nama, String kategori, int harga, int stok,
                    String size, String iceLevel, String sugarLevel) {
        this(0, kode, nama, kategori, harga, stok, size, iceLevel, sugarLevel);
    }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getIceLevel() { return iceLevel; }
    public void setIceLevel(String iceLevel) { this.iceLevel = iceLevel; }

    public String getSugarLevel() { return sugarLevel; }
    public void setSugarLevel(String sugarLevel) { this.sugarLevel = sugarLevel; }

    @Override
    public String getDetailInfo() {
        return size + " | " + iceLevel + " | " + sugarLevel;
    }

    @Override
    public String toString() {
        return super.toString() + " [" + size + ", " + iceLevel + ", " + sugarLevel + "]";
    }
}