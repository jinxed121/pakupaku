package project;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class Frame extends JFrame{
	JPanel p =new JPanel();
	Maze maze=new Maze();
	private int playerSize=20;
	private int tileSize=maze.tileSize,cornerTolerance=20;
	private int playerX=35*tileSize,playerY=15*tileSize;
	int playerVX=0,playerVY=0,speed=4,redSpeed=3;
	private int startAngle=35,baseAngle=300,arcAngle=300,fillArc=360,cnt=0;
	private int redX=36*tileSize,redY=6*tileSize;
	private int pinkX=34*tileSize,pinkY=8*tileSize;
	private int yellowX=36*tileSize,yellowY=8*tileSize;
	private int blueX=38*tileSize,blueY=8*tileSize;
	private SoundEffect normalMove=new SoundEffect("LagTrain.wav");
	enum Directions {UP,DOWN,LEFT,RIGHT,NONE};
	Directions dir=Directions.RIGHT;
	Queue Redstore=new Queue();
	Queue PinkStore=new Queue();
	Timer ghostTimer;
	Timer gameLoop;
	public Frame() {
		this.setIconImage((new ImageIcon("pac.jpg")).getImage());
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
			
			@Override
			protected void paintComponent(Graphics g) {
				int[] xPoints = {yellowX-10+tileSize/2,yellowX+10+tileSize/2, yellowX+tileSize/2};
				int[] yPoints = {yellowY+20,yellowY+20,yellowY};
				super.paintComponent(g);
				Graphics2D g2= (Graphics2D) g;
				g2.setColor(Color.green);
				g2.fillPolygon(xPoints, yPoints, 3);
			}
		};
		JPanel blue=new JPanel() {
			
			@Override
			protected void paintComponent(Graphics g) {
				int[] xPoints = {blueX-10+tileSize/2,blueX+10+tileSize/2, blueX+tileSize/2};
				int[] yPoints = {blueY+20,blueY+20,blueY};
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
		p.add(yellow);
		p.add(blue);
		p.add(pink);
		p.add(maze);
		add(p);
		gameLoop=new Timer(16,e->{
//			normalMove.play();
			updateGame();
//			if(GetCaught()) GameOver();
			pac.repaint();
			red.repaint();
			pink.repaint();
			blue.repaint();
			yellow.repaint();
		});
		gameLoop.start();
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) { handleKey(e.getKeyCode());}
		});
		ghostTimer=new Timer(250,e->{
			RedFind();
			PinkFind();
			YellowFind();
			BlueFind();
		});
		ghostTimer.start();
		setFocusable(true);
	}
	private boolean opening=true,closing=false;
	// Update Game
	private void updateGame() {
		updatePlayer();
		
		if(!Redpath.isEmpty()) UpdateRed();
		if(!pinkpath.isEmpty()) Updatepink();
		if(!yellowpath.isEmpty()) Updateyellow();
		if(!bluepath.isEmpty()) Updateblue();
		cnt++;
		
	}
	private boolean GetCaught() {
		return redX/tileSize==playerX/tileSize&&playerY/tileSize==redY/tileSize||pinkX/tileSize==playerX/tileSize&&pinkY/tileSize==playerY/tileSize||yellowX==playerX&&yellowY==playerY;
	}
	//Mouth Animation
	private void updateMouthAnimation() {
		if(cnt%10==0) {
			if(opening) {baseAngle=arcAngle; opening=false; closing=true;}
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
	public void GameOver() {
		gameLoop.stop();
		ghostTimer.stop();
	}
	
	
	
	
	
	//RED GHOST
	// Movement of red ghost
	// find player
	boolean[][] vis=new boolean[maze.col+1][maze.row+1];
	Point[][] parents=new Point[maze.col+1][maze.row+1];
	private void RedFind() {
		if(redX/tileSize==playerX/tileSize&&redY/tileSize == playerY/tileSize) {
			Redpath.push((playerX / tileSize) * tileSize,(playerY / tileSize) * tileSize);
			return;
		}
		Redstore.enqueue(redX, redY);
	    vis[redX/tileSize][redY/tileSize]=true;
	    
		while(!Redstore.isEmpty()) {
			int x=Redstore.peek()[0],y=Redstore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
			Redstore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
			if(Ix==playerX/tileSize&&Iy==playerY/tileSize) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!vis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
				Redstore.enqueue(l.x, l.y);
				parents[Cx][Cy]=new Point(Ix,Iy);
				vis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!vis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
				Redstore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
				parents[Cx][Cy]=new Point(Ix,Iy);
				vis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!vis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
				Redstore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
				parents[Cx][Cy]=new Point(Ix,Iy);
				vis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!vis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
				Redstore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
				parents[Cx][Cy]=new Point(Ix,Iy);
				vis[Cx][Cy]=true;
			}
		}
		RedFollowing();
		Redstore.clear();
		for(int i=0;i<vis.length;i++) {
			for(int j=0;j<vis[i].length;j++) vis[i][j]=false;
		}
		for(int z=0;z<maze.col;z++) {
			for(int k=0;k<maze.row;k++) parents[z][k]=null;
		}
	}
	// RedRedstore the path
	Stack Redpath=new Stack();
	private void RedFollowing() {
		int i=playerX/tileSize,j=playerY/tileSize;
		if(i<0||i>= maze.col||j<0||j>=maze.row) return;
		if(parents[i][j]==null) return;
		int CredX=redX/tileSize,CredY=redY/tileSize;
//		System.out.println("Start Following: ");
//		System.out.println("coord of red:"+CredX+" "+CredY);
		Redpath.push((playerX / tileSize) * tileSize,(playerY / tileSize) * tileSize);
		while(parents[i][j].x!=CredX||parents[i][j].y!=CredY) {
			Redpath.push(parents[i][j].x*tileSize,parents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
//			System.out.println(parents[i][j].x+" "+parents[i][j].y);
			i=parents[oriI][oriJ].x;
			j=parents[oriI][oriJ].y;
		}
		
//		path.display();
	}
	// start moving
	private void UpdateRed() {
		if(Redpath.isEmpty()) return;
		Point tar=new Point(Redpath.peek()[0],Redpath.peek()[1]);
//		System.out.println(tar.x/tileSize+" "+tar.y/tileSize);

		if(redX<tar.x) {
			redX=Math.min(redX+redSpeed,tar.x);
		}
		else if(redX>tar.x) {
			redX=Math.max(redX-redSpeed,tar.x);
		}
		else if(redY<tar.y) {
			redY=Math.min(redY+redSpeed,tar.y);
		}
		else if(redY>tar.y) {
			redY=Math.max(redY-redSpeed,tar.y);
		}
		if(redX==tar.x&&redY==tar.y) Redpath.pop();
//		System.out.println("RedX:"+redX+"RedY: "+redY);
//		System.out.println("");
	}

	
	
	
	
	//PINK GHOST
	// Movement of pink ghost
	int targetPinkX=playerX,targetPinkY=playerY;
	// find player
	boolean[][] PinkVis=new boolean[maze.col+1][maze.row+1];
	Point[][] PinkParents=new Point[maze.col+1][maze.row+1];
	public void getTheNearestReachablePoint() {
		PinkStore.enqueue(targetPinkX, targetPinkY);
		if(targetPinkX/tileSize>=0&&targetPinkX/tileSize<maze.col&&targetPinkY/tileSize>=0&&targetPinkY/tileSize<maze.row) PinkVis[targetPinkX/tileSize][targetPinkY/tileSize] = true;		
//		Sysem.out.println("helloz");
		while(!PinkStore.isEmpty()) {
			int x=PinkStore.peek()[0],y=PinkStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
//			System.out.println("In Queue: ");
//			PinkStore.display();
			PinkStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
//			System.out.println("for this point: "+Ix+" "+Iy );
//			System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+PinkVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//			System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+PinkVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//			System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+PinkVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//			System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+PinkVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//			System.out.println("Enter points: ");
			if(Ix>=0&&Ix<maze.col&&Iy>=0&&Iy<maze.row&&!maze.isWallAtPixel(x,y,playerSize,playerSize)) {
				targetPinkX=x;
				targetPinkY=y;
				break;
			}
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!PinkVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
//				System.out.println("for left: "+Cx+" "+Cy+" ");
				PinkStore.enqueue(l.x, l.y);
				PinkVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!PinkVis[r.x/tileSize][r.y/tileSize]) {
				PinkStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
//				System.out.println("for right: "+Cx+" "+Cy+" ");
				PinkVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!PinkVis[u.x/tileSize][u.y/tileSize]) {
				PinkStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
//				System.out.println("for upper: "+Cx+" "+Cy+" ");
				PinkVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!PinkVis[d.x/tileSize][d.y/tileSize]) {
				PinkStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
//				System.out.println("for lower: "+Cx+" "+Cy+" ");
				PinkVis[Cx][Cy]=true;
			}
		}
		PinkStore.clear();
		for(int i=0;i<PinkVis.length;i++) {
			for(int j=0;j<PinkVis[i].length;j++) PinkVis[i][j]=false;
		}
	}
	private void PinkFind() {
		targetPinkX=playerX;targetPinkY=playerY;
		if(dir==Directions.UP) targetPinkY=(playerY/tileSize-4)*tileSize;
		else if(dir==Directions.DOWN) targetPinkY=(playerY/tileSize+4)*tileSize;
		else if(dir==Directions.LEFT) targetPinkX=(playerX/tileSize-4)*tileSize;
		else if(dir==Directions.RIGHT) targetPinkX=(playerX/tileSize+4)*tileSize;
		if(maze.isWallAtPixel(targetPinkX,targetPinkY,playerSize,playerSize)||targetPinkX/tileSize>=maze.col||targetPinkX/tileSize<0||targetPinkY/tileSize>=maze.row||targetPinkY/tileSize<0) {
//			System.out.println("baddd");
			getTheNearestReachablePoint();
		}
		if(pinkX/tileSize==(targetPinkX)/tileSize&&pinkY/tileSize == (targetPinkY)/tileSize) {
			pinkpath.push((targetPinkX / tileSize) * tileSize,(targetPinkY/ tileSize) * tileSize);
			return;
		}
		PinkStore.enqueue(pinkX, pinkY);
	    PinkVis[pinkX/tileSize][pinkY/tileSize] = true;		
//		Sysem.out.println("helloz");
		while(!PinkStore.isEmpty()) {
			int x=PinkStore.peek()[0],y=PinkStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
//			System.out.println("In Queue: ");
//			PinkStore.display();
			PinkStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
//			System.out.println("for this point: "+Ix+" "+Iy );
//			System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+PinkVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//			System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+PinkVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//			System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+PinkVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//			System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+PinkVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//			System.out.println("Enter points: ");
			if(Ix==((targetPinkX)/tileSize)&&Iy==((targetPinkY)/tileSize)) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!PinkVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
//				System.out.println("for left: "+Cx+" "+Cy+" ");
				PinkStore.enqueue(l.x, l.y);
				PinkParents[Cx][Cy]=new Point(Ix,Iy);
				PinkVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!PinkVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
				PinkStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
//				System.out.println("for right: "+Cx+" "+Cy+" ");
				PinkParents[Cx][Cy]=new Point(Ix,Iy);
				PinkVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!PinkVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
				PinkStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
//				System.out.println("for upper: "+Cx+" "+Cy+" ");
				PinkParents[Cx][Cy]=new Point(Ix,Iy);
				PinkVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!PinkVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
				PinkStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
//				System.out.println("for lower: "+Cx+" "+Cy+" ");
				PinkParents[Cx][Cy]=new Point(Ix,Iy);
				PinkVis[Cx][Cy]=true;
			}
		}
		pinkFollowing();
		PinkStore.clear();
		for(int i=0;i<PinkVis.length;i++) {
			for(int j=0;j<PinkVis[i].length;j++) PinkVis[i][j]=false;
		}
		for(int z=0;z<maze.col;z++) {
			for(int k=0;k<maze.row;k++) PinkParents[z][k]=null;
		}
	}
	// PinkStore the path
	Stack pinkpath=new Stack();
	private void pinkFollowing() {
		int i=(targetPinkX)/tileSize,j=(targetPinkY)/tileSize;
		if(i<0||i>= maze.col||j<0||j>=maze.row) return;
		if(PinkParents[i][j]==null) return;
		int CpinkX=pinkX/tileSize,CpinkY=pinkY/tileSize;
//		System.out.println("Start Following: ");
//		System.out.println("coord of pink:"+CpinkX+" "+CpinkY);
		pinkpath.push(((targetPinkX) / tileSize) * tileSize,((targetPinkY) / tileSize) * tileSize);
		while(PinkParents[i][j].x!=CpinkX||PinkParents[i][j].y!=CpinkY) {
			pinkpath.push(PinkParents[i][j].x*tileSize,PinkParents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
//			System.out.println(PinkParents[i][j].x+" "+PinkParents[i][j].y);
			i=PinkParents[oriI][oriJ].x;
			j=PinkParents[oriI][oriJ].y;
		}
		
//		path.display();
	}
	// start moving
	private void Updatepink() {
		if(pinkpath.isEmpty()) return;
		Point tar=new Point(pinkpath.peek()[0],pinkpath.peek()[1]);
//		System.out.println(tar.x/tileSize+" "+tar.y/tileSize);

		if(pinkX<tar.x) {
			pinkX=Math.min(pinkX+redSpeed,tar.x);
		}
		else if(pinkX>tar.x) {
			pinkX=Math.max(pinkX-redSpeed,tar.x);
		}
		else if(pinkY<tar.y) {
			pinkY=Math.min(pinkY+redSpeed,tar.y);
		}
		else if(pinkY>tar.y) {
			pinkY=Math.max(pinkY-redSpeed,tar.y);
		}
		if(pinkX==tar.x&&pinkY==tar.y) pinkpath.pop();
	}
	
	
	
	
	
	//GREEN GHOST
	int targetYellowX=playerX,targetYellowY=playerY;
	// find player
		boolean[][] yellowVis=new boolean[maze.col+1][maze.row+1];
		Point[][] yellowParents=new Point[maze.col+1][maze.row+1];
		private void YellowFind() {
			Queue yellowStore=new Queue();
			targetYellowX=playerX; targetYellowY=playerY;
			double dis=Math.sqrt((playerX-yellowX)*(playerX-yellowX)+(playerY-yellowY)*(playerY-yellowY))/tileSize;
			if(dis<=8) { targetYellowX=tileSize;targetYellowY=15*tileSize;}
//			System.out.println(dis);
			if(yellowX/tileSize==(targetYellowX)/tileSize&&yellowY/tileSize == (targetYellowY)/tileSize) {
				yellowpath.push((targetYellowX / tileSize) * tileSize,(targetYellowY/ tileSize) * tileSize);
				return;
			}
			yellowStore.enqueue(yellowX, yellowY);
		    yellowVis[yellowX/tileSize][yellowY/tileSize] = true;		
//			Sysem.out.println("helloz");
			while(!yellowStore.isEmpty()) {
				int x=yellowStore.peek()[0],y=yellowStore.peek()[1];
				int Ix=x/tileSize,Iy=y/tileSize;
//				System.out.println("In Queue: ");
//				yellowStore.display();
				yellowStore.dequeue();
				Point l=new Point(x-tileSize,y);
				Point r=new Point(x+tileSize,y);
				Point d=new Point(x,y+tileSize);
				Point u=new Point(x,y-tileSize);
//				System.out.println("for this point: "+Ix+" "+Iy );
//				System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+yellowVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//				System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+yellowVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//				System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+yellowVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//				System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+yellowVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//				System.out.println("Enter points: ");
				if(Ix==((targetYellowX)/tileSize)&&Iy==((targetYellowY)/tileSize)) break;
				if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!yellowVis[l.x/tileSize][l.y/tileSize]) {
					int Cx=l.x/tileSize,Cy=l.y/tileSize;
//					System.out.println("for left: "+Cx+" "+Cy+" ");
					yellowStore.enqueue(l.x, l.y);
					yellowParents[Cx][Cy]=new Point(Ix,Iy);
					yellowVis[Cx][Cy]=true;
				}
				if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!yellowVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
					yellowStore.enqueue(r.x, r.y);
					int Cx=r.x/tileSize,Cy=r.y/tileSize;
//					System.out.println("for right: "+Cx+" "+Cy+" ");
					yellowParents[Cx][Cy]=new Point(Ix,Iy);
					yellowVis[Cx][Cy]=true;
				}
				if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!yellowVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
					yellowStore.enqueue(u.x, u.y);
					int Cx=u.x/tileSize,Cy=u.y/tileSize;
//					System.out.println("for upper: "+Cx+" "+Cy+" ");
					yellowParents[Cx][Cy]=new Point(Ix,Iy);
					yellowVis[Cx][Cy]=true;
				}
				if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!yellowVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
					yellowStore.enqueue(d.x, d.y);
					int Cx=d.x/tileSize,Cy=d.y/tileSize;
