import java.awt.Rectangle;

class Entity {
	int x, y, targetX, targetY;
	boolean frightenedState=false;
	Direction movementDirection;
	final Rectangle hitbox;
	
	Entity(int x, int y, Rectangle hitbox) {
		this.x=x;
		this.y=y;
		this.hitbox=hitbox;
	}
	
	Rectangle bounds() { return new Rectangle(x+hitbox.x, y+hitbox.y, hitbox.width, hitbox.height); }
	
}
