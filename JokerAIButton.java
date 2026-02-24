package com.mycompany.mavenprojecttasarim1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class JokerAIButton extends JButton {

    private boolean hover = false;
    private boolean pressed = false;
    private boolean used = false;

    public JokerAIButton() {

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled() && !used) {
                    hover = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled() && !used) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    /** 🔒 Joker kullanıldığında çağır */
    public void setUsed() {
        used = true;
        setEnabled(false);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        /* =====================
           🎨 ARKA PLAN RENKLERİ
           ===================== */
        Color normal  = new Color(150, 150, 200);
        Color hoverC  = new Color(200, 200, 195);
        Color pressC  = new Color(150, 150, 145);
        Color usedC   = new Color(120, 120, 120);

        Color bg;

        if (used) bg = usedC;
        else if (pressed) bg = pressC;
        else if (hover) bg = hoverC;
        else bg = normal;

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w, h, 14, 14);

        /* =====================
           🤖 AI / SİNYAL İKONU
           ===================== */
        Color iconColor = used
                ? new Color(90, 90, 90)
                : new Color(60, 60, 65);

        g2.setColor(iconColor);

        int cx = w / 2;
        int cy = h / 2;

        // merkez nokta
        g2.fillOval(cx - 3, cy - 3, 6, 6);

        // çevresel noktalar
        g2.fillOval(cx - 11, cy - 2, 4, 4);
        g2.fillOval(cx + 7,  cy - 2, 4, 4);
        g2.fillOval(cx - 2,  cy - 11, 4, 4);
        g2.fillOval(cx - 2,  cy + 7,  4, 4);

        // bağlantı çizgileri
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(cx, cy, cx - 9, cy);
        g2.drawLine(cx, cy, cx + 9, cy);
        g2.drawLine(cx, cy, cx, cy - 9);
        g2.drawLine(cx, cy, cx, cy + 9);

        g2.dispose();
    }
}
