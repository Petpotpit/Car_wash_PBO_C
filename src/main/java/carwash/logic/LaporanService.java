/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package carwash.logic;

import carwash.model.KoreksiLoyalitas;
import carwash.model.RingkasanKasir;
import carwash.model.Transaction;
import carwash.model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author argor
 */
public class LaporanService {

    private final CheckoutService checkout;
    private final LoyaltyTracker loyalty;
    private final AuthService auth;                       // BARU

    public LaporanService(CheckoutService checkout, LoyaltyTracker loyalty, AuthService auth) {
        this.checkout = checkout;
        this.loyalty = loyalty;
        this.auth = auth;
    }

    // ================= BARU: ringkasan untuk dashboard =================

    /**
     * Satu baris per kasir (kasir tanpa aktivitas tetap muncul dengan nilai 0).
     * awal/akhir null = tanpa batas. Rentang inklusif. Hanya membaca data.
     */
    public List<RingkasanKasir> ringkasanPerKasir(LocalDate awal, LocalDate akhir) {
        Map<String, RingkasanKasir> peta = new LinkedHashMap<>();
        for (User u : auth.getDaftarKasir()) {
            peta.put(u.getId(), new RingkasanKasir(u.getId(), u.getNama()));
        }

        for (Transaction t : checkout.getRiwayat()) {
            if (!dalamRentang(t.getTanggal(), awal, akhir)) continue;
            peta.computeIfAbsent(t.getKasirId(), id -> new RingkasanKasir(id, namaKasir(id)))
                .tambahTransaksi(t.getTotal(), t.getJumlahReward());
        }

        for (KoreksiLoyalitas k : loyalty.getLogKoreksi()) {
            if (!dalamRentang(k.getTanggal(), awal, akhir)) continue;
            peta.computeIfAbsent(k.getKasirId(), id -> new RingkasanKasir(id, namaKasir(id)))
                .tambahKoreksi();
        }
        return new ArrayList<>(peta.values());
    }

    // ================= yang sudah Anda punya (tidak berubah) =================

    public List<Transaction> riwayatPelanggan(String customerId) {
        List<Transaction> hasil = new ArrayList<>();
        for (Transaction t : checkout.getRiwayat()) {
            if (t.getCustomerId().equals(customerId)) hasil.add(t);
        }
        return hasil;
    }

    public List<KoreksiLoyalitas> koreksiPelanggan(String customerId) {
        List<KoreksiLoyalitas> hasil = new ArrayList<>();
        for (KoreksiLoyalitas k : loyalty.getLogKoreksi()) {
            if (k.getCustomerId().equals(customerId)) hasil.add(k);
        }
        return hasil;
    }

    /** kasirId null = semua kasir. awal/akhir null = tanpa batas. Rentang inklusif. */
    public List<Transaction> filterTransaksi(String kasirId, LocalDate awal, LocalDate akhir) {
        List<Transaction> hasil = new ArrayList<>();
        for (Transaction t : checkout.getRiwayat()) {
            if (cocokKasir(kasirId, t.getKasirId()) && dalamRentang(t.getTanggal(), awal, akhir)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public List<KoreksiLoyalitas> filterKoreksi(String kasirId, LocalDate awal, LocalDate akhir) {
        List<KoreksiLoyalitas> hasil = new ArrayList<>();
        for (KoreksiLoyalitas k : loyalty.getLogKoreksi()) {
            if (cocokKasir(kasirId, k.getKasirId()) && dalamRentang(k.getTanggal(), awal, akhir)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    // ---- bantu ----

    private String namaKasir(String id) {                 // BARU
        User u = auth.cariById(id);
        return (u != null) ? u.getNama() : id;            // akun sudah tidak ada di users.csv
    }

    private boolean cocokKasir(String filter, String id) {
        return filter == null || filter.equals(id);
    }

    private boolean dalamRentang(LocalDate t, LocalDate awal, LocalDate akhir) {
        return (awal == null || !t.isBefore(awal)) && (akhir == null || !t.isAfter(akhir));
    }
}