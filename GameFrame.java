import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

@SuppressWarnings("serial")
class GameFrame extends JFrame {
	protected int playerDX=0, playerDY=0, nextDX=playerDX, nextDY=playerDY;
	protected int playerMouthSpeed=7, mouthHalfAngle=45, facingAngle=180, nextAngle=facingAngle; // initially fully open facing left
	private int col, row;

	private final int totalPellets=281, tileSize=Maze.tileSize; 
	protected boolean secondPowerup=false, thirdPowerup=false;
	protected final int playerSpeed=(int)(0.17*tileSize);
	protected double baseGhostSpeed=0.12*tileSize, ghostSpeed=baseGhostSpeed;
	
	private long lastUpdate;
	private double accumulator=0;
	private final double stepMS=16;
	private boolean over=false;
	
	protected Entity player, red, blue, green, pink;
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop, ghostRedLoop,ghostPinkLoop,ghostGreenLoop,ghostBlueLoop, powerupLoop;
	private SoundEffect normalMove=new SoundEffect("assets/LagTrain.wav");
	
	String playerName;
	Scoreboard SB;
	
	Stack redPath=new Stack(), pinkPath=new Stack(), greenPath=new Stack(), bluePath=new Stack();
	Queue redStore=new Queue(), pinkStore=new Queue(), greenStore=new Queue(), blueStore=new Queue();
	
	protected JPanel board, playerPanel;
	private final JLabel hud=new JLabel();
	private Maze maze;
	
	public GameFrame(String playerName, Scoreboard SB) {
		this.playerName = playerName;
		this.SB = SB;
		
		setIconImage((new ImageIcon("assets/paku.jpg")).getImage());
		setTitle("PakuPaku");
		int entitySize=20;
		player=new Entity(36*tileSize, 15*tileSize, new Rectangle(0,0, entitySize, entitySize), entitySize);
		red=new Entity(36*tileSize,6*tileSize,new Rectangle(0,0,entitySize,entitySize), entitySize);
		blue=new Entity(38*tileSize,8*tileSize,new Rectangle(0,0,entitySize,entitySize), entitySize);
		green=new Entity(36*tileSize,8*tileSize,new Rectangle(0,0,entitySize,entitySize), entitySize);
		pink=new Entity(34*tileSize,8*tileSize,new Rectangle(0,0,entitySize,entitySize), entitySize);
		
		maze=new Maze(player, new Entity[] {red,blue,green,pink});
		Dimension boardSize=maze.getPreferredSize();
		
		playerPanel=new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				
				Graphics2D g2=(Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				
				g2.setColor(Color.YELLOW);
				int arcAngle=360-(2*mouthHalfAngle), startingAngle=facingAngle+mouthHalfAngle;
				g2.fillArc(player.x, player.y, player.size, player.size, startingAngle, arcAngle);
				
				g2.dispose();
			}
		};
		playerPanel.setOpaque(false);
		playerPanel.setAlignmentX(0.0f);
		playerPanel.setAlignmentY(0.0f);
		playerPanel.setPreferredSize(boardSize);
		
