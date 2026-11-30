package ex3Full;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

@SuppressWarnings("serial")
class GameFrame extends JFrame {
	protected int playerX=(int)(35.5*Maze.tileSize), playerY=15*Maze.tileSize, playerDX=0, playerDY=0, nextDX=playerDX, nextDY=playerDY; // for map 2
	protected int playerMouthSpeed=7, mouthHalfAngle=45, facingAngle=180, nextAngle=facingAngle; // initially fully open facing left
	protected int pelletRespawnTimer=0, cherryRespawnTimer=0;
	protected final int playerSize=25, playerSpeed=(int)(0.16*Maze.tileSize);
//	private int redX=0, redY=0, blueX=0, blueY=0, yellowX=0, yellowY=0, pinkX=0, pinkY=0;
	
	protected JPanel board, player;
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
		
		Timer gameLoop=new Timer(16, _ -> {
			updateGame();
			pelletRespawnTimer++; cherryRespawnTimer++;
			player.repaint();
		});
		gameLoop.start();
		
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				handleKey(e.getKeyCode());
			}
		});
		setFocusable(true);
}	
	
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
//		currentDirection=(pressedDirection==currentDirection ? Direction.none:pressedDirection); // toggle keys
		currentDirection=pressedDirection;
	}
	private void syncDirection() {
		nextDX=nextDY=0;
		switch(currentDirection) {
			case Direction.up:
				nextDY=-playerSpeed; 
				nextAngle=90;
				break;
			case Direction.down:
				nextDY=playerSpeed; 
				nextAngle=270;
				break;
			case Direction.right:
				nextDX=playerSpeed;
				nextAngle=0;
				break;
			case Direction.left:
				nextDX=-playerSpeed;
				nextAngle=180;
				break;
			default:
				break;
		}
	}
	
	
	
	private void updateGame() {
		updatePlayer();
		if(!updateMaze()) updateMouth();
	}
	private void updatePlayer() {
		syncDirection();
		if((playerDX!=nextDX || playerDY!=nextDY) && !maze.isWallAtPixel(playerX+nextDX, playerY+nextDY, playerSize)) {
			playerDX=nextDX;
			playerDY=nextDY;
			facingAngle=nextAngle;
			mouthHalfAngle=45;
		}
		playerX+=playerDX;
		playerY+=playerDY;
	}
	private boolean updateMaze() {
		maze.consume(playerX, playerY, playerSize);
		if(pelletRespawnTimer>=100) {
			maze.manageTimers();
			pelletRespawnTimer=0;
		}
		if(cherryRespawnTimer>=62.5) { // 62.5: 1 second; 125: 2 seconds; 250: 4 seconds
			if(!maze.cherryExists) maze.spawnCherry(playerX,playerY);
			cherryRespawnTimer=0;
		}
		if(maze.isWallAtPixel(playerX, playerY, playerSize)) {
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
