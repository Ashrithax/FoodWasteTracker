package com.foodwaste.util;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.util.concurrent.Callable;
import java.util.function.Consumer;





public final class Async {
    private Async() { }

    public static <T> void run(JButton button, JLabel status, String busyText,
                               Callable<T> work, Consumer<T> onSuccess, String doneText) {

        if (button != null) button.setEnabled(false);
        status.setForeground(UIManager.getColor("Label.foreground"));
        status.setText(busyText);


        Thread worker = new Thread(() -> {
            try {
                int delay = DBConnection.demoDelayMs();
                if (delay > 0) Thread.sleep(delay);
                T result = work.call();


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
