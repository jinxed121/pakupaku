package project;

public class Stack extends List{
	public Stack() {
		super("Stack");
	}
	public void push(int d1,int d2) {insertAtFront(d1,d2);}
	public int[] pop() {return removeFromFront();}
	
	Maze maze=new Maze();

	public int[] peek() {
		if(isEmpty()) return new int[] {-1,-1};
		return new int[]{head.data1,head.data2};
	}
	public void display() {
		Stack temp=new Stack();
		while(!isEmpty()) {
			int x=peek()[0],y=peek()[1];
			System.out.println(x/maze.tileSize+" "+y/maze.tileSize);
			temp.push(x,y);
			pop();
		}
		while(!temp.isEmpty()) {
			int x=temp.peek()[0],y=temp.peek()[1];
			push(x,y);
			temp.pop();
		}
	}
	public void clear() {
		while(!isEmpty()) pop();
	}
}
