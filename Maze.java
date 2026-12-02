import javax.swing.*;
import java.awt.*;
import java.util.Random;

@SuppressWarnings("serial")
class Maze extends JPanel {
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
	protected int eatenPellets=0, powerupCount=1;
	protected static int powerupLight=0;
	protected boolean cherryExists=false;
	protected static final Random rand=new Random();
	private LinkedList coordinateTimer;
	public Maze() {
		setBackground(Color.BLACK);
		setOpaque(true);
		Dimension boardSize=new Dimension(map[0].length*tileSize, map.length*tileSize);
		setAlignmentX(0.0f);
		setAlignmentY(0.0f);
		setPreferredSize(boardSize);
		coordinateTimer=new LinkedList();
	}
	@Override 
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		Graphics2D g2=(Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		powerupLight++;
		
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
					if(powerupLight>30) powerupLight=0;
					else if(powerupLight>15) continue;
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
		}
	} 
	
	protected void consume(int x, int y, int playerSize) {
		int c=(x+playerSize/2)/tileSize;
		int r=(y+playerSize/2)/tileSize;
		if(r<0 || c<0 || r>=map.length || c>=map[r].length) return;
		if(map[r][c]==2) {
			map[r][c]=0;
			timer t=new timer(r,c,0);
			coordinateTimer.add(t);
			eatenPellets++;
		}
		else if(map[r][c]==3) {
			map[r][c]=0;
			cherryExists=false;
		}
	}
	
	private final double maxTime=1000; 
	private boolean roll(int time) { return rand.nextDouble() < time/maxTime; }
	protected void manageTimers() {
		Node prev=coordinateTimer.head, trav=coordinateTimer.head.next;
		while(trav!=coordinateTimer.tail) {
			timer old=trav.data;
			timer current=new timer(old.r(),old.c(),old.time()+16); // increase timer by 16
			trav.data=current; 
			if(map[old.r()][old.c()]==0 && roll(current.time())) {
				map[old.r()][old.c()]=2;
				prev.next=trav.next; // remove element
				coordinateTimer.length--;
				trav=trav.next; 
			}
			else {
				prev=trav;
				trav=trav.next;	
			}
		}
	}
	
}


