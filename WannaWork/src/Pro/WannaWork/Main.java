package Pro.WannaWork;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Load data first
        DataStore.loadAll();

        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to set system look and feel: " + e.getMessage());
        }

        // Launch UI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                new WannaWorkUI().launch();
            } catch (Exception e) {
                System.err.println("Failed to launch UI: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Failed to start application: " + e.getMessage(), 
                    "Startup Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        // Save on JVM exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DataStore.saveAll();
            System.out.println("Data saved on exit.");
        }));
    }
}