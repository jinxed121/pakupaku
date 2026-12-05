import java.awt.Rectangle;

class Entity {
	int x, y, targetX, targetY, size;
	double moveable=0;
	boolean frightenedState=false;
	Direction movementDirection;
	final Rectangle hitbox;
	
	Entity(int x, int y, Rectangle hitbox, int size) {
		this.x=x;
		this.y=y;
		this.hitbox=hitbox;
		this.size=size;
	}
	
	Rectangle bounds() { return new Rectangle(x+hitbox.x, y+hitbox.y, hitbox.width, hitbox.height); }
	
}
