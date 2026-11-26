package util;

import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Pola utama tugas ini:  DB di thread  ->  invokeLater  ->  UI
 *
 * Analogi restoran: GUI = pelayan (harus selalu siap melayani),
 * thread background = dapur. Pelayan titip pesanan ke dapur (submit),
 * dan saat masakan jadi, dapur memanggil pelayan untuk mengantar
 * ke meja (invokeLater).
 */
public class AsyncRunner {

    // Satu worker: query berjalan berurutan, jadi tidak saling tabrak.
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "db-worker");
        t.setDaemon(true);   // otomatis mati saat jendela ditutup
        return t;
    });

    private AsyncRunner() { }

    public static <T> void run(Callable<T> dbTask, Consumer<T> onSuccess, Consumer<Exception> onError) {
        POOL.submit(() -> {
            try {
                T result = dbTask.call();                                   // kerja berat, BUKAN di EDT
                SwingUtilities.invokeLater(() -> onSuccess.accept(result)); // balik ke EDT
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));        // error juga balik ke EDT
            }
        });
    }
}
