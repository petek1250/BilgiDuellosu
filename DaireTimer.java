package com.mycompany.mavenprojecttasarim1;

import javax.swing.*;
import java.awt.*;

public class DaireTimer extends JComponent {

    private int value = 100; // %0–100

    public void setValue(int v) {
        value = Math.max(0, Math.min(100, v));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 8;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        // Arka daire
        g2.setStroke(new BasicStroke(8));
        g2.setColor(new Color(60, 60, 60));
        g2.drawOval(x, y, size, size);

        // Süre rengi (sona yaklaşınca kırmızı)
        if (value <= 30) g2.setColor(new Color(200, 50, 50));
        else g2.setColor(new Color(255, 153, 51)); // turuncu

        // Yay (süre)
        int angle = (int) (360 * (value / 100.0));
        g2.drawArc(x, y, size, size, 90, -angle);

        // Ortadaki yüzde yazısı
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        int saniye = (int)(value * 0.2); // 100 → 20 sn gibi düşün
        String txt = saniye + " sn";

        FontMetrics fm = g2.getFontMetrics();
        int tx = getWidth()/2 - fm.stringWidth(txt)/2;
        int ty = getHeight()/2 + fm.getAscent()/2 - 2;
        g2.drawString(txt, tx, ty);
    }
}
