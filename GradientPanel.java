package com.mycompany.mavenprojecttasarim1;

import java.awt.*;
import javax.swing.*;

public class GradientPanel extends JPanel {

 @Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g;
    g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
    );

    int w = getWidth();
    int h = getHeight();

    // 1️⃣ Dikey (linear) koyu geçiş
    GradientPaint linear = new GradientPaint(
            0, 0, new Color(32, 35, 41),
            0, h, new Color(16, 18, 22)
    );
    g2.setPaint(linear);
    g2.fillRect(0, 0, w, h);

    // 2️⃣ Ortadan dışa (radial) hafif aydınlatma
    RadialGradientPaint radial = new RadialGradientPaint(
            new Point(w / 2, h / 3),           // merkez biraz yukarıda
            Math.max(w, h),
            new float[]{0f, 1f},
            new Color[]{
                    new Color(255, 255, 255, 18), // çok hafif aydınlık
                    new Color(0, 0, 0, 0)
            }
    );

    g2.setPaint(radial);
    g2.fillRect(0, 0, w, h);
}

}
