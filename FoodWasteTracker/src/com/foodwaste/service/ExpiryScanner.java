package com.foodwaste.service;

import com.foodwaste.dao.BatchDAO;
import com.foodwaste.dao.IngredientDAO;
import com.foodwaste.model.Batch;

import javax.swing.SwingUtilities;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;


public class ExpiryScanner {
    public static final int WARNING_DAYS = 3;

    public record Snapshot(int expired, int soon, int lowStock, List<Batch> alerts) { }

    private final BatchDAO batchDAO = new BatchDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "expiry-scanner");
        t.setDaemon(true);
        return t;
    });


    public Snapshot scanNow() throws SQLException {
        List<Batch> alerts = batchDAO.findAlerts(WARNING_DAYS);
        int expired = (int) alerts.stream().filter(b -> b.daysLeft() < 0).count();
        int low = (int) ingredientDAO.findAll().stream()
                .filter(i -> i.totalStock() < i.minStock()).count();
        return new Snapshot(expired, alerts.size() - expired, low, alerts);
    }

    public void start(int periodSeconds, Consumer<Snapshot> onResult, Consumer<Exception> onError) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                Snapshot s = scanNow();
                SwingUtilities.invokeLater(() -> onResult.accept(s));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        }, 0, periodSeconds, TimeUnit.SECONDS);
    }

    public void stop() { scheduler.shutdownNow(); }
}
