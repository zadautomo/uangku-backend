package com.uangku.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tabungan")
public class Tabungan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "jenis_aksi", nullable = false)
    private String jenisAksi; // "MENABUNG" atau "MENGAMBIL"

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal nominal;

    @Column(length = 255)
    private String keterangan;

    @Column(name = "waktu_transaksi", nullable = false)
    private LocalDateTime waktuTransaksi;

    // --- Constructor Kosong ---
    public Tabungan() {}

    // --- Getter dan Setter ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getJenisAksi() { return jenisAksi; }
    public void setJenisAksi(String jenisAksi) { this.jenisAksi = jenisAksi; }

    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public LocalDateTime getWaktuTransaksi() { return waktuTransaksi; }
    public void setWaktuTransaksi(LocalDateTime waktuTransaksi) { this.waktuTransaksi = waktuTransaksi; }
}