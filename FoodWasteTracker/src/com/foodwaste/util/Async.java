package com.foodwaste.util;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Pola wajib tugas:  klik -> disable tombol -> label "Saving…" -> DB di thread lain
 *                    -> SwingUtilities.invokeLater -> update GUI.
 */
public final class Async {
    private Async() { }

    public static <T> void run(JButton button, JLabel status, String busyText,
                               Callable<T> work, Consumer<T> onSuccess, String doneText) {
        // --- 1) Masih di Event Dispatch Thread (EDT): update GUI boleh langsung ---
        if (button != null) button.setEnabled(false);
        status.setForeground(UIManager.getColor("Label.foreground"));
        status.setText(busyText);

        // --- 2) Pekerjaan DB dijalankan di thread terpisah supaya GUI tidak freeze ---
        Thread worker = new Thread(() -> {
            try {
                int delay = DBConnection.demoDelayMs();
                if (delay > 0) Thread.sleep(delay);          // simulasi proses lambat (untuk demo)
                T result = work.call();                      // <-- DAO dipanggil di sini

                // --- 3) Kembali ke EDT lewat invokeLater untuk menyentuh komponen Swing ---
                SwingUtilities.invokeLater(() -> {
                    if (button != null) button.setEnabled(true);
                    status.setText(doneText);
                    if (onSuccess != null) onSuccess.accept(result);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    if (button != null) button.setEnabled(true);
                    status.setForeground(new Color(180, 0, 0));
                    status.setText("Error: " + ex.getMessage());
                });
            }
        }, "db-worker");
        worker.start();
    }
}
