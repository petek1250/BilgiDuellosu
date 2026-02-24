package com.mycompany.mavenprojecttasarim1;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

public class LogoPanel extends JPanel {

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(400, 260);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int baseWidth = 120;
        int height = 90;
        int questionSize = 120;

        int cx = getWidth() / 2;
        int cy = 85;

       
         // BEYAZ ÜÇGEN
        g2.setStroke(new BasicStroke(
                2.2f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));
        g2.setColor(new Color(255, 255, 255, 70));
        AffineTransform old = g2.getTransform();
        g2.rotate(Math.toRadians(-3), cx, cy); // çok hafif eğik
        drawSoftTriangle(g2, cx, cy,
                baseWidth + 26,
                height + 22,
                18);
        g2.setTransform(old);
         //  TURUNCU ÜÇGEN
        g2.setStroke(new BasicStroke(
                10f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));
        g2.setColor(new Color(255, 159, 43));
        Path2D mainTriangle = createTriangle(cx, cy, baseWidth, height);
        g2.fill(mainTriangle);
        g2.draw(mainTriangle);
           // SORU İŞARETİ
        g2.setFont(new Font("Segoe UI Black", Font.BOLD, questionSize));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        String q = "?";
        int qx = cx - fm.stringWidth(q) / 2;
        int qy = cy + fm.getAscent() / 3 + 22;
        g2.drawString(q, qx, qy);
    }

    /* =========================
       YUMUŞAK ÜÇGEN ÇİZİMİ
       ========================= */
    private void drawSoftTriangle(Graphics2D g2,
                                  int cx, int cy,
                                  int w, int h,
                                  int r) {

        Path2D p = new Path2D.Double();

        p.moveTo(cx, cy - h / 2 + r);

        p.quadTo(cx, cy - h / 2,
                 cx - r, cy - h / 2 + r);

        p.lineTo(cx - w / 2 + r, cy + h / 2 - r);
        p.quadTo(cx - w / 2, cy + h / 2,
                 cx - w / 2 + r, cy + h / 2);

        p.lineTo(cx + w / 2 - r, cy + h / 2);
        p.quadTo(cx + w / 2, cy + h / 2,
                 cx + w / 2 - r, cy + h / 2 - r);

        p.lineTo(cx + r, cy - h / 2 + r);
        p.quadTo(cx, cy - h / 2,
                 cx, cy - h / 2 + r);

        p.closePath();
        g2.draw(p);
    }

    private Path2D createTriangle(int cx, int cy, int w, int h) {
        Path2D path = new Path2D.Double();
        path.moveTo(cx, cy - h / 2);
        path.lineTo(cx - w / 2, cy + h / 2);
        path.lineTo(cx + w / 2, cy + h / 2);
        path.closePath();
        return path;
    }
}
