package com.mycompany.beasiswaku.view;

import com.mycompany.beasiswaku.model.AkunMahasiswa;
import com.mycompany.beasiswaku.model.Beasiswa;
import com.mycompany.beasiswaku.model.PendaftaranBeasiswa;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Antarmuka utama sederhana aplikasi BeasiswaKu yang menyediakan halaman Login,
 * halaman Daftar Akun, halaman daftar beasiswa Ormawa/UKM Unila, dan riwayat pendaftaran.
 */
public class BeasiswaView {

    /**
     * Kontrak callback untuk aksi submit login dari halaman Login.
     */
    @FunctionalInterface
    public interface LoginSubmitHandler {
        /**
         * Menyerahkan NPM dan password untuk proses autentikasi.
         *
         * @param npm      NPM mahasiswa (10 digit angka)
         * @param password kata sandi
         */
        void onSubmit(String npm, String password);
    }

    /**
     * Kontrak callback untuk aksi submit pendaftaran akun dari halaman Daftar Akun.
     */
    @FunctionalInterface
    public interface DaftarAkunSubmitHandler {
        /**
         * Menyerahkan data akun baru untuk didaftarkan.
         *
         * @param namaLengkap  nama lengkap mahasiswa
         * @param npm          NPM mahasiswa (10 digit angka)
         * @param programStudi program studi mahasiswa
         * @param password     kata sandi
         */
        void onSubmit(String namaLengkap, String npm, String programStudi, String password);
    }

    private static final int WINDOW_WIDTH = 960;
    private static final int WINDOW_HEIGHT = 650;
    private static final int AUTH_CARD_WIDTH = 420;
    private static final String WARNA_UTAMA = "#12355B";

    private Stage stage;
    private BorderPane root;

    private VBox halamanUtama;
    private VBox containerDaftar;
    private TextField fieldPencarian;
    private HBox barPencarian;
    private Label judulHalaman;
    private Label judulBagian;
    private Label labelStatusAkun;

    private Button tombolBeranda;
    private Button tombolPengingat;
    private Button tombolPendaftaranSaya;
    private Button tombolLogout;
    private Button tombolCari;
    private Button tombolReset;

    private LoginSubmitHandler loginSubmitHandler;
    private DaftarAkunSubmitHandler daftarAkunSubmitHandler;
    private Runnable onKeHalamanLogin;
    private Runnable onKeHalamanDaftar;

    /**
     * Membangun dan menampilkan antarmuka utama pada {@link Stage}.
     *
     * @param primaryStage stage utama JavaFX
     */
    public void bangunTampilan(Stage primaryStage) {
        this.stage = primaryStage;

        HBox header = buatHeader();
        halamanUtama = buatHalamanUtama();

        root = new BorderPane();
        root.setTop(header);
        root.setCenter(halamanUtama);
        root.setStyle("-fx-background-color: #F7F9FC;");

        primaryStage.setTitle("BeasiswaKu - Beasiswa Ormawa & UKM Unila");
        primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        primaryStage.show();
    }

