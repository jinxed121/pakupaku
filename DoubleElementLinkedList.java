
class DoubleNode {
    int data1, data2;
    DoubleNode prev, next;

    DoubleNode(int data1, int data2) {
        this.data1 = data1;
        this.data2 = data2;
    }
}

class DoubleElementLinkedList {
    final DoubleNode head = new DoubleNode(-1, -1); 
    final DoubleNode tail = new DoubleNode(-1, -1);

    public DoubleElementLinkedList() {
        head.next = tail;
        tail.prev = head;
    }

    public boolean isEmpty() { return head.next==tail; }

    private DoubleNode insertAfter(DoubleNode pos, int d1, int d2) { // auxiliary method for real insertion 
        DoubleNode n = new DoubleNode(d1, d2);
        n.prev = pos;
        n.next = pos.next;
        pos.next.prev = n;
        pos.next = n;
        return n;
    }

    public DoubleNode insertAtFront(int d1, int d2) { return insertAfter(head, d1, d2); }
    public DoubleNode insertAtBack(int d1, int d2)  { return insertAfter(tail.prev, d1, d2); }

    private int[] remove(DoubleNode n) {
    	int[] data={n.data1, n.data2};
    	if(n!=head && n!=tail) {
            n.prev.next = n.next;
            n.next.prev = n.prev;	
    	}
        return data;
    }

    public int[] removeFromFront() { return remove(head.next); }
    public int[] removeFromBack() { return remove(tail.prev); }
    
    public int[] peek() {
		DoubleNode front=head.next;
		int[] data={front.data1, front.data2};
		return data;
	}
    
    public void display() {
    	DoubleNode trav=head.next;
    	while(trav!=tail) {
    		int x=trav.data1, y=trav.data2;
			System.out.println(x/Maze.tileSize+" "+y/Maze.tileSize);
			trav=trav.next;
    	}
    }
    
    public void clear() {
    	head.next=tail;
    	tail.prev=head;
    }
}