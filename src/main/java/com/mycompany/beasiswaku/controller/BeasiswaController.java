package com.mycompany.beasiswaku.controller;

import com.mycompany.beasiswaku.model.AkunMahasiswa;
import com.mycompany.beasiswaku.model.Beasiswa;
import com.mycompany.beasiswaku.model.BeasiswaService;
import com.mycompany.beasiswaku.view.BeasiswaView;
import com.mycompany.beasiswaku.view.DetailBeasiswaDialog;
import com.mycompany.beasiswaku.view.FormPendaftaranDialog;
import java.time.LocalDate;
import java.util.List;
import javafx.scene.control.Alert;

/**
 * Controller utama pada arsitektur MVC yang menghubungkan {@link BeasiswaService}
 * (Model) dengan {@link BeasiswaView} beserta dialognya (View).
 */
public class BeasiswaController {

    private final BeasiswaService service;
    private final BeasiswaView view;
    private final DetailBeasiswaDialog detailDialog;
    private final FormPendaftaranDialog formDialog;

    /**
     * Membuat controller baru dengan dependensi Model dan View.
     *
     * @param service layanan logika bisnis beasiswa dan autentikasi
     * @param view    antarmuka utama JavaFX
     */
    public BeasiswaController(BeasiswaService service, BeasiswaView view) {
        this.service = service;
        this.view = view;
        this.detailDialog = new DetailBeasiswaDialog();
        this.formDialog = new FormPendaftaranDialog();
    }

    /**
     * Menginisialisasi tampilan awal (halaman Login) dan mendaftarkan seluruh event handler.
     */
    public void inisialisasi() {
        view.aturStatusLogin(service.getMahasiswaAktif());

        view.setOnCari(this::tanganiPencarian);
        view.setOnReset(this::tanganiReset);
        view.setOnBeranda(this::tanganiReset);
        view.setOnPengingat(this::tanganiPengingat);
        view.setOnPendaftaranSaya(this::tanganiPendaftaranSaya);
        view.setOnLogin(view::tampilkanHalamanLogin);
        view.setOnDaftarAkun(view::tampilkanHalamanDaftarAkun);
        view.setOnLoginSubmit(this::tanganiLoginSubmit);
        view.setOnDaftarAkunSubmit(this::tanganiDaftarAkunSubmit);
        view.setOnLogout(this::tanganiLogout);

        view.tampilkanHalamanLogin();
    }

    private void tampilkanBeranda() {
        List<Beasiswa> semuaBeasiswa = service.getDaftarBeasiswa();
        LocalDate hariIni = LocalDate.now();
        view.tampilkanDaftarBeasiswa(
                semuaBeasiswa,
                service::hitungSisaKuota,
                b -> service.formatStatusDeadline(b, hariIni),
                this::cekSudahTerdaftarAktif,
                this::tanganiLihatDetail
        );
    }

    private boolean cekSudahTerdaftarAktif(Beasiswa beasiswa) {
        AkunMahasiswa akun = service.getMahasiswaAktif();
        return akun != null && service.isSudahTerdaftar(beasiswa, akun.getNpm());
    }

    private void tanganiPengingat() {
        LocalDate hariIni = LocalDate.now();
        List<Beasiswa> terurut = service.getPengingatDeadline(hariIni);
        view.tampilkanPengingatDeadline(
                terurut,
                service::hitungSisaKuota,
                b -> service.formatStatusDeadline(b, hariIni),
                this::tanganiLihatDetail
        );
    }

    private void tanganiPencarian() {
        String kata = view.getKataKunciPencarian();
        if (kata == null || kata.trim().isEmpty()) {
            view.tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Peringatan",
                    "Input Pencarian Kosong",
                    "Silakan masukkan nama beasiswa atau nama Ormawa/UKM."
            );
            return;
        }

        List<Beasiswa> hasil = service.cariBeasiswa(kata);
        LocalDate hariIni = LocalDate.now();
        view.tampilkanDaftarBeasiswa(
                hasil,
                service::hitungSisaKuota,
                b -> service.formatStatusDeadline(b, hariIni),
                this::cekSudahTerdaftarAktif,
                this::tanganiLihatDetail
        );

