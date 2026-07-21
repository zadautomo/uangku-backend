package com.uangku.app.Repository;

import com.uangku.app.model.Transaksi;
import com.uangku.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransaksiRepository extends JpaRepository<Transaksi, Long> {
    
    // Diubah menjadi WaktuTransaksiDesc sesuai variabel di Service kamu!
    List<Transaksi> findByUserOrderByWaktuTransaksiDesc(User user);
}