import java.awt.*;
import javax.swing.*;
import java.util.Random;

@SuppressWarnings("serial")
class SpacePanel extends JPanel {
    private final double[] starX = new double[45], starY = new double[45], starSize = new double[45];

    public SpacePanel() {
        Random r = new Random(7);
        for (int i = 0; i < starX.length; i++) {
            starX[i] = r.nextDouble();
            starY[i] = r.nextDouble();
            starSize[i] = 1 + r.nextInt(3);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, new Color(8, 8, 45), 0, h, new Color(55, 20, 105)));
        g2.fillRect(0, 0, w, h);

        glow(g2, w * 0.15f, h * 0.30f, w * 0.35f, new Color(70, 60, 220));
        glow(g2, w * 0.85f, h * 0.70f, w * 0.40f, new Color(150, 50, 200));
        glow(g2, w * 0.50f, h * 0.50f, w * 0.45f, new Color(40, 50, 170));

        g2.setColor(new Color(255, 255, 255, 170));
        for (int i = 0; i < starX.length; i++) {
            g2.fillOval((int) (starX[i] * w), (int) (starY[i] * h), (int) starSize[i], (int) starSize[i]);
        }
        g2.dispose();
    }


    private void glow(Graphics2D g2, float cx, float cy, float radius, Color c) {
        Color[] colors = {
            new Color(c.getRed(), c.getGreen(), c.getBlue(), 120),
            new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)
        };
        g2.setPaint(new RadialGradientPaint(cx, cy, radius, new float[] {0f, 1f}, colors));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}