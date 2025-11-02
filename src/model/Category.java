package model;

public class Category {
    private int id;
    private String name;
    private String description;

    public int getId(){ return id; }
    public void setId(int id){ this.id=id; }
    public String getName(){ return name; }
    public void setName(String n){ this.name=n; }
    public String getDescription(){ return description; }
    public void setDescription(String d){ this.description=d; }

    // --- TAMBAHAN DI SINI ---
    /**
     * Method ini akan dipanggil oleh JComboBox secara otomatis
     * untuk menampilkan teks di dalam box.
     */
    @Override
    public String toString() {
        // Mengembalikan 'name' agar JComboBox menampilkan nama kategori
        return this.name;
    }
    // --- AKHIR TAMBAHAN ---
}