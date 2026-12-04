import java.awt.*;
import javax.swing.*;

@SuppressWarnings("serial")
class EndScreen extends JFrame {
    public EndScreen(Scoreboard sb, ScoreEntry latest) {
        super("Hall of Fame");
        ScoreEntry[] top = sb.getTopScores();

        JPanel rows = new JPanel(new GridLayout(top.length + 1, 1));
        rows.setBackground(Color.BLACK);
        rows.add(label("Hall of Fame - you scored " + latest.totalScore, Color.YELLOW));
        for (int i = 0; i < top.length; i++) {
            String name = (top[i] == null) ? "---" : top[i].playerName;
            int score = (top[i] == null) ? 0 : top[i].totalScore;
            rows.add(label((i + 1) + ".  " + name + "  " + score, top[i] == latest ? Color.YELLOW : Color.WHITE));
        }

        JButton ok = new JButton("OK");
        ok.addActionListener(_ -> {
            new StartScreen(sb).setVisible(true);
            dispose();
        });

        add(rows, BorderLayout.CENTER);
        add(ok, BorderLayout.SOUTH);
        setSize(400, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private static JLabel label(String text, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setForeground(color);
        return l;
    }
}