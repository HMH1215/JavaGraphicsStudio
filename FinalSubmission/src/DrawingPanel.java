
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DrawingPanel extends JPanel {

    public enum Tool {
        BRUSH, LINE, RECTANGLE, ELLIPSE, TEXT
    }

    private static class DrawItem {
        Shape shape;
        Color color;
        float strokeWidth;
        boolean filled;
        String text;
        Font font;
        int x, y;

        DrawItem(Shape shape, Color color,
                 float strokeWidth, boolean filled) {
            this.shape = shape;
            this.color = color;
            this.strokeWidth = strokeWidth;
            this.filled = filled;
        }

        DrawItem(String text, int x, int y,
                 Color color, Font font) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
            this.font = font;
        }
    }

    private final List<DrawItem> items = new ArrayList<>();

    private BufferedImage importedImage;

    // 保存亮度和对比度调整前的原始画布
    private BufferedImage adjustmentOriginal;

    // 画布缩放和旋转参数
    private double canvasScale = 1.0;
    private int canvasRotation = 0;

    private Tool currentTool = Tool.BRUSH;
    private Color drawingColor = Color.BLACK;
    private float strokeWidth = 3.0f;
    private boolean filled = false;

    private int startX, startY;
    private Shape previewShape;
    private Path2D currentPath;

    private String pendingText = "";

    private Font textFont =
            new Font("Microsoft YaHei", Font.PLAIN, 24);

    // 裁剪功能相关变量
    private boolean cropMode = false;
    private int cropStartX, cropStartY;
    private Rectangle cropRectangle;

    // 撤销与重做历史记录
    private final List<BufferedImage> history = new ArrayList<>();

    // 当前历史记录的位置
    private int historyIndex = -1;

    // 最多保存50个历史状态
    private static final int MAX_HISTORY = 50;

    public DrawingPanel() {

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 600));

        MouseAdapter mouseHandler = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                startX = e.getX();
                startY = e.getY();

                // 裁剪模式：记录框选起点
                if (cropMode) {
                    cropStartX = e.getX();
                    cropStartY = e.getY();
                    cropRectangle = new Rectangle(
                            cropStartX, cropStartY, 0, 0
                    );
                    repaint();
                    return;
                }

                // 文字绘制
                if (currentTool == Tool.TEXT) {

                    if (!pendingText.isEmpty()) {
                        items.add(new DrawItem(
                                pendingText,
                                startX,
                                startY,
                                drawingColor,
                                textFont
                ));

                pendingText = "";
                repaint();
                saveHistory();
                    }

                    return;
                }

                // 自由画笔
                if (currentTool == Tool.BRUSH) {
                    currentPath = new Path2D.Double();
                    currentPath.moveTo(startX, startY);
                    previewShape = currentPath;
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {

                int x = e.getX();
                int y = e.getY();

                // 裁剪模式：更新选择框
                if (cropMode) {
                    cropRectangle = makeRectangle(
                            cropStartX,
                            cropStartY,
                            x,
                            y
                    );
                    repaint();
                    return;
                }

                if (currentTool == Tool.BRUSH
                        && currentPath != null) {

                    currentPath.lineTo(x, y);
                    previewShape = currentPath;

                } else {
                    previewShape = createShape(
                            startX, startY, x, y
                    );
                }

                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                // 裁剪模式：确定选择框
                if (cropMode) {
                    cropRectangle = makeRectangle(
                            cropStartX,
                            cropStartY,
                            e.getX(),
                            e.getY()
                    );
                    repaint();
                    return;
                }

                if (currentTool != Tool.TEXT) {

                    Shape shape;

                    if (currentTool == Tool.BRUSH) {
                        shape = currentPath;
                    } else {
                        shape = createShape(
                                startX,
                                startY,
                                e.getX(),
                                e.getY()
                        );
                    }

                    if (shape != null) {
                        items.add(new DrawItem(
                                shape,
                                drawingColor,
                                strokeWidth,
                                filled
                        ));
                        saveHistory();
                    }
                }

                currentPath = null;
                previewShape = null;
                repaint();
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        // 保存程序刚启动时的空白画布
        saveHistory();
    }

    // 创建标准矩形，兼容任意拖动方向
    private Rectangle makeRectangle(
            int x1, int y1, int x2, int y2) {

        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        return new Rectangle(x, y, width, height);
    }

    // 导入图片
    public void setImportedImage(BufferedImage image) {
    importedImage = image;

    canvasScale = 1.0;
    canvasRotation = 0;

    repaint();
    saveHistory();
}

    // 创建图形
    private Shape createShape(
            int x1, int y1, int x2, int y2) {

        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);

        int w = Math.abs(x2 - x1);
        int h = Math.abs(y2 - y1);

        switch (currentTool) {

            case LINE:
                return new Line2D.Double(
                        x1, y1, x2, y2
                );

            case RECTANGLE:
                return new Rectangle2D.Double(
                        x, y, w, h
                );

            case ELLIPSE:
                return new Ellipse2D.Double(
                        x, y, w, h
                );

            default:
                return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // 绘制图片和已有图形
        paintCanvasContent(g2);

        // 绘制正在拖动的图形预览
        if (!cropMode && previewShape != null) {

            DrawItem preview = new DrawItem(
                    previewShape,
                    drawingColor,
                    strokeWidth,
                    filled
            );

            drawItem(g2, preview);
        }

        // 绘制裁剪选择框
        if (cropMode && cropRectangle != null
                && cropRectangle.width > 0
                && cropRectangle.height > 0) {

            g2.setColor(new Color(30, 120, 255, 45));
            g2.fill(cropRectangle);

            g2.setColor(new Color(30, 100, 230));
            g2.setStroke(new BasicStroke(
                    2,
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER,
                    10,
                    new float[]{8, 5},
                    0
            ));

            g2.draw(cropRectangle);
        }

        g2.dispose();
    }

    // 绘制图片和所有已经完成的图形

// 绘制图片和所有已经完成的图形
private void paintCanvasContent(Graphics2D g2) {

    // 创建独立画笔，避免影响其他绘制内容
    Graphics2D content = (Graphics2D) g2.create();

    // 设置变换中心为画布中心
    double centerX = getWidth() / 2.0;
    double centerY = getHeight() / 2.0;

    // 执行旋转和缩放
    content.translate(centerX, centerY);
    content.rotate(Math.toRadians(canvasRotation));
    content.scale(canvasScale, canvasScale);
    content.translate(-centerX, -centerY);

    // 绘制导入的图片
    if (importedImage != null) {

        int imageWidth = importedImage.getWidth();
        int imageHeight = importedImage.getHeight();

        double scaleX = (double) getWidth() / imageWidth;
        double scaleY = (double) getHeight() / imageHeight;

        double scale = Math.min(scaleX, scaleY);

        int drawWidth = (int) (imageWidth * scale);
        int drawHeight = (int) (imageHeight * scale);

        int drawX = (getWidth() - drawWidth) / 2;
        int drawY = (getHeight() - drawHeight) / 2;

        content.drawImage(
                importedImage,
                drawX,
                drawY,
                drawWidth,
                drawHeight,
                this
        );
    }

    // 绘制已经完成的图形和文字
    for (DrawItem item : items) {
        drawItem(content, item);
    }

    content.dispose();
}


    // 绘制单个图形或文字
    private void drawItem(Graphics2D g2, DrawItem item) {

        g2.setColor(item.color);

        if (item.text != null) {

            g2.setFont(item.font);
            g2.drawString(
                    item.text,
                    item.x,
                    item.y
            );

            return;
        }

        g2.setStroke(new BasicStroke(
                item.strokeWidth,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        if (item.filled
                && !(item.shape instanceof Line2D)
                && !(item.shape instanceof Path2D)) {

            g2.fill(item.shape);

        } else {
            g2.draw(item.shape);
        }
    }

    // 开始裁剪
    public void startCropMode() {
        cropMode = true;
        cropRectangle = null;
        previewShape = null;
        currentPath = null;
        repaint();
    }

    // 应用裁剪
    public boolean applyCrop() {

        if (!cropMode || cropRectangle == null
                || cropRectangle.width < 5
                || cropRectangle.height < 5) {

            return false;
        }

        int x = Math.max(0, cropRectangle.x);
        int y = Math.max(0, cropRectangle.y);

        int right = Math.min(
                getWidth(),
                cropRectangle.x + cropRectangle.width
        );

        int bottom = Math.min(
                getHeight(),
                cropRectangle.y + cropRectangle.height
        );

        int width = right - x;
        int height = bottom - y;

        if (width < 5 || height < 5) {
            return false;
        }

        // 将当前画布内容绘制到临时图片
        BufferedImage fullImage = new BufferedImage(
                getWidth(),
                getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D imageGraphics = fullImage.createGraphics();

        imageGraphics.setColor(Color.WHITE);
        imageGraphics.fillRect(
                0, 0, getWidth(), getHeight()
        );

        imageGraphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        paintCanvasContent(imageGraphics);
        imageGraphics.dispose();

        // 截取选中的区域
        BufferedImage croppedImage =
                fullImage.getSubimage(
                        x, y, width, height
                );

        // 复制裁剪结果，避免依赖临时图片
        BufferedImage result = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D resultGraphics = result.createGraphics();
        resultGraphics.drawImage(
                croppedImage, 0, 0, null
        );
        resultGraphics.dispose();

        // 裁剪结果作为新的画布图片
        importedImage = result;

        canvasScale = 1.0;
        canvasRotation = 0;

        // 原有绘图内容已经合并进裁剪图片
        items.clear();

        previewShape = null;
        currentPath = null;
        cropRectangle = null;
        cropMode = false;

        repaint();
        saveHistory();

        return true;
    }

    // 取消裁剪
    public void cancelCrop() {
        cropMode = false;
        cropRectangle = null;
        repaint();
    }

    // 判断是否处于裁剪模式
    public boolean isCropMode() {
        return cropMode;
    }

// 图片滤镜处理
public void applyFilter(String filterType) {

    // 获取当前画布的完整内容
    BufferedImage source = createCanvasImage();

    if (source == null) {
        return;
    }

    BufferedImage result = new BufferedImage(
            source.getWidth(),
            source.getHeight(),
            BufferedImage.TYPE_INT_ARGB
    );

    for (int y = 0; y < source.getHeight(); y++) {
        for (int x = 0; x < source.getWidth(); x++) {

            int pixel = source.getRGB(x, y);

            int alpha = (pixel >> 24) & 0xff;
            int red = (pixel >> 16) & 0xff;
            int green = (pixel >> 8) & 0xff;
            int blue = pixel & 0xff;

            int newRed = red;
            int newGreen = green;
            int newBlue = blue;

            // 灰度滤镜
            if ("GRAY".equals(filterType)) {
                int gray = (red + green + blue) / 3;
                newRed = gray;
                newGreen = gray;
                newBlue = gray;
            }

            // 黑白滤镜
            else if ("BLACK_WHITE".equals(filterType)) {
                int gray = (red + green + blue) / 3;
                int value = gray >= 128 ? 255 : 0;

                newRed = value;
                newGreen = value;
                newBlue = value;
            }

            // 复古滤镜
            else if ("SEPIA".equals(filterType)) {
                newRed = (int) (0.393 * red + 0.769 * green + 0.189 * blue);
                newGreen = (int) (0.349 * red + 0.686 * green + 0.168 * blue);
                newBlue = (int) (0.272 * red + 0.534 * green + 0.131 * blue);
            }

            // 提亮滤镜
            else if ("BRIGHTNESS".equals(filterType)) {
                newRed = Math.min(255, red + 40);
                newGreen = Math.min(255, green + 40);
                newBlue = Math.min(255, blue + 40);
            }

            // 防止颜色数值超出范围
            newRed = Math.max(0, Math.min(255, newRed));
            newGreen = Math.max(0, Math.min(255, newGreen));
            newBlue = Math.max(0, Math.min(255, newBlue));

            int newPixel = (alpha << 24)
                    | (newRed << 16)
                    | (newGreen << 8)
                    | newBlue;

            result.setRGB(x, y, newPixel);
        }
    }

    // 将处理后的图片设置为当前画布内容
    importedImage = result;

    canvasScale = 1.0;
    canvasRotation = 0;

    // 清除原来的独立绘图对象
    items.clear();
    previewShape = null;
    currentPath = null;

    // 保存历史记录，支持撤销
    saveHistory();

    repaint();
}


// 放大画布
public void zoomIn() {
    canvasScale = Math.min(4.0, canvasScale * 1.2);
    saveHistory();
    repaint();
}

// 缩小画布
public void zoomOut() {
    canvasScale = Math.max(0.2, canvasScale / 1.2);
    saveHistory();
    repaint();
}

// 向左旋转90度
public void rotateLeft() {
    canvasRotation = (canvasRotation - 90) % 360;
    saveHistory();
    repaint();
}

// 向右旋转90度
public void rotateRight() {
    canvasRotation = (canvasRotation + 90) % 360;
    saveHistory();
    repaint();
}

// 重置画布大小和角度
public void resetTransform() {
    canvasScale = 1.0;
    canvasRotation = 0;
    saveHistory();
    repaint();
}


// 水平翻转
public void flipHorizontal() {

    BufferedImage source = createCanvasImage();

    if (source == null) {
        return;
    }

    int width = source.getWidth();
    int height = source.getHeight();

    BufferedImage result = new BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g2 = result.createGraphics();

    // 左右镜像
    g2.translate(width, 0);
    g2.scale(-1, 1);
    g2.drawImage(source, 0, 0, null);

    g2.dispose();

    // 更新画布
    importedImage = result;
    items.clear();

    canvasScale = 1.0;
    canvasRotation = 0;

    previewShape = null;
    currentPath = null;

    saveHistory();
    repaint();
}

// 垂直翻转
public void flipVertical() {

    BufferedImage source = createCanvasImage();

    if (source == null) {
        return;
    }

    int width = source.getWidth();
    int height = source.getHeight();

    BufferedImage result = new BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g2 = result.createGraphics();

    // 上下镜像
    g2.translate(0, height);
    g2.scale(1, -1);
    g2.drawImage(source, 0, 0, null);

    g2.dispose();

    // 更新画布
    importedImage = result;
    items.clear();

    canvasScale = 1.0;
    canvasRotation = 0;

    previewShape = null;
    currentPath = null;

    saveHistory();
    repaint();
}


/**
 * 添加文字水印
 */
public void addTextWatermark(
        String text,
        int fontSize,
        int opacity,
        Color color,
        String position) {

    if (text == null || text.trim().isEmpty()) {
        return;
    }

    BufferedImage source = createCanvasImage();

    if (source == null) {
        return;
    }

    BufferedImage result = new BufferedImage(
            source.getWidth(),
            source.getHeight(),
            BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g2 = result.createGraphics();

    g2.drawImage(source, 0, 0, null);

    // 设置抗锯齿
    g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
    );

    // 设置字体
    g2.setFont(new Font(
            "Microsoft YaHei",
            Font.BOLD,
            fontSize
    ));

    // 设置透明度
    float alpha = Math.max(0, Math.min(100, opacity)) / 100.0f;

    g2.setComposite(
            AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER,
                    alpha
            )
    );

    g2.setColor(color);

    FontMetrics fm = g2.getFontMetrics();

    int textWidth = fm.stringWidth(text);
    int textHeight = fm.getHeight();

    int margin = 25;

    int x;
    int y;

    // 根据位置设置水印坐标
    switch (position) {
        case "左上":
            x = margin;
            y = margin + fm.getAscent();
            break;

        case "右上":
            x = source.getWidth() - textWidth - margin;
            y = margin + fm.getAscent();
            break;

        case "左下":
            x = margin;
            y = source.getHeight() - margin - fm.getDescent();
            break;

        case "居中":
            x = (source.getWidth() - textWidth) / 2;
            y = (source.getHeight() + fm.getAscent()
                    - fm.getDescent()) / 2;
            break;

        default:
            x = source.getWidth() - textWidth - margin;
            y = source.getHeight() - margin - fm.getDescent();
            break;
    }

    // 避免文字超出画布
    x = Math.max(0, Math.min(x,
            Math.max(0, source.getWidth() - textWidth)));

    y = Math.max(fm.getAscent(),
            Math.min(y, source.getHeight()));

    g2.drawString(text, x, y);

    g2.dispose();

    // 更新画布
    importedImage = result;
    items.clear();

    canvasScale = 1.0;
    canvasRotation = 0;

    previewShape = null;
    currentPath = null;

    saveHistory();
    repaint();
}

/**
 * 添加图片水印
 */
public void addImageWatermark(
        BufferedImage watermark,
        int opacity,
        String position) {

    if (watermark == null) {
        return;
    }

    BufferedImage source = createCanvasImage();

    if (source == null) {
        return;
    }

    int width = source.getWidth();
    int height = source.getHeight();

    BufferedImage result = new BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g2 = result.createGraphics();

    g2.drawImage(source, 0, 0, null);

    // 控制水印最大尺寸，不让它遮挡整张图片
    double scale = Math.min(
            0.25 * width / watermark.getWidth(),
            0.25 * height / watermark.getHeight()
    );

    scale = Math.min(1.0, scale);

    int watermarkWidth = Math.max(
            1, (int) (watermark.getWidth() * scale)
    );

    int watermarkHeight = Math.max(
            1, (int) (watermark.getHeight() * scale)
    );

    int margin = 20;

    int x;
    int y;

    switch (position) {
        case "左上":
            x = margin;
            y = margin;
            break;

        case "右上":
            x = width - watermarkWidth - margin;
            y = margin;
            break;

        case "左下":
            x = margin;
            y = height - watermarkHeight - margin;
            break;

        case "居中":
            x = (width - watermarkWidth) / 2;
            y = (height - watermarkHeight) / 2;
            break;

        default:
            x = width - watermarkWidth - margin;
            y = height - watermarkHeight - margin;
            break;
    }

    // 设置水印透明度
    float alpha = Math.max(0, Math.min(100, opacity)) / 100.0f;

    g2.setComposite(
            AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER,
                    alpha
            )
    );

    g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
    );

    g2.drawImage(
            watermark,
            x,
            y,
            watermarkWidth,
            watermarkHeight,
            null
    );

    g2.dispose();

    // 更新画布
    importedImage = result;
    items.clear();

    canvasScale = 1.0;
    canvasRotation = 0;

    previewShape = null;
    currentPath = null;

    saveHistory();
    repaint();
}


// 开始亮度和对比度调整
public boolean beginImageAdjustment() {
    adjustmentOriginal = createCanvasImage();
    return adjustmentOriginal != null;
}

// 根据原始画布实时预览调整效果
public void previewImageAdjustment(int brightness, int contrast) {

    if (adjustmentOriginal == null) {
        return;
    }

    int width = adjustmentOriginal.getWidth();
    int height = adjustmentOriginal.getHeight();

    BufferedImage result = new BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
    );

    // 计算对比度系数
    double factor = (259.0 * (contrast + 255))
            / (255.0 * (259 - contrast));

    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {

            int pixel = adjustmentOriginal.getRGB(x, y);

            int alpha = (pixel >>> 24) & 0xff;
            int red = (pixel >>> 16) & 0xff;
            int green = (pixel >>> 8) & 0xff;
            int blue = pixel & 0xff;

            int newRed = (int) (factor * (red - 128) + 128 + brightness);
            int newGreen = (int) (factor * (green - 128) + 128 + brightness);
            int newBlue = (int) (factor * (blue - 128) + 128 + brightness);

            newRed = Math.max(0, Math.min(255, newRed));
            newGreen = Math.max(0, Math.min(255, newGreen));
            newBlue = Math.max(0, Math.min(255, newBlue));

            int newPixel = (alpha << 24)
                    | (newRed << 16)
                    | (newGreen << 8)
                    | newBlue;

            result.setRGB(x, y, newPixel);
        }
    }

    importedImage = result;
    items.clear();

    canvasScale = 1.0;
    canvasRotation = 0;

    previewShape = null;
    currentPath = null;

    repaint();
}

