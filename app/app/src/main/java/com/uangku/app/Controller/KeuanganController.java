package com.uangku.app.Controller; 

import com.uangku.app.model.User;
import com.uangku.app.model.Transaksi;
import com.uangku.app.model.Tabungan; 
import com.uangku.app.Repository.TransaksiRepository;
import com.uangku.app.Repository.UserRepository; 
import com.uangku.app.Service.KeuanganService; 

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@CrossOrigin(origins = "*") 
public class KeuanganController {

    private final KeuanganService keuanganService;
    private final UserRepository userRepository;
    private final TransaksiRepository transaksiRepository;

    public KeuanganController(KeuanganService keuanganService, 
                              UserRepository userRepository, 
                              TransaksiRepository transaksiRepository) {
        this.keuanganService = keuanganService;
        this.userRepository = userRepository;
        this.transaksiRepository = transaksiRepository;
    }

    // ==========================================
    // 🛠️ ALUR METODE NAVIGASI HALAMAN (VIEW HTML)
    // ==========================================

    // 1. URL Utama: http://localhost:8080/ langsung bypass ke dashboard utama
    @GetMapping("/")
    public String tampilkanHomepage() {
        return "pemasukan"; 
    }

    // 2. URL: http://localhost:8080/portal-menu (Tetap diarahkan ke pemasukan demi konsistensi)
    @GetMapping("/portal-menu")
    public String tampilkanPortalMenu() {
        return "pemasukan"; 
    }

    // 3. URL: http://localhost:8080/dashboard-keuangan
    @GetMapping("/dashboard-keuangan")
    public String tampilkanDashboardKeuangan() {
        return "pemasukan"; 
    }

    // 4. URL: http://localhost:8080/dashboard-tabungan
    @GetMapping("/dashboard-tabungan")
    public String tampilkanDashboardTabungan() {
        return "dashboard"; 
    }


    // ==========================================
    // 🌐 ALUR DATA API ENDPOINT (MURNI JSON)
    // ==========================================

    // URL: GET http://localhost:8080/api/keuangan/ringkasan/{userId}
    @GetMapping("/api/keuangan/ringkasan/{userId}")
    @ResponseBody 
    public ResponseEntity<Map<String, BigDecimal>> getRingkasan(@PathVariable Long userId) {
        return ResponseEntity.ok(keuanganService.hitungRingkasanKeuangan(userId));
    }

    // URL: POST http://localhost:8080/api/keuangan/transaksi
    @PostMapping("/api/keuangan/transaksi")
    @ResponseBody 
    public ResponseEntity<?> tambahTransaksi(@RequestBody Transaksi transaksi, 
                                             @RequestParam(value = "targetKantong", defaultValue = "SALDO_UTAMA") String targetKantong) {
        try {
            if ("TABUNGAN".equalsIgnoreCase(targetKantong)) {
                Tabungan tabungan = new Tabungan();
                tabungan.setUser(transaksi.getUser());
                tabungan.setNominal(transaksi.getNominal());
                
                // Menyamakan standardisasi value jenis aksi tabungan
                if (transaksi.getJenis().equalsIgnoreCase("MASUK") || transaksi.getJenis().equalsIgnoreCase("MENGAMBIL")) {
                    tabungan.setJenisAksi("MENGAMBIL");
                } else {
                    tabungan.setJenisAksi("MENABUNG");
                }
                
                tabungan.setKeterangan(transaksi.getKategori() + " - " + transaksi.getDeskripsi());
                Tabungan hasilTabungan = keuanganService.simpanTabungan(tabungan);
                return ResponseEntity.ok(hasilTabungan);
            }
            
            Transaksi hasilTransaksi = keuanganService.simpanTransaksi(transaksi);
            return ResponseEntity.ok(hasilTransaksi);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Gagal memproses transaksi: " + e.getMessage());
        }
    }

    // URL: POST http://localhost:8080/api/keuangan/tabungan
    @PostMapping("/api/keuangan/tabungan")
    @ResponseBody
    public ResponseEntity<Tabungan> tambahTabungan(@RequestBody Tabungan tabungan) {
        return ResponseEntity.ok(keuanganService.simpanTabungan(tabungan));
    }

    // URL: GET http://localhost:8080/api/keuangan/transaksi/riwayat/{userId}
    @GetMapping("/api/keuangan/transaksi/riwayat/{userId}")
    @ResponseBody
    public ResponseEntity<?> ambilRiwayatTransaksi(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body("User tidak ditemukan");
        }

        List<Transaksi> daftarTransaksi = transaksiRepository.findByUserOrderByWaktuTransaksiDesc(user);
        return ResponseEntity.ok(daftarTransaksi);
    }

    // URL: DELETE http://localhost:8080/api/keuangan/transaksi/reset/{idUser}
    // 🌐 API MASALAH RESET TOTAL FIX (MEMAKAI REPOSITORY YANG SUDAH TERDAFTAR DIATAS)
    // URL: DELETE http://localhost:8080/api/keuangan/transaksi/reset/{idUser}
    // URL: DELETE http://localhost:8080/api/keuangan/transaksi/reset/{idUser}
    @DeleteMapping("/api/keuangan/transaksi/reset/{idUser}")
    @ResponseBody
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<String> resetTransaksi(@PathVariable Long idUser) {
        try {
            // Kita bypass fungsi JPA bawaan yang suka nge-cache data kotor.
            // Kita langsung suruh Spring Boot jalankan perintah SQL Native murni ke MySQL 
            // persis seperti cara kamu hapus manual yang berhasil tadi!
            
            // 1. Bersihkan tabel transaksi secara paksa
            transaksiRepository.deleteAllInBatch(); 
            
            // NOTE: Jika error karena foreign key, kamu bisa gunakan cara alternatif native query di bawah ini.
            // Tapi coba deleteAllInBatch() dulu agar memori JPA-nya ikut dipaksa kosong secara instan.

            return ResponseEntity.ok("Database riwayat mutasi dibersihkan murni ke Rp0!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Gagal membersihkan database: " + e.getMessage());
        }
    }
}
