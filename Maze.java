package ex3Full;
import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.Map; // temp
import java.util.HashMap; // temp
import java.util.List; // temp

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
		      {0,0,0,0,0,2,1,1,1,2,2,2,1,1,1,2,1,1,0,0,0,1,1,2,1,1,0,0,0,1,1,2,1,0,0,0,0,0,0,1,2,1,1,1,2,1,2,1,1,1,1,1,2,0,0,0,0,0},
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
	protected final int cherrySize=15, cherryOffset=(tileSize-cherrySize)/2;
	protected final int pelletSize=6, pelletOffset=(tileSize-pelletSize)/2;
	protected int eatenPellets=0;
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
	
	protected final int minimumCherryDistance=20;
	private int manhattanDistance(int x1,int y1,int x2,int y2) { return Math.abs(x1+y1-x2-y2); }
//	private boolean unreachable(int x, int y) {
//		for(int r=7;r<=9;r++) {
//			for(int c=18;c<=20;c++) {
//				if(r==x && c==y) return true;
//			}
//			for(int c=26;c<=28;c++) {
//				if(r==x && c==y) return true;
//			}
//		}
//		for(int c=32;c<=34;c++) {
//			if(x==13 && y==c) return true;
//		}
//		for(int c=37;c<=39;c++) {
//			if(x==13 && y==c) return true;
//		}
//		for(int r=12;r<=11;r--) {
//			if(x==r && (y==34 || y==37)) return true;
//		}
//		if(x==11 && (y==35 || y==36)) return true;
//		return false;
//	} // maybe
	
	private static final Map<Integer, List<Integer>> POINTS = new HashMap<>(); 
	{
	    POINTS.put(4,  List.of(32, 33, 34, 35, 36, 37, 38, 39));
	    POINTS.put(5,  List.of(35, 36));
	    POINTS.put(6,  List.of(33, 34, 35, 36, 37, 38));
	    POINTS.put(7,  List.of(18, 19, 20, 26, 27, 28, 33, 34, 35, 36, 37, 38));
	    POINTS.put(8,  List.of(0, 1, 2, 3, 4, 18, 19, 20, 26, 27, 28, 33, 34, 35, 36, 37, 38, 53, 54, 55, 56, 57));
	    POINTS.put(9,  List.of(18, 19, 20, 26, 27, 28));
	    POINTS.put(13, List.of(32, 33, 34, 37, 38, 39));
	    POINTS.put(14, List.of(34, 37));
	    POINTS.put(15, List.of(34, 35, 36, 37));
	}

	public static boolean unreachable(int x, int y) {
	    return POINTS.containsKey(x) && POINTS.get(x).contains(y);
	}
	
	protected void spawnCherry(int playerX, int playerY) {
		// get a random coordinate, if its empty and X away from player, place a cherry here
		int r=rand.nextInt(map.length), c=rand.nextInt(map[r].length);
		if(map[r][c]==0 && !unreachable(r,c) && manhattanDistance(playerX/tileSize,playerY/tileSize,r,c)>=minimumCherryDistance) {
			map[r][c]=3;
			cherryExists=true;
		}
	} 
	
	protected void consume(int x, int y, int playerSize) {
		int c=(x+playerSize/2)/tileSize;
		int r=(y+playerSize/2)/tileSize;
		if(r<0 || c<0 || r>map.length || c>map[r].length) return;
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


