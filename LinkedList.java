
class TimerNode {
	protected TimerNode next;
	protected timer data;
	public TimerNode(timer data, TimerNode next){
		this.data=data;
		this.next=next;
	}
}

class LinkedList { 
	protected TimerNode head=new TimerNode(null,null);
	protected int length=0;
	
	public boolean isEmpty() { return head.next==null; }
	
	public void add(timer data) {
		TimerNode newNode=new TimerNode(data,head.next);
		head.next=newNode;
		length++;
	}
	
}

