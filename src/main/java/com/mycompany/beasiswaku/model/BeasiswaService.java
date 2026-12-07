package com.mycompany.beasiswaku.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Mengelola logika bisnis data beasiswa Ormawa/UKM Universitas Lampung,
 * autentikasi akun mahasiswa (login/daftar), pencarian, dan pendaftaran beasiswa.
 */
public class BeasiswaService {

    /** Batas bawah skala IPK perguruan tinggi. */
    public static final double MIN_IPK_SKALA = 0.0;

    /** Batas atas skala IPK perguruan tinggi. */
    public static final double MAX_IPK_SKALA = 4.0;

    /** Batas bawah semester aktif mahasiswa. */
    public static final int MIN_SEMESTER_SKALA = 1;

    /** Batas atas semester aktif mahasiswa. */
    public static final int MAX_SEMESTER_SKALA = 14;

    private static final int PANJANG_NPM = 10;
    private static final int MIN_PANJANG_PASSWORD = 6;

    private final List<Beasiswa> daftarBeasiswa;
    private final List<PendaftaranBeasiswa> daftarPendaftaran;
    private final List<AkunMahasiswa> daftarAkun;
    private AkunMahasiswa mahasiswaAktif;

    /**
     * Menginisialisasi layanan dengan data awal beasiswa Ormawa/UKM Universitas Lampung.
     */
    public BeasiswaService() {
        this(DataBeasiswaKampus.getDaftarAwal());
    }

    /**
     * Menginisialisasi layanan dengan daftar beasiswa tertentu (berguna untuk pengujian).
     *
     * @param daftarBeasiswaAwal daftar beasiswa awal
     * @throws IllegalArgumentException jika daftar beasiswa bernilai {@code null}
     */
    public BeasiswaService(List<Beasiswa> daftarBeasiswaAwal) {
        if (daftarBeasiswaAwal == null) {
            throw new IllegalArgumentException("Daftar beasiswa tidak boleh null.");
        }
        this.daftarBeasiswa = new ArrayList<>(daftarBeasiswaAwal);
        this.daftarPendaftaran = new ArrayList<>();
        this.daftarAkun = new ArrayList<>();
    }

    /**
     * Mendaftarkan akun mahasiswa baru untuk dapat melakukan login.
     *
     * @param namaLengkap  nama lengkap mahasiswa
     * @param npm          nomor pokok mahasiswa (8-15 digit angka)
     * @param programStudi program studi mahasiswa
     * @param password     kata sandi minimal 6 karakter
     * @return objek {@link AkunMahasiswa} yang berhasil dibuat
     * @throws IllegalArgumentException jika input tidak valid
     * @throws IllegalStateException    jika NPM sudah terdaftar sebagai akun
     */
    public AkunMahasiswa daftarAkun(
            String namaLengkap,
            String npm,
            String programStudi,
            String password) {

        String namaValid = validasiTeksWajib(namaLengkap, "Nama lengkap");
        String npmValid = validasiNpm(npm);
        String prodiValid = validasiTeksWajib(programStudi, "Program studi");
        String passwordValid = validasiTeksWajib(password, "Password");

        if (passwordValid.length() < MIN_PANJANG_PASSWORD) {
            throw new IllegalArgumentException(
                    "Password minimal terdiri dari " + MIN_PANJANG_PASSWORD + " karakter."
            );
        }
        if (cariAkunByNpm(npmValid) != null) {
            throw new IllegalStateException("NPM " + npmValid + " sudah terdaftar. Silakan login.");
        }

        AkunMahasiswa akunBaru = new AkunMahasiswa(namaValid, npmValid, prodiValid, passwordValid);
        daftarAkun.add(akunBaru);
        return akunBaru;
    }

    /**
     * Melakukan autentikasi mahasiswa berdasarkan NPM dan password.
     *
     * @param npm      NPM mahasiswa
     * @param password kata sandi akun
     * @return akun mahasiswa yang berhasil login
     * @throws IllegalArgumentException jika NPM/password kosong atau tidak cocok
     */
    public AkunMahasiswa login(String npm, String password) {
        String npmValid = validasiNpm(npm);
        String passwordValid = validasiTeksWajib(password, "Password");

        AkunMahasiswa akun = cariAkunByNpm(npmValid);
        if (akun == null || !akun.cocokPassword(passwordValid)) {
            throw new IllegalArgumentException("NPM atau password salah.");
        }
        this.mahasiswaAktif = akun;
        return akun;
    }

