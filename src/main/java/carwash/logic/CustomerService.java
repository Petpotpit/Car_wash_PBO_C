package carwash.logic;

import carwash.data.CsvRepository;
import carwash.exception.AksesDitolakException;
import carwash.exception.CustomerNotFoundException;
import carwash.exception.InputTidakValidException;
import carwash.exception.PenyimpananGagalException;
import carwash.model.Customer;
import carwash.model.Role;
import carwash.model.Transaction;
import carwash.model.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class CustomerService {
    private final CsvRepository repo;
    private final HashMap<String, Customer> customers = new HashMap<>();

    public CustomerService(CsvRepository repo, List<Customer> awal) {
        this.repo = repo;
        for (Customer c : awal) {
            customers.put(c.getId(), c);
        }
    }

    public Customer daftar(String nama, String telepon, User kasir)
            throws AksesDitolakException, InputTidakValidException, PenyimpananGagalException {
        return daftar(nama, telepon, "-", kasir);
    }

    public Customer daftar(String nama, String telepon, String platNomor, User kasir)
            throws AksesDitolakException, InputTidakValidException, PenyimpananGagalException {

        if (kasir == null || kasir.getRole() != Role.KASIR) {
            throw new AksesDitolakException("Hanya Kasir yang boleh mendaftarkan pelanggan");
        }

        String n = Validator.validasiNama(nama);
        String t = Validator.validasiTelepon(telepon);
        String plat = (platNomor == null || platNomor.trim().isEmpty()) ? "-" : platNomor.trim().toUpperCase();
        if (plat.contains(",")) {
            throw new InputTidakValidException("Plat nomor tidak boleh mengandung koma");
        }

        Customer ada = cariByTelepon(t);
        if (ada != null) {
            throw new InputTidakValidException(
                    "Nomor sudah terdaftar atas nama " + ada.getNama());
        }

        Customer baru = new Customer(buatIdBaru(), n, t, plat);
        customers.put(baru.getId(), baru);
        try {
            repo.simpanCustomers(daftarUrut());
        } catch (IOException e) {
            customers.remove(baru.getId());
            throw new PenyimpananGagalException(
                    "Gagal menyimpan pelanggan, pendaftaran dibatalkan", e);
        }
        return baru;
    }

    public void hapus(String customerId, List<Transaction> riwayatTransaksi, User kasir)
            throws AksesDitolakException, InputTidakValidException, PenyimpananGagalException {

        if (kasir == null || kasir.getRole() != Role.KASIR) {
            throw new AksesDitolakException("Hanya Kasir yang boleh menghapus pelanggan");
        }
        Customer target = customers.get(customerId);
        if (target == null) {
            throw new InputTidakValidException("Pelanggan tidak ditemukan");
        }
        for (Transaction tx : riwayatTransaksi) {
            if (tx.getCustomerId().equals(customerId)) {
                throw new InputTidakValidException(
                        "Pelanggan tidak bisa dihapus karena sudah memiliki riwayat transaksi");
            }
        }

        customers.remove(customerId);
        try {
            repo.simpanCustomers(daftarUrut());
        } catch (IOException e) {
            customers.put(target.getId(), target);
            throw new PenyimpananGagalException("Gagal menyimpan perubahan data pelanggan", e);
        }
    }

    public Customer cariById(String id) {
        return customers.get(id);
    }

    public Customer cariByTelepon(String telepon) {
        for (Customer c : customers.values()) {
            if (c.getTelepon().equals(telepon)) return c;
        }
        return null;
    }

    public List<Customer> cari(String kata) {
        String k = (kata == null) ? "" : kata.trim().toLowerCase();
        List<Customer> hasil = new ArrayList<>();
        if (k.isEmpty()) return hasil;
        for (Customer c : customers.values()) {
            if (c.getId().toLowerCase().equals(k)
                    || c.getTelepon().contains(k)
                    || c.getNama().toLowerCase().contains(k)
                    || c.getPlatNomor().toLowerCase().contains(k)) {
                hasil.add(c);
            }
        }
        hasil.sort(Comparator.comparing(Customer::getId));
        return hasil;
    }

    public List<Customer> daftarUrut() {
        List<Customer> daftar = new ArrayList<>(customers.values());
        daftar.sort(Comparator.comparing(Customer::getId));
        return Collections.unmodifiableList(daftar);
    }

    private String buatIdBaru() {
        int max = 0;
        for (String id : customers.keySet()) {
            try {
                max = Math.max(max, Integer.parseInt(id.substring(1)));
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // abaikan id non-standar
            }
        }
        return String.format("C%03d", max + 1);
    }

    public List<Customer> cariWajib(String kata)
            throws InputTidakValidException, CustomerNotFoundException {
        if (kata == null || kata.trim().isEmpty()) {
            throw new InputTidakValidException("Isi ID, telepon, nama, atau plat pelanggan");
        }
        List<Customer> hasil = cari(kata);
        if (hasil.isEmpty()) {
            throw new CustomerNotFoundException("Pelanggan tidak ditemukan");
        }
        return hasil;
    }
}