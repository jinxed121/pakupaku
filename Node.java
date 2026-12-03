package project;
public class Node {
	public int data1,data2;
	public Node next;

	public Node(int object,int object2) {
		this(object,object2, null);
	}

	public Node(int object,int object2, Node node) {
		data1 = object;
		data2=object2;
		next = node;
	}
}
