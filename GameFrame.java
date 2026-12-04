import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
@SuppressWarnings("serial")
class GameFrame extends JFrame {
	protected int playerDX=0, playerDY=0, nextDX=playerDX, nextDY=playerDY;
	protected int playerMouthSpeed=7, mouthHalfAngle=45, facingAngle=180, nextAngle=facingAngle; // initially fully open facing left
	private int col, row;

	private final int totalPellets=281, tileSize=Maze.tileSize;
	protected boolean secondPowerup=false, thirdPowerup=false;
	protected final int playerSize=20, playerSpeed=(int)(0.2*tileSize);
	protected double ghostSpeed=3+(double)Maze.eatenPellets/(2.0*totalPellets);
	
	protected Entity player, red, blue, green, pink;
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop, ghostRedLoop,ghostPinkLoop,ghostGreenLoop,ghostBlueLoop;
	private SoundEffect normalMove=new SoundEffect("assets/LagTrain.wav");
	
	String playerName;
	Scoreboard SB;
	
	Stack redPath=new Stack(), pinkPath=new Stack(), greenPath=new Stack(), bluePath=new Stack();
	
	protected JPanel board, playerPanel;
	private final JLabel hud=new JLabel();
	private Maze maze;
	
	public GameFrame(String playerName, Scoreboard SB) {
		this.playerName = playerName;
		this.SB = SB;
		
		setIconImage((new ImageIcon("assets/pac.jpg")).getImage());
		setTitle("PakuPaku");
		
		player=new Entity((int)(35.5*tileSize), 15*tileSize, new Rectangle(0,0,playerSize, playerSize));
		red=new Entity(36*tileSize,6*tileSize,new Rectangle(0,0,20,20));
		blue=new Entity(38*tileSize,8*tileSize,new Rectangle(0,0,20,20));
		green=new Entity(36*tileSize,8*tileSize,new Rectangle(0,0,20,20));
		pink=new Entity(34*tileSize,8*tileSize,new Rectangle(0,0,20,20));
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
		
		targetPinkX=player.x;
		targetPinkY=player.y;
		pinkVis=new boolean[col+1][row+1];
		pinkParents=new Point[col+1][row+1];
		
		redVis=new boolean[col+1][row+1];
		redParents=new Point[col+1][row+1];
		

		targetGreenX=player.x;
		targetGreenY=player.y;
		greenVis=new boolean[col+1][row+1];
		greenParents=new Point[col+1][row+1];
		

		targetBlueX=player.x;
		targetBlueY=player.y;
		blueVis=new boolean[col+1][row+1];
		blueParents=new Point[col+1][row+1];
		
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
				System.out.println("Spawning third powerup");
			}
			else if(!secondPowerup && Maze.eatenPellets>=totalPellets) {
				maze.spawnPowerup();
				secondPowerup=true;
				System.out.println("Spawning second powerup");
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
			redFind();
		});
		ghostPinkLoop=new Timer(250, _ -> {
			pinkFind();
		});ghostBlueLoop=new Timer(250, _ -> {
			blueFind();
		});ghostGreenLoop=new Timer(250, _ -> {
			greenFind();
		});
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
		
//		if(redPath.isEmpty())
			updateRed(); 
//		if(greenPath.isEmpty()) 
			updateGreen();
//		if(bluePath.isEmpty())
			updateBlue();
