
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import java.awt.geom.AffineTransform;

import javax.swing.*;

public class Dice_Upgrade {

    static JFrame frm = new JFrame("Dice Simulator");

    static JLabel statsLabel = new JLabel(
        "Rolls: 0 | Time: 00:00 | Total: 0 | Average: 0.00",
        JLabel.CENTER
    );

    static JLabel resultLabel = new JLabel("-", JLabel.CENTER);

    static JButton btn = new JButton("Roll Dice");

    static Random rand = new Random();

    static int nTimes = 0;
    static int total = 0;

    static long startTime = 0;

    static DicePanel dicePanel = new DicePanel();

    static Timer statsTimer;

    public static void main(String[] args) {

        frm.setSize(400, 320);
        frm.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frm.setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBackground(new Color(245, 247, 250));

        // Statistics
        statsLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statsLabel.setBorder(
            BorderFactory.createEmptyBorder(10, 3, 10, 3)
        );

        // Result label
        resultLabel.setFont(new Font("Arial", Font.BOLD, 23));
        resultLabel.setForeground(Color.BLACK);

        JPanel diceArea = new JPanel(new BorderLayout());
        diceArea.setBackground(new Color(245, 247, 250));

        diceArea.add(resultLabel, BorderLayout.NORTH);
        diceArea.add(dicePanel, BorderLayout.CENTER);

        // Roll button
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.addActionListener(e -> rollDice());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(245, 247, 250));
        buttonPanel.add(btn);

