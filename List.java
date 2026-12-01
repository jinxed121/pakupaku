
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
public class List {
	public Node head;
	public String name;
	public List() {
		this("list");
	}
	public List(String listName) {
		name = listName;
		head = null;
	}
	public boolean isEmpty() {
		return head == null;
	}
	public void insertAtFront(int d1,int d2) {
		Node n=new Node(d1,d2);
		n.next=head;
		head=n;
	}
	public void insertAtBack(int d1,int d2) {
		Node p = new Node(d1,d2);
		if (isEmpty())
			head = p;
		else {
			Node current = head; // Start at head of list
			while (current.next != null) // Find the end of the list
				current = current.next;

			current.next = p;
		}
	}
	public int[] removeFromFront() {
		if(isEmpty()) return new int[]{-1,-1};
		int st = head.data1,st2=head.data2;
		head = head.next;
		return new int[]{st,st2};
	}
	public int[] removeFromBack() {
		if (isEmpty()) return new int[]{-1,-1};
		Node current = head;
		if (current.next == null){
			head = null;
			return new int[]{current.data1,current.data2};
		}

		Node previous = null; // All other cases
		while (current.next != null) {
			previous = current;
			current = current.next;
		}
		previous.next= null;
		return new int[]{current.data1,current.data2};
	}
}
