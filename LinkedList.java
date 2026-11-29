package ex3Full;

record timer(int r, int c, int time) {}

class Node {
	protected Node next;
	protected timer data;
	public Node(timer data, Node next){
		this.data=data;
		this.next=next;
	}
}

class LinkedList { 
	protected Node tail=new Node(null,null);
	protected Node head=new Node(null,tail);
	protected int length=0;
	
	private Node travAt(int index) {
		Node trav=head.next;
		for(int travIn=0;travIn<index;travIn++) { trav=trav.next; }
		return trav;
	}
	
	public boolean isEmpty() { return head.next==tail; }
	
	public void add(timer data) {
		Node newNode=new Node(data,tail);
		if(isEmpty()) head.next=(newNode);
		else {
			Node trav=travAt(length-1);
			trav.next=(newNode);
		}
		length++;
	}
	
}

