import javax.swing.*;
import java.awt.*;
import java.util.Random;

@SuppressWarnings("serial")
class Maze extends JPanel {
	private final Entity playerEntity;
	private final Entity[] ghosts;
	private int[][] map= {
		      {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,2,2,2,2,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0,0,0,0,0,0,0,0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,1,1,1,1,2,1,1,1,2,2,2,2,2,2,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,0,0,1,1,1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,0,0,0,0,0,0,1,2,1,1,1,2,1,2,2,2,2,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,1,2,1,1,1,2,1,2,1,1,1,1,1,2,1,1,1,1,1},
		      {0,0,0,0,0,2,1,1,1,2,2,4,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,1,2,1,1,1,2,1,2,1,1,1,1,1,2,0,0,0,0,0},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,1,1,1,1,1,1,1,2,1,1,1,2,1,2,2,2,2,2,2,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,2,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,0,0,0,1,1,0,0,0,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,0,1,1,0,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,1,1,0,0,0,0,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
	};
	
	protected final static int tileSize=30;
	protected final int powerupSize=20, powerupOffset=(tileSize-powerupSize)/2;
	protected final int cherrySize=15, cherryOffset=(tileSize-cherrySize)/2;
	protected final int pelletSize=6, pelletOffset=(tileSize-pelletSize)/2;
	
	protected static int eatenPellets=0;
	protected boolean cherryExists=false;
	
	protected int score=0;
	protected final int pelletPoints=10, cherryPoints=1000;
	
	protected static final Random rand=new Random();
	
	private LinkedList pelletTimer, powerupTimer;
	
