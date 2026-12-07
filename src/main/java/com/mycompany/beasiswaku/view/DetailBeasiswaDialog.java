package com.mycompany.beasiswaku.view;

import com.mycompany.beasiswaku.model.Beasiswa;
import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Dialog sederhana untuk menampilkan detail beasiswa Ormawa/UKM Unila
 * sebelum pengguna menekan tombol Daftar Beasiswa.
 */
public class DetailBeasiswaDialog {

    private static final int DIALOG_WIDTH = 540;
    private static final int DIALOG_HEIGHT = 520;
    private static final String WARNA_UTAMA = "#12355B";

    /**
     * Menampilkan dialog detail beasiswa dan tombol untuk melanjutkan ke formulir pendaftaran.
     *
     * @param owner          jendela induk
     * @param beasiswa       beasiswa yang dipilih
     * @param sisaKuota      sisa kuota penerima yang tersedia
     * @param sudahTerdaftar {@code true} jika mahasiswa sudah terdaftar pada beasiswa ini
     * @param adaAktifLain   {@code true} jika mahasiswa masih memiliki pendaftaran aktif di beasiswa lain
     * @param onDaftar       aksi yang dijalankan saat tombol Daftar Beasiswa ditekan
     */
    public void tampilkan(
            Stage owner,
            Beasiswa beasiswa,
            int sisaKuota,
            boolean sudahTerdaftar,
            boolean adaAktifLain,
            Runnable onDaftar) {
        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Detail Beasiswa");

        Label nama = new Label(beasiswa.getNama());
        nama.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        nama.setTextFill(Color.web(WARNA_UTAMA));
        nama.setWrapText(true);

        VBox isi = new VBox(10);
        isi.setPadding(new Insets(18));
        isi.getChildren().addAll(
                nama,
                buatBaris("Penyelenggara", beasiswa.getPenyelenggara()),
                buatBaris("Ketentuan", String.format(
                        "Min. IPK %.2f  |  Min. Semester %d  |  Sisa Kuota %d/%d",
                        beasiswa.getMinIpk(),
                        beasiswa.getMinSemester(),
                        sisaKuota,
                        beasiswa.getKuota()
                )),
                buatBaris("Deskripsi", beasiswa.getDeskripsi()),
                buatBaris("Persyaratan", beasiswa.getPersyaratan()),
                buatBaris("Manfaat", beasiswa.getManfaat()),
                buatBaris("Periode", beasiswa.getPeriode()
                        + " (DL: " + beasiswa.getBatasPendaftaranFormatted() + ")"),
                buatBaris("Kontak", beasiswa.getKontak())
        );

        ScrollPane scroll = new ScrollPane(isi);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button tombolTutup = new Button("Tutup");
        tombolTutup.setOnAction(e -> dialog.close());

        boolean masihDibuka = beasiswa.isMasihDibuka(LocalDate.now());
        boolean bisaDaftar = sisaKuota > 0 && masihDibuka && !sudahTerdaftar && !adaAktifLain;
        String labelDaftar;
        if (sudahTerdaftar) {
            labelDaftar = "Sudah Terdaftar";
        } else if (adaAktifLain) {
            labelDaftar = "Sudah Daftar Beasiswa Lain";
        } else if (!masihDibuka) {
            labelDaftar = "Pendaftaran Ditutup";
        } else if (sisaKuota <= 0) {
            labelDaftar = "Kuota Penuh";
        } else {
            labelDaftar = "Daftar Beasiswa";
        }

        Button tombolDaftar = new Button(labelDaftar);
        tombolDaftar.setDisable(!bisaDaftar);
        tombolDaftar.setStyle(
                "-fx-background-color: " + (bisaDaftar ? "#1D7A46" : "#94A3B8") + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
        );
        tombolDaftar.setOnAction(e -> {
            dialog.close();
            if (onDaftar != null) {
                onDaftar.run();
            }
        });

        HBox footer = new HBox(10, tombolTutup, tombolDaftar);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(12, 18, 12, 18));

        VBox root = new VBox(scroll, footer);
        dialog.setScene(new Scene(root, DIALOG_WIDTH, DIALOG_HEIGHT));
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private VBox buatBaris(String judul, String isi) {
        Label labelJudul = new Label(judul + ":");
        labelJudul.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        labelJudul.setTextFill(Color.web(WARNA_UTAMA));

        Label labelIsi = new Label(isi);
        labelIsi.setFont(Font.font("Arial", 12));
        labelIsi.setWrapText(true);

        return new VBox(2, labelJudul, labelIsi);
    }
}