        if (hasil.isEmpty()) {
            view.tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Hasil Pencarian",
                    "Beasiswa Tidak Ditemukan",
                    "Tidak ada beasiswa Ormawa/UKM Unila yang sesuai dengan pencarian."
            );
        }
    }

    private void tanganiReset() {
        view.resetInputPencarian();
        tampilkanBeranda();
    }

    private void tanganiLihatDetail(Beasiswa beasiswa) {
        int sisaKuota = service.hitungSisaKuota(beasiswa);
        AkunMahasiswa akun = service.getMahasiswaAktif();
        boolean sudahTerdaftar = akun != null && service.isSudahTerdaftar(beasiswa, akun.getNpm());
        boolean adaAktifLain = !sudahTerdaftar && akun != null
                && service.cariPendaftaranAktif(akun.getNpm(), LocalDate.now()) != null;

        detailDialog.tampilkan(
                view.getStage(),
                beasiswa,
                sisaKuota,
                sudahTerdaftar,
                adaAktifLain,
                () -> bukaFormPendaftaran(beasiswa)
        );
    }

    private void bukaFormPendaftaran(Beasiswa beasiswa) {
        AkunMahasiswa akunAktif = service.getMahasiswaAktif();
        if (akunAktif != null) {
            var pendaftaranAktif = service.cariPendaftaranAktif(akunAktif.getNpm(), LocalDate.now());
            if (pendaftaranAktif != null) {
                view.tampilkanAlert(
                        Alert.AlertType.WARNING,
                        "Pendaftaran Dibatasi",
                        "Masih Ada Pendaftaran Beasiswa Aktif",
                        "Anda masih terdaftar pada " + pendaftaranAktif.getBeasiswa().getNama()
                                + " (DL: " + pendaftaranAktif.getBeasiswa().getBatasPendaftaranFormatted() + ").\n"
                                + "Anda baru dapat mendaftar beasiswa lain setelah masa pendaftaran tersebut berakhir."
                );
                return;
            }
        }

        formDialog.tampilkan(
                view.getStage(),
                beasiswa,
                akunAktif,
                (nama, npm, prodi, semester, ipk, kontak, motivasi) -> {
                    var hasil = service.daftarBeasiswa(
                            beasiswa,
                            nama,
                            npm,
                            prodi,
                            semester,
                            ipk,
                            kontak,
                            motivasi
                    );
                    tampilkanBeranda();
                    return hasil;
                }
        );
    }

    private void tanganiPendaftaranSaya() {
        view.tampilkanDaftarPendaftaran(service.getDaftarPendaftaran());
    }

    private void tanganiLoginSubmit(String npm, String password) {
        try {
            AkunMahasiswa akun = service.login(npm, password);
            view.aturStatusLogin(akun);
            view.tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Login Berhasil",
                    "Selamat Datang, " + akun.getNamaLengkap(),
                    "Anda masuk dengan NPM " + akun.getNpm() + "."
            );
            tampilkanBeranda();
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Login Gagal", "Data Tidak Valid", ex.getMessage());
        }
    }

    private void tanganiDaftarAkunSubmit(
            String namaLengkap,
            String npm,
            String programStudi,
            String password) {
        try {
            AkunMahasiswa akun = service.daftarAkun(namaLengkap, npm, programStudi, password);
            view.tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Pendaftaran Akun Berhasil",
                    "Akun " + akun.getNamaLengkap() + " Dibuat",
                    "Silakan login menggunakan NPM " + akun.getNpm() + "."
            );
            view.tampilkanHalamanLogin();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Daftar Akun Gagal", "Periksa Input", ex.getMessage());
        }
    }

    private void tanganiLogout() {
        service.logout();
        view.aturStatusLogin(null);
        view.tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Logout",
                "Berhasil Logout",
                "Anda telah keluar dari akun mahasiswa."
        );
        view.tampilkanHalamanLogin();
    }
}
