package com.foodwaste;

import com.foodwaste.ui.MainFrame;

import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException ex) {
            System.err.println("Nimbus look and feel tidak tersedia: " + ex.getMessage());
        }
        UIManager.put("control", new Color(245, 245, 247));
        UIManager.put("nimbusBase", new Color(0, 122, 255));
        UIManager.put("nimbusBlueGrey", new Color(229, 229, 234));
        UIManager.put("nimbusLightBackground", Color.WHITE);
        UIManager.put("nimbusFocus", new Color(0, 122, 255));
        UIManager.put("TabbedPane.background", new Color(245, 245, 247));
        UIManager.put("TabbedPane.foreground", new Color(28, 28, 30));
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.background", Color.WHITE);
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

