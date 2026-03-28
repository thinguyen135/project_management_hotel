package org.example.hotel;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.hotel.util.JpaUtil;
import org.example.hotel.view.MainFrame;

import javax.swing.*;
public class App {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatLightLaf()); }
        catch (Exception e) { e.printStackTrace(); }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    JpaUtil.shutdown();
                }
            });

            frame.setVisible(true);
        });
    }
}
