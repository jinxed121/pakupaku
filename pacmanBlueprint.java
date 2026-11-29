package ex3Full;
import javax.swing.*;

record timer(int r, int c, int time) {}
enum Direction { up, down, right, left, none };

class pacmanBlueprint {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> { new GameFrame().setVisible(true); });
	}

}
