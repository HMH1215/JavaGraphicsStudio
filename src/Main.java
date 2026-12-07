
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        // 在事件调度线程中启动程序
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

    }
}
