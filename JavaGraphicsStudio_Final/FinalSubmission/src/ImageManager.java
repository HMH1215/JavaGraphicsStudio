
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageManager {

    // 打开文件选择窗口并导入图片
    public static BufferedImage chooseAndLoadImage(Component parent) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("选择需要导入的图片");

        // 设置图片文件过滤器
        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "图片文件 (*.jpg, *.jpeg, *.png, *.bmp, *.gif)",
                        "jpg", "jpeg", "png", "bmp", "gif"
                );

        chooser.setFileFilter(filter);

        // 打开文件选择窗口
        int result = chooser.showOpenDialog(parent);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            try {

                BufferedImage image = ImageIO.read(file);

                if (image == null) {
                    JOptionPane.showMessageDialog(
                            parent,
                            "无法识别该图片格式！",
                            "导入失败",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return null;
                }

                JOptionPane.showMessageDialog(
                        parent,
                        "图片导入成功！\n" +
                        "文件名：" + file.getName() +
                        "\n图片宽度：" + image.getWidth() +
                        "\n图片高度：" + image.getHeight(),
                        "导入成功",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return image;

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                        parent,
                        "图片读取失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        return null;
    }
}