    private HBox buatHeader() {
        Label logo = new Label("BeasiswaKu");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        logo.setTextFill(Color.WHITE);

        labelStatusAkun = new Label("Ormawa & UKM Universitas Lampung");
        labelStatusAkun.setFont(Font.font("Arial", 12));
        labelStatusAkun.setTextFill(Color.web("#D6E4F0"));

        VBox logoBox = new VBox(2, logo, labelStatusAkun);

        tombolBeranda = buatTombolMenu("Beranda");
        tombolPengingat = buatTombolMenu("Pengingat DL");
        tombolPendaftaranSaya = buatTombolMenu("Pendaftaran Saya");
        tombolLogout = buatTombolMenu("Logout");

        aturStatusLogin(null);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                14,
                logoBox,
                spacer,
                tombolBeranda,
                tombolPengingat,
                tombolPendaftaranSaya,
                tombolLogout
        );
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle("-fx-background-color: " + WARNA_UTAMA + ";");
        return header;
    }

    private VBox buatHalamanUtama() {
        judulHalaman = new Label("Beasiswa Ormawa & UKM Universitas Lampung");
        judulHalaman.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        judulHalaman.setTextFill(Color.web(WARNA_UTAMA));

        barPencarian = buatBarPencarian();

        judulBagian = new Label("Daftar Beasiswa");
        judulBagian.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        judulBagian.setTextFill(Color.web(WARNA_UTAMA));

        containerDaftar = new VBox(12);
        ScrollPane scroll = new ScrollPane(containerDaftar);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox content = new VBox(12, judulHalaman, barPencarian, judulBagian, scroll);
        content.setPadding(new Insets(20, 30, 20, 30));
        return content;
    }

    private HBox buatBarPencarian() {
        fieldPencarian = new TextField();
        fieldPencarian.setPromptText("Cari nama beasiswa atau Ormawa/UKM Unila...");
        fieldPencarian.setPrefHeight(36);
        HBox.setHgrow(fieldPencarian, Priority.ALWAYS);

        tombolCari = buatTombolUtama("Cari", WARNA_UTAMA, 80, 36);
        tombolReset = buatTombolUtama("Reset", "#64748B", 80, 36);

        return new HBox(8, fieldPencarian, tombolCari, tombolReset);
    }

    private Button buatTombolMenu(String teks) {
        Button button = new Button(teks);
        button.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-cursor: hand;"
        );
        return button;
    }

    private Button buatTombolUtama(String teks, String warnaHex, int lebar, int tinggi) {
        Button button = new Button(teks);
        button.setPrefWidth(lebar);
        button.setPrefHeight(tinggi);
        button.setStyle(
                "-fx-background-color: " + warnaHex + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 5;"
                        + "-fx-cursor: hand;"
        );
        return button;
    }

    /**
     * Memperbarui tampilan menu header sesuai status login mahasiswa.
     *
     * @param akun akun yang sedang login, atau {@code null} jika belum login
     */
    public void aturStatusLogin(AkunMahasiswa akun) {
        boolean sudahLogin = akun != null;
        labelStatusAkun.setText(sudahLogin
                ? "Login: " + akun.getNamaLengkap() + " (" + akun.getNpm() + ")"
                : "Ormawa & UKM Universitas Lampung");

        aturVisibilitas(tombolBeranda, sudahLogin);
        aturVisibilitas(tombolPengingat, sudahLogin);
        aturVisibilitas(tombolPendaftaranSaya, sudahLogin);
        aturVisibilitas(tombolLogout, sudahLogin);
    }

    private void aturVisibilitas(Node node, boolean tampil) {
        node.setVisible(tampil);
        node.setManaged(tampil);
    }

    /**
     * Menampilkan halaman Login mahasiswa.
     */
    public void tampilkanHalamanLogin() {
        Label judul = new Label("Login Mahasiswa");
        judul.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        judul.setTextFill(Color.web(WARNA_UTAMA));

        Label subjudul = new Label("Masuk menggunakan NPM (10 digit angka) dan password Anda.");
        subjudul.setFont(Font.font("Arial", 12));
        subjudul.setTextFill(Color.GRAY);
        subjudul.setWrapText(true);

        TextField fieldNpm = new TextField();
        fieldNpm.setPromptText("Masukkan 10 digit angka NPM");
        fieldNpm.setPrefHeight(36);

        PasswordField fieldPassword = new PasswordField();
        fieldPassword.setPromptText("Masukkan password");
        fieldPassword.setPrefHeight(36);

        Button tombolLogin = buatTombolUtama("Login", WARNA_UTAMA, AUTH_CARD_WIDTH, 38);
        tombolLogin.setMaxWidth(Double.MAX_VALUE);
        tombolLogin.setOnAction(e -> {
            if (loginSubmitHandler != null) {
                loginSubmitHandler.onSubmit(fieldNpm.getText(), fieldPassword.getText());
            }
        });

        Button tombolPindahDaftar = new Button("Belum punya akun? Daftar Akun");
        tombolPindahDaftar.setStyle("-fx-background-color: transparent; -fx-text-fill: #12355B; -fx-cursor: hand;");
        tombolPindahDaftar.setOnAction(e -> {
            if (onKeHalamanDaftar != null) {
                onKeHalamanDaftar.run();
            }
        });

        VBox card = buatKartuAuth(
                judul,
                subjudul,
                buatGroupInput("NPM (10 digit angka)", fieldNpm),
                buatGroupInput("Password", fieldPassword),
                tombolLogin,
                tombolPindahDaftar
        );
        root.setCenter(bungkusTengah(card));
    }

    /**
     * Menampilkan halaman Daftar Akun mahasiswa baru.
     */
    public void tampilkanHalamanDaftarAkun() {
        Label judul = new Label("Daftar Akun Mahasiswa");
        judul.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        judul.setTextFill(Color.web(WARNA_UTAMA));

        Label subjudul = new Label("Lengkapi data berikut. NPM wajib berupa 10 digit angka.");
        subjudul.setFont(Font.font("Arial", 12));
        subjudul.setTextFill(Color.GRAY);
        subjudul.setWrapText(true);

        TextField fieldNama = new TextField();
        fieldNama.setPromptText("Nama lengkap mahasiswa");
        fieldNama.setPrefHeight(36);

        TextField fieldNpm = new TextField();
        fieldNpm.setPromptText("Wajib 10 digit angka (contoh: 2417051004)");
        fieldNpm.setPrefHeight(36);

        TextField fieldProdi = new TextField();
        fieldProdi.setPromptText("Contoh: S1 Ilmu Komputer");
        fieldProdi.setPrefHeight(36);

        PasswordField fieldPassword = new PasswordField();
        fieldPassword.setPromptText("Minimal 6 karakter");
        fieldPassword.setPrefHeight(36);

        Button tombolDaftar = buatTombolUtama("Daftar Akun", "#1D7A46", AUTH_CARD_WIDTH, 38);
        tombolDaftar.setMaxWidth(Double.MAX_VALUE);
        tombolDaftar.setOnAction(e -> {
            if (daftarAkunSubmitHandler != null) {
                daftarAkunSubmitHandler.onSubmit(
                        fieldNama.getText(),
                        fieldNpm.getText(),
                        fieldProdi.getText(),
                        fieldPassword.getText()
                );
            }
        });

        Button tombolPindahLogin = new Button("Sudah punya akun? Kembali ke Login");
        tombolPindahLogin.setStyle("-fx-background-color: transparent; -fx-text-fill: #12355B; -fx-cursor: hand;");
        tombolPindahLogin.setOnAction(e -> {
            if (onKeHalamanLogin != null) {
                onKeHalamanLogin.run();
            }
        });

        VBox card = buatKartuAuth(
                judul,
                subjudul,
                buatGroupInput("Nama Lengkap", fieldNama),
                buatGroupInput("NPM (Wajib 10 digit angka)", fieldNpm),
                buatGroupInput("Program Studi", fieldProdi),
                buatGroupInput("Password", fieldPassword),
                tombolDaftar,
                tombolPindahLogin
        );
        root.setCenter(bungkusTengah(card));
    }

    private VBox buatKartuAuth(Node... isi) {
        VBox card = new VBox(12, isi);
        card.setPrefWidth(AUTH_CARD_WIDTH);
        card.setMaxWidth(AUTH_CARD_WIDTH);
        card.setPadding(new Insets(24));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: #D9DEE5;"
                        + "-fx-border-radius: 8;"
                        + "-fx-background-radius: 8;"
        );
        return card;
    }

    private VBox bungkusTengah(Node konten) {
        VBox wrapper = new VBox(konten);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(24));
        return wrapper;
    }

    private VBox buatGroupInput(String labelText, Node input) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        return new VBox(4, label, input);
    }

    /**
     * Menampilkan halaman daftar beasiswa Ormawa/UKM Universitas Lampung.
     *
     * @param daftarBeasiswa         daftar beasiswa yang ditampilkan
     * @param penghitungKuota        fungsi untuk menghitung sisa kuota
     * @param statusDeadlineProvider fungsi untuk mengambil teks status deadline
     * @param cekSudahTerdaftar      predikat untuk mengecek apakah mahasiswa sudah terdaftar
     * @param onLihatDetail          aksi saat pengguna mengklik Lihat Detail
     */
    public void tampilkanDaftarBeasiswa(
            List<Beasiswa> daftarBeasiswa,
            ToIntFunction<Beasiswa> penghitungKuota,
            Function<Beasiswa, String> statusDeadlineProvider,
            Predicate<Beasiswa> cekSudahTerdaftar,
            Consumer<Beasiswa> onLihatDetail) {

        root.setCenter(halamanUtama);
        judulHalaman.setText("Beasiswa Ormawa & UKM Universitas Lampung");
        barPencarian.setVisible(true);
        barPencarian.setManaged(true);
        judulBagian.setText("Daftar Beasiswa (" + daftarBeasiswa.size() + ")");

        containerDaftar.getChildren().clear();

        if (daftarBeasiswa.isEmpty()) {
            containerDaftar.getChildren().add(
                    buatKartuKosong("Beasiswa yang dicari tidak ditemukan.")
            );
            return;
        }

        for (Beasiswa beasiswa : daftarBeasiswa) {
            int sisaKuota = penghitungKuota.applyAsInt(beasiswa);
            String statusDeadline = statusDeadlineProvider.apply(beasiswa);
            boolean sudahTerdaftar = cekSudahTerdaftar.test(beasiswa);
            containerDaftar.getChildren().add(
                    buatKartuBeasiswa(beasiswa, sisaKuota, statusDeadline, sudahTerdaftar, onLihatDetail)
            );
        }
    }

    /**
     * Menampilkan halaman pengingat batas waktu (deadline) pendaftaran beasiswa
     * yang sudah diurutkan dari tenggat waktu terdekat.
     *
     * @param daftarTerurut          daftar beasiswa terurut berdasarkan deadline terdekat
     * @param penghitungKuota        fungsi untuk menghitung sisa kuota
     * @param statusDeadlineProvider fungsi untuk mengambil teks status deadline
     * @param onLihatDetail          aksi saat pengguna mengklik Lihat Detail
     */
    public void tampilkanPengingatDeadline(
            List<Beasiswa> daftarTerurut,
            ToIntFunction<Beasiswa> penghitungKuota,
            Function<Beasiswa, String> statusDeadlineProvider,
            Consumer<Beasiswa> onLihatDetail) {

        root.setCenter(halamanUtama);
        judulHalaman.setText("Pengingat & Batas Waktu (DL) Pendaftaran");
        barPencarian.setVisible(false);
        barPencarian.setManaged(false);
        judulBagian.setText("Diurutkan dari Deadline Terdekat (" + daftarTerurut.size() + ")");

        containerDaftar.getChildren().clear();

        for (Beasiswa beasiswa : daftarTerurut) {
            int sisaKuota = penghitungKuota.applyAsInt(beasiswa);
            String statusDeadline = statusDeadlineProvider.apply(beasiswa);
            containerDaftar.getChildren().add(
                    buatKartuPengingat(beasiswa, sisaKuota, statusDeadline, onLihatDetail)
            );
        }
    }

    private VBox buatKartuBeasiswa(
            Beasiswa beasiswa,
            int sisaKuota,
            String statusDeadline,
            boolean sudahTerdaftar,
            Consumer<Beasiswa> onLihatDetail) {

        Label nama = new Label(beasiswa.getNama() + (sudahTerdaftar ? "  (Sudah Terdaftar)" : ""));
        nama.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        nama.setTextFill(Color.web(WARNA_UTAMA));

        Label penyelenggara = new Label("Penyelenggara: " + beasiswa.getPenyelenggara());
        Label info = new Label(String.format(
                "Min. IPK: %.2f  |  DL: %s (%s)  |  Sisa Kuota: %d/%d",
                beasiswa.getMinIpk(),
                beasiswa.getBatasPendaftaranFormatted(),
                statusDeadline,
                sisaKuota,
                beasiswa.getKuota()
        ));

        Button tombolDetail = buatTombolUtama("Lihat Detail", WARNA_UTAMA, 130, 32);
        tombolDetail.setOnAction(e -> onLihatDetail.accept(beasiswa));

        VBox card = new VBox(6, nama, penyelenggara, info, tombolDetail);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: #D9DEE5;"
                        + "-fx-border-radius: 6;"
                        + "-fx-background-radius: 6;"
        );
        return card;
    }

    private VBox buatKartuPengingat(
            Beasiswa beasiswa,
            int sisaKuota,
            String statusDeadline,
            Consumer<Beasiswa> onLihatDetail) {

        Label badgeDeadline = new Label(
                "DL: " + beasiswa.getBatasPendaftaranFormatted() + "  •  " + statusDeadline
        );
        badgeDeadline.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        badgeDeadline.setTextFill(statusDeadline.contains("Ditutup")
                ? Color.web("#B91C1C")
                : Color.web("#B45309"));

        Label nama = new Label(beasiswa.getNama());
        nama.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        nama.setTextFill(Color.web(WARNA_UTAMA));

        Label penyelenggara = new Label(
                "Penyelenggara: " + beasiswa.getPenyelenggara()
                        + "  |  Sisa Kuota: " + sisaKuota + "/" + beasiswa.getKuota()
        );

        Button tombolDetail = buatTombolUtama("Lihat Detail", WARNA_UTAMA, 130, 32);
        tombolDetail.setOnAction(e -> onLihatDetail.accept(beasiswa));

        VBox card = new VBox(6, badgeDeadline, nama, penyelenggara, tombolDetail);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: #D9DEE5;"
                        + "-fx-border-radius: 6;"
                        + "-fx-background-radius: 6;"
        );
        return card;
    }

    /**
     * Menampilkan daftar riwayat pendaftaran beasiswa yang telah dikirim.
     *
     * @param daftarPendaftaran daftar pendaftaran mahasiswa
     */
    public void tampilkanDaftarPendaftaran(List<PendaftaranBeasiswa> daftarPendaftaran) {
        root.setCenter(halamanUtama);
        judulHalaman.setText("Pendaftaran Saya");
        barPencarian.setVisible(false);
        barPencarian.setManaged(false);
        judulBagian.setText("Riwayat Pendaftaran (" + daftarPendaftaran.size() + ")");

        containerDaftar.getChildren().clear();

        if (daftarPendaftaran.isEmpty()) {
            containerDaftar.getChildren().add(
                    buatKartuKosong("Belum ada pendaftaran. Pilih beasiswa di Beranda untuk melihat detail dan mendaftar.")
            );
            return;
        }

        for (PendaftaranBeasiswa pendaftaran : daftarPendaftaran) {
            containerDaftar.getChildren().add(buatKartuPendaftaran(pendaftaran));
        }
    }

    private VBox buatKartuPendaftaran(PendaftaranBeasiswa pendaftaran) {
        Label judul = new Label(
                pendaftaran.getIdPendaftaran() + " - " + pendaftaran.getBeasiswa().getNama()
        );
        judul.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        judul.setTextFill(Color.web(WARNA_UTAMA));

        Label detail = new Label(String.format(
                "Nama: %s (%s)  |  Prodi: %s  |  Status: %s",
                pendaftaran.getNamaMahasiswa(),
                pendaftaran.getNpm(),
                pendaftaran.getProgramStudi(),
                pendaftaran.getStatus()
        ));

        VBox card = new VBox(5, judul, detail);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: #D9DEE5;"
                        + "-fx-border-radius: 6;"
                        + "-fx-background-radius: 6;"
        );
        return card;
    }

    private VBox buatKartuKosong(String pesan) {
        Label label = new Label(pesan);
        label.setFont(Font.font("Arial", 13));
        label.setTextFill(Color.GRAY);

        VBox box = new VBox(label);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));
        box.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: #D9DEE5;"
                        + "-fx-border-radius: 6;"
                        + "-fx-background-radius: 6;"
        );
        return box;
    }

    /**
     * Menampilkan kotak dialog informasi atau peringatan kepada pengguna.
     *
     * @param tipe   jenis alert JavaFX
     * @param judul  judul jendela alert
     * @param header teks header alert
     * @param konten isi pesan alert
     */
    public void tampilkanAlert(Alert.AlertType tipe, String judul, String header, String konten) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(konten);
        alert.showAndWait();
    }

    /**
     * Mengembalikan stage utama aplikasi.
     *
     * @return stage utama
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Mengambil teks kata kunci pencarian saat ini.
     *
     * @return teks pencarian
     */
    public String getKataKunciPencarian() {
        return fieldPencarian.getText();
    }

    /**
     * Mengosongkan kolom pencarian.
     */
    public void resetInputPencarian() {
        fieldPencarian.clear();
    }

    /**
     * Menghubungkan aksi pencarian (tombol Cari dan tekan Enter pada kolom teks).
     *
     * @param aksi handler pencarian
     */
    public void setOnCari(Runnable aksi) {
        tombolCari.setOnAction(e -> aksi.run());
        fieldPencarian.setOnAction(e -> aksi.run());
    }

    /**
     * Menghubungkan aksi tombol Reset.
     *
     * @param aksi handler reset
     */
    public void setOnReset(Runnable aksi) {
        tombolReset.setOnAction(e -> aksi.run());
    }

    /**
     * Menghubungkan aksi menu Beranda.
     *
     * @param aksi handler menu Beranda
     */
    public void setOnBeranda(Runnable aksi) {
        tombolBeranda.setOnAction(e -> aksi.run());
    }

    /**
     * Menghubungkan aksi menu Pengingat DL.
     *
     * @param aksi handler menu Pengingat DL
     */
    public void setOnPengingat(Runnable aksi) {
        tombolPengingat.setOnAction(e -> aksi.run());
    }

    /**
     * Menghubungkan aksi menu Pendaftaran Saya.
     *
     * @param aksi handler menu Pendaftaran Saya
     */
    public void setOnPendaftaranSaya(Runnable aksi) {
        tombolPendaftaranSaya.setOnAction(e -> aksi.run());
    }

    /**
     * Menghubungkan aksi navigasi ke halaman Login.
     *
     * @param aksi handler halaman Login
     */
    public void setOnLogin(Runnable aksi) {
        this.onKeHalamanLogin = aksi;
    }

    /**
     * Menghubungkan aksi navigasi ke halaman Daftar Akun.
     *
     * @param aksi handler halaman Daftar Akun
     */
    public void setOnDaftarAkun(Runnable aksi) {
        this.onKeHalamanDaftar = aksi;
    }

    /**
     * Menghubungkan aksi submit form pada halaman Login.
     *
     * @param handler handler submit login
     */
    public void setOnLoginSubmit(LoginSubmitHandler handler) {
        this.loginSubmitHandler = handler;
    }

    /**
     * Menghubungkan aksi submit form pada halaman Daftar Akun.
     *
     * @param handler handler submit daftar akun
     */
    public void setOnDaftarAkunSubmit(DaftarAkunSubmitHandler handler) {
        this.daftarAkunSubmitHandler = handler;
    }

    /**
     * Menghubungkan aksi menu Logout.
     *
     * @param aksi handler menu Logout
     */
    public void setOnLogout(Runnable aksi) {
        tombolLogout.setOnAction(e -> aksi.run());
    }
}
