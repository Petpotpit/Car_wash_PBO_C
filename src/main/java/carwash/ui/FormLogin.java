package carwash.ui;

import carwash.exception.InputTidakValidException;
import carwash.exception.LoginGagalException;
import carwash.logic.AppContext;
import carwash.logic.AuthService;
import carwash.logic.Session;
import carwash.model.Role;
import carwash.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class FormLogin extends JFrame {

    private static final Color PRIMARY = new Color(0x1E88E5);
    private static final Color PRIMARY_DARK = new Color(0x0D47A1);
    private static final Color TEXT_DARK = new Color(0x263238);
    private static final Color TEXT_GRAY = new Color(0x78909C);

    private final AuthService authService = AppContext.get().getAuth();

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JCheckBox chkLihat = new JCheckBox("Tampilkan password");
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnMasuk = new JButton("Masuk");

    public FormLogin() {
        setTitle("Login - Car Wash");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buatPanelKiri());
        root.add(buatPanelKanan());
        setContentPane(root);
        getRootPane().setDefaultButton(btnMasuk); // Enter = Masuk
    }

    private JPanel buatPanelKiri() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), PRIMARY_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // dekorasi lingkaran
                g2.setColor(new Color(255, 255, 255, 25));
                g2.fillOval(-60, getHeight() - 160, 240, 240);
                g2.fillOval(getWidth() - 120, -80, 220, 220);
                g2.dispose();
            }
        };
        p.setOpaque(false);

        JLabel ikon = new JLabel("\uD83D\uDE97", SwingConstants.CENTER); // emoji mobil
        ikon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        ikon.setForeground(Color.WHITE);

        JLabel judul = new JLabel("CAR WASH", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 34));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Sistem Kasir & Manajemen Cuci Mobil", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(new Color(255, 255, 255, 210));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE;
        c.insets = new Insets(4, 0, 4, 0);
        p.add(ikon, c);
        p.add(judul, c);
        p.add(sub, c);
        return p;
    }

    private JPanel buatPanelKanan() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(50, 50, 50, 50));

        JLabel judul = new JLabel("Selamat Datang");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 26));
        judul.setForeground(TEXT_DARK);

        JLabel sub = new JLabel("Silakan masuk untuk melanjutkan");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_GRAY);

        styleField(txtUsername);
        styleField(txtPassword);
        txtUsername.putClientProperty("JTextField.placeholderText", "Masukkan username");
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan password");

        chkLihat.setBackground(Color.WHITE);
        chkLihat.setForeground(TEXT_GRAY);
        chkLihat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkLihat.setFocusPainted(false);
        final char echoDefault = txtPassword.getEchoChar();
        chkLihat.addActionListener(e ->
            txtPassword.setEchoChar(chkLihat.isSelected() ? (char) 0 : echoDefault));

        lblError.setForeground(new Color(0xD32F2F));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnMasuk.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnMasuk.setBackground(PRIMARY);
        btnMasuk.setForeground(Color.WHITE);
        btnMasuk.setOpaque(true);
        btnMasuk.setBorderPainted(false);
        btnMasuk.setFocusPainted(false);
        btnMasuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMasuk.putClientProperty("JButton.buttonType", "roundRect");
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnMasuk.setPreferredSize(new Dimension(100, 44));
        btnMasuk.addActionListener(e -> prosesLogin());

        for (JComponent comp : new JComponent[]{judul, sub, txtUsername, txtPassword, chkLihat, lblError, btnMasuk}) {
            comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        p.add(judul);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(28));
        p.add(buatLabel("Username"));
        p.add(Box.createVerticalStrut(6));
        p.add(txtUsername);
        p.add(Box.createVerticalStrut(16));
        p.add(buatLabel("Password"));
        p.add(Box.createVerticalStrut(6));
        p.add(txtPassword);
        p.add(Box.createVerticalStrut(8));
        p.add(chkLihat);
        p.add(Box.createVerticalStrut(6));
        p.add(lblError);
        p.add(Box.createVerticalStrut(10));
        p.add(btnMasuk);
        return p;
    }

    private JLabel buatLabel(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setPreferredSize(new Dimension(100, 40));
    }

    private void prosesLogin() {
        try {
            String u = txtUsername.getText().trim();
            String p = new String(txtPassword.getPassword());

            User user = authService.login(u, p);
            Session.setUser(user);
            lblError.setText(" ");

            if (user.getRole() == Role.MANAGER) {
                new FormMenuManager().setVisible(true);
            } else {
                new FormMenuKasir().setVisible(true);
            }
            dispose();
        } catch (InputTidakValidException | LoginGagalException e) {
            lblError.setText(e.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new FormLogin().setVisible(true));
    }
}