// 确认应用调整
public void finishImageAdjustment() {
    if (adjustmentOriginal == null) {
        return;
    }

    adjustmentOriginal = null;
    saveHistory();
    repaint();
}

// 取消调整，恢复调整前的画布
public void cancelImageAdjustment() {
    if (adjustmentOriginal == null) {
        return;
    }

    importedImage = adjustmentOriginal;
    adjustmentOriginal = null;

    items.clear();
    previewShape = null;
    currentPath = null;

    canvasScale = 1.0;
    canvasRotation = 0;

    repaint();
}

    // 保存当前画布状态
    private void saveHistory() {

        BufferedImage snapshot = createCanvasImage();

        // 如果画布还没有显示，创建初始空白画布
        if (snapshot == null) {

            snapshot = new BufferedImage(
                    getPreferredSize().width,
                    getPreferredSize().height,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2 = snapshot.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(
                    0,
                    0,
                    snapshot.getWidth(),
                    snapshot.getHeight()
            );
            g2.dispose();
        }

        // 如果之前执行过撤销，删除当前位置之后的历史
        while (history.size() > historyIndex + 1) {
            history.remove(history.size() - 1);
        }

        history.add(snapshot);
        historyIndex = history.size() - 1;

        // 限制历史记录数量
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
            historyIndex--;
        }
    }

    // 恢复指定历史状态
    private void restoreHistory(int index) {

        if (index < 0 || index >= history.size()) {
            return;
        }

        BufferedImage savedImage = history.get(index);

        // 复制图片，避免直接修改历史记录
        BufferedImage copy = new BufferedImage(
                savedImage.getWidth(),
                savedImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = copy.createGraphics();
        g2.drawImage(savedImage, 0, 0, null);
        g2.dispose();

        // 恢复画布
        importedImage = copy;

        canvasScale = 1.0;
        canvasRotation = 0;

        // 历史状态已经合并为图片
        items.clear();

        previewShape = null;
        currentPath = null;
        cropRectangle = null;
        cropMode = false;

        repaint();
    }

    // 撤销
    public boolean undo() {

        if (historyIndex <= 0) {
            return false;
        }

        historyIndex--;
        restoreHistory(historyIndex);

        return true;
    }

    // 重做
    public boolean redo() {

        if (historyIndex >= history.size() - 1) {
            return false;
        }

        historyIndex++;
        restoreHistory(historyIndex);

        return true;
    }

    // 设置绘图工具
    public void setTool(Tool tool) {
        currentTool = tool;
    }

    // 设置是否实心填充
    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    // 设置绘图颜色
    public void setDrawingColor(Color color) {
        drawingColor = color;
    }

    // 设置画笔粗细
    public void setStrokeWidth(float width) {
        strokeWidth = width;
    }

    // 设置文字字体
    public void setTextFont(Font font) {
        textFont = font;
    }

    // 设置待绘制文字
    public void setPendingText(String text) {
        pendingText = text;
        currentTool = Tool.TEXT;
    }

    // 将当前画布内容生成图片，供保存功能使用
    public BufferedImage createCanvasImage() {

        int imageWidth = getWidth();
        int imageHeight = getHeight();

        if (imageWidth <= 0 || imageHeight <= 0) {
            return null;
        }

        BufferedImage result = new BufferedImage(
                imageWidth,
                imageHeight,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = result.createGraphics();

        // 白色背景
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, imageWidth, imageHeight);

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // 绘制图片和已经完成的图形、文字
        paintCanvasContent(g2);

        g2.dispose();

        return result;
    }


/**
 * 根据指定尺寸生成导出图片。
 * 保持原始画布比例，不拉伸图片。
 */
public BufferedImage createResizedCanvasImage(
        int targetWidth,
        int targetHeight) {

    // 检查目标尺寸
    if (targetWidth <= 0 || targetHeight <= 0) {
        throw new IllegalArgumentException("图片宽度和高度必须大于0");
    }

    // 获取当前画布内容
    BufferedImage source = createCanvasImage();

    if (source == null) {
        return null;
    }

    // 创建指定尺寸的图片
    BufferedImage result = new BufferedImage(
            targetWidth,
            targetHeight,
            BufferedImage.TYPE_INT_RGB
    );

    Graphics2D g2 = result.createGraphics();

    // 白色背景
    g2.setColor(Color.WHITE);
    g2.fillRect(0, 0, targetWidth, targetHeight);

    // 设置高质量缩放
    g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
    );

    g2.setRenderingHint(
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY
    );

    // 计算保持比例的缩放倍数
    double scaleX = (double) targetWidth / source.getWidth();
    double scaleY = (double) targetHeight / source.getHeight();

    double scale = Math.min(scaleX, scaleY);

    int drawWidth = (int) Math.round(source.getWidth() * scale);
    int drawHeight = (int) Math.round(source.getHeight() * scale);

    // 居中绘制
    int x = (targetWidth - drawWidth) / 2;
    int y = (targetHeight - drawHeight) / 2;

    g2.drawImage(
            source,
            x,
            y,
            drawWidth,
            drawHeight,
            null
    );

    g2.dispose();

    return result;
}


    // 清空画布
    public void clearCanvas() {

        items.clear();
        previewShape = null;
        currentPath = null;
        importedImage = null;

        canvasScale = 1.0;
        canvasRotation = 0;

        cropMode = false;
        cropRectangle = null;

        repaint();
        saveHistory();
    }
}
