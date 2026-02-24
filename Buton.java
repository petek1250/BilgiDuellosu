package com.mycompany.mavenprojecttasarim1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Buton extends JButton {

    private boolean hover = false;
    private boolean pressed = false;

    public Buton(String text) {
        super(text);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);

        setFont(new Font("Segoe UI Semibold", Font.PLAIN, 16));
        setForeground(Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = 26;

        /* ======================
           🌟 GLOW (HOVER)
           ====================== */
        if (hover && !pressed) {
            g2.setColor(new Color(0, 140, 255, 60));
            g2.fillRoundRect(
                    -4, -4,
                    getWidth() + 8,
                    getHeight() + 8,
                    arc, arc
            );
        }

        /* ======================
           🔵 ANA BUTON
           ====================== */
        Color top = pressed
                ? new Color(0, 90, 170)
                : new Color(0, 125, 230);

        Color bottom = pressed
                ? new Color(0, 70, 140)
                : new Color(0, 95, 190);

        GradientPaint gp = new GradientPaint(
                0, 0, top,
                0, getHeight(), bottom
        );

        g2.setPaint(gp);
        g2.fillRoundRect(
                0,
                pressed ? 2 : 0,
                getWidth(),
                getHeight() - (pressed ? 2 : 0),
                arc, arc
        );

        /* ======================
           ✏️ YAZI
           ====================== */
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 3 + (pressed ? 1 : 0);

        g2.setColor(Color.WHITE);
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}
