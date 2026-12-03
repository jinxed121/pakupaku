import java.awt.*;
import javax.swing.*;

@SuppressWarnings("serial")
class StartScreen extends JFrame {
    private static final int MAX_NAME_LENGTH = 12;
    private final Scoreboard SB;
    private final JTextField nameField = new JTextField(MAX_NAME_LENGTH);

    public StartScreen(Scoreboard SB) {
        this.SB = SB;
        setTitle("PakuPaku");

        JLabel title = new JLabel("PAKUPAKU", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 36));
        title.setForeground(Color.YELLOW);

        JLabel prompt = new JLabel("Enter your name:", SwingConstants.CENTER);
        prompt.setForeground(Color.WHITE);

        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.addActionListener(_ -> startGame());

        JButton startButton = new JButton("Start");
        startButton.addActionListener(_ -> startGame());

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10)); // row, col, horizontal gap, vertical gap 
        panel.setBackground(Color.BLACK);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50)); // padding 
        panel.add(title);
        panel.add(prompt);
        panel.add(nameField);
        panel.add(startButton);

        add(panel);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void startGame() {
        String name = nameField.getText();
        if (name.length() > MAX_NAME_LENGTH) name = name.substring(0, MAX_NAME_LENGTH);
        new GameFrame(name, SB).setVisible(true);
        dispose();
    }
}
