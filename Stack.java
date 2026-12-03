
class Stack extends DoubleElementLinkedList {

	public void push(int d1,int d2) { insertAtFront(d1,d2); }
	public int[] pop() { return removeFromFront(); }
	
	public void clear() { 
		while(!isEmpty()) pop();
	}
}
