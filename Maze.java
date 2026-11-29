package ex3Full;
import javax.swing.*;
import java.awt.*;
import java.util.Random;

@SuppressWarnings("serial")
class Maze extends JPanel {
	private int[][] map={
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
	protected final static int tileSize=30;
	protected final int cherrySize=15, cherryOffset=(tileSize-cherrySize)/2;
	protected final int pelletSize=6, pelletOffset=(tileSize-pelletSize)/2;
	protected int eatenPellets=0;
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
			}
		}
		
		g2.dispose();
	}
	
	protected boolean isWallAtPixel(int x, int y, int playerSize) {
		int leftCol=x/tileSize, rightCol=(x+playerSize-1)/tileSize;
		int topRow=y/tileSize, bottomRow=(y+playerSize-1)/tileSize;
		for(int r=topRow;r<map.length && r<=bottomRow;r++) {
			for(int c=leftCol;c<map[0].length && c<=rightCol;c++) {
				if(map[r][c]==1) return true;
			}
		}
		return false;
	}
	protected void eatPellet(int x, int y, int playerSize) {
		// pellet will be at (nearest multiple of tileSize) + pelletSize (for X and Y)
		int leftCol=x/tileSize, rightCol=(x+playerSize-1)/tileSize;
		int topRow=y/tileSize, bottomRow=(y+playerSize-1)/tileSize;
		for(int r=topRow;r<map.length && r<=bottomRow;r++) {
			for(int c=leftCol;c<map[0].length && c<=rightCol;c++) {
				if(map[r][c]==2) {
					map[r][c]=0;
					timer t=new timer(r,c,0);
					coordinateTimer.add(t);
					eatenPellets++;
				}
			}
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
			if(roll(current.time())) {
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
	
	protected void spawnCherry() {
		// get a random coordinate, if its 0, place a cherry here
		int r=rand.nextInt(map.length), c=rand.nextInt(map[r].length);
		if(map[r][c]==0) map[r][c]=3;
	}
	
}


