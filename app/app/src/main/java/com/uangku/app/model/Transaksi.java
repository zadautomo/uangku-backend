package com.uangku.app.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaksi")
public class Transaksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String jenis; // "MASUK" atau "KELUAR"

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal nominal;

    @Column(nullable = false, length = 50)
    private String kategori;

    @Column(length = 255)
    private String deskripsi;

    @Column(name = "waktu_transaksi", nullable = false)
    private LocalDateTime waktuTransaksi;

    // --- Constructor Kosong ---
    public Transaksi() {}

    // --- Getter dan Setter ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public LocalDateTime getWaktuTransaksi() { return waktuTransaksi; }
    public void setWaktuTransaksi(LocalDateTime waktuTransaksi) { this.waktuTransaksi = waktuTransaksi; }
}