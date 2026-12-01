package carwash.ui;

import carwash.logic.Session;
import carwash.model.Role;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenuBar;

/** Navigasi kembali ke menu utama sesuai role pengguna yang sedang login. */
public final class Navigasi {
    private Navigasi() { }

    public static void tambahTombolMenuAwal(JFrame form) {
        JButton btnKembali = new JButton("Kembali ke Menu Awal");
        btnKembali.addActionListener(e -> {
            if (!Session.isLoggedIn()) {
                form.dispose();
                new FormLogin().setVisible(true);
                return;
            }

            JFrame menu = Session.getUser().getRole() == Role.MANAGER
                    ? new FormMenuManager() : new FormMenuKasir();
            menu.setVisible(true);
            form.dispose();
        });

        JMenuBar bar = new JMenuBar();
        bar.add(btnKembali);
        form.setJMenuBar(bar);
    }
}
