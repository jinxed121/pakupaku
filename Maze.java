import javax.swing.*;
import java.awt.*;
import java.util.Random;

@SuppressWarnings("serial")
class Maze extends JPanel {
	private final Entity player;
	private final Entity[] ghosts;
	protected int[][] map= {
		      {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,2,2,2,2,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,0,0,0,0,0,0,0,0,0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,1,1,1,1,2,1,1,1,2,2,2,2,2,2,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,0,0,0,1,1,1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,0,0,0,0,0,0,0,1,2,1,1,1,2,1,2,2,2,2,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,0,1,2,1,1,1,2,1,2,1,1,1,1,1,2,1,1,1,1,1},
		      {0,0,0,0,0,2,1,1,1,2,2,4,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,0,1,2,1,1,1,2,1,2,1,1,1,1,1,2,0,0,0,0,0},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,2,1,2,2,2,2,2,2,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,2,1,1,1,1,1,1,1,2,1,1,1,1,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,1,1,1,1,1,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,2,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,0,0,0,1,1,1,0,0,0,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,1,1,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,2,1,1,1,1,1,1,1,1,1,1,2,1,1,0,1,1,1,0,1,1,2,1,1,1,1,1,1,1,1,1,2,1,1,1,1,1,2,1},
		      {1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,1,2,2,2,2,2,2,2,2,2,2,2,2,1,1,0,0,0,0,0,1,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1},
		      {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
	};
	
	protected final int row=map.length,col=map[0].length;
	protected final static int tileSize=25;
	private final int powerupRespawnTimer=12000, powerupDuration=5000;
	protected final int powerupSize=20, powerupOffset=(tileSize-powerupSize)/2;
	protected final int cherrySize=15, cherryOffset=(tileSize-cherrySize)/2;
	protected final int pelletSize=6, pelletOffset=(tileSize-pelletSize)/2;
	
	protected int eatenPellets=0;
	protected boolean cherryExists=false;
	
	protected int score=0;
	protected final int pelletPoints=10, cherryPoints=1000;
	
	private SoundEffect chompSound=new SoundEffect("assets/pakupaku_waka.wav");
	
	protected static final Random rand=new Random();
	
	private LinkedList pelletTimer, powerupTimer;
	
	private Timer ghostsFrightened;
	
