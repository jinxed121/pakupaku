package ex3Full;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
//import java.util.Random;

@SuppressWarnings("serial")
class GameFrame extends JFrame {
//	private int playerX=1195, playerY=600, playerDX=0, playerDY=0; // for map 1
	private int playerX=1740, playerY=270, playerDX=0, playerDY=0; // for map 2
	private int playerMouthSpeed=10, mouthHalfAngle=45, facingAngle=180; // initially fully open facing left
	private final int playerSize=25, playerSpeed=10, cornerTolerance=10;
//	private int redX=0, redY=0, blueX=0, blueY=0, yellowX=0, yellowY=0, pinkX=0, pinkY=0;
	
	private JPanel board, player;
	private Maze maze;
	
	public GameFrame() {
		maze=new Maze();
		Dimension boardSize=maze.getPreferredSize();
		
		player=new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				
				Graphics2D g2=(Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				
				g2.setColor(Color.YELLOW);
				int arcAngle=360-(2*mouthHalfAngle), startingAngle=facingAngle+mouthHalfAngle;
				g2.fillArc(playerX, playerY, playerSize, playerSize, startingAngle, arcAngle);
				
				g2.dispose();
			}
		};
		player.setOpaque(false);
		player.setAlignmentX(0.0f);
		player.setAlignmentY(0.0f);
		player.setPreferredSize(boardSize);
		
		board=new JPanel();
		board.setLayout(new OverlayLayout(board));
		board.setBackground(Color.BLACK);
		board.setOpaque(true);
		board.setAlignmentX(0.0f);
		board.setAlignmentY(0.0f);
		board.setPreferredSize(boardSize);

		board.add(player);
		board.add(maze);

		add(board);
		pack();
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				handleKey(e.getKeyCode());
			}
		});
		setFocusable(true);
		
		Timer gameLoop=new Timer(16, _ -> {
			updateGame();
			player.repaint();
		});
		gameLoop.start();
}
	
	private enum Direction { up, down, right, left, none };
	private Direction currentDirection=Direction.none;
	private void handleKey(int keyCode) {
		Direction pressedDirection=switch(keyCode) {
			case KeyEvent.VK_W, KeyEvent.VK_UP -> Direction.up;
			case KeyEvent.VK_S, KeyEvent.VK_DOWN -> Direction.down;
			case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> Direction.right;
			case KeyEvent.VK_A, KeyEvent.VK_LEFT -> Direction.left;
			default -> null;
		};
		if(pressedDirection==null) return;
		currentDirection=(pressedDirection==currentDirection ? Direction.none:pressedDirection);
		syncDirection();
	}
	private void syncDirection() {
		mouthHalfAngle=45;
		switch(currentDirection) {
			case Direction.up: 
				playerDX=0;
				playerDY=-playerSpeed; 
				facingAngle=90;
				break;
			case Direction.down:
				playerDX=0;
				playerDY=playerSpeed; 
				facingAngle=270;
				break;
			case Direction.right:
				playerDX=playerSpeed;
				playerDY=0;
				facingAngle=0;
				break;
			case Direction.left:
				playerDX=-playerSpeed;
				playerDY=0;
				facingAngle=180;
				break;
			default:
				playerDX=playerDY=0;
		}
	}
	
	
	private void updateGame() {
		updatePlayer();
		if(!updateMaze()) updateMouth();
	}
	private void updatePlayer() {
		playerX+=playerDX;
		playerY+=playerDY;
	}
	private boolean updateMaze() {
		if(maze.interactionWith(playerX, playerY, playerSize)) {
			if(playerDX!=0) {
				if(!maze.interactionWith(playerX, playerY+cornerTolerance, playerSize)) { playerY+=cornerTolerance; return false; }
				else if(!maze.interactionWith(playerX, playerY-cornerTolerance, playerSize)) { playerY-=cornerTolerance; return false; }
			}
			else if(playerDY!=0) {
				if(!maze.interactionWith(playerX+cornerTolerance, playerY, playerSize)) { playerX+=cornerTolerance; return false; }
				else if(!maze.interactionWith(playerX+cornerTolerance, playerY, playerSize)) { playerX-=cornerTolerance; return false; }
			}
			playerX-=playerDX;
			playerY-=playerDY;
			return true;
		}
		return false;
	}
	
	private void updateMouth() {
		mouthHalfAngle+=playerMouthSpeed; // range is {0,45}
		playerMouthSpeed=-playerMouthSpeed;
		if(mouthHalfAngle>=45) mouthHalfAngle=45;
		else if (mouthHalfAngle<=0) mouthHalfAngle=0;
		else playerMouthSpeed=-playerMouthSpeed; 
	}
}