    /**
     * Mengeluarkan sesi mahasiswa yang sedang login.
     */
    public void logout() {
        this.mahasiswaAktif = null;
    }

    /**
     * Mengembalikan akun mahasiswa yang sedang login saat ini.
     *
     * @return akun aktif, atau {@code null} jika belum login
     */
    public AkunMahasiswa getMahasiswaAktif() {
        return mahasiswaAktif;
    }

    private AkunMahasiswa cariAkunByNpm(String npm) {
        for (AkunMahasiswa akun : daftarAkun) {
            if (akun.getNpm().equalsIgnoreCase(npm)) {
                return akun;
            }
        }
        return null;
    }

    /**
     * Mengembalikan seluruh daftar beasiswa Ormawa/UKM Universitas Lampung yang tersedia.
     *
     * @return daftar beasiswa yang tidak dapat dimodifikasi langsung
     */
    public List<Beasiswa> getDaftarBeasiswa() {
        return Collections.unmodifiableList(daftarBeasiswa);
    }

    /**
     * Mencari beasiswa berdasarkan kata kunci pada nama beasiswa atau nama Ormawa/UKM penyelenggara.
     *
     * @param kataKunci kata kunci pencarian (boleh kosong/null untuk menampilkan semua)
     * @return daftar beasiswa yang cocok
     */
    public List<Beasiswa> cariBeasiswa(String kataKunci) {
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        if (kata.isEmpty()) {
            return getDaftarBeasiswa();
        }

        List<Beasiswa> hasil = new ArrayList<>();
        for (Beasiswa beasiswa : daftarBeasiswa) {
            boolean cocokNama = beasiswa.getNama().toLowerCase().contains(kata);
            boolean cocokPenyelenggara = beasiswa.getPenyelenggara().toLowerCase().contains(kata);
            if (cocokNama || cocokPenyelenggara) {
                hasil.add(beasiswa);
            }
        }
        return hasil;
    }

    /**
     * Menghitung sisa kuota yang masih tersedia pada suatu beasiswa.
     *
     * @param beasiswa beasiswa yang diperiksa
     * @return jumlah sisa kuota (&gt;= 0)
     * @throws IllegalArgumentException jika beasiswa bernilai {@code null}
     */
    public int hitungSisaKuota(Beasiswa beasiswa) {
        if (beasiswa == null) {
            throw new IllegalArgumentException("Beasiswa tidak boleh null.");
        }
        int jumlahTerdaftar = 0;
        for (PendaftaranBeasiswa pendaftaran : daftarPendaftaran) {
            if (pendaftaran.getBeasiswa().equals(beasiswa)) {
                jumlahTerdaftar++;
            }
        }
        return Math.max(0, beasiswa.getKuota() - jumlahTerdaftar);
    }

