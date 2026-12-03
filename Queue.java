
class Queue extends DoubleElementLinkedList {
	
	public void enqueue(int d1,int d2) { insertAtBack(d1,d2); }
	public int[] dequeue() { return removeFromFront(); }
	
	public void clear() { 
		while(!isEmpty()) dequeue(); 
	}
}
