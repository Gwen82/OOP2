
import javax.swing.*;
import java.awt.*;

public class HW_house extends JPanel {

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. Sky and Grass
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 500, 250);

        g.setColor(new Color(76, 175, 80));
        g.fillRect(0, 250, 500, 150);

        // 2. Sun
        g.setColor(Color.YELLOW);
        g.fillOval(385, 40, 55, 55);

        // Sun rays (8 rays)
        g.setColor(Color.YELLOW);

        int centerX = 412;
        int centerY = 67;

        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8;

            int x1 = centerX + (int)(32 * Math.cos(angle));
            int y1 = centerY + (int)(32 * Math.sin(angle));

            int x2 = centerX + (int)(48 * Math.cos(angle));
            int y2 = centerY + (int)(48 * Math.sin(angle));

            g.drawLine(x1, y1, x2, y2);
        }

        // 3. Clouds (3 overlapping ovals)
        g.setColor(Color.WHITE);
        g.fillOval(60, 75, 55, 30);
        g.fillOval(85, 60, 55, 40);
        g.fillOval(115, 75, 55, 30);

        // 4. House Body
        g.setColor(new Color(255, 228, 181));
        g.fillRect(150, 180, 200, 140);

        g.setColor(Color.BLACK);
        g.drawRect(150, 180, 200, 140);

        // 5. Roof (only drawLine)
        g.setColor(Color.RED);
        g.drawLine(135, 180, 250, 100);
        g.drawLine(250, 100, 365, 180);
        g.drawLine(135, 180, 365, 180);

        // 6. Door
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(225, 250, 50, 70, 10, 10);

        // Door knob
        g.setColor(Color.YELLOW);
        g.fillOval(263, 283, 6, 6);

        // 7. Windows (Left)
        g.setColor(Color.WHITE);
        g.fillRect(170, 205, 45, 45);

        g.setColor(Color.BLACK);
        g.drawRect(170, 205, 45, 45);
        g.drawLine(192, 205, 192, 250);
        g.drawLine(170, 227, 215, 227);

        // Windows (Right)
        g.setColor(Color.WHITE);
        g.fillRect(285, 205, 45, 45);

        g.setColor(Color.BLACK);
        g.drawRect(285, 205, 45, 45);
        g.drawLine(307, 205, 307, 250);
        g.drawLine(285, 227, 330, 227);

        // 8. Student ID and Name
        g.setColor(Color.BLACK);
        g.drawString("A1123328 劉晶雯", 10, 385);
    }

    public static void main(String[] args) {
        JFrame frm = new JFrame("House");

        frm.getContentPane().add(new HW_house());

        frm.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frm.setSize(500, 400);
        frm.setLocationRelativeTo(null);
        frm.setVisible(true);
    }
}
