import java.awt.*;
import javax.swing.*;
import java.util.List;

@SuppressWarnings("serial")
class EndScreen extends JFrame {
    public EndScreen(Scoreboard SB, ScoreEntry latest) {
        setTitle("Game Over");

        JLabel header = new JLabel("GAME OVER - " + latest.playerName + ": "
                + latest.totalScore + " pts", SwingConstants.CENTER);
        header.setFont(new Font("Monospaced", Font.BOLD, 20));
        header.setForeground(Color.YELLOW);
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultListModel<String> model = new DefaultListModel<>();
        List<ScoreEntry> ranked = SB.getRankedScores();
        for (int i = 0; i < ranked.size(); i++) {
            ScoreEntry e = ranked.get(i);
            String row = (i + 1) + ". " + e;
            if (e == latest) row += "   <-- you";
            model.addElement(row);
        }
        JList<String> list = new JList<>(model);
        list.setBackground(Color.BLACK);
        list.setForeground(Color.WHITE);
        list.setFont(new Font("Monospaced", Font.PLAIN, 16));

        JButton again = new JButton("Play Again");
        again.addActionListener(_ -> { new StartScreen(SB).setVisible(true); dispose(); });
        JButton quit = new JButton("Quit");
        quit.addActionListener(_ -> System.exit(0));
        JPanel buttons = new JPanel();
        buttons.setBackground(Color.BLACK);
        buttons.add(again);
        buttons.add(quit);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(list), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        add(root);
        setSize(420, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