        mainPanel.add(statsLabel, BorderLayout.NORTH);
        mainPanel.add(diceArea, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        frm.add(mainPanel);

        // Spacebar shortcut
        KeyStroke space = KeyStroke.getKeyStroke(
            KeyEvent.VK_SPACE, 0
        );

        dicePanel.getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(space, "rollDice");

        dicePanel.getActionMap().put(
            "rollDice",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    rollDice();
                }
            }
        );

        // Update time
        statsTimer = new Timer(1000, e -> updateStats());

        frm.setVisible(true);
    }

    // Roll dice
    static void rollDice() {

        // Prevent another roll during animation
        if (dicePanel.animating) {
            return;
        }

        int result = rand.nextInt(6) + 1;

        nTimes++;
        total += result;

        if (startTime == 0) {
            startTime = System.currentTimeMillis();
            statsTimer.start();
        }

        // Keep previous result until dice lands
        btn.setEnabled(false);

        updateStats();

        dicePanel.throwDice(result);
    }

    // Update statistics
    static void updateStats() {

        double average = nTimes == 0
            ? 0 : (double) total / nTimes;

        long elapsed = 0;

        if (startTime != 0) {
            elapsed =
                (System.currentTimeMillis() - startTime) / 1000;
        }

        long minutes = elapsed / 60;
        long seconds = elapsed % 60;

        statsLabel.setText(String.format(
            "Rolls: %d | Time: %02d:%02d | Total: %d | Average: %.2f",
            nTimes, minutes, seconds, total, average
        ));
    }

    // Display result after landing
    static void showResult(int result) {

        resultLabel.setText("Result: " + result);

        if (result == 1) {
            resultLabel.setForeground(Color.RED);
        } else if (result == 6) {
            resultLabel.setForeground(Color.GREEN);
        } else {
            resultLabel.setForeground(Color.BLACK);
        }

        btn.setEnabled(true);
    }

    // Dice drawing and animation
    static class DicePanel extends JPanel {

        int result = 1;

        int diceSize = 76;

        double x = 0;
        double y = 0;

        double vx = 0;
        double vy = 0;

        double angle = 0;
        double angularVelocity = 0;

        boolean animating = false;
        boolean resultShown = false;

        ArrayList<Confetti> confetti = new ArrayList<>();

        Timer animationTimer;

        DicePanel() {

            setBackground(new Color(245, 247, 250));

            animationTimer = new Timer(16, e -> updateAnimation());
        }

        // Safe space for rotated dice
        double getSafeRadius() {
            return diceSize * 0.71;
        }

        // Landing line position
        double getLandingLineY() {
            return getHeight() - 8;
        }

        // Dice center when touching landing line
        double getGroundCenterY() {
            return getLandingLineY() - getSafeRadius();
        }

        // Start throwing
        void throwDice(int number) {

            result = number;

            confetti.clear();
            resultShown = false;

            x = 0;

            // Start at the landing position
            y = getGroundCenterY() - getHeight() / 2.0;

            vx = rand.nextDouble() * 10 - 5;
            vy = -15 - rand.nextDouble() * 3;

            angle = 0;
            angularVelocity = rand.nextDouble() * 0.3 - 0.15;

            animating = true;

            animationTimer.start();
        }

        // Update animation
        void updateAnimation() {

            if (animating) {

                // Gravity
                vy += 0.65;

                x += vx;
                y += vy;

                // Rotation
                angle += angularVelocity;
                angularVelocity *= 0.985;

                // Horizontal friction
                vx *= 0.99;

                double centerX = getWidth() / 2.0 + x;

                double radius = getSafeRadius();

                // Keep dice inside left and right boundaries
                if (centerX < radius) {
                    x = radius - getWidth() / 2.0;
                    vx = Math.abs(vx) * 0.55;
                }

                if (centerX > getWidth() - radius) {
                    x = getWidth() - radius - getWidth() / 2.0;
                    vx = -Math.abs(vx) * 0.55;
                }

                // Prevent dice from going above the panel
                double topLimit = radius + 3 - getHeight() / 2.0;

                if (y < topLimit) {
                    y = topLimit;
                    vy = Math.abs(vy) * 0.45;
                }

                // Landing collision
                double ground =
                    getGroundCenterY() - getHeight() / 2.0;

                if (y >= ground) {

                    y = ground;

                    if (Math.abs(vy) > 2) {
                        vy = -vy * 0.42;
                    } else {
                        vy = 0;
                    }

                    vx *= 0.65;
                }

                // Dice has completely landed
                if (Math.abs(vy) < 0.5 &&
                    Math.abs(vx) < 0.3 &&
                    y >= ground - 0.5) {

                    vy = 0;
                    vx = 0;

                    angularVelocity = 0;
                    animating = false;

                    // Show result after landing
                    if (!resultShown) {

                        resultShown = true;

                        showResult(result);

                        // Confetti appears at the same time
                        if (result == 6) {
                            createConfetti();
                        }
                    }
                }
            }

            // Update confetti
            for (int i = confetti.size() - 1; i >= 0; i--) {

                Confetti c = confetti.get(i);

                c.x += c.vx;
                c.y += c.vy;

                c.vy += 0.25;

                c.life--;

                if (c.life <= 0) {
                    confetti.remove(i);
                }
            }

            if (!animating && confetti.isEmpty()) {
                animationTimer.stop();
            }

            repaint();
        }

        // Create confetti after landing
        void createConfetti() {

            Color[] colors = {
                Color.RED,
                Color.BLUE,
                Color.GREEN,
                Color.ORANGE,
                Color.MAGENTA,
                Color.YELLOW
            };

            double centerX = getWidth() / 2.0 + x;
            double centerY = getHeight() / 2.0 + y;

            for (int i = 0; i < 80; i++) {

                double vx = rand.nextDouble() * 12 - 6;
                double vy = rand.nextDouble() * -10 - 2;

                Color color =
                    colors[rand.nextInt(colors.length)];

                confetti.add(new Confetti(
                    centerX, centerY, vx, vy, color
                ));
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

            double centerX = getWidth() / 2.0 + x;
            double centerY = getHeight() / 2.0 + y;

            // Landing line
            g2.setColor(new Color(130, 140, 155));
            g2.setStroke(new BasicStroke(
                2,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND,
                0,
                new float[]{6, 5},
                0
            ));

            g2.drawLine(
                10,
                (int) getLandingLineY(),
                getWidth() - 10,
                (int) getLandingLineY()
            );

            // Ground label
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.setColor(new Color(120, 130, 145));

            g2.drawString(
                "LANDING LINE",
                12,
                (int) getLandingLineY() - 5
            );

            // Dice shadow
            g2.setColor(new Color(0, 0, 0, 35));

            g2.fillOval(
                (int) centerX - 40,
                (int) (getGroundCenterY() + 45),
                80, 12
            );

            // Save transform
            AffineTransform old = g2.getTransform();

            // Rotate dice
            g2.rotate(angle, centerX, centerY);

            // Dice body
            g2.setColor(new Color(220, 225, 235));

            g2.fillRoundRect(
                (int) centerX - diceSize / 2,
                (int) centerY - diceSize / 2,
                diceSize,
                diceSize,
                25, 25
            );

            // Dice outline
            g2.setColor(new Color(80, 90, 110));
            g2.setStroke(new BasicStroke(2));

            g2.drawRoundRect(
                (int) centerX - diceSize / 2,
                (int) centerY - diceSize / 2,
                diceSize,
                diceSize,
                25, 25
            );

            drawDots(g2, centerX, centerY);

            // Restore transform
            g2.setTransform(old);

            // Confetti
            for (Confetti c : confetti) {

                g2.setColor(c.color);

                g2.fillOval(
                    (int) c.x,
                    (int) c.y,
                    7, 7
                );
            }

            g2.dispose();
        }

        // Draw dice dots
        void drawDots(Graphics2D g2, double cx, double cy) {

            g2.setColor(Color.BLACK);

            int d = 12;

            int left = (int) cx - 23;
            int right = (int) cx + 23;
            int top = (int) cy - 23;
            int bottom = (int) cy + 23;

            int middleX = (int) cx;
            int middleY = (int) cy;

            if (result == 2 || result == 3 ||
                result == 4 || result == 5 || result == 6) {

                g2.fillOval(left - d / 2, top - d / 2, d, d);
                g2.fillOval(right - d / 2, bottom - d / 2, d, d);
            }

            if (result == 4 || result == 5 || result == 6) {

                g2.fillOval(right - d / 2, top - d / 2, d, d);
                g2.fillOval(left - d / 2, bottom - d / 2, d, d);
            }

            if (result == 1 || result == 3 || result == 5) {

                g2.fillOval(
                    middleX - d / 2,
                    middleY - d / 2,
                    d, d
                );
            }

            if (result == 6) {

                g2.fillOval(left - d / 2, middleY - d / 2, d, d);
                g2.fillOval(right - d / 2, middleY - d / 2, d, d);
            }
        }
    }

    // Confetti particle
    static class Confetti {

        double x, y;
        double vx, vy;

        int life = 100;

        Color color;

        Confetti(double x, double y,
                 double vx, double vy, Color color) {

            this.x = x;
            this.y = y;

            this.vx = vx;
            this.vy = vy;

            this.color = color;
        }
    }
}