package com.foodwaste;

import com.foodwaste.dao.BatchDAO;
import com.foodwaste.dao.InsufficientStockException;
import com.foodwaste.dao.UsageDAO;
import com.foodwaste.model.Batch;

/** Demo konsol tanpa GUI: membuktikan FEFO + commit + rollback. Jalankan setelah schema.sql di-import. */
public class DaoDemo {
    public static void main(String[] args) throws Exception {
        BatchDAO batches = new BatchDAO();
        UsageDAO usage = new UsageDAO();
        final int AYAM = 2;

        System.out.println("== Stok awal Ayam (urut FEFO) ==");
        print(batches);

        System.out.println("\n== Pakai 12 kg Ayam (COOKING): habiskan batch #1 (8 kg) lalu ambil 4 kg dari batch #2 ==");
        usage.useStock(AYAM, 12, "COOKING");
        print(batches);

        System.out.println("\n== Pakai 999 kg Ayam -> harus gagal & ROLLBACK ==");
        try {
            usage.useStock(AYAM, 999, "COOKING");
        } catch (InsufficientStockException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
        print(batches);
    }

    private static void print(BatchDAO dao) throws Exception {
        for (Batch b : dao.findAll()) {
            if (b.ingredientId() == 2) {
                System.out.printf("  batch #%d  sisa=%.1f %s  expired=%s%n", b.id(), b.qtyRemaining(), b.unit(), b.expiryDate());
            }
        }
    }
}
