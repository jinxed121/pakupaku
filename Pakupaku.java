import javax.swing.*;
import java.io.*;
record timer(int r, int c, int time) {}
enum Direction { up, down, right, left, none };

class Pakupaku {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> { new StartScreen(new Scoreboard()).setVisible(true); });
	}

}
