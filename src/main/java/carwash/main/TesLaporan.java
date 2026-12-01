/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package carwash.main;

import carwash.data.CsvRepository;
import carwash.logic.*;
import carwash.model.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 *
 * @author argor
 */
public class TesLaporan {

    /** Repo yang tidak menulis file apa pun. */
    static class RepoPalsu extends CsvRepository {
        @Override public void simpanKatalog(Collection<Item> d) throws IOException { }
        @Override public void simpanLoyalty(Map<String, Integer> d) throws IOException { }
        @Override public void simpanTransaksi(List<Transaction> d) throws IOException { }
        @Override public void simpanKoreksi(List<KoreksiLoyalitas> d) throws IOException { }
    }

    static final LocalDate RABU  = LocalDate.of(2026, 11, 18);   // aktif
    static final LocalDate KAMIS = LocalDate.of(2026, 11, 19);   // aktif

    public static void main(String[] args) throws Exception {
        Service reguler = new Service("S01", "Cuci Reguler", 50000, true);
        Service poles   = new Service("S03", "Poles", 100000, false);
        Product pewangi = new Product("P01", "Pewangi", 15000, 10);
        Customer budi = new Customer("C001", "Budi Santoso", "081234567890");
        Customer siti = new Customer("C002", "Siti Aminah", "085711112222");
        User manager = new User("U001", "manager", "x", Role.MANAGER, "Pak Hendra");
        User kasir1  = new User("U002", "kasir", "x", Role.KASIR, "Budi Kasir");
        User kasir2  = new User("U003", "kasir2", "x", Role.KASIR, "Sari Kasir");

        CsvRepository palsu = new RepoPalsu();
        AuthService auth = new AuthService(List.of(manager, kasir1, kasir2));
        CatalogService catalog = new CatalogService(palsu, List.of(reguler, poles, pewangi));
        LoyaltyTracker loyalty = new LoyaltyTracker(palsu, new HolidayCalendar(List.of()),
                Map.of("C001", 8, "C002", 0), List.of());
        CheckoutService co = new CheckoutService(catalog, loyalty, palsu, List.of());
        LaporanService lap = new LaporanService(co, loyalty, auth);

        // kasir1: 2 transaksi. Pertama kasus C (1 reward), kedua cuci biasa
        Cart c = new Cart();
        c.tambah(reguler, 4); c.tambah(pewangi, 2);
        co.checkout(kasir1, budi, c, 200000, 180000, RABU);
        c.tambah(reguler, 1);
        co.checkout(kasir1, budi, c, 50000, 50000, KAMIS);

        // kasir2: 1 transaksi (poles) dan 1 koreksi (tanggal koreksi = hari ini)
        c.tambah(poles, 1);
        co.checkout(kasir2, siti, c, 100000, 100000, KAMIS);
        loyalty.koreksi(kasir2, "C002", 5, "uji laporan");

        System.out.println("--- Semua tanggal ---");
        cetak(lap.ringkasanPerKasir(null, null));

        cek("L1 semua tanggal: kasir1 2 trx/230000/reward 1/koreksi 0, kasir2 1 trx/100000/reward 0/koreksi 1",
                cocok(lap.ringkasanPerKasir(null, null), "U002", 2, 230000, 1, 0)
                && cocok(lap.ringkasanPerKasir(null, null), "U003", 1, 100000, 0, 1));

        cek("L2 hanya Rabu: kasir1 1 trx/180000/reward 1, kasir2 0 trx",
                cocok(lap.ringkasanPerKasir(RABU, RABU), "U002", 1, 180000, 1, null)
                && cocok(lap.ringkasanPerKasir(RABU, RABU), "U003", 0, 0, 0, null));

        cek("L3 hanya Kamis: kasir1 1 trx/50000, kasir2 1 trx/100000",
                cocok(lap.ringkasanPerKasir(KAMIS, KAMIS), "U002", 1, 50000, 0, null)
                && cocok(lap.ringkasanPerKasir(KAMIS, KAMIS), "U003", 1, 100000, 0, null));

        List<RingkasanKasir> kosong = lap.ringkasanPerKasir(
                LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 2));
        cek("L4 rentang tanpa data: tetap 2 baris, semua nol",
                kosong.size() == 2 && cocok(kosong, "U002", 0, 0, 0, 0) && cocok(kosong, "U003", 0, 0, 0, 0));

        LocalDate hariIni = LocalDate.now();
        List<RingkasanKasir> kor = lap.ringkasanPerKasir(hariIni, hariIni);
        cek("L5 rentang hari ini: koreksi kasir2 = 1, kasir1 = 0",
                find(kor, "U003").getJumlahKoreksi() == 1 && find(kor, "U002").getJumlahKoreksi() == 0);

        cek("L6 laporan tidak mengubah data (riwayat 3, hitungan C001 = 2)",
                co.getRiwayat().size() == 3 && loyalty.getHitungan("C001") == 2);
    }

    static RingkasanKasir find(List<RingkasanKasir> daftar, String id) {
        for (RingkasanKasir r : daftar) if (r.getKasirId().equals(id)) return r;
        throw new IllegalStateException("Kasir tidak ada di ringkasan: " + id);
    }

    /** koreksi null = tidak diperiksa. */
    static boolean cocok(List<RingkasanKasir> daftar, String id, int trx, double total,
                         int reward, Integer koreksi) {
        RingkasanKasir r = find(daftar, id);
        return r.getJumlahTransaksi() == trx && r.getTotalPenjualan() == total
                && r.getJumlahReward() == reward
                && (koreksi == null || r.getJumlahKoreksi() == koreksi);
    }

    static void cetak(List<RingkasanKasir> daftar) {
        for (RingkasanKasir r : daftar) {
            System.out.println(r.getNamaKasir() + " (" + r.getKasirId() + ") | transaksi "
                    + r.getJumlahTransaksi() + " | penjualan " + (long) r.getTotalPenjualan()
                    + " | reward " + r.getJumlahReward() + " | koreksi " + r.getJumlahKoreksi());
        }
    }

    static void cek(String label, boolean ok) {
        System.out.println((ok ? "OK   " : "GAGAL ") + label);
    }
}
