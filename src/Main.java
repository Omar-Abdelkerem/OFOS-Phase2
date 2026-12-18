import controller.AuthController;
import javax.swing.SwingUtilities;
import model.Database;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        Database.loadSeedData();
        final AuthController authController = new AuthController();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginFrame loginFrame = new LoginFrame(authController);
                loginFrame.setVisible(true);
            }
        });
    }
}
