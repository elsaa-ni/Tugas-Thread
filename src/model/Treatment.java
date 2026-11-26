package model;

/** Model: satu baris di tabel treatments. */
public class Treatment {
    private int id;
    private String namaPerawatan;
    private String kategori;
    private int durasiMenit;
    private int harga;

    public Treatment(int id, String namaPerawatan, String kategori, int durasiMenit, int harga) {
        this.id = id;
        this.namaPerawatan = namaPerawatan;
        this.kategori = kategori;
        this.durasiMenit = durasiMenit;
        this.harga = harga;
    }

    /** Untuk data baru yang belum punya id (id dibuat otomatis oleh database). */
    public Treatment(String namaPerawatan, String kategori, int durasiMenit, int harga) {
        this(0, namaPerawatan, kategori, durasiMenit, harga);
    }

    public int getId()               { return id; }
    public String getNamaPerawatan() { return namaPerawatan; }
    public String getKategori()      { return kategori; }
    public int getDurasiMenit()      { return durasiMenit; }
    public int getHarga()            { return harga; }
}
