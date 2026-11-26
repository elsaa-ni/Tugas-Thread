package gui;

import javax.swing.JButton;
import java.awt.*;

/** Tombol bersudut bulat dengan warna sendiri (supaya tampilan konsisten di semua OS). */
public class RoundedButton extends JButton {
    private final Color base;

    public RoundedButton(String text, Color base) {
        super(text);
        this.base = base;
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 18, 8, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = base;
        if (!isEnabled())                 c = new Color(0xD9CFD2);
        else if (getModel().isPressed())  c = base.darker();
        else if (getModel().isRollover()) c = base.brighter();
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
        g2.dispose();
        super.paintComponent(g);
    }
}
