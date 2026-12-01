package com.kelompok2.ta.car_wash_pbo_c;

import carwash.logic.AppContext;
import carwash.ui.FormLogin;
import java.io.IOException;
import javax.swing.JOptionPane;

public class Car_wash_PBO_C {

    public static void main(String[] args) {
        try {
            AppContext.muat();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        java.awt.EventQueue.invokeLater(() -> new FormLogin().setVisible(true));
    }
}