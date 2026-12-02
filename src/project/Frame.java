package project;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class Frame extends JFrame{
	JPanel p =new JPanel();
	Maze maze=new Maze();
	protected int playerSize=20;
	protected int tileSize=maze.tileSize,cornerTolerance=20;
	protected int playerX=35*tileSize,playerY=15*tileSize;
	protected int playerVX=0,playerVY=0,speed=4,redSpeed=3;
	protected int startAngle=35,baseAngle=300,arcAngle=300,fillArc=360,cnt=0;
	protected int redX=36*tileSize,redY=6*tileSize;
	protected int pinkX=34*tileSize,pinkY=8*tileSize;
	// private SoundEffect normalMove=new SoundEffect("assets/LagTrain.wav");
	enum Directions{UP,DOWN,LEFT,RIGHT,NONE};
	Directions dir=Directions.NONE;
	GhostMovement red=new GhostMovement();
	public Frame() {
		this.setIconImage((new ImageIcon("assets/pac.jpg")).getImage());
		setSize(maze.col*tileSize+20,maze.row*tileSize+40);
		setLocationRelativeTo(null);
		setTitle("Ex2: Game loop Structure");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JPanel pac=new JPanel() {
			@Override 
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2=(Graphics2D) g;
				g2.setColor(Color.yellow);
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
				g2.fillArc(playerX, playerY, playerSize, playerSize,startAngle,baseAngle);
			}
		};
		JPanel red=new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				int[] xPoints = {redX-10+tileSize/2,redX+10+tileSize/2, redX+tileSize/2};
				int[] yPoints = {redY+20,redY+20,redY};
				super.paintComponent(g);
				Graphics2D g2= (Graphics2D) g;
				g2.setColor(Color.white);
				g2.setStroke(new BasicStroke(5));
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
				g2.drawLine(35*tileSize+2, 5*tileSize+tileSize/2, 37*tileSize-2, 5*tileSize+tileSize/2);
				g2.setColor(Color.red);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		JPanel pink=new JPanel() {
			
			@Override
			protected void paintComponent(Graphics g) {
				int[] xPoints = {pinkX-10+tileSize/2,pinkX+10+tileSize/2, pinkX+tileSize/2};
				int[] yPoints = {pinkY+20,pinkY+20,pinkY};
				super.paintComponent(g);
				Graphics2D g2= (Graphics2D) g;
				g2.setColor(Color.pink);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		JPanel yellow=new JPanel() {
			int[] xPoints = {36*tileSize,36*tileSize-10, 36*tileSize+10};
			int[] yPoints = {8*tileSize,8*tileSize+20,8*tileSize+20};
			
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2= (Graphics2D) g;
				g2.setColor(Color.yellow);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		JPanel blue=new JPanel() {
			int[] xPoints = {38*tileSize,38*tileSize-10, 38*tileSize+10};
			int[] yPoints = {8*tileSize,8*tileSize+20,8*tileSize+20};
			
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2= (Graphics2D) g;
				g2.setColor(Color.blue);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		pac.setOpaque(false);
		red.setOpaque(false);
		pink.setOpaque(false);
		yellow.setOpaque(false);
		blue.setOpaque(false);
		p.setBackground(Color.black);
		p.setOpaque(true);
		p.setLayout(new OverlayLayout(p));
		p.add(pac);
		p.add(red);
//		p.add(yellow);
//		p.add(blue);
		p.add(pink);
		p.add(maze);
		add(p);
		Timer time=new Timer(16,e->{
			// normalMove.play();
			updateGame();
			pac.repaint();
			red.repaint();
			pink.repaint();
		});
		time.start();
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) { handleKey(e.getKeyCode());}
		});
		setFocusable(true);
	}
	protected boolean opening=true,closing=false;
	// Update Game
	private void updateGame() {
		updatePlayer();
		if(red.redPath.isEmpty()&&(playerX!=redX||playerY!=redY)) red.FindPlayer();
		if(!red.redPath.isEmpty()) red.UpdateRed();
		cnt++;
		Toolkit.getDefaultToolkit().sync();
	}
	//Mouth Animation
	private void updateMouthAnimation() {
		if(cnt%10==0) {
			if(opening) {baseAngle=arcAngle;opening=false; closing=true;}
			else {baseAngle=fillArc; closing=false; opening=true;}
		}
	}
	private void updatePlayer() {
	    int nextX=playerX+playerVX;
	    int nextY=playerY+playerVY;
	    if(!maze.isWallAtPixel(nextX, playerY, playerSize, playerSize)) {
	    	playerX=nextX;
			updateMouthAnimation();
	    	maze.eatenPellets(playerX,playerY,playerSize,playerSize);
	    }
	    else if(nextX+playerVX>maze.col*tileSize-tileSize||nextX<0) playerX=(nextX+maze.col*tileSize-playerSize)%(maze.col*tileSize)+playerSize; 
	    else { 
	    	if(playerVX!=0) {
	    		int alignY=getNearestAlignedPosition(playerY);
	    		if(Math.abs(playerY-alignY)<=cornerTolerance&&!maze.isWallAtPixel(nextX, alignY, playerSize, playerSize)) {
	    			playerY=alignY;
	    			playerX=nextX;
	    		}
	    	}
	    	closing=false; opening=false; baseAngle=arcAngle;
	    } 
	    if(!maze.isWallAtPixel(playerX, nextY, playerSize, playerSize)) { 
	    	playerY=nextY;
	    	maze.eatenPellets(playerX,playerY,playerSize,playerSize);
	    }
	    else {
	    	if(playerVY!=0) {
	    		int alignX=getNearestAlignedPosition(playerX);
	    		if(Math.abs(playerX-alignX)<=cornerTolerance&&!maze.isWallAtPixel(alignX, nextY, playerSize, playerSize)) {
	    			playerX=alignX;
	    			playerY=nextY;
	    		}
	    	}
	    	closing=false; opening=false; baseAngle=arcAngle;
	    }
	}
	private int getNearestAlignedPosition(int position) {
		int offset=(tileSize-playerSize)/2;
		return Math.round((float)(position-offset)/tileSize)*tileSize+offset;
	}
	private void handleKey(int key) {
		playerVX=0; playerVY=0;
		if(key==KeyEvent.VK_UP||key==KeyEvent.VK_W) {
			dir=Directions.UP;
			playerVY=-speed;
			startAngle=120;
		}
		if(key==KeyEvent.VK_DOWN||key==KeyEvent.VK_S) {
			dir=Directions.DOWN;
			playerVY=speed;
			startAngle=300;
		}
		if(key==KeyEvent.VK_LEFT||key==KeyEvent.VK_A) {
			dir=Directions.LEFT;
			playerVX=-speed;
			startAngle=210;
		}
		if(key==KeyEvent.VK_RIGHT||key==KeyEvent.VK_D) {
			dir=Directions.RIGHT;
			playerVX=speed;
			startAngle=30;
		}
	}
	public static void main(String args[]) {
		Frame f=new Frame();
		f.setVisible(true);
	}
} 