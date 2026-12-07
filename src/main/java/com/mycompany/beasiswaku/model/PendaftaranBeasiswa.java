package com.mycompany.beasiswaku.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Merepresentasikan data pendaftaran mahasiswa pada salah satu beasiswa kampus.
 */
public class PendaftaranBeasiswa {

    /** Status awal pendaftaran saat berkas baru dikirimkan. */
    public static final String STATUS_TERDAFTAR = "Menunggu Verifikasi";

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String idPendaftaran;
    private final Beasiswa beasiswa;
    private final String namaMahasiswa;
    private final String npm;
    private final String programStudi;
    private final int semester;
    private final double ipk;
    private final String kontakMahasiswa;
    private final String motivasi;
    private final LocalDateTime tanggalDaftar;
    private final String status;

    /**
     * Membuat objek {@code PendaftaranBeasiswa} baru.
     *
     * @param idPendaftaran   kode unik pendaftaran
     * @param beasiswa        beasiswa kampus yang dipilih
     * @param namaMahasiswa   nama lengkap pendaftar
     * @param npm             nomor pokok mahasiswa
     * @param programStudi    fakultas atau program studi pendaftar
     * @param semester        semester aktif pendaftar
     * @param ipk             indeks prestasi kumulatif terakhir
     * @param kontakMahasiswa nomor telepon atau email aktif pendaftar
     * @param motivasi        alasan atau motivasi mendaftar beasiswa
     * @param tanggalDaftar   waktu pendaftaran dicatat
     */
    public PendaftaranBeasiswa(
            String idPendaftaran,
            Beasiswa beasiswa,
            String namaMahasiswa,
            String npm,
            String programStudi,
            int semester,
            double ipk,
            String kontakMahasiswa,
            String motivasi,
            LocalDateTime tanggalDaftar) {

        this.idPendaftaran = idPendaftaran;
        this.beasiswa = beasiswa;
        this.namaMahasiswa = namaMahasiswa;
        this.npm = npm;
        this.programStudi = programStudi;
        this.semester = semester;
        this.ipk = ipk;
        this.kontakMahasiswa = kontakMahasiswa;
        this.motivasi = motivasi;
        this.tanggalDaftar = tanggalDaftar;
        this.status = STATUS_TERDAFTAR;
    }

    /**
     * Mengembalikan kode unik pendaftaran.
     *
     * @return ID pendaftaran
     */
    public String getIdPendaftaran() {
        return idPendaftaran;
    }

    /**
     * Mengembalikan objek beasiswa kampus yang didaftari.
     *
     * @return beasiswa pilihan
     */
    public Beasiswa getBeasiswa() {
        return beasiswa;
    }

    /**
     * Mengembalikan nama lengkap mahasiswa pendaftar.
     *
     * @return nama mahasiswa
     */
    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    /**
     * Mengembalikan NPM mahasiswa pendaftar.
     *
     * @return NPM mahasiswa
     */
    public String getNpm() {
        return npm;
    }

    /**
     * Mengembalikan program studi mahasiswa pendaftar.
     *
     * @return program studi
     */
    public String getProgramStudi() {
        return programStudi;
    }

    /**
     * Mengembalikan semester aktif mahasiswa pendaftar.
     *
     * @return semester
     */
    public int getSemester() {
        return semester;
    }

    /**
     * Mengembalikan IPK mahasiswa pendaftar.
     *
     * @return IPK
     */
    public double getIpk() {
        return ipk;
    }

    /**
     * Mengembalikan kontak mahasiswa pendaftar.
     *
     * @return kontak mahasiswa
     */
    public String getKontakMahasiswa() {
        return kontakMahasiswa;
    }

    /**
     * Mengembalikan motivasi mendaftar beasiswa.
     *
     * @return motivasi pendaftaran
     */
    public String getMotivasi() {
        return motivasi;
    }

    /**
     * Mengembalikan waktu pendaftaran dalam format {@code dd-MM-yyyy HH:mm}.
     *
     * @return string tanggal dan jam pendaftaran
     */
    public String getTanggalDaftarFormatted() {
        return tanggalDaftar.format(FORMAT_TANGGAL);
    }

    /**
     * Mengembalikan status verifikasi pendaftaran saat ini.
     *
     * @return status pendaftaran
     */
    public String getStatus() {
        return status;
    }
}
