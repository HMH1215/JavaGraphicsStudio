
import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class MainFrame extends JFrame {

    private DrawingPanel drawingPanel;
    private ToolPanel toolPanel;
    private JLabel statusLabel;

    public MainFrame() {

        setTitle("Java Graphics Studio - 图形绘制系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        drawingPanel = new DrawingPanel();
        toolPanel = new ToolPanel(drawingPanel);

        // 顶部标题栏
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 65, 90));

        JLabel title = new JLabel(
                "  Java Graphics Studio  |  图形绘制与图片处理系统",
                JLabel.LEFT
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        header.add(title, BorderLayout.CENTER);

        // 导入图片按钮
        JButton importButton = new JButton("导入图片");

        importButton.addActionListener(e -> {

            BufferedImage image =
                    ImageManager.chooseAndLoadImage(this);

            if (image != null) {
                drawingPanel.setImportedImage(image);
            }
        });

        // 开始裁剪按钮
        JButton startCropButton = new JButton("开始裁剪");

        startCropButton.addActionListener(e -> {

            drawingPanel.startCropMode();

            JOptionPane.showMessageDialog(
                    this,
                    "请在画布上按住鼠标左键拖动，框选需要保留的区域。",
                    "裁剪提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        // 应用裁剪按钮
        JButton applyCropButton = new JButton("应用裁剪");

        applyCropButton.addActionListener(e -> {

            boolean success = drawingPanel.applyCrop();

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "裁剪成功！",
                        "操作成功",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "请先框选需要保留的区域。",
                        "无法裁剪",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        // 撤销按钮
JButton undoButton = new JButton("撤销");

undoButton.addActionListener(e -> {
    boolean success = drawingPanel.undo();

    if (!success) {
        JOptionPane.showMessageDialog(
                this,
                "没有可以撤销的操作。",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
});

// 重做按钮
JButton redoButton = new JButton("重做");

redoButton.addActionListener(e -> {
    boolean success = drawingPanel.redo();

    if (!success) {
        JOptionPane.showMessageDialog(
                this,
                "没有可以重做的操作。",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
});

// 灰度滤镜
JButton grayButton = new JButton("灰度滤镜");
grayButton.addActionListener(e -> {
    drawingPanel.applyFilter("GRAY");
});

// 黑白滤镜
JButton blackWhiteButton = new JButton("黑白滤镜");
blackWhiteButton.addActionListener(e -> {
    drawingPanel.applyFilter("BLACK_WHITE");
});

// 复古滤镜
JButton sepiaButton = new JButton("复古滤镜");
sepiaButton.addActionListener(e -> {
    drawingPanel.applyFilter("SEPIA");
});

// 提亮滤镜
JButton brightnessButton = new JButton("提亮滤镜");
brightnessButton.addActionListener(e -> {
    drawingPanel.applyFilter("BRIGHTNESS");
});

// 放大按钮
JButton zoomInButton = new JButton("放大");
zoomInButton.addActionListener(e -> {
    drawingPanel.zoomIn();
});

// 缩小按钮
JButton zoomOutButton = new JButton("缩小");
zoomOutButton.addActionListener(e -> {
    drawingPanel.zoomOut();
});

// 左旋转按钮
JButton rotateLeftButton = new JButton("向左旋转");
rotateLeftButton.addActionListener(e -> {
    drawingPanel.rotateLeft();
});

// 右旋转按钮
JButton rotateRightButton = new JButton("向右旋转");
rotateRightButton.addActionListener(e -> {
    drawingPanel.rotateRight();
});

// 重置按钮
JButton resetTransformButton = new JButton("重置变换");
resetTransformButton.addActionListener(e -> {
    drawingPanel.resetTransform();
});


// 水平翻转按钮
JButton flipHorizontalButton = new JButton("水平翻转");

flipHorizontalButton.addActionListener(e -> {
    drawingPanel.flipHorizontal();
});

// 垂直翻转按钮
JButton flipVerticalButton = new JButton("垂直翻转");

flipVerticalButton.addActionListener(e -> {
    drawingPanel.flipVertical();
});

// 亮度与对比度调整按钮
JButton adjustmentButton = new JButton("亮度/对比度");

adjustmentButton.addActionListener(e -> {
    showAdjustmentDialog();
});


// 自定义分辨率导出按钮
JButton customExportButton = new JButton("自定义尺寸导出");

customExportButton.addActionListener(e -> {
    exportCustomSize();
});


// 文字水印按钮
JButton textWatermarkButton = new JButton("文字水印");

textWatermarkButton.addActionListener(e -> {
    showTextWatermarkDialog();
});

// 图片水印按钮
JButton imageWatermarkButton = new JButton("图片水印");

imageWatermarkButton.addActionListener(e -> {
    showImageWatermarkDialog();
});


        // 取消裁剪按钮
        JButton cancelCropButton = new JButton("取消裁剪");

        cancelCropButton.addActionListener(e -> {
            drawingPanel.cancelCrop();
        });

        // 保存图片按钮
        JButton saveButton = new JButton("保存图片");

        saveButton.addActionListener(e -> saveCanvasImage());

        // 设置按钮字体


JButton[] buttons = {
    importButton,

    // 裁剪功能
    startCropButton,
    applyCropButton,
    cancelCropButton,

    // 撤销与重做
    undoButton,
    redoButton,

    // 图片滤镜
    grayButton,
    blackWhiteButton,
    sepiaButton,
    brightnessButton,

    // 缩放与旋转
    zoomInButton,
    zoomOutButton,
    rotateLeftButton,
    rotateRightButton,
    resetTransformButton,

    // 图片翻转功能
    flipHorizontalButton,
    flipVerticalButton,

    // 图片调整
    adjustmentButton,

    // 自定义尺寸导出
    customExportButton,

    // 水印功能
    textWatermarkButton,
    imageWatermarkButton,

    // 保存图片
    saveButton
};


        for (JButton button : buttons) {
            button.setFont(new Font(
                    "Microsoft YaHei",
                    Font.PLAIN,
                    13
            ));
            button.setFocusPainted(false);
        }


        // 设置按钮字体和操作提示
        for (JButton button : buttons) {
            button.setFont(new Font(
                    "Microsoft YaHei",
                    Font.PLAIN,
                    13
            ));

            button.setFocusPainted(false);

            button.setToolTipText(
                    "点击执行：" + button.getText()
            );

            // 鼠标悬停时更新底部状态栏
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    statusLabel.setText(
                            "功能提示：" + button.getText()
                    );
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    statusLabel.setText("就绪 | Java Graphics Studio");
                }
            });
        }

        // 创建功能分类标签页
        JTabbedPane featureTabs = new JTabbedPane();

        featureTabs.addTab("文件", createButtonGroup(
                importButton,
                customExportButton,
                saveButton
        ));

        featureTabs.addTab("编辑", createButtonGroup(
                undoButton,
                redoButton
        ));

        featureTabs.addTab("裁剪", createButtonGroup(
                startCropButton,
                applyCropButton,
                cancelCropButton
        ));

        featureTabs.addTab("滤镜与调整", createButtonGroup(
                grayButton,
                blackWhiteButton,
                sepiaButton,
                brightnessButton,
                adjustmentButton
        ));

        featureTabs.addTab("图片变换", createButtonGroup(
                zoomInButton,
                zoomOutButton,
                rotateLeftButton,
                rotateRightButton,
                resetTransformButton,
                flipHorizontalButton,
                flipVerticalButton
        ));

        featureTabs.addTab("水印", createButtonGroup(
                textWatermarkButton,
                imageWatermarkButton
        ));

        // 设置标题栏
        header.add(title, BorderLayout.CENTER);
        header.setPreferredSize(new Dimension(1200, 55));

        // 顶部工具区域
        JPanel topPanel = new JPanel();

        topPanel.setLayout(new BoxLayout(
                topPanel,
                BoxLayout.Y_AXIS
        ));

        topPanel.add(header);
        topPanel.add(featureTabs);
        topPanel.add(toolPanel);

        // 画布滚动区域
        JScrollPane scrollPane =
                new JScrollPane(drawingPanel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // 创建底部状态栏
statusLabel = new JLabel(
        "就绪 | Java Graphics Studio"
);

statusLabel.setFont(new Font(
        "Microsoft YaHei",
        Font.PLAIN,
        12
));

statusLabel.setBorder(
        BorderFactory.createEmptyBorder(5, 12, 5, 12)
);

JPanel statusBar = new JPanel(
        new BorderLayout()
);

statusBar.add(statusLabel, BorderLayout.WEST);

statusBar.setBorder(
        BorderFactory.createMatteBorder(
                1, 0, 0, 0, Color.LIGHT_GRAY
        )
);

add(statusBar, BorderLayout.SOUTH);

        // 设置软件菜单栏
        setJMenuBar(createMenuBar());

        setSize(1250, 850);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        // Ctrl + Z 撤销
getRootPane().getInputMap(
        JComponent.WHEN_IN_FOCUSED_WINDOW
).put(
        KeyStroke.getKeyStroke("control Z"),
        "undo"
);

getRootPane().getActionMap().put(
        "undo",
        new AbstractAction() {
            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {
                drawingPanel.undo();
            }
        }
);

// Ctrl + Y 重做
getRootPane().getInputMap(
        JComponent.WHEN_IN_FOCUSED_WINDOW
).put(
        KeyStroke.getKeyStroke("control Y"),
        "redo"
);

getRootPane().getActionMap().put(
        "redo",
        new AbstractAction() {
            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {
                drawingPanel.redo();
            }
        }
);

        setVisible(true);
    }

    // 保存画布图片
    private void saveCanvasImage() {

        BufferedImage image =
                drawingPanel.createCanvasImage();

        if (image == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "当前画布无法生成图片。",
                    "保存失败",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("保存画布图片");

        chooser.setSelectedFile(
                new File("MyDrawing.png")
        );

        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "PNG 图片 (*.png)",
                        "png"
                )
        );

        chooser.addChoosableFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "JPG 图片 (*.jpg, *.jpeg)",
                        "jpg",
                        "jpeg"
                )
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        String fileName = file.getName().toLowerCase();

        String format;

        if (fileName.endsWith(".jpg")
                || fileName.endsWith(".jpeg")) {

            format = "jpg";

        } else if (fileName.endsWith(".png")) {

            format = "png";

        } else {

            format = chooser.getFileFilter().getDescription()
                    .startsWith("JPG") ? "jpg" : "png";

            file = new File(
                    file.getAbsolutePath() + "." + format
            );
        }

        try {

            BufferedImage outputImage = image;

            // JPG 不支持透明背景，转换为白色背景
            if (format.equals("jpg")) {

                outputImage = new BufferedImage(
                        image.getWidth(),
                        image.getHeight(),
                        BufferedImage.TYPE_INT_RGB
                );

                Graphics2D g2 = outputImage.createGraphics();

                g2.setColor(Color.WHITE);
                g2.fillRect(
                        0,
                        0,
                        image.getWidth(),
                        image.getHeight()
                );

                g2.drawImage(image, 0, 0, null);
                g2.dispose();
            }

            boolean written = ImageIO.write(
                    outputImage,
                    format,
                    file
            );

            if (written) {

                JOptionPane.showMessageDialog(
                        this,
                        "图片保存成功！\n保存位置：\n"
                                + file.getAbsolutePath(),
                        "保存成功",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "当前格式暂时无法保存。",
                        "保存失败",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "保存图片时发生错误："
                            + ex.getMessage(),
                    "保存失败",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

private void showAdjustmentDialog() {

    // 保存调整前的画布
    boolean started = drawingPanel.beginImageAdjustment();

    if (!started) {
        JOptionPane.showMessageDialog(
                this,
                "当前没有可调整的画布内容。",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
        );
        return;
    }

    // 亮度滑块：-100 到 100
    JSlider brightnessSlider = new JSlider(-100, 100, 0);

    // 对比度滑块：-100 到 100
    JSlider contrastSlider = new JSlider(-100, 100, 0);

    brightnessSlider.setMajorTickSpacing(50);
    brightnessSlider.setMinorTickSpacing(10);
    brightnessSlider.setPaintTicks(true);
    brightnessSlider.setPaintLabels(true);

    contrastSlider.setMajorTickSpacing(50);
    contrastSlider.setMinorTickSpacing(10);
    contrastSlider.setPaintTicks(true);
    contrastSlider.setPaintLabels(true);

    JPanel panel = new JPanel(new GridLayout(4, 1, 5, 8));

    panel.add(new JLabel("亮度调节："));
    panel.add(brightnessSlider);
    panel.add(new JLabel("对比度调节："));
    panel.add(contrastSlider);

    // 拖动任意滑块时，实时预览
    javax.swing.event.ChangeListener previewListener = e -> {
        drawingPanel.previewImageAdjustment(
                brightnessSlider.getValue(),
                contrastSlider.getValue()
        );
    };

    brightnessSlider.addChangeListener(previewListener);
    contrastSlider.addChangeListener(previewListener);

    int choice = JOptionPane.showConfirmDialog(
            this,
            panel,
            "图片亮度与对比度调整",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (choice == JOptionPane.OK_OPTION) {
        // 确认应用
        drawingPanel.finishImageAdjustment();
    } else {
        // 取消并恢复原来的画布
        drawingPanel.cancelImageAdjustment();
    }
}


/**
 * 自定义分辨率导出
 */
private void exportCustomSize() {

    // 输入目标宽度
    String widthText = JOptionPane.showInputDialog(
            this,
            "请输入导出图片的宽度（像素）：",
            "1920"
    );

    if (widthText == null) {
        return;
    }

    // 输入目标高度
    String heightText = JOptionPane.showInputDialog(
            this,
            "请输入导出图片的高度（像素）：",
            "1080"
    );

    if (heightText == null) {
        return;
    }

    int width;
    int height;

    try {
        width = Integer.parseInt(widthText.trim());
        height = Integer.parseInt(heightText.trim());

        if (width <= 0 || height <= 0
                || width > 10000 || height > 10000) {
            JOptionPane.showMessageDialog(
                    this,
                    "宽度和高度必须在1到10000之间。",
                    "输入错误",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
                this,
                "请输入有效的整数。",
                "输入错误",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // 生成指定尺寸的图片
    java.awt.image.BufferedImage image;

    try {
        image = drawingPanel.createResizedCanvasImage(width, height);
    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "导出失败",
                JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    if (image == null) {
        JOptionPane.showMessageDialog(
                this,
                "当前没有可导出的画布内容。",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
        );
        return;
    }

    // 选择保存位置
    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("保存自定义尺寸图片");
    chooser.setSelectedFile(
            new java.io.File("custom_export.png")
    );

    int choice = chooser.showSaveDialog(this);

    if (choice != JFileChooser.APPROVE_OPTION) {
        return;
    }

    java.io.File file = chooser.getSelectedFile();

    // 自动补充PNG扩展名
    if (!file.getName().toLowerCase().endsWith(".png")) {
        file = new java.io.File(
                file.getParentFile(),
                file.getName() + ".png"
        );
    }

    // 保存PNG图片
    try {
        javax.imageio.ImageIO.write(image, "png", file);

        JOptionPane.showMessageDialog(
                this,
                "图片导出成功！\n"
                        + "尺寸：" + width + " × " + height
                        + "\n保存位置：" + file.getAbsolutePath(),
                "导出成功",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (java.io.IOException ex) {
        JOptionPane.showMessageDialog(
                this,
                "图片保存失败：" + ex.getMessage(),
                "导出失败",
                JOptionPane.ERROR_MESSAGE
        );
    }
}


/**
 * 文字水印设置窗口
 */
private void showTextWatermarkDialog() {

    JTextField textField = new JTextField("版权所有");

    JSlider sizeSlider = new JSlider(12, 100, 32);
    JSlider opacitySlider = new JSlider(10, 100, 60);

    sizeSlider.setMajorTickSpacing(20);
    sizeSlider.setPaintTicks(true);
    sizeSlider.setPaintLabels(true);

    opacitySlider.setMajorTickSpacing(20);
    opacitySlider.setPaintTicks(true);
    opacitySlider.setPaintLabels(true);

    JComboBox<String> positionBox = new JComboBox<>(
            new String[]{"左上", "右上", "左下", "右下", "居中"}
    );

    String[] colors = {"白色", "黑色", "红色", "蓝色"};

    JComboBox<String> colorBox = new JComboBox<>(colors);

    JPanel panel = new JPanel(new GridLayout(10, 1, 5, 5));

    panel.add(new JLabel("水印文字："));
    panel.add(textField);

    panel.add(new JLabel("文字大小："));
    panel.add(sizeSlider);

    panel.add(new JLabel("透明度："));
    panel.add(opacitySlider);

    panel.add(new JLabel("水印位置："));
    panel.add(positionBox);

    panel.add(new JLabel("文字颜色："));
    panel.add(colorBox);

    int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "文字水印设置",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
        return;
    }

    Color selectedColor;

    switch ((String) colorBox.getSelectedItem()) {
        case "黑色":
            selectedColor = Color.BLACK;
            break;
        case "红色":
            selectedColor = Color.RED;
            break;
        case "蓝色":
            selectedColor = Color.BLUE;
            break;
        default:
            selectedColor = Color.WHITE;
            break;
    }

    drawingPanel.addTextWatermark(
            textField.getText(),
            sizeSlider.getValue(),
            opacitySlider.getValue(),
            selectedColor,
            (String) positionBox.getSelectedItem()
    );
}

/**
 * 图片水印选择窗口
 */
private void showImageWatermarkDialog() {

    JFileChooser chooser = new JFileChooser();

    chooser.setDialogTitle("选择水印图片");

    int result = chooser.showOpenDialog(this);

    if (result != JFileChooser.APPROVE_OPTION) {
        return;
    }

    try {

        java.awt.image.BufferedImage watermark =
                javax.imageio.ImageIO.read(
                        chooser.getSelectedFile()
                );

        if (watermark == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "无法读取该图片，请选择有效的 PNG 或 JPG 图片。",
                    "图片错误",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String[] positions = {
                "左上", "右上", "左下", "右下", "居中"
        };

        String position = (String) JOptionPane.showInputDialog(
                this,
                "请选择图片水印的位置：",
                "水印位置",
                JOptionPane.PLAIN_MESSAGE,
                null,
                positions,
                "右下"
        );

        if (position == null) {
            return;
        }

        String opacityText = JOptionPane.showInputDialog(
                this,
                "请输入水印透明度（10-100）：",
                "60"
        );

        if (opacityText == null) {
            return;
        }

        int opacity = Integer.parseInt(opacityText.trim());

        if (opacity < 10 || opacity > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "透明度必须在10到100之间。",
                    "输入错误",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        drawingPanel.addImageWatermark(
                watermark,
                opacity,
                position
        );

        JOptionPane.showMessageDialog(
                this,
                "图片水印添加成功！",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException ex) {

        JOptionPane.showMessageDialog(
                this,
                "透明度请输入有效的整数。",
                "输入错误",
                JOptionPane.WARNING_MESSAGE
        );

    } catch (java.io.IOException ex) {

        JOptionPane.showMessageDialog(
                this,
                "读取水印图片失败：" + ex.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE
        );
    }
}


/**
 * 创建软件菜单栏
 */
private JMenuBar createMenuBar() {

    JMenuBar menuBar = new JMenuBar();

    // 文件菜单
    JMenu fileMenu = new JMenu("文件");

    fileMenu.add(createMenuItem("导入图片", () -> {
        BufferedImage image =
                ImageManager.chooseAndLoadImage(this);

        if (image != null) {
            drawingPanel.setImportedImage(image);
            statusLabel.setText("已导入图片");
        }
    }));

    fileMenu.add(createMenuItem("保存图片", () -> {
        saveCanvasImage();
        statusLabel.setText("执行图片保存操作");
    }));

    fileMenu.add(createMenuItem("自定义尺寸导出", () -> {
        exportCustomSize();
        statusLabel.setText("执行自定义尺寸导出");
    }));

    fileMenu.addSeparator();

    fileMenu.add(createMenuItem("退出软件", () -> {
        dispose();
    }));

    // 编辑菜单
    JMenu editMenu = new JMenu("编辑");

    editMenu.add(createMenuItem("撤销 Ctrl+Z", () -> {
        drawingPanel.undo();
        statusLabel.setText("已执行撤销操作");
    }));

    editMenu.add(createMenuItem("重做 Ctrl+Y", () -> {
        drawingPanel.redo();
        statusLabel.setText("已执行重做操作");
    }));

    // 图片处理菜单
    JMenu imageMenu = new JMenu("图片处理");

    imageMenu.add(createMenuItem("灰度滤镜", () -> {
        drawingPanel.applyFilter("GRAY");
        statusLabel.setText("已应用灰度滤镜");
    }));

    imageMenu.add(createMenuItem("黑白滤镜", () -> {
        drawingPanel.applyFilter("BLACK_WHITE");
        statusLabel.setText("已应用黑白滤镜");
    }));

    imageMenu.add(createMenuItem("复古滤镜", () -> {
        drawingPanel.applyFilter("SEPIA");
        statusLabel.setText("已应用复古滤镜");
    }));

    imageMenu.add(createMenuItem("提亮滤镜", () -> {
        drawingPanel.applyFilter("BRIGHTNESS");
        statusLabel.setText("已应用提亮滤镜");
    }));

    imageMenu.add(createMenuItem("亮度与对比度", () -> {
        showAdjustmentDialog();
    }));

    menuBar.add(fileMenu);
    menuBar.add(editMenu);
    menuBar.add(imageMenu);

    return menuBar;
}

/**
 * 创建菜单项目
 */
private JMenuItem createMenuItem(
        String name,
        Runnable action) {

    JMenuItem item = new JMenuItem(name);

    item.addActionListener(e -> action.run());

    return item;
}

/**
 * 创建功能按钮分组
 */
private JPanel createButtonGroup(JButton... buttons) {

    JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 5)
    );

    for (JButton button : buttons) {
        panel.add(button);
    }

    return panel;
}

}
