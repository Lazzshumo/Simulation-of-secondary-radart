package Background;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import MainPackage.DataProcess;

public class Backgnd extends JPanel {
    private BufferedImage imageBackground;

    public Backgnd() {
        this.setBackground(Color.BLACK);
        // 生成并着色 1000x1000 的地形图
        int[][] data = DataProcess.GenerateData(1000, 1000);
        imageBackground = DataProcess.DrawImageBackground(1000, 1000, data);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g); // 必须调用父类函数 [cite: 614, 639]
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 1. 绘制地形背景
        g2.drawImage(imageBackground, 0, 0, this);

        // 2. 绘制雷达探测连线 [cite: 645-648]
        int rx = DataProcess.RADAR[0], ry = DataProcess.RADAR[1];
        g2.setColor(Color.YELLOW);
        // 设置虚线样式
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{8f}, 0f));
        
        for (double[] p : DataProcess.PEAKS) {
            // 将雷达站与每个山峰的最高点连线
            g2.drawLine(rx, ry, (int)p[0], (int)p[1]); 
            g2.drawOval((int)p[0]-5, (int)p[1]-5, 10, 10);
        }
        
        // 3. 标记雷达站位置
        g2.setColor(Color.RED);
        g2.fillOval(rx-6, ry-6, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString("Radar Station", rx + 15, ry + 5);
    }
}