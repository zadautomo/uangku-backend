package com.uangku.app.Repository;

import com.uangku.app.model.Transaksi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransaksiRepository extends JpaRepository<Transaksi, Long> {
    // Mengambil semua transaksi milik user tertentu dan diurutkan dari yang terbaru
    List<Transaksi> findByUserIdOrderByWaktuTransaksiDesc(Long userId);
}