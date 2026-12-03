import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

@SuppressWarnings("serial")
class GameFrame extends JFrame {
	protected int playerDX=0, playerDY=0, nextDX=playerDX, nextDY=playerDY;
	protected int playerMouthSpeed=7, mouthHalfAngle=45, facingAngle=180, nextAngle=facingAngle; // initially fully open facing left
	private final int totalPellets=617;
	protected boolean secondPowerup=false, thirdPowerup=false;
	protected final int playerSize=25, playerSpeed=(int)(0.18*Maze.tileSize);
	protected Entity playerEntity, red, blue, yellow, pink;
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop;
	
	String playerName;
	Scoreboard SB;
	
	protected JPanel board, player;
	private final JLabel hud=new JLabel();
	private Maze maze;
	
	public GameFrame(String playerName, Scoreboard SB) {
		this.playerName = playerName;
		this.SB = SB;
		
		playerEntity=new Entity((int)(35.5*Maze.tileSize), 15*Maze.tileSize, new Rectangle(0,0,playerSize, playerSize));
		red=new Entity(36*Maze.tileSize,6*Maze.tileSize,new Rectangle(0,0,20,20));
		blue=new Entity(Maze.tileSize,Maze.tileSize,new Rectangle(0,0,20,20));
		yellow=new Entity(Maze.tileSize,Maze.tileSize,new Rectangle(0,0,20,20));
		pink=new Entity(34*Maze.tileSize,8*Maze.tileSize,new Rectangle(0,0,20,20));
		maze=new Maze(playerEntity, new Entity[] {red,blue,yellow,pink});
		Dimension boardSize=maze.getPreferredSize();
		
		player=new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				
				Graphics2D g2=(Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				
				g2.setColor(Color.YELLOW);
				int arcAngle=360-(2*mouthHalfAngle), startingAngle=facingAngle+mouthHalfAngle;
				g2.fillArc(playerEntity.x, playerEntity.y, playerSize, playerSize, startingAngle, arcAngle);
				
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

		hud.setOpaque(true);
		hud.setBackground(Color.BLACK);
		hud.setForeground(Color.WHITE);
		hud.setFont(new Font("Monospaced", Font.BOLD, 16));
		add(hud, BorderLayout.NORTH);
		
		pack();
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		gameLoop=new Timer(16, _ -> {
			Entity[] all={playerEntity, red, blue, yellow, pink};
			Rectangle[] old=new Rectangle[5];
			for(int i=0;i<5;i++) old[i]=all[i].bounds();
			updateGame();
			for(int i=0;i<5;i++) {
				Rectangle dirty=old[i].union(all[i].bounds());
				dirty.grow(Maze.tileSize, Maze.tileSize);
				player.repaint(dirty);	
			}
			if(!thirdPowerup && Maze.eatenPellets>=3*totalPellets) {
				maze.spawnPowerup();
				thirdPowerup=true;
			}
			else if(!secondPowerup && Maze.eatenPellets>=totalPellets) {
				maze.spawnPowerup();
				secondPowerup=true;
			}
		    Toolkit.getDefaultToolkit().sync(); // forces screen to refresh instantly instead of trying to optimize 
		});
		pelletPowerupLoop=new Timer(250, _ -> {
			maze.managePelletRespawn();
			maze.managePowerups();
		});
		cherryLoop=new Timer(3000, _ -> {
			if(!maze.cherryExists) maze.spawnCherry(playerEntity.x,playerEntity.y);
		});
		gameLoop.start();
		pelletPowerupLoop.start();
		cherryLoop.start();
		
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
			default -> Direction.none;
		};
		if(pressedDirection==Direction.none) return;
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
		updateHUD();
		if(!updateMaze()) updateMouth();
	}
	private void updatePlayer() {
		syncDirection();
		if((playerDX!=nextDX || playerDY!=nextDY) && !maze.isWallAtPixel(playerEntity.x+nextDX, playerEntity.y+nextDY, playerSize+2)) {
			playerDX=nextDX;
			playerDY=nextDY;
			facingAngle=nextAngle;
			mouthHalfAngle=45;
		}
		playerEntity.x+=playerDX;
		playerEntity.y+=playerDY;
	}
	private boolean updateMaze() {
		maze.consume();
		if(maze.isWallAtPixel(playerEntity.x, playerEntity.y, playerSize+2)) {
			playerEntity.x-=playerDX;
			playerEntity.y-=playerDY;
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
	
	private void updateHUD() {
		hud.setText("  Score: "+maze.score);
	}
	
	
//	private void gameOver() {
//		gameLoop.stop();
//		pelletPowerupLoop.stop();
//		cherryLoop.stop();
////		ghostTimer.stop();
//		ScoreEntry entry=new ScoreEntry(playerName, maze.score);
//		SB.add(entry);
//		new EndScreen(SB, entry).setVisible(true);
//		dispose();
//	}
}
