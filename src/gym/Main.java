package gym;
import gym.controller.MemberController;
import gym.view.MainFrame;
import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                MemberController controller = new MemberController();
                controller.start();
                new MainFrame(controller).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not load data: " + e.getMessage());
            }
        });
    }
}
