/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package carwash.model;

/**
 *
 * @author argor
 */
public class RingkasanKasir {
    private final String kasirId;
    private final String namaKasir;
    private int jumlahTransaksi;
    private double totalPenjualan;
    private int jumlahReward;
    private int jumlahKoreksi;

    public RingkasanKasir(String kasirId, String namaKasir) {
        this.kasirId = kasirId;
        this.namaKasir = namaKasir;
    }

    public void tambahTransaksi(double total, int reward) {
        jumlahTransaksi++;
        totalPenjualan += total;
        jumlahReward += reward;
    }

    public void tambahKoreksi() { jumlahKoreksi++; }

    public String getKasirId() { return kasirId; }
    public String getNamaKasir() { return namaKasir; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public double getTotalPenjualan() { return totalPenjualan; }
    public int getJumlahReward() { return jumlahReward; }
    public int getJumlahKoreksi() { return jumlahKoreksi; }
}