//					System.out.println("for lower: "+Cx+" "+Cy+" ");
					yellowParents[Cx][Cy]=new Point(Ix,Iy);
					yellowVis[Cx][Cy]=true;
				}
			}
			yellowFollowing();
			for(int i=0;i<yellowVis.length;i++) {
				for(int j=0;j<yellowVis[i].length;j++) yellowVis[i][j]=false;
			}
			for(int z=0;z<maze.col;z++) {
				for(int k=0;k<maze.row;k++) yellowParents[z][k]=null;
			}
		}
		// yellowStore the path
		Stack yellowpath=new Stack();
		private void yellowFollowing() {
			int i=(targetYellowX)/tileSize,j=(targetYellowY)/tileSize;
			if(i<0||i>= maze.col||j<0||j>=maze.row) return;
			if(yellowParents[i][j]==null) return;
			int CyellowX=yellowX/tileSize,CyellowY=yellowY/tileSize;
//			System.out.println("Start Following: ");
//			System.out.println("coord of yellow:"+CyellowX+" "+CyellowY);
			yellowpath.push(((targetYellowX) / tileSize) * tileSize,((targetYellowY) / tileSize) * tileSize);
			while(yellowParents[i][j].x!=CyellowX||yellowParents[i][j].y!=CyellowY) {
				yellowpath.push(yellowParents[i][j].x*tileSize,yellowParents[i][j].y*tileSize);
				int oriI=i,oriJ=j;
//				System.out.println(yellowParents[i][j].x+" "+yellowParents[i][j].y);
				i=yellowParents[oriI][oriJ].x;
				j=yellowParents[oriI][oriJ].y;
			}
			
//			path.display();
		}
		// start moving
		private void Updateyellow() {
			if(yellowpath.isEmpty()) return;
			Point tar=new Point(yellowpath.peek()[0],yellowpath.peek()[1]);
//			System.out.println(tar.x/tileSize+" "+tar.y/tileSize);

			if(yellowX<tar.x) {
				yellowX=Math.min(yellowX+redSpeed,tar.x);
			}
			else if(yellowX>tar.x) {
				yellowX=Math.max(yellowX-redSpeed,tar.x);
			}
			else if(yellowY<tar.y) {
				yellowY=Math.min(yellowY+redSpeed,tar.y);
			}
			else if(yellowY>tar.y) {
				yellowY=Math.max(yellowY-redSpeed,tar.y);
			}
			if(yellowX==tar.x&&yellowY==tar.y) yellowpath.pop();
		}
		
		
		
		
		
		
	//BLUE GHOST
		int targetBlueX=playerX,targetBlueY=playerY;
		// find player
		boolean[][] blueVis=new boolean[maze.col+1][maze.row+1];
		Point[][] blueParents=new Point[maze.col+1][maze.row+1];
		public void getTheNearestReachablePointInBlue() {
			Queue blueStore=new Queue();
			blueStore.enqueue(targetBlueX, targetBlueY);
			if(targetBlueX/tileSize>=0&&targetBlueX/tileSize<maze.col&&targetBlueY/tileSize>=0&&targetBlueY/tileSize<maze.row) blueVis[targetBlueX/tileSize][targetBlueY/tileSize] = true;		
//			Sysem.out.println("helloz");
			while(!blueStore.isEmpty()) {
				int x=blueStore.peek()[0],y=blueStore.peek()[1];
				int Ix=x/tileSize,Iy=y/tileSize;
//				System.out.println("In Queue: ");
//				blueStore.display();
				blueStore.dequeue();
				Point l=new Point(x-tileSize,y);
				Point r=new Point(x+tileSize,y);
				Point d=new Point(x,y+tileSize);
				Point u=new Point(x,y-tileSize);
//				System.out.println("for this point: "+Ix+" "+Iy );
//				System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+blueVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//				System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+blueVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//				System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+blueVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//				System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+blueVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//				System.out.println("Enter points: ");
				if(Ix>=0&&Ix<maze.col&&Iy>=0&&Iy<maze.row&&!maze.isWallAtPixel(x,y,playerSize,playerSize)) {
					targetBlueX=x;
					targetBlueY=y;
					break;
				}
				if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!blueVis[l.x/tileSize][l.y/tileSize]) {
					int Cx=l.x/tileSize,Cy=l.y/tileSize;
//					System.out.println("for left: "+Cx+" "+Cy+" ");
					blueStore.enqueue(l.x, l.y);
					blueVis[Cx][Cy]=true;
				}
				if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!blueVis[r.x/tileSize][r.y/tileSize]) {
					blueStore.enqueue(r.x, r.y);
					int Cx=r.x/tileSize,Cy=r.y/tileSize;
//					System.out.println("for right: "+Cx+" "+Cy+" ");
					blueVis[Cx][Cy]=true;
				}
				if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!blueVis[u.x/tileSize][u.y/tileSize]) {
					blueStore.enqueue(u.x, u.y);
					int Cx=u.x/tileSize,Cy=u.y/tileSize;
//					System.out.println("for upper: "+Cx+" "+Cy+" ");
					blueVis[Cx][Cy]=true;
				}
				if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!blueVis[d.x/tileSize][d.y/tileSize]) {
					blueStore.enqueue(d.x, d.y);
					int Cx=d.x/tileSize,Cy=d.y/tileSize;
//					System.out.println("for lower: "+Cx+" "+Cy+" ");
					blueVis[Cx][Cy]=true;
				}
			}
			for(int i=0;i<blueVis.length;i++) {
				for(int j=0;j<blueVis[i].length;j++) blueVis[i][j]=false;
			}
		}
		private void BlueFind() {
			Queue blueStore=new Queue();
			int twoPointX=playerX/tileSize,twoPointY=playerY/tileSize;
			if(dir==Directions.UP) twoPointY-=2;
			else if(dir==Directions.DOWN) twoPointY+=2;
			else if(dir==Directions.LEFT) twoPointX-=2;
			else if(dir==Directions.RIGHT) twoPointX+=2;
			int redCoX=redX/tileSize,redCoY=redY/tileSize;
			targetBlueX=((twoPointX-redCoX)*2+redCoX)*tileSize;
			targetBlueY=((twoPointY-redCoY)*2+redCoY)*tileSize;
			if(maze.isWallAtPixel(targetBlueX,targetBlueY,playerSize,playerSize)||targetBlueX/tileSize>=maze.col||targetBlueX/tileSize<0||targetBlueY/tileSize>=maze.row||targetBlueY/tileSize<0) {
				getTheNearestReachablePointInBlue();
			}
//			System.out.println(targetBlueX/tileSize+" "+targetBlueY/tileSize);
			if(blueX/tileSize==(targetBlueX)/tileSize&&blueY/tileSize == (targetBlueY)/tileSize) {
				bluepath.push((targetBlueX / tileSize) * tileSize,(targetBlueY/ tileSize) * tileSize);
				return;
			}
			blueStore.enqueue(blueX, blueY);
		    blueVis[blueX/tileSize][blueY/tileSize] = true;		
//			Sysem.out.println("helloz");
			while(!blueStore.isEmpty()) {
				int x=blueStore.peek()[0],y=blueStore.peek()[1];
				int Ix=x/tileSize,Iy=y/tileSize;
//				System.out.println("In Queue: ");
//				blueStore.display();
				blueStore.dequeue();
				Point l=new Point(x-tileSize,y);
				Point r=new Point(x+tileSize,y);
				Point d=new Point(x,y+tileSize);
				Point u=new Point(x,y-tileSize);
//				System.out.println("for this point: "+Ix+" "+Iy );
//				System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+blueVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//				System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+blueVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//				System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+blueVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//				System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+blueVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//				System.out.println("Enter points: ");
				if(Ix==((targetBlueX)/tileSize)&&Iy==((targetBlueY)/tileSize)) break;
				if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!blueVis[l.x/tileSize][l.y/tileSize]) {
					int Cx=l.x/tileSize,Cy=l.y/tileSize;
//					System.out.println("for left: "+Cx+" "+Cy+" ");
					blueStore.enqueue(l.x, l.y);
					blueParents[Cx][Cy]=new Point(Ix,Iy);
					blueVis[Cx][Cy]=true;
				}
				if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!blueVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
					blueStore.enqueue(r.x, r.y);
					int Cx=r.x/tileSize,Cy=r.y/tileSize;
//					System.out.println("for right: "+Cx+" "+Cy+" ");
					blueParents[Cx][Cy]=new Point(Ix,Iy);
					blueVis[Cx][Cy]=true;
				}
				if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!blueVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
					blueStore.enqueue(u.x, u.y);
					int Cx=u.x/tileSize,Cy=u.y/tileSize;