    /**
     * Memeriksa apakah mahasiswa dengan NPM tertentu sudah mendaftar pada beasiswa yang sama.
     *
     * @param beasiswa beasiswa tujuan
     * @param npm      NPM mahasiswa
     * @return {@code true} jika sudah terdaftar pada beasiswa tersebut
     */
    public boolean isSudahTerdaftar(Beasiswa beasiswa, String npm) {
        if (beasiswa == null || npm == null) {
            return false;
        }
        String npmBersih = npm.trim();
        for (PendaftaranBeasiswa pendaftaran : daftarPendaftaran) {
            if (pendaftaran.getBeasiswa().equals(beasiswa)
                    && pendaftaran.getNpm().equalsIgnoreCase(npmBersih)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mencari pendaftaran aktif milik mahasiswa yang masa pendaftaran beasiswanya
     * belum berakhir pada tanggal referensi.
     *
     * @param npm              NPM mahasiswa
     * @param tanggalReferensi tanggal acuan
     * @return pendaftaran aktif jika ada, atau {@code null} jika tidak ada
     */
    public PendaftaranBeasiswa cariPendaftaranAktif(String npm, LocalDate tanggalReferensi) {
        if (npm == null || tanggalReferensi == null) {
            return null;
        }
        String npmBersih = npm.trim();
        for (PendaftaranBeasiswa pendaftaran : daftarPendaftaran) {
            if (pendaftaran.getNpm().equalsIgnoreCase(npmBersih)
                    && pendaftaran.getBeasiswa().isMasihDibuka(tanggalReferensi)) {
                return pendaftaran;
            }
        }
        return null;
    }

    /**
     * Memvalidasi seluruh syarat pendaftaran dan menyimpan pendaftaran beasiswa baru
     * menggunakan tanggal hari ini.
     *
     * @param beasiswa        beasiswa yang dipilih pendaftar
     * @param namaMahasiswa   nama lengkap mahasiswa
     * @param npm             nomor pokok mahasiswa (10 digit angka)
     * @param programStudi    fakultas atau program studi mahasiswa
     * @param semester        semester aktif mahasiswa (1-14)
     * @param ipk             IPK terakhir mahasiswa (0.0-4.0)
     * @param kontakMahasiswa nomor HP atau email kampus
     * @param motivasi        alasan mengikuti program beasiswa
     * @return objek {@link PendaftaranBeasiswa} yang berhasil tersimpan
     * @throws IllegalArgumentException jika input kosong, format salah, atau syarat IPK/semester tidak terpenuhi
     * @throws IllegalStateException    jika melewati deadline, kuota penuh, atau masih memiliki pendaftaran aktif
     */
    public PendaftaranBeasiswa daftarBeasiswa(
            Beasiswa beasiswa,
            String namaMahasiswa,
            String npm,
            String programStudi,
            int semester,
            double ipk,
            String kontakMahasiswa,
            String motivasi) {
        return daftarBeasiswa(
                beasiswa,
                namaMahasiswa,
                npm,
                programStudi,
                semester,
                ipk,
                kontakMahasiswa,
                motivasi,
                LocalDate.now()
        );
    }

    /**
     * Memvalidasi seluruh syarat pendaftaran dan menyimpan pendaftaran beasiswa baru
     * pada tanggal referensi tertentu.
     *
     * @param beasiswa         beasiswa yang dipilih pendaftar
     * @param namaMahasiswa    nama lengkap mahasiswa
     * @param npm              nomor pokok mahasiswa (10 digit angka)
     * @param programStudi     fakultas atau program studi mahasiswa
     * @param semester         semester aktif mahasiswa (1-14)
     * @param ipk              IPK terakhir mahasiswa (0.0-4.0)
     * @param kontakMahasiswa  nomor HP atau email kampus
     * @param motivasi         alasan mengikuti program beasiswa
     * @param tanggalReferensi tanggal acuan pendaftaran
     * @return objek {@link PendaftaranBeasiswa} yang berhasil tersimpan
     * @throws IllegalArgumentException jika input kosong, format salah, atau syarat IPK/semester tidak terpenuhi
     * @throws IllegalStateException    jika melewati deadline, kuota penuh, atau masih memiliki pendaftaran aktif
     */
    public PendaftaranBeasiswa daftarBeasiswa(
            Beasiswa beasiswa,
            String namaMahasiswa,
            String npm,
            String programStudi,
            int semester,
            double ipk,
            String kontakMahasiswa,
            String motivasi,
            LocalDate tanggalReferensi) {

        if (beasiswa == null) {
            throw new IllegalArgumentException("Beasiswa yang dipilih tidak valid.");
        }
        if (tanggalReferensi == null) {
            throw new IllegalArgumentException("Tanggal referensi tidak boleh null.");
        }

        String namaValid = validasiTeksWajib(namaMahasiswa, "Nama lengkap");
        String npmValid = validasiNpm(npm);
        String prodiValid = validasiTeksWajib(programStudi, "Program studi");
        String kontakValid = validasiTeksWajib(kontakMahasiswa, "Kontak (HP/Email)");
        String motivasiValid = validasiTeksWajib(motivasi, "Motivasi pendaftaran");

        validasiKelayakanAkademik(beasiswa, semester, ipk);

        if (!beasiswa.isMasihDibuka(tanggalReferensi)) {
            throw new IllegalStateException(
                    "Batas waktu pendaftaran untuk " + beasiswa.getNama() + " sudah berakhir."
            );
        }

        PendaftaranBeasiswa pendaftaranAktif = cariPendaftaranAktif(npmValid, tanggalReferensi);
        if (pendaftaranAktif != null) {
            throw new IllegalStateException(
                    "NPM " + npmValid + " masih terdaftar pada "
                            + pendaftaranAktif.getBeasiswa().getNama()
                            + " (DL: " + pendaftaranAktif.getBeasiswa().getBatasPendaftaranFormatted() + "). "
                            + "Anda hanya boleh mendaftar 1 beasiswa selama masa pendaftarannya belum berakhir."
            );
        }

        if (hitungSisaKuota(beasiswa) <= 0) {
            throw new IllegalStateException("Kuota pendaftaran untuk " + beasiswa.getNama() + " sudah penuh.");
        }
        if (isSudahTerdaftar(beasiswa, npmValid)) {
            throw new IllegalStateException(
                    "NPM " + npmValid + " sudah terdaftar pada " + beasiswa.getNama() + "."
            );
        }

        String idPendaftaran = String.format("REG-%03d", daftarPendaftaran.size() + 1);
        PendaftaranBeasiswa pendaftaran = new PendaftaranBeasiswa(
                idPendaftaran,
                beasiswa,
                namaValid,
                npmValid,
                prodiValid,
                semester,
                ipk,
                kontakValid,
                motivasiValid,
                LocalDateTime.now()
        );
        daftarPendaftaran.add(pendaftaran);
        return pendaftaran;
    }

    private String validasiTeksWajib(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }

    private String validasiNpm(String npm) {
        String npmBersih = validasiTeksWajib(npm, "NPM");
        if (!npmBersih.matches("\\d{" + PANJANG_NPM + "}")) {
            throw new IllegalArgumentException(
                    "NPM wajib berupa " + PANJANG_NPM + " digit angka."
            );
        }
        return npmBersih;
    }

    private void validasiKelayakanAkademik(Beasiswa beasiswa, int semester, double ipk) {
        if (semester < MIN_SEMESTER_SKALA || semester > MAX_SEMESTER_SKALA) {
            throw new IllegalArgumentException(
                    "Semester harus berada pada rentang " + MIN_SEMESTER_SKALA + " - " + MAX_SEMESTER_SKALA + "."
            );
        }
        if (ipk < MIN_IPK_SKALA || ipk > MAX_IPK_SKALA) {
            throw new IllegalArgumentException(
                    "IPK harus berada pada rentang " + MIN_IPK_SKALA + " - " + MAX_IPK_SKALA + "."
            );
        }
        if (semester < beasiswa.getMinSemester()) {
            throw new IllegalArgumentException(
                    "Semester minimal untuk " + beasiswa.getNama() + " adalah semester "
                            + beasiswa.getMinSemester() + "."
            );
        }
        if (ipk < beasiswa.getMinIpk()) {
            throw new IllegalArgumentException(
                    String.format("IPK minimal untuk %s adalah %.2f.", beasiswa.getNama(), beasiswa.getMinIpk())
            );
        }
    }

    /**
     * Mengembalikan daftar beasiswa yang diurutkan berdasarkan batas pendaftaran (deadline)
     * paling dekat dari tanggal referensi.
     *
     * @param tanggalReferensi tanggal acuan (misalnya hari ini)
     * @return daftar beasiswa terurut berdasarkan deadline terdekat
     * @throws IllegalArgumentException jika tanggalReferensi bernilai {@code null}
     */
    public List<Beasiswa> getPengingatDeadline(LocalDate tanggalReferensi) {
        if (tanggalReferensi == null) {
            throw new IllegalArgumentException("Tanggal referensi tidak boleh null.");
        }
        List<Beasiswa> terurut = new ArrayList<>(daftarBeasiswa);
        terurut.sort(Comparator.comparing(Beasiswa::getBatasPendaftaran));
        return terurut;
    }

    /**
     * Menghasilkan label status pengingat batas pendaftaran berdasarkan sisa hari.
     *
     * @param beasiswa         beasiswa yang diperiksa
     * @param tanggalReferensi tanggal acuan
     * @return teks status pengingat deadline
     */
    public String formatStatusDeadline(Beasiswa beasiswa, LocalDate tanggalReferensi) {
        long sisaHari = beasiswa.hitungSisaHari(tanggalReferensi);
        if (sisaHari < 0) {
            return "Sudah Ditutup";
        }
        if (sisaHari == 0) {
            return "Hari Terakhir Pendaftaran!";
        }
        return "Sisa " + sisaHari + " hari lagi";
    }

    /**
     * Mengembalikan seluruh riwayat pendaftaran beasiswa yang sudah masuk.
     *
     * @return daftar pendaftaran yang tidak dapat dimodifikasi langsung
     */
    public List<PendaftaranBeasiswa> getDaftarPendaftaran() {
        return Collections.unmodifiableList(daftarPendaftaran);
    }
}
