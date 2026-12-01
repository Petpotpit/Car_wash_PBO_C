package carwash.model;

public class Customer {
    private final String id;
    private final String nama;
    private final String telepon;
    private final String platNomor;

    public Customer(String id, String nama, String telepon) {
        this(id, nama, telepon, "-");
    }

    public Customer(String id, String nama, String telepon, String platNomor) {
        this.id = id;
        this.nama = nama;
        this.telepon = telepon;
        this.platNomor = (platNomor == null || platNomor.trim().isEmpty()) ? "-" : platNomor.trim();
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getTelepon() { return telepon; }
    public String getPlatNomor() { return platNomor; }

    @Override
    public String toString() {
        return id + " | " + nama + " | " + telepon + " | " + platNomor;
    }
}