//					System.out.println("for upper: "+Cx+" "+Cy+" ");
					blueParents[Cx][Cy]=new Point(Ix,Iy);
					blueVis[Cx][Cy]=true;
				}
				if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!blueVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
					blueStore.enqueue(d.x, d.y);
					int Cx=d.x/tileSize,Cy=d.y/tileSize;
//					System.out.println("for lower: "+Cx+" "+Cy+" ");
					blueParents[Cx][Cy]=new Point(Ix,Iy);
					blueVis[Cx][Cy]=true;
				}
			}
			blueFollowing();
			for(int i=0;i<blueVis.length;i++) {
				for(int j=0;j<blueVis[i].length;j++) blueVis[i][j]=false;
			}
			for(int z=0;z<maze.col;z++) {
				for(int k=0;k<maze.row;k++) blueParents[z][k]=null;
			}
		}
		// blueStore the path
		Stack bluepath=new Stack();
		private void blueFollowing() {
			int i=(targetBlueX)/tileSize,j=(targetBlueY)/tileSize;
			if(i<0||i>= maze.col||j<0||j>=maze.row) return;
			if(blueParents[i][j]==null) return;
			int CblueX=blueX/tileSize,CblueY=blueY/tileSize;
//			System.out.println("Start Following: ");
//			System.out.println("coord of blue:"+CblueX+" "+CblueY);
			bluepath.push(((targetBlueX) / tileSize) * tileSize,((targetBlueY) / tileSize) * tileSize);
			while(blueParents[i][j].x!=CblueX||blueParents[i][j].y!=CblueY) {
				bluepath.push(blueParents[i][j].x*tileSize,blueParents[i][j].y*tileSize);
				int oriI=i,oriJ=j;
//				System.out.println(blueParents[i][j].x+" "+blueParents[i][j].y);
				i=blueParents[oriI][oriJ].x;
				j=blueParents[oriI][oriJ].y;
			}
			
//			path.display();
		}
		// start moving
		private void Updateblue() {
			if(bluepath.isEmpty()) return;
			Point tar=new Point(bluepath.peek()[0],bluepath.peek()[1]);
//			System.out.println(tar.x/tileSize+" "+tar.y/tileSize);

			if(blueX<tar.x) {
				blueX=Math.min(blueX+redSpeed,tar.x);
			}
			else if(blueX>tar.x) {
				blueX=Math.max(blueX-redSpeed,tar.x);
			}
			else if(blueY<tar.y) {
				blueY=Math.min(blueY+redSpeed,tar.y);
			}
			else if(blueY>tar.y) {
				blueY=Math.max(blueY-redSpeed,tar.y);
			}
			if(blueX==tar.x&&blueY==tar.y) bluepath.pop();
		}
	public static void main(String args[]) {
		Frame f=new Frame();
		f.setVisible(true);
	}
} 