package hostel;

import hostel.exception.HostelException;
import hostel.service.AuthService;
import hostel.service.HostelService;
import hostel.storage.FileStorage;
import hostel.ui.LoginDialog;
import hostel.ui.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the Hostel Room Allocation System. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // default look and feel is fine
            }
            try {
                FileStorage storage = new FileStorage("data");
                AuthService auth = new AuthService(storage);
                HostelService service = new HostelService(storage);
                boolean firstRun = !service.hasRoomData();
                service.load();
                if (firstRun) service.seedSampleRooms();
                if (LoginDialog.authenticate(auth)) new MainFrame(service).setVisible(true);
                else System.exit(0);
            } catch (HostelException | java.io.IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
