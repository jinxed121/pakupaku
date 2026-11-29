package ex3Full;
import javax.swing.*;

public class pacmanBlueprint {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> { new GameFrame().setVisible(true); });
	}

}
