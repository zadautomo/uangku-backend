package com.uangku.app.Service; // Memperbaiki penulisan huruf kecil pada package agar standar

import com.uangku.app.model.Tabungan;
import com.uangku.app.model.Transaksi;
import com.uangku.app.model.User; // Ditambahkan agar tidak error
import com.uangku.app.Repository.TabunganRepository;
import com.uangku.app.Repository.TransaksiRepository;
import com.uangku.app.Repository.UserRepository; // Ditambahkan agar bisa mencari User

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeuanganService {

    private final TransaksiRepository transaksiRepository;
    private final TabunganRepository tabunganRepository;
    private final UserRepository userRepository; // Ditambahkan

    // Dependency Injection via Constructor (Disesuaikan)
    public KeuanganService(TransaksiRepository transaksiRepository, 
                           TabunganRepository tabunganRepository,
                           UserRepository userRepository) {
        this.transaksiRepository = transaksiRepository;
        this.tabunganRepository = tabunganRepository;
        this.userRepository = userRepository;
    }

    // 1. Simpan Transaksi Manual (MASUK / KELUAR)
    public Transaksi simpanTransaksi(Transaksi transaksi) {
        transaksi.setWaktuTransaksi(LocalDateTime.now()); // Menggunakan waktuTransaksi
        return transaksiRepository.save(transaksi);
    }

    // 2. Simpan Histori Tabungan Manual (MENABUNG / MENGAMBIL)
    public Tabungan simpanTabungan(Tabungan tabungan) {
        tabungan.setWaktuTransaksi(LocalDateTime.now()); 
        return tabunganRepository.save(tabungan);
    }

    // 3. RUMUS UTAMA: Hitung Ringkasan Saldo Secara Akumulatif Sepanjang Masa (Tanpa Reset)
    public Map<String, BigDecimal> hitungRingkasanKeuangan(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        
        List<Transaksi> daftarTransaksi = transaksiRepository.findByUserOrderByWaktuTransaksiDesc(user);
        List<Tabungan> daftarTabungan = tabunganRepository.findByUserIdOrderByWaktuTransaksiDesc(userId);

        BigDecimal totalMasuk = BigDecimal.ZERO;
        BigDecimal totalKeluar = BigDecimal.ZERO;
        BigDecimal totalMenabung = BigDecimal.ZERO;
        BigDecimal totalMengambil = BigDecimal.ZERO;

        // Hitung semua transaksi tanpa filter tanggal
        for (Transaksi t : daftarTransaksi) {
            if ("MASUK".equalsIgnoreCase(t.getJenis())) {
                totalMasuk = totalMasuk.add(t.getNominal());
            } else if ("KELUAR".equalsIgnoreCase(t.getJenis())) {
                totalKeluar = totalKeluar.add(t.getNominal());
            }
        }

        // Hitung semua data celengan tabungan
        for (Tabungan tab : daftarTabungan) {
            if ("MENABUNG".equalsIgnoreCase(tab.getJenisAksi())) {
                totalMenabung = totalMenabung.add(tab.getNominal());
            } else if ("MENGAMBIL".equalsIgnoreCase(tab.getJenisAksi())) {
                totalMengambil = totalMengambil.add(tab.getNominal());
            }
        }

        // Rumus Finansial Akumulatif Real
        BigDecimal saldoTabunganSekarang = totalMenabung.subtract(totalMengambil);
        BigDecimal saldoUtamaSekarang = totalMasuk.subtract(totalKeluar).subtract(totalMenabung);

        Map<String, BigDecimal> ringkasan = new HashMap<>();
        ringkasan.put("totalMasuk", totalMasuk);
        ringkasan.put("totalKeluar", totalKeluar);
        ringkasan.put("saldoTabungan", saldoTabunganSekarang);
        ringkasan.put("saldoUtama", saldoUtamaSekarang);

        return ringkasan;
    }
}