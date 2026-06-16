package com.uangku.app.Repository;

import com.uangku.app.model.Tabungan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TabunganRepository extends JpaRepository<Tabungan, Long> {
    // Mengambil semua histori tabungan milik user tertentu dan diurutkan dari yang terbaru
    List<Tabungan> findByUserIdOrderByWaktuTransaksiDesc(Long userId);
}