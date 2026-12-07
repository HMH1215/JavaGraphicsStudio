
import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;

public class ToolPanel extends JPanel {

    private final DrawingPanel drawingPanel;

    private final JSlider redSlider =
        new JSlider(0, 255, 0);

    private final JSlider greenSlider =
        new JSlider(0, 255, 0);

    private final JSlider blueSlider =
        new JSlider(0, 255, 0);

    private final JSlider widthSlider =
        new JSlider(1, 30, 3);

    private boolean updatingColor = false;

    public ToolPanel(DrawingPanel drawingPanel) {
        this.drawingPanel = drawingPanel;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("绘图设置"));

        add(createToolButtons());
        add(createColorPanel());
        add(createWidthPanel());
        add(createTextPanel());
    }

    private JPanel createToolButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        ButtonGroup group = new ButtonGroup();

        addToolButton(panel, group, "画笔",
            DrawingPanel.Tool.BRUSH, true);

        addToolButton(panel, group, "直线",
            DrawingPanel.Tool.LINE, false);

        addToolButton(panel, group, "矩形",
            DrawingPanel.Tool.RECTANGLE, false);

        addToolButton(panel, group, "椭圆",
            DrawingPanel.Tool.ELLIPSE, false);

        JCheckBox filledBox = new JCheckBox("实心填充");

        filledBox.addActionListener(e ->
            drawingPanel.setFilled(filledBox.isSelected())
        );

        panel.add(filledBox);

        JButton clearButton = new JButton("清空画布");

        clearButton.addActionListener(e ->
            drawingPanel.clearCanvas()
        );

        panel.add(clearButton);

        return panel;
    }

    private void addToolButton(
            JPanel panel,
            ButtonGroup group,
            String name,
            DrawingPanel.Tool tool,
            boolean selected) {

        JToggleButton button = new JToggleButton(name);
        button.setSelected(selected);

        button.addActionListener(e ->
            drawingPanel.setTool(tool)
        );

        group.add(button);
        panel.add(button);
    }

    private JPanel createColorPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panel.setBorder(
            BorderFactory.createTitledBorder("RGB颜色调节")
        );

        addColorSlider(panel, "R", redSlider);
        addColorSlider(panel, "G", greenSlider);
        addColorSlider(panel, "B", blueSlider);

        JButton chooseButton = new JButton("选择颜色");

        chooseButton.addActionListener(e -> {
            Color color = JColorChooser.showDialog(
                this,
                "选择绘图颜色",
                getCurrentColor()
            );

            if (color != null) {
                updatingColor = true;

                redSlider.setValue(color.getRed());
                greenSlider.setValue(color.getGreen());
                blueSlider.setValue(color.getBlue());

                updatingColor = false;
                updateDrawingColor();
            }
        });

        panel.add(chooseButton);

        return panel;
    }

    private void addColorSlider(
            JPanel panel, String name, JSlider slider) {

        JPanel item = new JPanel();

        item.add(new JLabel(name));
        slider.setPreferredSize(new Dimension(120, 35));
        slider.setMajorTickSpacing(50);
        slider.setPaintTicks(true);

        slider.addChangeListener(e -> updateDrawingColor());

        item.add(slider);
        panel.add(item);
    }

    private Color getCurrentColor() {
        return new Color(
            redSlider.getValue(),
            greenSlider.getValue(),
            blueSlider.getValue()
        );
    }

    private void updateDrawingColor() {
        if (!updatingColor) {
            drawingPanel.setDrawingColor(getCurrentColor());
        }
    }

    private JPanel createWidthPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panel.setBorder(
            BorderFactory.createTitledBorder("画笔粗细")
        );

        widthSlider.setMajorTickSpacing(5);
        widthSlider.setPaintTicks(true);
        widthSlider.setPaintLabels(true);

        widthSlider.addChangeListener(e ->
            drawingPanel.setStrokeWidth(widthSlider.getValue())
        );

        panel.add(new JLabel("粗细："));
        panel.add(widthSlider);

        return panel;
    }

    private JPanel createTextPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panel.setBorder(
            BorderFactory.createTitledBorder("文字设置")
        );

        JTextField textField = new JTextField(12);

        String[] sizes = {
            "16", "20", "24", "28", "32", "40", "48", "60"
        };

        JComboBox<String> sizeBox =
            new JComboBox<>(sizes);

        sizeBox.setSelectedItem("24");

        String[] styles = {
            "普通", "粗体", "斜体", "粗斜体"
        };

        JComboBox<String> styleBox =
            new JComboBox<>(styles);

        JButton addTextButton = new JButton("添加文字");

        addTextButton.addActionListener(e -> {
            String text = textField.getText().trim();

            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "请先输入文字！"
                );
                return;
            }

            int style = Font.PLAIN;

            switch (styleBox.getSelectedIndex()) {
                case 1:
                    style = Font.BOLD;
                    break;
                case 2:
                    style = Font.ITALIC;
                    break;
                case 3:
                    style = Font.BOLD | Font.ITALIC;
                    break;
            }

            int size = Integer.parseInt(
                (String) sizeBox.getSelectedItem()
            );

            Font font = new Font("Dialog", style, size);

            drawingPanel.setDrawingColor(getCurrentColor());
            drawingPanel.setTextFont(font);
            drawingPanel.setPendingText(text);

            JOptionPane.showMessageDialog(
                this,
                "请在画布上点击需要放置文字的位置。"
            );
        });

        panel.add(new JLabel("文字："));
        panel.add(textField);

        panel.add(new JLabel("字号："));
        panel.add(sizeBox);

        panel.add(new JLabel("样式："));
        panel.add(styleBox);

        panel.add(addTextButton);

        return panel;
    }
}
