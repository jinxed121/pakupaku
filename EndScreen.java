import java.awt.*;
import javax.swing.*;

@SuppressWarnings("serial")
class EndScreen extends JFrame {
    private static final Color TITLE_COLOR = new Color(190, 200, 225);
    private static final Color HIGHLIGHT = new Color(150, 255, 60);
    private static final Font ROW_FONT = new Font("SansSerif", Font.BOLD, 17);

    private final Scoreboard SB;
    private final ScoreEntry latest;
    private final JPanel rows = new JPanel(new GridLayout(Scoreboard.MAX_SCORES, 3));
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);

    public EndScreen(Scoreboard SB, ScoreEntry latest) {
        this.SB = SB;
        this.latest = latest;
        setTitle("Hall of Fame");

        JLabel title = new JLabel("Hall of Fame", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 40));
        title.setForeground(TITLE_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);


        status.setForeground(Color.WHITE);
        status.setFont(new Font("SansSerif", Font.PLAIN, 14));
        status.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        header.add(title);
        header.add(Box.createVerticalStrut(15));
        header.add(status);
        header.add(Box.createVerticalStrut(10));

        rows.setOpaque(false);
        rows.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 60));
        fillRows();

        RoundedButton okButton = new RoundedButton("OK");
        okButton.setPreferredSize(new Dimension(130, 36));
        okButton.addActionListener(e -> {
            new StartScreen(this.SB).setVisible(true);
            dispose();
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setOpaque(false);
        footer.add(okButton);

        SpacePanel root = new SpacePanel();
        root.setLayout(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(rows, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        setSize(600, 540);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void fillRows() {
        rows.removeAll();
        ScoreEntry[] top = SB.getTopScores();
        boolean madeIt = false;

        for (int i = 0; i < top.length; i++) {
            ScoreEntry e = top[i];
            boolean mine = (e != null && e == latest);
            if (mine) madeIt = true;
            Color color = mine ? HIGHLIGHT : Color.WHITE;

            String name = (e == null) ? "---" : e.playerName;
            String score = (e == null) ? "0" : String.format("%,d", e.totalScore);

            rows.add(makeCell(name, SwingConstants.LEFT, color));
            rows.add(makeCell(String.valueOf(i + 1), SwingConstants.CENTER, color));
            rows.add(makeCell(score, SwingConstants.RIGHT, color));
        }

        status.setText(latest.playerName + " scored " + String.format("%,d", latest.totalScore)
                + (madeIt ? " - you made the top 10!" : " - not in the top 10"));
        rows.revalidate();
        rows.repaint();
    }

    private JLabel makeCell(String text, int alignment, Color color) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(ROW_FONT);
        label.setForeground(color);
        return label;
    }
}