//		if(pinkPath.isEmpt
				updatePink();
	}
	
	// red ghost movement:
	boolean[][] redVis;
	Point[][] redParents;
	private void redFind() {
		Queue redStore=new Queue();
		if(red.x%tileSize!=0||red.y%tileSize!=0) return;
		redPath.clear();
		int goalX=(player.x+playerSize/2)/tileSize,goalY=(player.y+playerSize/2)/tileSize;
		int startX=red.x/tileSize,startY=red.y/tileSize;
		if(startX==goalX&&startY==goalY) return;
		redStore.enqueue(startX, startY);
		redVis[startX][startY]=true;
		while(!redStore.isEmpty()) {
			int x=redStore.peek()[0],y=redStore.peek()[1];
			redStore.dequeue();
			Point l=new Point(x-1,y);
			Point r=new Point(x+1,y);
			Point d=new Point(x,y+1);
			Point u=new Point(x,y-1);
			if(x==goalX&&y==goalY) break;
			if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!maze.isWallAtPixel(l.x*tileSize, l.y*tileSize, playerSize)&&!redVis[l.x][l.y]) {
				redStore.enqueue(l.x, l.y);
				redParents[l.x][l.y]=new Point(x,y);
				redVis[l.x][l.y]=true;
			}
			if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!maze.isWallAtPixel(r.x*tileSize, r.y*tileSize, playerSize)&&!redVis[r.x][r.y]) {
				redStore.enqueue(r.x, r.y);
				redParents[r.x][r.y]=new Point(x,y);
				redVis[r.x][r.y]=true;
			}
			if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!maze.isWallAtPixel(u.x*tileSize, u.y*tileSize, playerSize)&&!redVis[u.x][u.y]) {
				redStore.enqueue(u.x, u.y);
				redParents[u.x][u.y]=new Point(x,y);
				redVis[u.x][u.y]=true;
			}
			if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!maze.isWallAtPixel(d.x*tileSize, d.y*tileSize, playerSize)&&!redVis[d.x][d.y]) {
				redStore.enqueue(d.x, d.y);
				redParents[d.x][d.y]=new Point(x,y);
				redVis[d.x][d.y]=true;
			}
		}
		if(redVis[goalX][goalY]) redFollowing(goalX,goalY);
		for(int i=0;i<redVis.length;i++) {
			for(int j=0;j<redVis[i].length;j++) redVis[i][j]=false;
		}
		for(int i=0;i<col;i++) {
			for(int j=0;j<row;j++) redParents[i][j]=null;
		}
	}
	
	private void redFollowing(int goalX,int goalY) {
		int i=goalX,j=goalY;
		if(redParents[i][j]==null) return;
		int CredX=red.x/tileSize,CredY=red.y/tileSize; 	
		while(i!=CredX||j!=CredY) {
			redPath.push(i*tileSize,j*tileSize);
			Point p=redParents[i][j];
			i=p.x;
			j=p.y;
		}
	}
	private void updateRed() {
		if(redPath.isEmpty()) return;
		int[] redNext=redPath.peek();
		Point tar=new Point(redNext[0],redNext[1]);

		if(red.x<tar.x) {
			red.x=(int)Math.min(red.x+ghostSpeed,tar.x);
			red.dir=Entity.Direction.right;
		}
		else if(red.x>tar.x) {
			red.x=(int)Math.max(red.x-ghostSpeed,tar.x);
			red.dir=Entity.Direction.left;
		}
		else if(red.y<tar.y) {
			red.y=(int)Math.min(red.y+ghostSpeed,tar.y);
			red.dir=Entity.Direction.down;
		}
		else if(red.y>tar.y) {
			red.y=(int)Math.max(red.y-ghostSpeed,tar.y);
			red.dir=Entity.Direction.up;
		}
		if(red.x==tar.x&&red.y==tar.y) redPath.pop();
	}
	int targetPinkX, targetPinkY;
	boolean[][] pinkVis;
	Point[][] pinkParents;
	public void getTheNearestReachablePoint() {
		Queue pinkStore=new Queue();
		pinkStore.enqueue(targetPinkX/tileSize,targetPinkY/tileSize);
		pinkVis[targetPinkX/tileSize][targetPinkY/tileSize] = true;
		while(!pinkStore.isEmpty()) {
			int x=pinkStore.peek()[0],y=pinkStore.peek()[1];
			pinkStore.dequeue();
			Point l=new Point(x-1,y);
			Point r=new Point(x+1,y);
			Point d=new Point(x,y+1);
			Point u=new Point(x,y-1);
			if(!maze.isWallAtPixel(x*tileSize,y*tileSize,playerSize)) {
				targetPinkX=x*tileSize;
				targetPinkY=y*tileSize;
				break;
			}
			if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!pinkVis[l.x][l.y]) {
				pinkStore.enqueue(l.x, l.y);
				pinkVis[l.x][l.y]=true;
			}
			if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!pinkVis[r.x][r.y]) {
				pinkStore.enqueue(r.x, r.y);
				pinkVis[r.x][r.y]=true;
			}
			if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!pinkVis[u.x][u.y]) {
				pinkStore.enqueue(u.x, u.y);
				pinkVis[u.x][u.y]=true;
			}
			if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!pinkVis[d.x][d.y]) {
				pinkStore.enqueue(d.x, d.y);
				pinkVis[d.x][d.y]=true;
			}
		}
		for(int i=0;i<pinkVis.length;i++) {
			for(int j=0;j<pinkVis[i].length;j++) pinkVis[i][j]=false;
		}
	}
	private void pinkFind() {
		
		if(pink.x%tileSize!=0||pink.y%tileSize!=0) return;
		pinkPath.clear();
		targetPinkX=player.x;targetPinkY=player.y;
		if(currentDirection==Direction.up) targetPinkY=(player.y/tileSize-4)*tileSize;
		else if(currentDirection==Direction.down) targetPinkY=(player.y/tileSize+4)*tileSize;
		else if(currentDirection==Direction.left) targetPinkX=(player.x/tileSize-4)*tileSize;
		else if(currentDirection==Direction.right) targetPinkX=(player.x/tileSize+4)*tileSize;
		targetPinkX=Math.max(0,Math.min(targetPinkX, (col-1)*tileSize));
		targetPinkY=Math.max(0,Math.min(targetPinkY, (row-1)*tileSize));
		if(maze.isWallAtPixel(targetPinkX,targetPinkY,playerSize)) getTheNearestReachablePoint();
		if(pink.x/tileSize==(targetPinkX)/tileSize&&pink.y/tileSize == (targetPinkY)/tileSize) return;
		Queue pinkStore=new Queue();
		pinkStore.enqueue(pink.x/tileSize, pink.y/tileSize);
	    pinkVis[pink.x/tileSize][pink.y/tileSize] = true;
		while(!pinkStore.isEmpty()) {
			int x=pinkStore.peek()[0],y=pinkStore.peek()[1];
			pinkStore.dequeue();
			Point l=new Point(x-1,y);
			Point r=new Point(x+1,y);
			Point d=new Point(x,y+1);
			Point u=new Point(x,y-1);
			if(x==((targetPinkX)/tileSize)&&y==((targetPinkY)/tileSize)) break;
			if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!maze.isWallAtPixel(l.x*tileSize, l.y*tileSize,playerSize)&&!pinkVis[l.x][l.y]) {
				pinkStore.enqueue(l.x, l.y);
				pinkParents[l.x][l.y]=new Point(x,y);
				pinkVis[l.x][l.y]=true;
			}
			if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!maze.isWallAtPixel(r.x*tileSize, r.y*tileSize,playerSize)&&!pinkVis[r.x][r.y]) {
				pinkStore.enqueue(r.x, r.y);
				pinkParents[r.x][r.y]=new Point(x,y);
				pinkVis[r.x][r.y]=true;
			}
			if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!maze.isWallAtPixel(u.x*tileSize, u.y*tileSize,playerSize)&&!pinkVis[u.x][u.y]) {
				pinkStore.enqueue(u.x, u.y);
				pinkParents[u.x][u.y]=new Point(x,y);
				pinkVis[u.x][u.y]=true;
			}
			if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!maze.isWallAtPixel(d.x*tileSize, d.y*tileSize,playerSize)&&!pinkVis[d.x][d.y]) {
				pinkStore.enqueue(d.x, d.y);
				pinkParents[d.x][d.y]=new Point(x,y);
				pinkVis[d.x][d.y]=true;
			}
		}
		if(pinkVis[targetPinkX/tileSize][targetPinkY/tileSize]) pinkFollowing();
		for(int i=0;i<pinkVis.length;i++) {
			for(int j=0;j<pinkVis[i].length;j++) pinkVis[i][j]=false;
		}
		for(int z=0;z<col;z++) {
			for(int k=0;k<row;k++) pinkParents[z][k]=null;
		}
	}
	private void pinkFollowing() {
		int i=(targetPinkX)/tileSize,j=(targetPinkY)/tileSize;
		if(pinkParents[i][j]==null) return;
		int CpinkX=pink.x/tileSize,CpinkY=pink.y/tileSize;
		while(i!=CpinkX||j!=CpinkY) {
			pinkPath.push(i*tileSize,j*tileSize);
			Point p=pinkParents[i][j];
			i=p.x;
			j=p.y;
		}
	}
	
	private void updatePink() {
		if(pinkPath.isEmpty()) return;
		Point tar=new Point(pinkPath.peek()[0],pinkPath.peek()[1]);

		if(pink.x<tar.x) {
			pink.x=(int)Math.min(pink.x+ghostSpeed,tar.x);
			pink.dir=Entity.Direction.right;
		}
		else if(pink.x>tar.x) {
			pink.x=(int)Math.max(pink.x-ghostSpeed,tar.x);
			pink.dir=Entity.Direction.left;
		}
		else if(pink.y<tar.y) {
			pink.y=(int)Math.min(pink.y+ghostSpeed,tar.y);
		}
		else if(pink.y>tar.y) pink.y=(int)Math.max(pink.y-ghostSpeed,tar.y);
		
		if(pink.x==tar.x&&pink.y==tar.y) pinkPath.pop();
	}


	// green ghost movement:
	int targetGreenX,targetGreenY;
	boolean[][] greenVis;
	Point[][] greenParents;
	
	// find player
	private void greenFind() {
		if(green.x%tileSize!=0||green.y%tileSize!=0) return;
		greenPath.clear();
		Queue greenStore=new Queue();
		targetGreenX=player.x; targetGreenY=player.y;
		double dis=Math.sqrt((player.x-green.x)*(player.x-green.x)+(player.y-green.y)*(player.y-green.y))/tileSize;
		if(dis<=8) {
			targetGreenX=tileSize; targetGreenY=15*tileSize;
			
		}
		targetGreenX=Math.max(0, Math.min(targetGreenX, (col-1)*tileSize));
		targetGreenY=Math.max(0, Math.min(targetGreenY, (row-1)*tileSize));
		greenStore.enqueue(green.x/tileSize, green.y/tileSize);
	    greenVis[green.x/tileSize][green.y/tileSize] = true;
	    while(!greenStore.isEmpty()) {
			int x=greenStore.peek()[0],y=greenStore.peek()[1];
			greenStore.dequeue();
			Point l=new Point(x-1,y);
			Point r=new Point(x+1,y);
			Point d=new Point(x,y+1);
			Point u=new Point(x,y-1);
			if(x==targetGreenX/tileSize&&y==targetGreenY/tileSize) break;
			if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!maze.isWallAtPixel(l.x*tileSize, l.y*tileSize, playerSize)&&!greenVis[l.x][l.y]) {
				greenStore.enqueue(l.x, l.y);
				greenParents[l.x][l.y]=new Point(x,y);
				greenVis[l.x][l.y]=true;
			}
			if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!maze.isWallAtPixel(r.x*tileSize, r.y*tileSize, playerSize)&&!greenVis[r.x][r.y]) {
				greenStore.enqueue(r.x, r.y);
				greenParents[r.x][r.y]=new Point(x,y);
				greenVis[r.x][r.y]=true;
			}
			if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!maze.isWallAtPixel(u.x*tileSize, u.y*tileSize, playerSize)&&!greenVis[u.x][u.y]) {
				greenStore.enqueue(u.x, u.y);
				greenParents[u.x][u.y]=new Point(x,y);
				greenVis[u.x][u.y]=true;
			}
			if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!maze.isWallAtPixel(d.x*tileSize, d.y*tileSize, playerSize)&&!greenVis[d.x][d.y]) {
				greenStore.enqueue(d.x, d.y);
				greenParents[d.x][d.y]=new Point(x,y);
				greenVis[d.x][d.y]=true;
			}
		}
		if(greenVis[targetGreenX/tileSize][targetGreenY/tileSize]) greenFollowing();
		for(int i=0;i<greenVis.length;i++) {
			for(int j=0;j<greenVis[i].length;j++) greenVis[i][j]=false;
		}
		for(int i=0;i<col;i++) {
			for(int j=0;j<row;j++) greenParents[i][j]=null;
		}
	}
	
	private void greenFollowing() {
		int i=(targetGreenX)/tileSize,j=(targetGreenY)/tileSize;;
		if(greenParents[i][j]==null) return;
		int CgreenX=green.x/tileSize,CgreenY=green.y/tileSize;
		while(i!=CgreenX||j!=CgreenY) {
			greenPath.push(i*tileSize,j*tileSize);
			Point p=greenParents[i][j];
			i=p.x;
			j=p.y;
		}
	}

	private void updateGreen() {
		if(greenPath.isEmpty()) return;
		Point tar=new Point(greenPath.peek()[0],greenPath.peek()[1]);
		
		if(green.x<tar.x) green.x=(int)Math.min(green.x+ghostSpeed,tar.x);
		else if(green.x>tar.x) green.x=(int)Math.max(green.x-ghostSpeed,tar.x);
		else if(green.y<tar.y) green.y=(int)Math.min(green.y+ghostSpeed,tar.y);
		else if(green.y>tar.y) green.y=(int)Math.max(green.y-ghostSpeed,tar.y);
		
		if(green.x==tar.x&&green.y==tar.y) greenPath.pop();
	}
		
		
		
		
		
		
	// blue ghost movement:
	int targetBlueX, targetBlueY;
	boolean[][] blueVis;
	Point[][] blueParents;
		// find player
		public void getTheNearestReachablePointInBlue() {
			Queue blueStore=new Queue();
			blueStore.enqueue(targetBlueX/tileSize, targetBlueY/tileSize);
			blueVis[targetBlueX/tileSize][targetBlueY/tileSize] = true;
			while(!blueStore.isEmpty()) {
				int x=blueStore.peek()[0],y=blueStore.peek()[1];
				blueStore.dequeue();
				Point l=new Point(x-1,y);
				Point r=new Point(x+1,y);
				Point d=new Point(x,y+1);
				Point u=new Point(x,y-1);
				if(x>=0&&x<col&&y>=0&&y<row&&!maze.isWallAtPixel(x*tileSize,y*tileSize,playerSize)) {
					targetBlueX=x*tileSize;
					targetBlueY=y*tileSize;
					break;
				}
				if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!blueVis[l.x][l.y]) {
					blueStore.enqueue(l.x, l.y);
					blueVis[l.x][l.y]=true;
				}
				if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!blueVis[r.x][r.y]) {
					blueStore.enqueue(r.x, r.y);
					blueVis[r.x][r.y]=true;
				}
				if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!blueVis[d.x][d.y]) {
					blueStore.enqueue(d.x, d.y);
					blueVis[d.x][d.y]=true;
				}
				if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!blueVis[u.x][u.y]) {
					blueStore.enqueue(u.x, u.y);
					blueVis[u.x][u.y]=true;
				}
			}
			for(int i=0;i<blueVis.length;i++) {
				for(int j=0;j<blueVis[i].length;j++) blueVis[i][j]=false;
			}
		}
		private void blueFind() {
			if(blue.x%tileSize!=0||blue.y%tileSize!=0) return;
			bluePath.clear();
			Queue blueStore=new Queue();
			int twoPointX=player.x/tileSize,twoPointY=player.y/tileSize;
			if(currentDirection==Direction.up) twoPointY-=2;
			else if(currentDirection==Direction.down) twoPointY+=2;
			else if(currentDirection==Direction.left) twoPointX-=2;
			else if(currentDirection==Direction.right) twoPointX+=2;
			int redCoX=red.x/tileSize,redCoY=red.y/tileSize;
			targetBlueX=((twoPointX-redCoX)*2+redCoX)*tileSize;
			targetBlueY=((twoPointY-redCoY)*2+redCoY)*tileSize;
			
			targetBlueX=Math.max(0, Math.min(targetBlueX, (col-1)*tileSize));
			targetBlueY=Math.max(0, Math.min(targetBlueY, (row-1)*tileSize));
			if(maze.isWallAtPixel(targetBlueX,targetBlueY,playerSize)) {
				getTheNearestReachablePointInBlue();
			}
			if(blue.x/tileSize==(targetBlueX)/tileSize&&blue.y/tileSize == (targetBlueY)/tileSize) return;
			
			blueStore.enqueue(blue.x/tileSize, blue.y/tileSize);
		    blueVis[blue.x/tileSize][blue.y/tileSize] = true;
			while(!blueStore.isEmpty()) {
				int x=blueStore.peek()[0],y=blueStore.peek()[1];
				blueStore.dequeue();
				Point l=new Point(x-1,y);
				Point r=new Point(x+1,y);
				Point d=new Point(x,y+1);
				Point u=new Point(x,y-1);
				if(x==((targetBlueX)/tileSize)&&y==((targetBlueY)/tileSize)) break;
				if(l.x>=0&&l.x<col&&l.y>=0&&l.y<row&&!maze.isWallAtPixel(l.x*tileSize, l.y*tileSize, playerSize)&&!blueVis[l.x][l.y]) {
					blueStore.enqueue(l.x, l.y);
					blueParents[l.x][l.y]=new Point(x,y);
					blueVis[l.x][l.y]=true;
				}
				if(r.x>=0&&r.x<col&&r.y>=0&&r.y<row&&!maze.isWallAtPixel(r.x*tileSize, r.y*tileSize, playerSize)&&!blueVis[r.x][r.y]) {
					blueStore.enqueue(r.x, r.y);
					blueParents[r.x][r.y]=new Point(x,y);
					blueVis[r.x][r.y]=true;
				}
				if(u.x>=0&&u.x<col&&u.y>=0&&u.y<row&&!maze.isWallAtPixel(u.x*tileSize, u.y*tileSize, playerSize)&&!blueVis[u.x][u.y]) {
					blueStore.enqueue(u.x, u.y);
					blueParents[u.x][u.y]=new Point(x,y);
					blueVis[u.x][u.y]=true;
				}
				if(d.x>=0&&d.x<col&&d.y>=0&&d.y<row&&!maze.isWallAtPixel(d.x*tileSize, d.y*tileSize, playerSize)&&!blueVis[d.x][d.y]) {
					blueStore.enqueue(d.x, d.y);
					blueParents[d.x][d.y]=new Point(x,y);
					blueVis[d.x][d.y]=true;
				}
			}
			if(blueVis[targetBlueX/tileSize][targetBlueY/tileSize]) blueFollowing();
			for(int i=0;i<blueVis.length;i++) {
				for(int j=0;j<blueVis[i].length;j++) blueVis[i][j]=false;
			}
			for(int z=0;z<col;z++) {
				for(int k=0;k<row;k++) blueParents[z][k]=null;
			}
		}
		private void blueFollowing() {
			int i=(targetBlueX)/tileSize,j=(targetBlueY)/tileSize;
			if(blueParents[i][j]==null) return;
			int CblueX=blue.x/tileSize,CblueY=blue.y/tileSize;
			while(i!=CblueX||j!=CblueY) {
				bluePath.push(i*tileSize,j*tileSize);
				Point p=blueParents[i][j];
				i=p.x;
				j=p.y;
			}
		}

		private void updateBlue() {
			if(bluePath.isEmpty()) return;
			Point tar=new Point(bluePath.peek()[0],bluePath.peek()[1]);

			if(blue.x<tar.x) blue.x=(int)Math.min(blue.x+ghostSpeed,tar.x);
			else if(blue.x>tar.x) blue.x=(int)Math.max(blue.x-ghostSpeed,tar.x);
			else if(blue.y<tar.y) blue.y=(int)Math.min(blue.y+ghostSpeed,tar.y);
			else if(blue.y>tar.y) blue.y=(int)Math.max(blue.y-ghostSpeed,tar.y);
			
			if(blue.x==tar.x&&blue.y==tar.y) bluePath.pop();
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
		Timer delay = new Timer(2000, _ -> {
			ScoreEntry entry=new ScoreEntry(playerName, maze.score);
			SB.add(entry);
			new EndScreen(SB, entry).setVisible(true);
			dispose();
		});
		delay.setRepeats(false); 
		delay.start();
	}
}