@SuppressWarnings("serial")
class Maze extends JPanel {
	private int tileSize=30;
//	private int[][] map = {
//		    {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
//		    {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
//		    {1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,2,1},
//		    {1,2,1,0,0,2,1,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,2,1,2,1},
//		    {1,2,1,0,0,2,1,0,1,1,1,0,1,2,1,0,1,1,1,1,0,0,1,2,1,0,1,1,1,0,1,2,1,2,1},
//		    {1,2,1,1,1,2,1,0,1,0,1,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,1,0,1,2,1,2,1},
//		    {1,2,2,2,1,2,1,0,1,0,1,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,1,0,1,2,1,2,1},
//		    {1,1,1,2,1,2,1,0,1,1,1,0,1,2,1,0,1,1,1,1,0,0,1,2,1,0,1,1,1,0,1,2,1,2,1},
//		    {0,0,1,2,1,2,1,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,2,1,2,0},
//		    {1,1,1,2,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,2,1},
//		    {1,2,2,2,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,2,1},
//		    {1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1},
//		    {1,2,1,0,0,2,1,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,0,1,2,1},
//		    {1,2,1,0,0,2,1,0,1,1,1,0,1,2,1,0,1,1,1,1,0,0,1,2,1,0,1,1,1,0,1,0,1,2,1},
//		    {1,2,1,1,1,2,1,0,1,0,1,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,1,0,1,0,1,2,1},
//		    {1,2,2,2,1,2,1,0,1,1,1,0,1,2,1,0,1,1,1,1,0,0,1,2,1,0,1,1,1,0,1,0,1,2,1},
//		    {1,1,1,2,1,2,1,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,0,1,2,1},
//		    {0,0,1,2,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,0,1,2,0},
//		    {1,1,1,2,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,2,1},
//		    {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
//		    {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
//	};
//	private int[][] map = {
//	    {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2},
//	    {2,0,1,0,2,0,1,1,1,1,1,0,2,0,1,1,1,1,1,1,1,0,2,0,1,1,1,1,1,1,0,2,0,1,1,1,0,0,0,1,0,2,0,1,1,1,0,2,0,1,1,1,0,2,0,2},
//	    {2,0,1,0,0,2,1,0,0,0,0,0,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,0,1,1,1,1,1,1,1,1,0,1,2,0,1,1,1,0,2,0,1,1,1,0,2},
//	    {2,2,2,2,2,1,0,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0,0,0,0,0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2},
//	    {1,1,1,0,2,0,1,2,2,2,2,2,1,2,1,1,1,0,2,0,1,1,1,1,1,1,0,0,0,0,0,0,0,1,2,0,1,1,1,0,2,0,1,0,1,1,1,0,2,0,1,1,1,0,2,2},
//	    {0,0,0,0,2,0,1,2,0,1,1,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,0,0,0,0,1,2,0,0,0,0},
//	    {1,1,1,0,2,0,1,2,0,1,0,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,0,0,0,0,1,2,0,0,0,0},
//	    {0,0,0,0,2,0,1,2,2,2,2,2,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,2,0,0,0,0,0,1,2,0,0,0,0,0,0,0},
//	    {1,1,1,0,2,0,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,0,2,1},
//	    {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2},
//	    {2,0,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,2,1,2},
//	    {2,0,1,0,0,2,1,0,0,0,0,0,1,2,1,0,0,0,0,0,0,0,1,2,1,0,0,0,0,0,1,0,1,2,1,0,0,0,0,0,1,2,1,0,1,1,1,0,1,2,1,0,1,2,1,0},
//	    {2,0,1,0,0,2,1,0,1,1,1,0,1,2,1,0,1,1,1,1,0,0,1,2,1,0,1,1,1,0,1,0,1,2,1,0,1,0,1,0,1,2,1,0,1,0,1,0,1,2,1,0,1,2,1,0},
//	    {2,0,1,1,1,2,1,0,1,0,1,0,1,2,1,0,1,0,0,1,0,0,1,2,1,0,1,0,1,0,1,0,1,2,1,0,1,0,1,0,1,2,1,0,1,0,1,0,1,2,1,0,1,2,1,0},
//	    {2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2}
//	};
	private int[][] map= {
	  {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
	  {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
	  {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,0,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
	  {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,0,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
	  {1,2,2,2,2,2,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0,0,0,0,0,0,0,0,0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
	  {1,1,1,1,1,2,1,1,1,2,2,2,2,2,2,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,0,0,1,1,1,0,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
	  {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,0,0,0,0,0,0,1,0,1,1,1,2,1,0,0,0,0,1,1,2,1,1,1,1,1},
	  {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,1,0,1,1,1,2,1,0,1,1,1,1,1,2,1,1,1,1,1},
	  {0,0,0,0,0,2,1,1,1,2,2,2,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,1,0,1,1,1,2,1,0,1,1,1,1,1,2,0,0,0,0,0},
	  {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,1,1,1,1,1,1,1,0,1,1,1,2,1,0,0,2,2,2,2,2,1,1,1,1,1},
	  {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,0,0,0,0,0,0,0,0,0,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
	  {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,0,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
	  {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
	  {1,2,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,2,2,2,1,1,2,2,2,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,2,1},
	  {1,0,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,0,1,1,0,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,0,1},
	  {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,0,0,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
	  {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
	};
	public Maze() {
		setBackground(Color.BLACK);
		setOpaque(true);
		Dimension boardSize=new Dimension(map[0].length*tileSize, map.length*tileSize);
		setAlignmentX(0.0f);
		setAlignmentY(0.0f);
		setPreferredSize(boardSize);
	}
	@Override 
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		Graphics2D g2=(Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		int pelletSize=6, pelletOffset=(tileSize-pelletSize)/2;
		
		for(int r=0;r<map.length;r++) {
			for(int c=0;c<map[r].length;c++) {
				int x=c*tileSize, y=r*tileSize;
				if(map[r][c]==1) {
					g2.setColor(Color.BLUE);
					g2.drawRect(x, y, tileSize-1, tileSize-1); // -1 so border sits exactly on the cell
				}
				else if(map[r][c]==2) {
					g2.setColor(Color.WHITE); 
					g2.fillOval(x+pelletOffset, y+pelletOffset, pelletSize, pelletSize); // +pelletOffset to place pellet in middle of tile
				}
			}
		}
		
		g2.dispose();
	}
	
	public boolean interactionWith(int x, int y, int playerSize) {
		int leftCol=x/tileSize, rightCol=(x+playerSize-1)/tileSize;
		int topRow=y/tileSize, bottomRow=(y+playerSize-1)/tileSize;
		for(int r=topRow;r<=bottomRow;r++) {
			for(int c=leftCol;c<=rightCol;c++) {
				if(map[r][c]==1) return true;
				else if(map[r][c]==2) map[r][c]=0;
			}
		}
		return false;
	}
	
}



public class pacmanBlueprint {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> { new GameFrame().setVisible(true); });
	}

}
