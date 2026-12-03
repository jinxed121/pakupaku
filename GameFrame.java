import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

@SuppressWarnings("serial")
class GameFrame extends JFrame {
	protected int playerDX=0, playerDY=0, nextDX=playerDX, nextDY=playerDY;
	protected int playerMouthSpeed=7, mouthHalfAngle=45, facingAngle=180, nextAngle=facingAngle; // initially fully open facing left
	private int col, row;

	private final int totalPellets=617, tileSize=Maze.tileSize;
	protected boolean secondPowerup=false, thirdPowerup=false;
	protected final int playerSize=25, playerSpeed=(int)(0.2*tileSize);
	protected double ghostSpeed=3+(double)Maze.eatenPellets/(2.0*totalPellets);
	
	protected Entity player, red, blue, green, pink;
	protected Timer gameLoop, pelletPowerupLoop, cherryLoop, ghostLoop;
	private SoundEffect normalMove=new SoundEffect("assets/LagTrain.wav");
	
	String playerName;
	Scoreboard SB;
	
	Stack redPath=new Stack(), pinkPath=new Stack();
	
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
		
		gameLoop=new Timer(16, _ -> {
			normalMove.play();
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
		ghostLoop=new Timer(250, _ -> {
			redFind();
			pinkFind();
		});
		gameLoop.start();
		pelletPowerupLoop.start();
		cherryLoop.start();
		ghostLoop.setInitialDelay(0); // run initially at 0ms, then every 250ms
		ghostLoop.start();
		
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
		hud.setText("\tScore: "+maze.score);
	}
	
	private void updateGhosts() {
		updateRed(); 
		updatePink();
	}
	
	// red ghost movement:
	boolean[][] redVis;
	Point[][] redParents;
	private void redFind() {
		Queue redStore=new Queue();
		if(red.x/tileSize==player.x/tileSize&&red.y/tileSize == player.y/tileSize) {
			redPath.push((player.x / tileSize) * tileSize,(player.y / tileSize) * tileSize);
			return;
		}
		redStore.enqueue(red.x, red.y);
	    redVis[red.x/tileSize][red.y/tileSize]=true;
	    
		while(!redStore.isEmpty()) {
			int x=redStore.peek()[0],y=redStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
			redStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
			if(Ix==player.x/tileSize&&Iy==player.y/tileSize) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize)&&!redVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
				redStore.enqueue(l.x, l.y);
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!redVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y,playerSize)) {
				redStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!redVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y,playerSize)) {
				redStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!redVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y,playerSize)) {
				redStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
		}
		redFollowing();
		redStore.clear();
		for(int i=0;i<redVis.length;i++) {
			for(int j=0;j<redVis[i].length;j++) redVis[i][j]=false;
		}
		for(int z=0;z<col;z++) {
			for(int k=0;k<row;k++) redParents[z][k]=null;
		}
	}
	
	private void redFollowing() {
		int i=player.x/tileSize,j=player.y/tileSize;
		if(i<0||i>= col||j<0||j>=row) return;
		if(redParents[i][j]==null) return;
		int CredX=red.x/tileSize,CredY=red.y/tileSize;
		redPath.push((player.x / tileSize) * tileSize,(player.y / tileSize) * tileSize);
		while(redParents[i][j].x!=CredX||redParents[i][j].y!=CredY) {
			redPath.push(redParents[i][j].x*tileSize,redParents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
			i=redParents[oriI][oriJ].x;
			j=redParents[oriI][oriJ].y;
		}
	}
	
	private void updateRed() {
		if(redPath.isEmpty()) return;
		int[] redNext=redPath.peek();
		Point tar=new Point(redNext[0],redNext[1]);


		if(red.x<tar.x) red.x=(int)Math.min(red.x+ghostSpeed,tar.x);
		else if(red.x>tar.x) red.x=(int)Math.max(red.x-ghostSpeed,tar.x);
		else if(red.y<tar.y) red.y=(int)Math.min(red.y+ghostSpeed,tar.y);
		else if(red.y>tar.y) red.y=(int)Math.max(red.y-ghostSpeed,tar.y);
		
		if(red.x==tar.x&&red.y==tar.y) redPath.pop();
	}
	
	// pink ghost movement:
	int targetPinkX, targetPinkY;
	boolean[][] pinkVis;
	Point[][] pinkParents;
	public void getTheNearestReachablePoint() {
		Queue pinkStore=new Queue();
		pinkStore.enqueue(targetPinkX, targetPinkY);
		if(targetPinkX/tileSize>=0&&targetPinkX/tileSize<col&&targetPinkY/tileSize>=0&&targetPinkY/tileSize<row) pinkVis[targetPinkX/tileSize][targetPinkY/tileSize] = true;
		while(!pinkStore.isEmpty()) {
			int x=pinkStore.peek()[0],y=pinkStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
			pinkStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
			if(Ix>=0&&Ix<col&&Iy>=0&&Iy<row&&!maze.isWallAtPixel(x,y,playerSize)) {
				targetPinkX=x;
				targetPinkY=y;
				break;
			}
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!pinkVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
				pinkStore.enqueue(l.x, l.y);
				pinkVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!pinkVis[r.x/tileSize][r.y/tileSize]) {
				pinkStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
				pinkVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!pinkVis[u.x/tileSize][u.y/tileSize]) {
				pinkStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
				pinkVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!pinkVis[d.x/tileSize][d.y/tileSize]) {
				pinkStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
				pinkVis[Cx][Cy]=true;
			}
		}
		pinkStore.clear();
		for(int i=0;i<pinkVis.length;i++) {
			for(int j=0;j<pinkVis[i].length;j++) pinkVis[i][j]=false;
		}
	}
	private void pinkFind() {
		targetPinkX=player.x;targetPinkY=player.y;
		if(currentDirection==Direction.up) targetPinkY=(player.y/tileSize-4)*tileSize;
		else if(currentDirection==Direction.down) targetPinkY=(player.y/tileSize+4)*tileSize;
		else if(currentDirection==Direction.left) targetPinkX=(player.x/tileSize-4)*tileSize;
		else if(currentDirection==Direction.right) targetPinkX=(player.x/tileSize+4)*tileSize;
		if(maze.isWallAtPixel(targetPinkX,targetPinkY,playerSize)||targetPinkX/tileSize>=col||targetPinkX/tileSize<0||targetPinkY/tileSize>=row||targetPinkY/tileSize<0) {
			getTheNearestReachablePoint();
		}
		if(pink.x/tileSize==(targetPinkX)/tileSize&&pink.y/tileSize == (targetPinkY)/tileSize) {
			pinkpath.push((targetPinkX / tileSize) * tileSize,(targetPinkY/ tileSize) * tileSize);
			return;
		}
		Queue pinkStore=new Queue();
		pinkStore.enqueue(pink.x, pink.y);
	    pinkVis[pink.x/tileSize][pink.y/tileSize] = true;
		while(!pinkStore.isEmpty()) {
			int x=pinkStore.peek()[0],y=pinkStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
			pinkStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
			if(Ix==((targetPinkX)/tileSize)&&Iy==((targetPinkY)/tileSize)) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y,playerSize)&&!pinkVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
				pinkStore.enqueue(l.x, l.y);
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!pinkVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y,playerSize)) {
				pinkStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!pinkVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y,playerSize)) {
				pinkStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!pinkVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y,playerSize)) {
				pinkStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
		}
		pinkFollowing();
		pinkStore.clear();
		for(int i=0;i<pinkVis.length;i++) {
			for(int j=0;j<pinkVis[i].length;j++) pinkVis[i][j]=false;
		}
		for(int z=0;z<col;z++) {
			for(int k=0;k<row;k++) pinkParents[z][k]=null;
		}
	}
	// pinkStore the path
	Stack pinkpath=new Stack();
	private void pinkFollowing() {
		int i=(targetPinkX)/tileSize,j=(targetPinkY)/tileSize;
		if(i<0||i>= col||j<0||j>=row) return;
		if(pinkParents[i][j]==null) return;
		int CpinkX=pink.x/tileSize,CpinkY=pink.y/tileSize;
		pinkpath.push(((targetPinkX) / tileSize) * tileSize,((targetPinkY) / tileSize) * tileSize);
		while(pinkParents[i][j].x!=CpinkX||pinkParents[i][j].y!=CpinkY) {
			pinkpath.push(pinkParents[i][j].x*tileSize,pinkParents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
			i=pinkParents[oriI][oriJ].x;
			j=pinkParents[oriI][oriJ].y;
		}
	}
	
	private void updatePink() {
		if(pinkpath.isEmpty()) return;
		Point tar=new Point(pinkpath.peek()[0],pinkpath.peek()[1]);

		if(pink.x<tar.x) {
			pink.x=(int)Math.min(pink.x+ghostSpeed,tar.x);
		}
		else if(pink.x>tar.x) {
			pink.x=(int)Math.max(pink.x-ghostSpeed,tar.x);
		}
		else if(pink.y<tar.y) {
			pink.y=(int)Math.min(pink.y+ghostSpeed,tar.y);
		}
		else if(pink.y>tar.y) {
			pink.y=(int)Math.max(pink.y-ghostSpeed,tar.y);
		}
		if(pink.x==tar.x&&pink.y==tar.y) pinkpath.pop();
	}

	
	private void gameOver() {
		gameLoop.stop();
		pelletPowerupLoop.stop();
		cherryLoop.stop();
		ghostLoop.stop();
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
