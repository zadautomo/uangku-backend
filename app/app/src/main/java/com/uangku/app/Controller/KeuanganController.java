package com.uangku.app.Controller;

import com.uangku.app.model.Tabungan;
import com.uangku.app.model.Transaksi;
import com.uangku.app.Service.KeuanganService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/keuangan")
@CrossOrigin(origins = "*") // Supaya bisa diakses bebas dari frontend nanti
public class KeuanganController {

    private final KeuanganService keuanganService;

    // Dependency Injection via Constructor
    public KeuanganController(KeuanganService keuanganService) {
        this.keuanganService = keuanganService;
    }

    // URL: GET http://localhost:8080/api/keuangan/ringkasan/{userId}
    // Mengambil total uang masuk, keluar, saldo utama, dan saldo tabungan
    @GetMapping("/ringkasan/{userId}")
    public ResponseEntity<Map<String, BigDecimal>> getRingkasan(@PathVariable Long userId) {
        return ResponseEntity.ok(keuanganService.hitungRingkasanKeuangan(userId));
    }

    // URL: POST http://localhost:8080/api/keuangan/transaksi
    // Menyimpan transaksi manual baru (MASUK atau KELUAR)
    @PostMapping("/transaksi")
    public ResponseEntity<Transaksi> tambahTransaksi(@RequestBody Transaksi transaksi) {
        return ResponseEntity.ok(keuanganService.simpanTransaksi(transaksi));
    }

    // URL: POST http://localhost:8080/api/keuangan/tabungan
    // Menyimpan histori tabungan baru (MENABUNG atau MENGAMBIL)
    @PostMapping("/tabungan")
    public ResponseEntity<Tabungan> tambahTabungan(@RequestBody Tabungan tabungan) {
        return ResponseEntity.ok(keuanganService.simpanTabungan(tabungan));
    }
}