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
	protected final int playerSize=20, playerSpeed=(int)(0.2*tileSize);
	protected double ghostSpeed=3+(double)Maze.eatenPellets/totalPellets;
	
	protected Entity player, red, blue, green, pink;
<<<<<<< HEAD
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop, ghostRedLoop,ghostPinkLoop,ghostGreenLoop,ghostBlueLoop,powerTime;
=======
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop, ghostRedLoop, ghostPinkLoop, ghostGreenLoop, ghostBlueLoop;
>>>>>>> 40d579e964e68dedc234127529632020b6cee5c4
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
		
		player=new Entity((int)(35.5*tileSize), 15*tileSize, new Rectangle(0,0,playerSize, playerSize),ghostState.normal);
		red=new Entity(36*tileSize,6*tileSize,new Rectangle(0,0,20,20),ghostState.normal);
		blue=new Entity(38*tileSize,8*tileSize,new Rectangle(0,0,20,20),ghostState.normal);
		green=new Entity(36*tileSize,8*tileSize,new Rectangle(0,0,20,20),ghostState.normal);
		pink=new Entity(34*tileSize,8*tileSize,new Rectangle(0,0,20,20),ghostState.normal);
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
				g2.fillArc(player.x, player.y, playerSize, playerSize, startingAngle, arcAngle);
				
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
				g2.setColor(Color.red);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{pink.x-10+tileSize/2,pink.x+10+tileSize/2, pink.x+tileSize/2};
				yPoints = new int[]{pink.y+20,pink.y+20,pink.y};
				g2.setColor(Color.pink);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{green.x-10+tileSize/2,green.x+10+tileSize/2, green.x+tileSize/2};
				yPoints = new int[]{green.y+20,green.y+20,green.y};
				g2.setColor(Color.GREEN);
				g2.fillPolygon(xPoints, yPoints, 3);
				
				xPoints = new int[]{blue.x-10+tileSize/2,blue.x+10+tileSize/2, blue.x+tileSize/2};
				yPoints = new int[]{blue.y+20,blue.y+20,blue.y};
				g2.setColor(Color.blue);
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
		
		gameLoop=new Timer(16, _ -> {
			Entity[] all={player, red, blue, green, pink};
			Rectangle[] old=new Rectangle[5];
			for(int i=0;i<5;i++) old[i]=all[i].bounds();
			updateGame();
			for(int i=0;i<5;i++) {
				Rectangle dirty=old[i].union(all[i].bounds());
				dirty.grow(tileSize, tileSize);
				playerPanel.repaint(dirty);	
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
			if(!maze.cherryExists) maze.spawnCherry(player.x,player.y);
		});
		
		ghostRedLoop=new Timer(250, _ -> {
			repath(red,redPath,this::redFind);
		});
		ghostPinkLoop=new Timer(250, _ -> {
			repath(pink,pinkPath,this::pinkFind);
		});
		ghostBlueLoop=new Timer(250, _ -> {
			repath(blue,bluePath,this::blueFind);
		});	
		ghostGreenLoop=new Timer(250, _ -> {
			repath(green,greenPath,this::greenFind);
		});
		gameLoop.start();
		pelletPowerupLoop.start();
		cherryLoop.start();
		
		ghostRedLoop.setInitialDelay(2000); 
		ghostRedLoop.start();
		
		ghostPinkLoop.setInitialDelay(4000);
		ghostPinkLoop.start();
		
		ghostGreenLoop.setInitialDelay(6000);
		ghostGreenLoop.start();
		
		ghostBlueLoop.setInitialDelay(8000); 
		ghostBlueLoop.start();

		normalMove.play();
		
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				handleKey(e.getKeyCode());
			}
		});
		setFocusable(true);
	}	
	
	private Direction currentDirection=Direction.right;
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
		updateHUD();
		if(maze.playerDeath()) gameOver();
		if(!updateMaze()) updateMouth();
	}
	private void updatePlayer() {
		syncDirection();
		if((playerDX!=nextDX || playerDY!=nextDY) && !maze.isWallAtPixel(player.x+nextDX, player.y+nextDY, playerSize+2)) {
			playerDX=nextDX;
			playerDY=nextDY;
			facingAngle=nextAngle;
			mouthHalfAngle=45;
		}
		player.x+=playerDX;
		player.y+=playerDY;
	    int fullCycle=col*tileSize+tileSize;
	    player.x=(player.x+playerSize+fullCycle)%fullCycle-playerSize;
	}
	private boolean updateMaze() {
		maze.consume();
		if(maze.isWallAtPixel(player.x, player.y, playerSize+2)) {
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
	private boolean isValidEdge(int x, int y, boolean[][] vis) { return (isInBounds(x, y) && !vis[x][y] && !maze.isWallAtPixel(x*tileSize, y*tileSize, playerSize)); }	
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
			if(!maze.isWallAtPixel(x*tileSize,y*tileSize,playerSize)) {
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
	
	private void updateGhost(Stack path,Entity ghost) {
		if(path.isEmpty()) return;
		int[] next=path.peek();
		Point tar=new Point(next[0],next[1]);

		if(ghost.x<tar.x) {
			ghost.x=(int)Math.min(ghost.x+ghostSpeed,tar.x);
			ghost.movementDirection=Direction.right;
		}
		else if(ghost.x>tar.x) {
			ghost.x=(int)Math.max(ghost.x-ghostSpeed,tar.x);
			ghost.movementDirection=Direction.left;
		}
		else if(ghost.y<tar.y) {
			ghost.y=(int)Math.min(ghost.y+ghostSpeed,tar.y);
			ghost.movementDirection=Direction.down;
		}
		else if(ghost.y>tar.y) {
			ghost.y=(int)Math.max(ghost.y-ghostSpeed,tar.y);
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
		g.x=nextX; g.y=nextY;      // search from the tile it's moving to
		find.run();
		g.x=realX; g.y=realY;      // put it back
		path.push(nextX,nextY);    // finish the current step first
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
		
		red.targetX=player.x+playerSize/2;
		red.targetY=player.y+playerSize/2;
		
		red.targetX=Math.max(0,Math.min(red.targetX, (col-1)*tileSize));
		red.targetY=Math.max(0,Math.min(red.targetY, (row-1)*tileSize));
		
		bfs(redStore, redVis, redParents, red.x, red.y, red.targetX, red.targetY);
		
		if(redVis[red.targetX/tileSize][red.targetY/tileSize]) following(red.x,red.y,red.targetX,red.targetY,redParents,redPath);
	}
	
	// pink ghost movement
	boolean[][] pinkVis;
	Point[][] pinkParents;
<<<<<<< HEAD
	public void getTheNearestReachablePoint() {
		pinkStore.clear();
		pinkVis=new boolean[col+1][row+1];
		
		int[] newTargetPink=reverseBfs(pinkStore, pinkVis, pink.targetX/tileSize, pink.targetY/tileSize);
		pink.targetX=newTargetPink[0];
		pink.targetY=newTargetPink[1];
		pinkStore.clear();
	}
=======
>>>>>>> 40d579e964e68dedc234127529632020b6cee5c4
	
	private void pinkFind() {
		if(pink.x%tileSize!=0 || pink.y%tileSize!=0) return;
		
		pinkPath.clear();
		pinkStore.clear();
		pinkVis=new boolean[col+1][row+1];
		pinkParents=new Point[col+1][row+1];
		
		pink.targetX=player.x;
		pink.targetY=player.y;
		if(currentDirection==Direction.up) pink.targetY=(player.y/tileSize-4)*tileSize;
		else if(currentDirection==Direction.down) pink.targetY=(player.y/tileSize+4)*tileSize;
		else if(currentDirection==Direction.left) pink.targetX=(player.x/tileSize-4)*tileSize;
		else if(currentDirection==Direction.right) pink.targetX=(player.x/tileSize+4)*tileSize;
		pink.targetX=Math.max(0,Math.min(pink.targetX, (col-1)*tileSize));
		pink.targetY=Math.max(0,Math.min(pink.targetY, (row-1)*tileSize));
		
<<<<<<< HEAD
		if(maze.isWallAtPixel(pink.targetX,pink.targetY,playerSize)) {
			getTheNearestReachablePoint();
			pinkVis=new boolean[col+1][row+1];	
		}
		
		if(pink.x/tileSize==(pink.targetX)/tileSize&&pink.y/tileSize == (pink.targetY)/tileSize) return;
		pinkStore.clear();
=======
		if(maze.isWallAtPixel(targetPinkX,targetPinkY,playerSize)) {
			int[] newTargetPink=reverseBfs(pinkStore, pinkVis, targetPinkX/tileSize, targetPinkY/tileSize);
			targetPinkX=newTargetPink[0];
			targetPinkY=newTargetPink[1];
			pinkStore.clear();
			pinkVis=new boolean[col+1][row+1];
		}
		
		if(pink.x/tileSize==(targetPinkX)/tileSize && pink.y/tileSize==(targetPinkY)/tileSize) return;
>>>>>>> 40d579e964e68dedc234127529632020b6cee5c4
		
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
		
		green.targetX=player.x; 
		green.targetY=player.y;
		int dx=player.x-green.x, dy=player.y-green.y;
		int distSq=dx*dx+dy*dy, range=8*tileSize;;
		if(distSq<=range*range) { green.targetX=tileSize; green.targetY=15*tileSize; }
		green.targetX=Math.max(0, Math.min(green.targetX, (col-1)*tileSize));
		green.targetY=Math.max(0, Math.min(green.targetY, (row-1)*tileSize));
		
	    bfs(greenStore, greenVis, greenParents, green.x, green.y, green.targetX, green.targetY);

		if(greenVis[green.targetX/tileSize][green.targetY/tileSize]) following(green.x,green.y,green.targetX,green.targetY,greenParents,greenPath);
	}
		
		
	// blue ghost movement:
	boolean[][] blueVis;
	Point[][] blueParents;
<<<<<<< HEAD
	public void getTheNearestReachablePointInBlue() {
		blueStore.clear();
		blueVis=new boolean[col+1][row+1];
		
		int[] newTargetBlue=reverseBfs(blueStore, blueVis, blue.targetX/tileSize, blue.targetY/tileSize);
		blue.targetX=newTargetBlue[0];
		blue.targetY=newTargetBlue[1];
		blueStore.clear();
	}
=======
	
>>>>>>> 40d579e964e68dedc234127529632020b6cee5c4
	private void blueFind() {
		if(blue.x%tileSize!=0||blue.y%tileSize!=0) return;
		bluePath.clear();
		blueStore.clear();
		blueVis=new boolean[col+1][row+1];
		blueParents=new Point[col+1][row+1];
		
		int twoPointX=player.x/tileSize,twoPointY=player.y/tileSize;
		if(currentDirection==Direction.up) twoPointY-=2;
		else if(currentDirection==Direction.down) twoPointY+=2;
		else if(currentDirection==Direction.left) twoPointX-=2;
		else if(currentDirection==Direction.right) twoPointX+=2;
		int redCoX=red.x/tileSize,redCoY=red.y/tileSize;
		blue.targetX=((twoPointX-redCoX)*2+redCoX)*tileSize;
		blue.targetY=((twoPointY-redCoY)*2+redCoY)*tileSize;
		
<<<<<<< HEAD
		blue.targetX=Math.max(0, Math.min(blue.targetX, (col-1)*tileSize));
		blue.targetY=Math.max(0, Math.min(blue.targetY, (row-1)*tileSize));
		if(maze.isWallAtPixel(blue.targetX,blue.targetY,playerSize)) {
			getTheNearestReachablePointInBlue();
			blueVis=new boolean[col+1][row+1];
		}

		if(blue.x/tileSize==(blue.targetX)/tileSize&&blue.y/tileSize == (blue.targetY)/tileSize) return;
	    bfs(blueStore,blueVis,blueParents,blue.x,blue.y,blue.targetX,blue.targetY);
=======
		targetBlueX=Math.max(0, Math.min(targetBlueX, (col-1)*tileSize));
		targetBlueY=Math.max(0, Math.min(targetBlueY, (row-1)*tileSize));
		if(maze.isWallAtPixel(targetBlueX,targetBlueY,playerSize)) {
			int[] newTargetBlue=reverseBfs(blueStore, blueVis, targetBlueX/tileSize, targetBlueY/tileSize);
			targetBlueX=newTargetBlue[0];
			targetBlueY=newTargetBlue[1];
			blueStore.clear();
			blueVis=new boolean[col+1][row+1];
		}
		
		if(blue.x/tileSize==(targetBlueX)/tileSize&&blue.y/tileSize == (targetBlueY)/tileSize) return;
		
	    bfs(blueStore,blueVis,blueParents,blue.x,blue.y,targetBlueX,targetBlueY);
>>>>>>> 40d579e964e68dedc234127529632020b6cee5c4
		
		if(blueVis[blue.targetX/tileSize][blue.targetY/tileSize]) following(blue.x,blue.y,blue.targetX,blue.targetY,blueParents,bluePath);
	}
	private void gameOver() {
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
