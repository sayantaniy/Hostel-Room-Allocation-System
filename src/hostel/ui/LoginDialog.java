package hostel.ui;

import hostel.service.AuthService;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public final class LoginDialog {
    private LoginDialog() { }

    /** Shows the login prompt up to three times. */
    public static boolean authenticate(AuthService auth) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            JTextField user = new JTextField();
            JPasswordField pass = new JPasswordField();
            JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
            p.add(new JLabel("Warden username:"));
            p.add(user);
            p.add(new JLabel("Password:"));
            p.add(pass);
            int r = JOptionPane.showConfirmDialog(null, p, "Hostel Room Allocation - Login",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return false;
            if (auth.authenticate(user.getText().trim(), new String(pass.getPassword()))) return true;
            JOptionPane.showMessageDialog(null, "Invalid credentials (" + attempt + "/3).",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}
