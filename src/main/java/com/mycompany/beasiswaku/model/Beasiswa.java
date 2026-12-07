package com.mycompany.beasiswaku.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;

/**
 * Merepresentasikan entitas beasiswa Ormawa/UKM di Universitas Lampung
 * beserta rincian persyaratan, manfaat, kuota, dan batas waktu pendaftaran.
 */
public class Beasiswa {

    private static final double MIN_IPK_VALID = 0.0;
    private static final double MAX_IPK_VALID = 4.0;
    private static final int MIN_SEMESTER_VALID = 1;
    private static final int MIN_KUOTA_VALID = 1;
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));

    private final String id;
    private final String nama;
    private final String penyelenggara;
    private final String deskripsi;
    private final String persyaratan;
    private final String manfaat;
    private final String periode;
    private final LocalDate batasPendaftaran;
    private final String kontak;
    private final double minIpk;
    private final int minSemester;
    private final int kuota;

    /**
     * Membuat objek {@code Beasiswa} baru dengan validasi nilai batas awal.
     *
     * @param id               kode unik beasiswa
     * @param nama             nama program beasiswa kampus
     * @param penyelenggara    Ormawa atau UKM penyelenggara di Universitas Lampung
     * @param deskripsi        deskripsi ringkas program beasiswa
     * @param persyaratan      rincian persyaratan administratif dan akademik
     * @param manfaat          manfaat yang diterima penerima beasiswa
     * @param periode          teks rentang waktu pendaftaran
     * @param batasPendaftaran tanggal batas akhir (deadline) pendaftaran
     * @param kontak           informasi kontak resmi penyelenggara
     * @param minIpk           batas minimal IPK pendaftar (0.0 - 4.0)
     * @param minSemester      batas minimal semester aktif mahasiswa (&gt;= 1)
     * @param kuota            jumlah kuota penerima yang tersedia (&gt;= 1)
     * @throws IllegalArgumentException jika ada teks wajib kosong, tanggal null, atau angka di luar rentang valid
     */
    public Beasiswa(
            String id,
            String nama,
            String penyelenggara,
            String deskripsi,
            String persyaratan,
            String manfaat,
            String periode,
            LocalDate batasPendaftaran,
            String kontak,
            double minIpk,
            int minSemester,
            int kuota) {

        this.id = validasiTeksWajib(id, "ID beasiswa");
        this.nama = validasiTeksWajib(nama, "Nama beasiswa");
        this.penyelenggara = validasiTeksWajib(penyelenggara, "Penyelenggara");
        this.deskripsi = validasiTeksWajib(deskripsi, "Deskripsi");
        this.persyaratan = validasiTeksWajib(persyaratan, "Persyaratan");
        this.manfaat = validasiTeksWajib(manfaat, "Manfaat");
        this.periode = validasiTeksWajib(periode, "Periode");
        if (batasPendaftaran == null) {
            throw new IllegalArgumentException("Batas pendaftaran tidak boleh null.");
        }
        this.batasPendaftaran = batasPendaftaran;
        this.kontak = validasiTeksWajib(kontak, "Kontak");

        if (minIpk < MIN_IPK_VALID || minIpk > MAX_IPK_VALID) {
            throw new IllegalArgumentException("Minimal IPK harus berada pada rentang 0.0 - 4.0.");
        }
        if (minSemester < MIN_SEMESTER_VALID) {
            throw new IllegalArgumentException("Minimal semester harus lebih besar atau sama dengan 1.");
        }
        if (kuota < MIN_KUOTA_VALID) {
            throw new IllegalArgumentException("Kuota beasiswa minimal 1.");
        }

        this.minIpk = minIpk;
        this.minSemester = minSemester;
        this.kuota = kuota;
    }

    private String validasiTeksWajib(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    /**
     * Menghitung sisa hari menuju batas pendaftaran dari tanggal referensi.
     *
     * @param tanggalReferensi tanggal acuan (misalnya hari ini)
     * @return jumlah sisa hari (bernilai negatif jika sudah melewati batas)
     * @throws IllegalArgumentException jika tanggalReferensi bernilai {@code null}
     */
    public long hitungSisaHari(LocalDate tanggalReferensi) {
        if (tanggalReferensi == null) {
            throw new IllegalArgumentException("Tanggal referensi tidak boleh null.");
        }
        return ChronoUnit.DAYS.between(tanggalReferensi, batasPendaftaran);
    }

    /**
     * Memeriksa apakah pendaftaran beasiswa masih dibuka pada tanggal referensi.
     *
     * @param tanggalReferensi tanggal acuan
     * @return {@code true} jika tanggal referensi belum melewati batas pendaftaran
     * @throws IllegalArgumentException jika tanggalReferensi bernilai {@code null}
     */
    public boolean isMasihDibuka(LocalDate tanggalReferensi) {
        if (tanggalReferensi == null) {
            throw new IllegalArgumentException("Tanggal referensi tidak boleh null.");
        }
        return !tanggalReferensi.isAfter(batasPendaftaran);
    }

    /**
     * Mengembalikan kode unik beasiswa.
     *
     * @return kode unik beasiswa
     */
    public String getId() {
        return id;
    }

    /**
     * Mengembalikan nama program beasiswa.
     *
     * @return nama beasiswa
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengembalikan nama Ormawa atau UKM penyelenggara di Universitas Lampung.
     *
     * @return nama penyelenggara
     */
    public String getPenyelenggara() {
        return penyelenggara;
    }

    /**
     * Mengembalikan deskripsi program beasiswa.
     *
     * @return deskripsi beasiswa
     */
    public String getDeskripsi() {
        return deskripsi;
    }

    /**
     * Mengembalikan rincian persyaratan pendaftaran.
     *
     * @return teks persyaratan
     */
    public String getPersyaratan() {
        return persyaratan;
    }

    /**
     * Mengembalikan rincian manfaat yang diperoleh penerima beasiswa.
     *
     * @return teks manfaat
     */
    public String getManfaat() {
        return manfaat;
    }

    /**
     * Mengembalikan periode pendaftaran.
     *
     * @return periode pendaftaran
     */
    public String getPeriode() {
        return periode;
    }

    /**
     * Mengembalikan tanggal batas akhir (deadline) pendaftaran.
     *
     * @return tanggal deadline pendaftaran
     */
    public LocalDate getBatasPendaftaran() {
        return batasPendaftaran;
    }

    /**
     * Mengembalikan tanggal batas pendaftaran dalam format terbaca.
     *
     * @return string tanggal deadline
     */
    public String getBatasPendaftaranFormatted() {
        return batasPendaftaran.format(FORMAT_TANGGAL);
    }

    /**
     * Mengembalikan informasi kontak resmi penyelenggara.
     *
     * @return kontak penyelenggara
     */
    public String getKontak() {
        return kontak;
    }

    /**
     * Mengembalikan syarat minimal IPK pendaftar.
     *
     * @return minimal IPK
     */
    public double getMinIpk() {
        return minIpk;
    }

    /**
     * Mengembalikan syarat minimal semester aktif pendaftar.
     *
     * @return minimal semester
     */
    public int getMinSemester() {
        return minSemester;
    }

    /**
     * Mengembalikan total kuota penerima beasiswa.
     *
     * @return kuota penerima
     */
    public int getKuota() {
        return kuota;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Beasiswa)) {
            return false;
        }
        Beasiswa other = (Beasiswa) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
