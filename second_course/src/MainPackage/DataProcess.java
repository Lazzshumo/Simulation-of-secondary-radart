package MainPackage;

import java.awt.*;
import java.awt.image.BufferedImage;

public class DataProcess {
    // 定义 4 个长条形山峰参数：{中心X, 中心Y, 最高高度, Sigma_X, Sigma_Y}
    public static final double[][] PEAKS = {
        {200, 300, 2500, 450, 150}, // 横向长山
        {750, 650, 1800, 120, 380}, // 纵向长山
        {400, 850, 1200, 280, 200}, 
        {850, 200, 2200, 180, 320}
    };
    
    // 雷达站坐标与高度
    public static final int[] RADAR = {500, 500, 30}; 

    public static int[][] GenerateData(int width, int height) {
        int[][] imageData = new int[width][height];
        for (int w = 0; w < width; w++) {
            for (int h = 0; h < height; h++) {
            	// 基础地形扰动，模拟地表起伏
                double elevation = 45 * Math.sin(w * 0.04) * Math.cos(h * 0.04);
                // 叠加椭圆高斯山脉
                for (double[] p : PEAKS) {
                    double dx = w - p[0], dy = h - p[1];
                    elevation += p[2] * Math.exp(-( (dx*dx/(2*p[3]*p[3])) + (dy*dy/(2*p[4]*p[4])) ));
                }
                imageData[w][h] = (int) elevation;
            }
        }
        imageData[RADAR[0]][RADAR[1]] += RADAR[2];
        return imageData;
    }

    public static BufferedImage DrawImageBackground(int width, int height, int[][] data) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        float d_max = 2600f, d_min = -50f;

        // 1. 绘制地形颜色和等高线
        for (int w = 0; w < width; w++) {
            for (int h = 0; h < height; h++) {
                int alt = data[w][h];
                float ratio = Math.max(0, Math.min(1, (alt - d_min) / (d_max - d_min)));

                // 绘制深色等高线：每 250m 一道
                if (alt > 0 && alt % 250 < 12) {
                    img.setRGB(w, h, new Color(40, 40, 40).getRGB());
                } else {
                    img.setRGB(w, h, interpolateColor(ratio).getRGB());
                }
            }
        }

        // 2. 在每一根等高线上标注数值
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setColor(new Color(245, 245, 245, 220)); // 高亮度白色文字
        g2d.setFont(new Font("Arial", Font.BOLD, 10));

        // 采样步长 120 像素，确保每根线都能抓到点且不拥挤
        for (int w = 60; w < width; w += 120) { 
            for (int h = 60; h < height; h += 120) {
                int alt = data[w][h];
                // 只要高度接近 250 的倍数，即认为是在等高线上，标注数字
                if (alt > 0 && alt % 250 < 15) {
                    g2d.drawString(alt + "m", w, h);
                }
            }
        }
        g2d.dispose();
        return img;
    }

    // 线性插值函数：实现多段颜色渐变
    public static Color interpolateColor(float r) {
        Color[] c = {new Color(0, 40, 80), new Color(139, 69, 19), 
                     new Color(144, 238, 144), new Color(0, 100, 0), Color.WHITE};
        float seg = 1.0f / (c.length - 1);
        int i = (int) (r / seg);
        if (i >= c.length - 1) return c[c.length - 1];
        float localR = (r - (i * seg)) / seg;
        return new Color(
            (int)(c[i].getRed() + (c[i+1].getRed()-c[i].getRed())*localR),
            (int)(c[i].getGreen() + (c[i+1].getGreen()-c[i].getGreen())*localR),
            (int)(c[i].getBlue() + (c[i+1].getBlue()-c[i].getBlue())*localR)
        );
    }
}
