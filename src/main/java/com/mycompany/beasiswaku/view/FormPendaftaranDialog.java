package com.mycompany.beasiswaku.view;

import com.mycompany.beasiswaku.model.AkunMahasiswa;
import com.mycompany.beasiswaku.model.Beasiswa;
import com.mycompany.beasiswaku.model.PendaftaranBeasiswa;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Jendela formulir pendaftaran sederhana untuk program beasiswa Ormawa/UKM Unila.
 */
public class FormPendaftaranDialog {

    /**
     * Kontrak callback untuk menyerahkan data formulir pendaftaran ke controller.
     */
    @FunctionalInterface
    public interface SubmitHandler {
        /**
         * Memproses data pendaftaran mahasiswa.
         *
         * @param namaMahasiswa   nama lengkap pendaftar
         * @param npm             NPM pendaftar
         * @param programStudi    program studi pendaftar
         * @param semester        semester aktif pendaftar
         * @param ipk             IPK pendaftar
         * @param kontakMahasiswa nomor HP atau email kampus
         * @param motivasi        motivasi mendaftar
         * @return objek {@link PendaftaranBeasiswa} yang berhasil tersimpan
         */
        PendaftaranBeasiswa submit(
                String namaMahasiswa,
                String npm,
                String programStudi,
                int semester,
                double ipk,
                String kontakMahasiswa,
                String motivasi
        );
    }

    private static final int DIALOG_WIDTH = 480;
    private static final int DIALOG_HEIGHT = 560;
    private static final String WARNA_UTAMA = "#12355B";

    /**
     * Menampilkan formulir pendaftaran untuk beasiswa tertentu.
     *
     * @param owner         jendela induk
     * @param beasiswa      beasiswa yang dipilih
     * @param akunAktif     akun mahasiswa yang sedang login (boleh {@code null})
     * @param submitHandler handler pengiriman data ke controller
     */
    public void tampilkan(
            Stage owner,
            Beasiswa beasiswa,
            AkunMahasiswa akunAktif,
            SubmitHandler submitHandler) {

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Daftar: " + beasiswa.getNama());

        TextField fieldNama = new TextField();
        TextField fieldNpm = new TextField();
        fieldNpm.setPromptText("Wajib 10 digit angka");
        TextField fieldProdi = new TextField();
        if (akunAktif != null) {
            fieldNama.setText(akunAktif.getNamaLengkap());
            fieldNpm.setText(akunAktif.getNpm());
            fieldProdi.setText(akunAktif.getProgramStudi());
        }

        TextField fieldSemester = new TextField();
        fieldSemester.setPromptText("Minimal semester " + beasiswa.getMinSemester());

        TextField fieldIpk = new TextField();
        fieldIpk.setPromptText(String.format("Minimal %.2f", beasiswa.getMinIpk()));

        TextField fieldKontak = new TextField();
        fieldKontak.setPromptText("No. HP / Email Unila");

        TextArea areaMotivasi = new TextArea();
        areaMotivasi.setPromptText("Alasan mendaftar beasiswa ini...");
        areaMotivasi.setPrefRowCount(3);
        areaMotivasi.setWrapText(true);

        Label judul = new Label(beasiswa.getNama());
        judul.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        judul.setTextFill(Color.web(WARNA_UTAMA));
        judul.setWrapText(true);

        VBox formBox = new VBox(
                10,
                judul,
                buatFieldGroup("Nama Lengkap", fieldNama),
                buatFieldGroup("NPM", fieldNpm),
                buatFieldGroup("Program Studi", fieldProdi),
                buatFieldGroup("Semester Aktif", fieldSemester),
                buatFieldGroup("IPK Terakhir", fieldIpk),
                buatFieldGroup("Kontak (HP/Email)", fieldKontak),
                buatFieldGroup("Motivasi Mendaftar", areaMotivasi)
        );
        formBox.setPadding(new Insets(18));

        ScrollPane scroll = new ScrollPane(formBox);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button tombolBatal = new Button("Batal");
        tombolBatal.setOnAction(e -> dialog.close());

        Button tombolKirim = new Button("Kirim Pendaftaran");
        tombolKirim.setStyle("-fx-background-color: #1D7A46; -fx-text-fill: white; -fx-font-weight: bold;");
        tombolKirim.setOnAction(e -> prosesSubmit(
                dialog,
                beasiswa,
                fieldNama,
                fieldNpm,
                fieldProdi,
                fieldSemester,
                fieldIpk,
                fieldKontak,
                areaMotivasi,
                submitHandler
        ));

        HBox footer = new HBox(10, tombolBatal, tombolKirim);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(12, 18, 12, 18));

        dialog.setScene(new Scene(new VBox(scroll, footer), DIALOG_WIDTH, DIALOG_HEIGHT));
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private void prosesSubmit(
            Stage dialog,
            Beasiswa beasiswa,
            TextField fieldNama,
            TextField fieldNpm,
            TextField fieldProdi,
            TextField fieldSemester,
            TextField fieldIpk,
            TextField fieldKontak,
            TextArea areaMotivasi,
            SubmitHandler submitHandler) {
        try {
            int semester = Integer.parseInt(fieldSemester.getText().trim());
            double ipk = Double.parseDouble(fieldIpk.getText().trim().replace(',', '.'));

            PendaftaranBeasiswa hasil = submitHandler.submit(
                    fieldNama.getText(),
                    fieldNpm.getText(),
                    fieldProdi.getText(),
                    semester,
                    ipk,
                    fieldKontak.getText(),
                    areaMotivasi.getText()
            );

            tampilkanAlert(
                    Alert.AlertType.INFORMATION,
                    "Pendaftaran Berhasil",
                    "Pendaftaran Terkirim (" + hasil.getIdPendaftaran() + ")",
                    "Anda terdaftar pada " + beasiswa.getNama() + "."
            );
            dialog.close();
        } catch (NumberFormatException ex) {
            tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Format Angka Salah",
                    "Periksa Semester dan IPK",
                    "Semester harus bilangan bulat dan IPK harus angka desimal (contoh: 3.50)."
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Pendaftaran Ditolak",
                    "Data Tidak Memenuhi Syarat",
                    ex.getMessage()
            );
        }
    }

    private VBox buatFieldGroup(String labelText, javafx.scene.Node inputNode) {
        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        return new VBox(3, label, inputNode);
    }

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String header, String konten) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(konten);
        alert.showAndWait();
    }
}