	public Maze(Entity playerEntity, Entity[] ghosts) {
		this.playerEntity=playerEntity;
		this.ghosts=ghosts;
		setBackground(Color.BLACK);
		setOpaque(true);
		Dimension boardSize=new Dimension(map[0].length*tileSize, map.length*tileSize);
		setAlignmentX(0.0f);
		setAlignmentY(0.0f);
		setPreferredSize(boardSize);
		pelletTimer=new LinkedList();
		powerupTimer=new LinkedList();
	}
	@Override 
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		Graphics2D g2=(Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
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
				else if(map[r][c]==3) {
					g2.setColor(Color.RED);
					g2.fillOval(x+cherryOffset, y+cherryOffset, cherrySize, cherrySize); 
				}
				else if(map[r][c]==4) {
					g2.setColor(Color.GRAY);
					g2.fillOval(x+powerupOffset, y+powerupOffset, powerupSize, powerupSize);
				}
			}
		}
		
		g2.dispose();
	}
	
	protected boolean isWallAtPixel(int x, int y, int playerSize) {
		int leftCol=x/tileSize, rightCol=(x+playerSize-1)/tileSize;
		int topRow=y/tileSize, bottomRow=(y+playerSize-1)/tileSize;
		for(int r=topRow;r<map.length && r<=bottomRow;r++) {
			for(int c=leftCol;c<map[r].length && c<=rightCol;c++) {
				if(map[r][c]==1) return true;
			}
		}
		return false;
	}
	
	protected final int minimumCherryDistance=20;
	private int manhattanDistance(int x1,int y1,int x2,int y2) { return Math.abs(x1-x2)+Math.abs(y1-y2); }
	private boolean in(int y,int lo,int hi) { return y>=lo && y<=hi; }
	private boolean isUnallowed(int x, int y) {
	    if (x == 4)  return in(y, 32, 39);
	    if (x == 5)  return in(y, 35, 36);
	    if (x == 6)  return in(y, 33, 38);
	    if (x == 7)  return in(y, 18, 20) || in(y, 26, 28) || in(y, 33, 38);
	    if (x == 8)  return in(y, 0, 4) || in(y, 18, 20) || in(y, 26, 28) || in(y, 33, 38) || in(y, 53, 57);
	    if (x == 9)  return in(y, 18, 20) || in(y, 26, 28);
	    if (x == 13) return in(y, 32, 34) || in(y, 37, 39);
	    if (x == 14) return y == 34 || y == 37;
	    if (x == 15) return in(y, 34, 37);
	    return false;
	}
	
	protected void spawnCherry(int playerX, int playerY) {
		// get a random coordinate: if its empty, valid, and X away from player, place a cherry here
		int r=rand.nextInt(map.length), c=rand.nextInt(map[r].length);
		if(map[r][c]==0 && !isUnallowed(r,c) && manhattanDistance(playerY/tileSize,playerX/tileSize,r,c)>=minimumCherryDistance) {
			map[r][c]=3;
			cherryExists=true;
			repaint();
		}
	} 
	
	
	protected void spawnPowerup() { // find farthest ghost and queue the spawn 
		int[] ghostDistances=new int[4];
		for(int i=0;i<4;i++) {
			ghostDistances[i]=manhattanDistance(playerEntity.x,playerEntity.y,ghosts[i].x,ghosts[i].y);
		}
		PriorityQueue ghostDistancesPQ=new PriorityQueue(ghostDistances);
		int max=ghostDistancesPQ.getMax();
		for(int i=0;i<4;i++) {
			if(max==ghostDistances[i]) {
				Rectangle ghost=ghosts[i].bounds();
				powerupTimer.add(new timer((ghost.y+ghost.height/2)/tileSize,(ghost.x+ghost.width/2)/tileSize,0)); // start a 3 second timer to respawn it			
			}
		}
	}
	protected void consume() {
		Rectangle player=playerEntity.bounds();
		int c=(player.x+player.width/2)/tileSize;
		int r=(player.y+player.height/2)/tileSize;
		if(r<0 || c<0 || r>=map.length || c>=map[r].length) return;
		if(map[r][c]==2) {
			map[r][c]=0;
			pelletTimer.add(new timer(r,c,0));
			eatenPellets++;
			score+=pelletPoints;
		}
		else if(map[r][c]==3) {
			map[r][c]=0;
			cherryExists=false;
			score+=cherryPoints;
		}
		else if(map[r][c]==4) {
			map[r][c]=0;
			if(!isUnallowed(r,c)) pelletTimer.add(new timer(r,c,0)); // place pellet here next time instead
			spawnPowerup();
			activatePowerup();
		}
	}
	
	private final double maxTime=500000; 
	private final int pelletPowerupTimer=250;
	private boolean roll(int time) { return rand.nextDouble() < time/maxTime; }
	protected void managePelletRespawn() {
		TimerNode prev=pelletTimer.head, trav=prev.next;
		while(trav!=null) {
			timer old=trav.data;
			int r=old.r(), c=old.c();
			timer current;
			if(map[r][c]==4) current=new timer(r,c,0); // if powerup is here, reset timer 
			else current=new timer(r,c,old.time()+pelletPowerupTimer); // increase timer by pelletPowerupTimer
			trav.data=current;
			if(map[r][c]==2) { // case when powerup despawns but there was already a pellet at map[r][c]
				prev.next=trav.next; // just remove element
				pelletTimer.length--;
				trav=trav.next;
			}
			else if(map[r][c]==0 && roll(current.time())) {
				map[r][c]=2;
				prev.next=trav.next; // remove element
				pelletTimer.length--;
				trav=trav.next;
			}
			else {
				prev=trav;
				trav=trav.next;	
			}
		}
		repaint();
	}
	
	protected void managePowerups() {
		TimerNode prev=powerupTimer.head, trav=prev.next;
		boolean modified=false;
		while(trav!=null) {
			timer old=trav.data;
			int r=old.r(), c=old.c();
			timer current=new timer(r,c,old.time()+pelletPowerupTimer); // increase timer by pelletPowerupTimer
			trav.data=current; 
			if(current.time()>=5000) { // respawn after 5 seconds 
				if(map[r][c]==3) cherryExists=false; 
				map[r][c]=4;
				prev.next=trav.next; // remove element
				powerupTimer.length--;
				modified=true;
				trav=trav.next;
			}
			else {
				prev=trav;
				trav=trav.next;
			}
		}
		if(modified) repaint();
	}
	protected void activatePowerup() {
		// swap ghosts to rng movement at intersections
	}
}
