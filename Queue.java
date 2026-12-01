package project;

public class Queue extends List{
	public boolean isEmpty() {return head==null;}
	public void enqueue(int d1,int d2) {
		insertAtBack(d1,d2);
	}
	public int[] dequeue() {
		return removeFromFront();
	}
	public int[] peek() {return new int[]{head.data1,head.data2};}
	Maze maze=new Maze();
	public void display() {
		Queue temp=new Queue();
		while(!isEmpty()) {
			int x=peek()[0],y=peek()[1];
			System.out.println(x/maze.tileSize+" "+y/maze.tileSize);
			temp.enqueue(x,y);
			dequeue();
		}
		while(!temp.isEmpty()) {
			int x=temp.peek()[0],y=temp.peek()[1];
			enqueue(x,y);
			temp.dequeue();
		}
	}
	public void clear() {
		while(!isEmpty()) dequeue();
	}
}