	public Maze(Entity player, Entity[] ghosts) {
		this.player=player;
		this.ghosts=ghosts;
		setBackground(Color.BLACK);
		setOpaque(true);
		Dimension boardSize=new Dimension(map[0].length*tileSize, map.length*tileSize+20); // +20 for HUD
		setAlignmentX(0.0f);
		setAlignmentY(0.0f);
		setPreferredSize(boardSize);

		ghostsFrightened=new Timer(powerupDuration, _ -> {
			for(int i=0;i<ghosts.length;i++) ghosts[i].frightenedState=false;
		});
		
		pelletTimer=new LinkedList();
		powerupTimer=new LinkedList();
	}
	@Override 
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		Graphics2D g2=(Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		g2.setColor(Color.white);
		g2.setStroke(new BasicStroke(5));
		g2.drawLine(35*tileSize+2, 5*tileSize+tileSize/2, 38*tileSize-2, 5*tileSize+tileSize/2);
		
		g2.setStroke(new BasicStroke(3));
		for(int r=0;r<row;r++) {
			for(int c=0;c<col;c++) {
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
	
	protected boolean isWallAtPixel(int x, int y) {
		int leftCol=x/tileSize, rightCol=(x+player.size+2-1)/tileSize; // player.size-1+(+2) (+2 for better fit within walls) 
		int topRow=y/tileSize, bottomRow=(y+player.size+2-1)/tileSize;
		for(int r=topRow;r<=bottomRow;r++) {
			if(r<0 || r>=map.length) return true;
			for(int c=leftCol;c<=rightCol;c++) {
				if(c<0 || c>=map[r].length) continue;
				if(map[r][c]==1) return true;
			}
		}
		return false;
	}
	
	protected final int minimumCherryDistance=20; 
	private int manhattanDistance(int x1,int y1,int x2,int y2) { return Math.abs(x1-x2)+Math.abs(y1-y2); }
	private boolean in(int y,int lo,int hi) { return y>=lo && y<=hi; }
	private boolean isUnallowed(int x, int y) {
	    if(x==5)  return in(y, 35, 37);
	    if(x==6)  return in(y, 33, 39);
	    if(x==7 || x==8)  return in(y, 18, 20) || in(y, 26, 28) || in(y, 33, 39);
	    if(x==9)  return in(y, 18, 20) || in(y, 26, 28);
	    return false;
	}
	protected boolean isHouseAtPixel(int x, int y) {
		if(x==5)  return in(y, 35, 37);
	    if(x==6 || x==7 || x==8)  return in(y, 33, 39);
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
	
	

	private boolean isInBounds(int x, int y) { return (x>=0 && x<col && y>=0 && y<row); } 
	private boolean isValidWallEdge(int x, int y, boolean[][] vis) { return isInBounds(x, y) && !vis[x][y]; }
	private int[] leaveGhostHouse(int startX, int startY) { // run back till u find a non-wall outside ghost house 
		Queue store=new Queue();
		boolean[][] vis=new boolean[col+1][row+1];
		store.enqueue(startX, startY);
		vis[startX][startY]=true;
		int[] newTarget=new int[2];
		
		while(!store.isEmpty()) {
			int[] top=store.peek();
			int x=top[0], y=top[1];
			store.dequeue();
			if(!isWallAtPixel(x*tileSize,y*tileSize) && !isHouseAtPixel(y,x)) {
				newTarget[0]=x;
				newTarget[1]=y;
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
	
	protected void spawnPowerup() { // find farthest ghost and queue the spawn 
		int[] ghostDistances=new int[4];
		for(int i=0;i<4;i++) {
			ghostDistances[i]=manhattanDistance(player.x,player.y,ghosts[i].x,ghosts[i].y);
		}
		PriorityQueue ghostDistancesPQ=new PriorityQueue(ghostDistances);
		int max=ghostDistancesPQ.getMax();
		for(int i=0;i<4;i++) {
			if(max==ghostDistances[i]) {
				Rectangle ghost=ghosts[i].bounds();
				int powerupR=(ghost.y+ghost.height/2)/tileSize, powerupC=(ghost.x+ghost.width/2)/tileSize; // default location right on ghost
				int[] powerupLocation=leaveGhostHouse(powerupC, powerupR); // if its inside the ghost house, find nearest position outside
				powerupTimer.add(new timer(powerupLocation[1],powerupLocation[0],0)); // start a timer to respawn it
				break;
			}
		}
	}
	protected void consume() {
		Rectangle playerRect=player.bounds();
		int c=(playerRect.x+playerRect.width/2)/tileSize;
		int r=(playerRect.y+playerRect.height/2)/tileSize;
		if(r<0 || c<0 || r>=row || c>=col) return;
		if(map[r][c]==2) {
			map[r][c]=0;
			pelletTimer.add(new timer(r,c,0));
			chompSound.play();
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
			if(!isUnallowed(r,c)) pelletTimer.add(new timer(r,c,0)); // place pellet here next time instead (if allowed)
			spawnPowerup();
			activatePowerup();
		}
	}
	
	private final double maxTime=500000; 
	protected static final int pelletPowerupTimer=250;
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
				trav=trav.next;
			}
			else if(map[r][c]==0 && roll(current.time())) {
				map[r][c]=2;
				prev.next=trav.next; // remove element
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
			if(current.time()>=powerupRespawnTimer) { // respawn after powerupRespawnTimer/1000 (12) seconds
				if(map[r][c]==3) cherryExists=false; 
				map[r][c]=4;
				prev.next=trav.next; // remove element
				modified=true;
				trav=trav.next;
				break;
			}
			else {
				prev=trav;
				trav=trav.next;
			}
		}
		if(modified) {
			prev=powerupTimer.head;
			trav=prev.next;
			while(trav!=null) {
				timer old=trav.data;
				int r=old.r(), c=old.c();
				timer current=new timer(r,c,0); // if one respawns, reset timer for the rest 
				trav.data=current;
				trav=trav.next;
			}
			repaint();
		}
	}
	protected void activatePowerup() {
		for(Entity ghost:ghosts) ghost.frightenedState=true;
		Entity red=ghosts[0], blue=ghosts[1], green=ghosts[2], pink=ghosts[3];
		
		red.targetX=36*tileSize;
		red.targetY=6*tileSize;
		
		pink.targetX=34*tileSize;
		pink.targetY=8*tileSize;
		
		blue.targetX=38*tileSize;
		blue.targetY=8*tileSize;
		
		green.targetX=36*tileSize;
		green.targetY=8*tileSize;

		ghostsFrightened.setRepeats(false);
		ghostsFrightened.restart();
	}
	
	protected boolean playerDeath() {
		int hitboxOffset=-5;
		for(Entity ghost:ghosts) {
			Rectangle gb=ghost.bounds(), pb=player.bounds();
			gb.grow(hitboxOffset, hitboxOffset); pb.grow(hitboxOffset, hitboxOffset);
			if(gb.intersects(pb) && !ghost.frightenedState) return true;
		}
		return false;
	}
	
}
