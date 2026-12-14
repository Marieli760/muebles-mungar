import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import mungar.ui.Login;
import mungar.ui.SplashLogo;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setup();
                UIManager.put("Button.arc", 12);
                UIManager.put("Component.arc", 10);
                UIManager.put("TextComponent.arc", 10);
            } catch (Exception ignored) {
            }

            SplashLogo splash = new SplashLogo(() -> new Login().setVisible(true));
            splash.setVisible(true);
        });
    }
}