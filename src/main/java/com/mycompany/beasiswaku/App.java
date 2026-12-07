package com.mycompany.beasiswaku;

import com.mycompany.beasiswaku.controller.BeasiswaController;
import com.mycompany.beasiswaku.model.BeasiswaService;
import com.mycompany.beasiswaku.view.BeasiswaView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Titik masuk utama aplikasi JavaFX BeasiswaKu yang merangkai lapisan Model,
 * View, dan Controller.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        BeasiswaService service = new BeasiswaService();
        BeasiswaView view = new BeasiswaView();
        view.bangunTampilan(stage);

        BeasiswaController controller = new BeasiswaController(service, view);
        controller.inisialisasi();
    }

    /**
     * Metode utama untuk meluncurkan aplikasi JavaFX.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}
