package project;
import java.awt.*;
import javax.swing.*;
public class Maze extends JPanel{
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
//	private int[][] map= {
//			{1,1,1,1,1},
//			{1,0,0,0,1},
//			{1,0,1,0,1},
//			{1,0,1,0,1},
//			{1,0,0,0,1},
//			{1,1,1,1,1},
//	};
	// private SoundEffect chompSound=new SoundEffect("assets/pac-man_waka.wav");
	int col=map[0].length,row=map.length,tileSize=25;
	Maze(){
		setBackground(Color.black);
		setOpaque(true);
		setPreferredSize(new Dimension(col*tileSize,row*tileSize));
	}
	public int getnumberOfTwo() {
		int cnt=0;
		for(int i=0;i<row;i++) {
			for(int j=0;j<col;j++) {
				if(map[i][j]==2) cnt++;
			}
		}
		return cnt;
	}
	public boolean isWallAtPixel(int x,int y,int width,int height) {
		int RightCol=Math.floorDiv(x+width-1, tileSize);
		int leftCol=Math.floorDiv(x,tileSize);
		int BottomRow=Math.floorDiv(y+height-1, tileSize);
		int TopRow=Math.floorDiv(y, tileSize);
		for(int r=TopRow;r<=BottomRow;r++) {
			if(r>=row||r<0) return true;
			for(int c=leftCol;c<=RightCol;c++) {
				if(c<0||c>=col) return true;
				if(map[r][c]==1) return true;
			}
		}
		return false;
	}
	public void eatenPellets(int x,int y,int width,int height) {
		int centerCol=Math.floorDiv(x+width/2, tileSize);
		int centerRow=Math.floorDiv(y+height/2, tileSize);
		if(centerCol<0||centerCol>=col||centerRow<0||centerRow>=row) return;
		if(map[centerRow][centerCol]==2) {
			map[centerRow][centerCol]=0;
			// chompSound.play();
		}
	}
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2=(Graphics2D) g;
		for(int i=0;i<map.length;i++) {
			for(int j=0;j<map[i].length;j++) {
				if(map[i][j]==1) {
					g2.setColor(Color.blue);
					g2.drawRect(j*tileSize,i*tileSize,tileSize,tileSize);
				}
				if(map[i][j]==2) {
					g2.setColor(Color.white);
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
					g2.fillOval(j*tileSize+10,i*tileSize+10,5,5);
				}
			}
		}
	}
	
}

