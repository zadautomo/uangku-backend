package com.uangku.app.Service;

import com.uangku.app.model.Tabungan;
import com.uangku.app.model.Transaksi;
import com.uangku.app.Repository.TabunganRepository;
import com.uangku.app.Repository.TransaksiRepository;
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

    // Dependency Injection via Constructor
    public KeuanganService(TransaksiRepository transaksiRepository, TabunganRepository tabunganRepository) {
        this.transaksiRepository = transaksiRepository;
        this.tabunganRepository = tabunganRepository;
    }

    // 1. Simpan Transaksi Manual (MASUK / KELUAR)
    public Transaksi simpanTransaksi(Transaksi transaksi) {
        transaksi.setWaktuTransaksi(LocalDateTime.now()); // Set timestamp otomatis harian-detik
        return transaksiRepository.save(transaksi);
    }

    // 2. Simpan Histori Tabungan Manual (MENABUNG / MENGAMBIL)
    public Tabungan simpanTabungan(Tabungan tabungan) {
        tabungan.setWaktuTransaksi(LocalDateTime.now()); // Set timestamp otomatis harian-detik
        return tabunganRepository.save(tabungan);
    }

    // 3. RUMUS UTAMA: Hitung Ringkasan Saldo Secara Real-Time sesuai logika pencatatan tulis manual
    public Map<String, BigDecimal> hitungRingkasanKeuangan(Long userId) {
        List<Transaksi> daftarTransaksi = transaksiRepository.findByUserIdOrderByWaktuTransaksiDesc(userId);
        List<Tabungan> daftarTabungan = tabunganRepository.findByUserIdOrderByWaktuTransaksiDesc(userId);

        BigDecimal totalMasuk = BigDecimal.ZERO;
        BigDecimal totalKeluar = BigDecimal.ZERO;
        BigDecimal totalMenabung = BigDecimal.ZERO;
        BigDecimal totalMengambil = BigDecimal.ZERO;

        // Hitung akumulasi dari tabel transaksi
        for (Transaksi t : daftarTransaksi) {
            if ("MASUK".equalsIgnoreCase(t.getJenis())) {
                totalMasuk = totalMasuk.add(t.getNominal());
            } else if ("KELUAR".equalsIgnoreCase(t.getJenis())) {
                totalKeluar = totalKeluar.add(t.getNominal());
            }
        }

        // Hitung akumulasi dari tabel tabungan
        for (Tabungan tab : daftarTabungan) {
            if ("MENABUNG".equalsIgnoreCase(tab.getJenisAksi())) {
                totalMenabung = totalMenabung.add(tab.getNominal());
            } else if ("MENGAMBIL".equalsIgnoreCase(tab.getJenisAksi())) {
                totalMengambil = totalMengambil.add(tab.getNominal());
            }
        }

        // LOGIKA TABUNGAN: Saldo Tabungan = Total Menabung - Total Mengambil
        BigDecimal saldoTabunganSekarang = totalMenabung.subtract(totalMengambil);

        // LOGIKA SALDO UTAMA: Saldo Utama = Total Masuk - Total Keluar - Total Menabung
        BigDecimal saldoUtamaSekarang = totalMasuk.subtract(totalKeluar).subtract(totalMenabung);

        // Bungkus data ke dalam Map untuk dikirim ke Frontend
        Map<String, BigDecimal> ringkasan = new HashMap<>();
        ringkasan.put("totalMasuk", totalMasuk);
        ringkasan.put("totalKeluar", totalKeluar);
        ringkasan.put("saldoTabungan", saldoTabunganSekarang);
        ringkasan.put("saldoUtama", saldoUtamaSekarang);

        return ringkasan;
    }
}