package project;
import java.awt.*;
public class GhostMovement extends Frame{
	Queue redStore=new Queue();
    // Movement of ghost red ghost
	// find player
	boolean[][] redVis=new boolean[maze.col+1][maze.row+1];
	Point[][] redParents=new Point[maze.col+1][maze.row+1];
	public void FindPlayer() {
		// if(redX/tileSize==playerX/tileSize&&redY/tileSize == playerY/tileSize) {
		// 	redPath.push((playerX/tileSize)*tileSize,(playerY/tileSize)*tileSize);
		// 	return;
		// }
		redStore.enqueue(redX, redY);
	    redVis[redX/tileSize][redY/tileSize] = true;		
		while(!redStore.isEmpty()) {
			int x=redStore.peek()[0],y=redStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
			redStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
			if(Ix==playerX/tileSize&&Iy==playerY/tileSize) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!redVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
				redStore.enqueue(l.x, l.y);
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!redVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
				redStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!redVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
				redStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!redVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
				redStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
				redParents[Cx][Cy]=new Point(Ix,Iy);
				redVis[Cx][Cy]=true;
			}
		}
		RedFollowing();
		redStore.clear();
		for(int i=0;i<redVis.length;i++) {
			for(int j=0;j<redVis[i].length;j++) redVis[i][j]=false;
		}
	}
	Stack redPath=new Stack();
	public void RedFollowing() {
		int i=playerX/tileSize,j=playerY/tileSize;
		if(i<0||i>= maze.col||j<0||j>=maze.row) return;
		if(redParents[i][j]==null) return;
		int CredX=redX/tileSize,CredY=redY/tileSize;
//		System.out.println("Start Following: ");
//		System.out.println("coord of red:"+CredX+" "+CredY);
		redPath.push(playerX ,playerY);
		while(redParents[i][j].x!=CredX||redParents[i][j].y!=CredY) {
			redPath.push(redParents[i][j].x*tileSize,redParents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
//			System.out.println(redParents[i][j].x+" "+redParents[i][j].y);
			i=redParents[oriI][oriJ].x;
			j=redParents[oriI][oriJ].y;
		}
		for(int z=0;z<maze.col;z++) {
			for(int k=0;k<maze.row;k++) redParents[z][k]=null;
		}
//		path.display();
	}
	// start moving
	public void UpdateRed() {
		if(redPath.isEmpty()) return;
		Point tar=new Point(redPath.peek()[0],redPath.peek()[1]);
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
		if(redX==tar.x&&redY==tar.y) redPath.pop();
//		System.out.println("RedX:"+redX+"RedY: "+redY);
//		System.out.println("");
	}



	// Movement of ghost pink ghost
	// find player
	Queue pinkStore=new Queue();
	Stack pinkPath=new Stack();
	boolean[][] pinkVis=new boolean[maze.col+1][maze.row+1];
	Point[][] pinkParents=new Point[maze.col+1][maze.row+1];
	int targetPinkX=playerX,targetPinkY=playerY;

	public void PinkFind() {
		if(dir==Directions.UP) targetPinkY=playerY-4;
		else if(dir==Directions.DOWN) targetPinkY=playerY+4;
		else if(dir==Directions.LEFT) targetPinkX=playerX-4;
		else if(dir==Directions.RIGHT) targetPinkX=playerX+4;
		if(targetPinkX/tileSize>=maze.col||targetPinkX/tileSize<0||targetPinkY/tileSize>=maze.row||targetPinkY/tileSize<0) return;
		if(pinkX/tileSize==targetPinkX/tileSize&&pinkY/tileSize == targetPinkY/tileSize) {
			pinkPath.push((targetPinkX/ tileSize) * tileSize,(targetPinkY/ tileSize) * tileSize);
			return;
		}
		pinkStore.enqueue(pinkX, pinkY);
	    pinkVis[pinkX/tileSize][pinkY/tileSize] = true;
		    // Your existing BFS code...
		
//		System.out.println("helloz");
		while(!pinkStore.isEmpty()) {
			int x=pinkStore.peek()[0],y=pinkStore.peek()[1];
			int Ix=x/tileSize,Iy=y/tileSize;
//			System.out.println("In Stack: ");
//			pinkStore.display();
			pinkStore.dequeue();
			Point l=new Point(x-tileSize,y);
			Point r=new Point(x+tileSize,y);
			Point d=new Point(x,y+tileSize);
			Point u=new Point(x,y-tileSize);
//			System.out.println("for this point: "+Ix+" "+Iy );
//			System.out.println("for left: "+l.x/tileSize+" "+l.y/tileSize+" "+pinkVis[l.x/tileSize][l.y/tileSize]+" "+maze.isWallAtPixel(l.x, l.y, playerSize,playerSize));
//			System.out.println("for right: "+r.x/tileSize+" "+r.y/tileSize+pinkVis[r.x/tileSize][r.y/tileSize]+" "+maze.isWallAtPixel(r.x, r.y, playerSize,playerSize));
//			System.out.println("for up: "+u.x/tileSize+" "+u.y/tileSize+pinkVis[u.x/tileSize][u.y/tileSize]+" "+maze.isWallAtPixel(u.x, u.y, playerSize,playerSize));
//			System.out.println("for down: "+d.x/tileSize+" "+d.y/tileSize+pinkVis[d.x/tileSize][d.y/tileSize]+" "+maze.isWallAtPixel(d.x, d.y, playerSize,playerSize));
//			System.out.println("Enter points: ");
			if(Ix==(targetPinkX/tileSize)&&Iy==(targetPinkY/tileSize)) break;
			if(l.x>=0&&l.x<maze.getWidth()&&l.y>=0&&l.y<maze.getHeight()&&!maze.isWallAtPixel(l.x, l.y, playerSize,playerSize)&&!pinkVis[l.x/tileSize][l.y/tileSize]) {
				int Cx=l.x/tileSize,Cy=l.y/tileSize;
//				System.out.println("for left: "+Cx+" "+Cy+" ");
				pinkStore.enqueue(l.x, l.y);
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(r.x>=0&&r.x<maze.getWidth()&&r.y>=0&&r.y<maze.getHeight()&&!pinkVis[r.x/tileSize][r.y/tileSize]&&!maze.isWallAtPixel(r.x, r.y, playerSize,playerSize)) {
				pinkStore.enqueue(r.x, r.y);
				int Cx=r.x/tileSize,Cy=r.y/tileSize;
//				System.out.println("for right: "+Cx+" "+Cy+" ");
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(u.x>=0&&u.x<maze.getWidth()&&u.y>=0&&u.y<maze.getHeight()&&!pinkVis[u.x/tileSize][u.y/tileSize]&&!maze.isWallAtPixel(u.x, u.y, playerSize,playerSize)) {
				pinkStore.enqueue(u.x, u.y);
				int Cx=u.x/tileSize,Cy=u.y/tileSize;
//				System.out.println("for upper: "+Cx+" "+Cy+" ");
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
			if(d.x>=0&&d.x<maze.getWidth()&&d.y>=0&&d.y<maze.getHeight()&&!pinkVis[d.x/tileSize][d.y/tileSize]&&!maze.isWallAtPixel(d.x, d.y, playerSize,playerSize)) {
				pinkStore.enqueue(d.x, d.y);
				int Cx=d.x/tileSize,Cy=d.y/tileSize;
//				System.out.println("for lower: "+Cx+" "+Cy+" ");
				pinkParents[Cx][Cy]=new Point(Ix,Iy);
				pinkVis[Cx][Cy]=true;
			}
		}
		pinkFollowing();
		pinkStore.clear();
		for(int i=0;i<pinkVis.length;i++) {
			for(int j=0;j<pinkVis[i].length;j++) pinkVis[i][j]=false;
		}
	}
	// pinkStore the path
	private void pinkFollowing() {
		int i=(targetPinkX)/tileSize,j=targetPinkY/tileSize;
		if(i<0||i>= maze.col||j<0||j>=maze.row) return;
		if(pinkParents[i][j]==null) return;
		int CpinkX=pinkX/tileSize,CpinkY=pinkY/tileSize;
//		System.out.println("Start Following: ");
//		System.out.println("coord of pink:"+CpinkX+" "+CpinkY);
		pinkPath.push((targetPinkX/ tileSize) * tileSize,(targetPinkY / tileSize) * tileSize);
		while(pinkParents[i][j].x!=CpinkX||pinkParents[i][j].y!=CpinkY) {
			pinkPath.push(pinkParents[i][j].x*tileSize,pinkParents[i][j].y*tileSize);
			int oriI=i,oriJ=j;
//			System.out.println(pinkParents[i][j].x+" "+pinkParents[i][j].y);
			i=pinkParents[oriI][oriJ].x;
			j=pinkParents[oriI][oriJ].y;
		}
		for(int z=0;z<maze.col;z++) {
			for(int k=0;k<maze.row;k++) pinkParents[z][k]=null;
		}
//		path.display();
	}
	// start moving
	public void Updatepink() {
		if(pinkPath.isEmpty()) return;
		Point tar=new Point(pinkPath.peek()[0],pinkPath.peek()[1]);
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
		if(pinkX==tar.x&&pinkY==tar.y) pinkPath.pop();
//		System.out.println("pinkX:"+pinkX+"pinkY: "+pinkY);
//		System.out.println("");
	}
}