		JPanel ghostsPanel=new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				
				Graphics2D g2= (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
				int[] xPoints, yPoints;
				xPoints = new int[]{red.x-10+tileSize/2,red.x+10+tileSize/2, red.x+tileSize/2};
				yPoints = new int[]{red.y+20,red.y+20,red.y};	
				if(!red.frightenedState) g2.setColor(Color.RED);
				else g2.setColor(Color.WHITE);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{pink.x-10+tileSize/2,pink.x+10+tileSize/2, pink.x+tileSize/2};
				yPoints = new int[]{pink.y+20,pink.y+20,pink.y};
				if(!pink.frightenedState) g2.setColor(Color.PINK);
				else g2.setColor(Color.WHITE);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{green.x-10+tileSize/2,green.x+10+tileSize/2, green.x+tileSize/2};
				yPoints = new int[]{green.y+20,green.y+20,green.y};
				if(!green.frightenedState) g2.setColor(Color.GREEN);
				else g2.setColor(Color.WHITE);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{blue.x-10+tileSize/2,blue.x+10+tileSize/2, blue.x+tileSize/2};
				yPoints = new int[]{blue.y+20,blue.y+20,blue.y};
				if(!blue.frightenedState) g2.setColor(Color.blue);
				else g2.setColor(Color.WHITE);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		
		ghostsPanel.setOpaque(false);
		ghostsPanel.setAlignmentX(0.0f);
		ghostsPanel.setAlignmentY(0.0f);
		ghostsPanel.setPreferredSize(boardSize);

		board=new JPanel() {
		    @Override
		    public boolean isOptimizedDrawingEnabled() { return false; }
		};
		board.setLayout(new OverlayLayout(board));
		board.setBackground(Color.BLACK);
		board.setOpaque(true);
		board.setAlignmentX(0.0f);
		board.setAlignmentY(0.0f);
		board.setPreferredSize(boardSize);

		board.add(playerPanel);
		board.add(ghostsPanel);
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
		
		col=maze.map[0].length;
		row=maze.map.length;
		
		gameLoop=new Timer(8, _ -> {
			long currentUpdate=System.nanoTime();
			accumulator+=(currentUpdate-lastUpdate)/1000000.0;
			lastUpdate=currentUpdate;
			
			Entity[] all={player, red, blue, green, pink};
			Rectangle[] old=new Rectangle[5];
			for(int i=0;i<5;i++) old[i]=all[i].bounds();
			ghostSpeed=baseGhostSpeed+maze.score/10000.0;
			
			int steps=0;
			while(accumulator>=stepMS && steps<5 && !over) {
				updateGame();
				accumulator-=stepMS;
				steps++;
			}
			if(steps==5) accumulator=0;
			
			for(int i=0;i<5;i++) {
				Rectangle dirty=old[i].union(all[i].bounds());
				dirty.grow(tileSize, tileSize);
				playerPanel.repaint(dirty);	
			}
			
			if(!thirdPowerup && maze.eatenPellets>=3*totalPellets) {
				maze.spawnPowerup();
				thirdPowerup=true;
			}
			else if(!secondPowerup && maze.eatenPellets>=totalPellets) {
				maze.spawnPowerup();
				secondPowerup=true;
			}
		    Toolkit.getDefaultToolkit().sync(); // forces screen to refresh instantly instead of trying to optimize 
		});
		
		pelletPowerupLoop=new Timer(Maze.pelletPowerupTimer, _ -> {
			maze.managePelletRespawn();
			maze.managePowerups();
		});
		cherryLoop=new Timer(500, _ -> {
			if(!maze.cherryExists) maze.spawnCherry(player.x,player.y);
		});
		
		ghostRedLoop=new Timer(100, _ -> { repath(red,redPath,this::redFind); });
		ghostPinkLoop=new Timer(100, _ -> { repath(pink,pinkPath,this::pinkFind); });
		ghostBlueLoop=new Timer(100, _ -> { repath(blue,bluePath,this::blueFind); });	
		ghostGreenLoop=new Timer(100, _ -> { repath(green,greenPath,this::greenFind); });
		
		lastUpdate=System.nanoTime();
		gameLoop.start();
		pelletPowerupLoop.start();
		cherryLoop.start();
		
		normalMove.play();
		
		ghostRedLoop.setInitialDelay(2000); 
		ghostRedLoop.start();
		
		ghostPinkLoop.setInitialDelay(4000);
		ghostPinkLoop.start();
		
		ghostGreenLoop.setInitialDelay(6000);
		ghostGreenLoop.start();
		
		ghostBlueLoop.setInitialDelay(8000); 
		ghostBlueLoop.start();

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
		updateGhosts();
		if(!updateMaze()) updateMouth(); 
		if(maze.playerDeath()) gameOver();
		else updateHUD(); 
	}
	private void updatePlayer() {
		syncDirection();
		boolean changedDir=(playerDX!=nextDX || playerDY!=nextDY);
		boolean blockedTurn=(player.x<0 || player.x>=col*tileSize) && nextDY!=0;
		if(changedDir && !blockedTurn && !maze.isWallAtPixel(player.x+nextDX, player.y+nextDY)) {
			playerDX=nextDX;
			playerDY=nextDY;
			facingAngle=nextAngle;
			mouthHalfAngle=45;
		}
	    int fullXCycle=col*tileSize+tileSize;
	    player.x=(player.x+playerDX+player.size+fullXCycle)%fullXCycle-player.size;
		player.y+=playerDY;
	}
	private boolean updateMaze() {
		maze.consume();
		if(maze.isWallAtPixel(player.x, player.y)) {
			player.x-=playerDX;
			player.y-=playerDY;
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
	
	private void updateGhosts() {
		updateGhost(redPath,red);
		updateGhost(pinkPath,pink);
		updateGhost(greenPath,green);
		updateGhost(bluePath,blue);
	}
	
	private boolean isInBounds(int x, int y) { return (x>=0 && x<col && y>=0 && y<row); } 
	private boolean isValidWallEdge(int x, int y, boolean[][] vis) { return isInBounds(x, y) && !vis[x][y]; }
	private boolean isValidEdge(int x, int y, boolean[][] vis) { return (isInBounds(x, y) && !vis[x][y] && !maze.isWallAtPixel(x*tileSize, y*tileSize)); }	
	private void bfs(Queue store, boolean[][] vis, Point[][] parents, int startX, int startY, int targetX, int targetY) {
		startX/=tileSize;
		startY/=tileSize;
		targetX/=tileSize;
		targetY/=tileSize;
		
		store.enqueue(startX, startY);
		vis[startX][startY]=true;
		
		while(!store.isEmpty()) {
			int[] top=store.peek();
			int x=top[0], y=top[1];
			Point currentPoint=new Point(x,y);
			store.dequeue();
			if(x==targetX && y==targetY) break;
			
			Point[] adj=new Point[] {new Point(x-1,y), new Point(x+1,y), new Point(x,y+1), new Point(x,y-1)};
			for(Point nextPoint:adj) {
				int nextX=nextPoint.x, nextY=nextPoint.y;
				if(isValidEdge(nextX, nextY, vis)) {
					store.enqueue(nextX, nextY);
					parents[nextX][nextY]=currentPoint;
					vis[nextX][nextY]=true;
				}
			}
		}
	}
	private int[] reverseBfs(Queue store, boolean[][] vis, int startX, int startY) { // run back till u find a non-wall
		store.enqueue(startX, startY);
		vis[startX][startY]=true;
		
		int[] newTarget=new int[2];
		
		while(!store.isEmpty()) {
			int[] top=store.peek();
			int x=top[0], y=top[1];
			store.dequeue();
			if(!maze.isWallAtPixel(x*tileSize,y*tileSize)) {
				newTarget[0]=x*tileSize;
				newTarget[1]=y*tileSize;
				break;
			}	
			
			Point[] adj=new Point[] {new Point(x-1,y), new Point(x+1,y), new Point(x,y+1), new Point(x,y-1)};
			for(Point nextPoint:adj) {
				int nextX=nextPoint.x, nextY=nextPoint.y;
				if(isValidWallEdge(nextX, nextY, vis)) {
					store.enqueue(nextX, nextY);
					vis[nextX][nextY]=true;
				}
			}
		}
		
		return newTarget;
	}
	
	private void following(int startX, int startY, int targetX, int targetY, Point[][] parents, Stack path) {
		int i=(targetX)/tileSize,j=(targetY)/tileSize;
		if(parents[i][j]==null) return;
		int CX=startX/tileSize,CY=startY/tileSize;
		while(i!=CX||j!=CY) {
			path.push(i*tileSize,j*tileSize);
			Point p=parents[i][j];
			i=p.x;
			j=p.y;
		}
	}
	
	private void updateGhost(Stack path, Entity ghost) {
		if(path.isEmpty()) return;
		
		ghost.moveable+=ghostSpeed;
		int move=(int)ghost.moveable;
		ghost.moveable-=move;
		if(move==0) return;
		
		int[] next=path.peek();
		Point tar=new Point(next[0],next[1]);
		
		if(ghost.x<tar.x) {
			ghost.x=Math.min(ghost.x+move,tar.x);
			ghost.movementDirection=Direction.right;
		}
		else if(ghost.x>tar.x) {
			ghost.x=Math.max(ghost.x-move,tar.x);
			ghost.movementDirection=Direction.left;
		}
		else if(ghost.y<tar.y) {
			ghost.y=Math.min(ghost.y+move,tar.y);
			ghost.movementDirection=Direction.down;
		}
		else if(ghost.y>tar.y) {
			ghost.y=Math.max(ghost.y-move,tar.y);
			ghost.movementDirection=Direction.up;
		}
		if(ghost.x==tar.x&&ghost.y==tar.y) path.pop();
	}
	
	private void repath(Entity g, Stack path, Runnable find) {
		int realX=g.x, realY=g.y;
		if(realX%tileSize==0&&realY%tileSize==0) {
			find.run();
			return;
		}
		if(path.isEmpty()) return;
		int nextX=path.peek()[0], nextY=path.peek()[1];
		g.x=nextX; g.y=nextY; // search from the tile it's moving to
		find.run();
		g.x=realX; g.y=realY; // put it back
		path.push(nextX,nextY); // finish the current step first
	}
	
	// red ghost movement:
	boolean[][] redVis;
	Point[][] redParents;
	private void redFind() {
		if(red.x%tileSize!=0||red.y%tileSize!=0) return;
		
		redStore.clear();
		redPath.clear();
		redVis=new boolean[col+1][row+1];
		redParents=new Point[col+1][row+1];
		
		if(!red.frightenedState) {
			red.targetX=player.x+player.size/2;
			red.targetY=player.y+player.size/2;
			
			red.targetX=Math.max(0,Math.min(red.targetX, (col-1)*tileSize));
			red.targetY=Math.max(0,Math.min(red.targetY, (row-1)*tileSize));	
		}
		
		bfs(redStore, redVis, redParents, red.x, red.y, red.targetX, red.targetY);
		
		if(redVis[red.targetX/tileSize][red.targetY/tileSize]) following(red.x,red.y,red.targetX,red.targetY,redParents,redPath);
	}
	
	// pink ghost movement
	boolean[][] pinkVis;
	Point[][] pinkParents;
	
	private void pinkFind() {
		if(pink.x%tileSize!=0 || pink.y%tileSize!=0) return;
		
		pinkPath.clear();
		pinkStore.clear();
		pinkVis=new boolean[col+1][row+1];
		pinkParents=new Point[col+1][row+1];
		
		if(!pink.frightenedState) {
			pink.targetX=player.x;
			pink.targetY=player.y;
			if(currentDirection==Direction.up) pink.targetY=(player.y/tileSize-4)*tileSize;
			else if(currentDirection==Direction.down) pink.targetY=(player.y/tileSize+4)*tileSize;
			else if(currentDirection==Direction.left) pink.targetX=(player.x/tileSize-4)*tileSize;
			else if(currentDirection==Direction.right) pink.targetX=(player.x/tileSize+4)*tileSize;
			pink.targetX=Math.max(0,Math.min(pink.targetX, (col-1)*tileSize));
			pink.targetY=Math.max(0,Math.min(pink.targetY, (row-1)*tileSize));
			

			if(maze.isWallAtPixel(pink.targetX,pink.targetY)) {
				int[] newTargetPink=reverseBfs(pinkStore, pinkVis, pink.targetX/tileSize, pink.targetY/tileSize);
				pink.targetX=newTargetPink[0];
				pink.targetY=newTargetPink[1];
				pinkStore.clear();
				pinkVis=new boolean[col+1][row+1];
			}	
		}
		
		if(pink.x/tileSize==(pink.targetX)/tileSize && pink.y/tileSize==(pink.targetY)/tileSize) return;
		
		bfs(pinkStore, pinkVis, pinkParents, pink.x, pink.y,pink.targetX, pink.targetY);
		
		if(pinkVis[pink.targetX/tileSize][pink.targetY/tileSize]) following(pink.x,pink.y,pink.targetX,pink.targetY,pinkParents,pinkPath);
	}
	
	// green ghost movement:
	boolean[][] greenVis;
	Point[][] greenParents;
	
	private void greenFind() {
		if(green.x%tileSize!=0||green.y%tileSize!=0) return;
		
		greenStore.clear();
		greenPath.clear();
		greenVis=new boolean[col+1][row+1];
		greenParents=new Point[col+1][row+1];
		
		if(!green.frightenedState) {
			green.targetX=player.x; 
			green.targetY=player.y;
			int dx=player.x-green.x, dy=player.y-green.y;
			int distSq=dx*dx+dy*dy, range=8*tileSize;;
			if(distSq<=range*range) { green.targetX=tileSize; green.targetY=15*tileSize; }
			green.targetX=Math.max(0, Math.min(green.targetX, (col-1)*tileSize));
			green.targetY=Math.max(0, Math.min(green.targetY, (row-1)*tileSize));	
		}
		
	    bfs(greenStore, greenVis, greenParents, green.x, green.y, green.targetX, green.targetY);

		if(greenVis[green.targetX/tileSize][green.targetY/tileSize]) following(green.x,green.y,green.targetX,green.targetY,greenParents,greenPath);
	}
		
		
	// blue ghost movement:
	boolean[][] blueVis;
	Point[][] blueParents;

	private void blueFind() {
		if(blue.x%tileSize!=0||blue.y%tileSize!=0) return;
		bluePath.clear();
		blueStore.clear();
		blueVis=new boolean[col+1][row+1];
		blueParents=new Point[col+1][row+1];
		
		if(!blue.frightenedState) {
			int twoPointX=player.x/tileSize,twoPointY=player.y/tileSize;
			if(currentDirection==Direction.up) twoPointY-=2;
			else if(currentDirection==Direction.down) twoPointY+=2;
			else if(currentDirection==Direction.left) twoPointX-=2;
			else if(currentDirection==Direction.right) twoPointX+=2;
			int redCoX=red.x/tileSize,redCoY=red.y/tileSize;
			blue.targetX=((twoPointX-redCoX)*2+redCoX)*tileSize;
			blue.targetY=((twoPointY-redCoY)*2+redCoY)*tileSize;
			

			blue.targetX=Math.max(0, Math.min(blue.targetX, (col-1)*tileSize));
			blue.targetY=Math.max(0, Math.min(blue.targetY, (row-1)*tileSize));
			
			if(maze.isWallAtPixel(blue.targetX,blue.targetY)) {
				int[] newTargetBlue=reverseBfs(blueStore, blueVis, blue.targetX/tileSize, blue.targetY/tileSize);
				blue.targetX=newTargetBlue[0];
				blue.targetY=newTargetBlue[1];
				blueStore.clear();
				blueVis=new boolean[col+1][row+1];
			}
		}
		
		if(blue.x/tileSize==blue.targetX/tileSize && blue.y/tileSize==blue.targetY/tileSize) return;
		
	    bfs(blueStore,blueVis,blueParents,blue.x,blue.y,blue.targetX,blue.targetY);

		if(blueVis[blue.targetX/tileSize][blue.targetY/tileSize]) following(blue.x,blue.y,blue.targetX,blue.targetY,blueParents,bluePath);
	}
	
	
	private void gameOver() {
		if(over) return;
		over=true;
		
		normalMove.fadeOut();
		gameLoop.stop();
		pelletPowerupLoop.stop();
		cherryLoop.stop();
		ghostRedLoop.stop();
		ghostPinkLoop.stop();
		ghostGreenLoop.stop();
		ghostBlueLoop.stop();
		
		Timer delay = new Timer(1000, _ -> {
			ScoreEntry entry=new ScoreEntry(playerName, maze.score);
			SB.add(entry);
			new EndScreen(SB, entry).setVisible(true);
			dispose();
		});
		delay.setRepeats(false); 
		delay.start();
	}
}
