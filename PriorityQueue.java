package ex3Full;

class PriorityQueue {
	int[] heapArr;
	public PriorityQueue(int[] heapArr) { // guaranteed non-empty && all positive elements
		this.heapArr=heapArr;
		buildHeap();
	}
	
	
	public void buildHeap() {
		for(int i=heapArr.length/2-1;i>=0;i--) {
			heapifyDown(i);
		}
	} // O(n)
	
	public int getMax() {
		return heapArr[0];
	}
	
	private void heapifyDown(int index) { // take parent, make sure it satisfies heap inv. 
		// if not, swap with child then recurse down to it
		int rcIn=2*index+2;
		int lcIn=2*index+1;
		int p=heapArr[index];
		if(lcIn>=heapArr.length) return; // leaf node, heap invariant satisfied by default
		int rc=(rcIn<heapArr.length)?heapArr[rcIn]:-1; // might not have right child
		int lc=heapArr[lcIn]; // if not a leaf node, then must have at least a left child
		int max, maxIn;
		if(rc<0) { // only has a left child
			maxIn=lcIn;
			max=lc;
		}
		else { // has 2 children
			maxIn=(rc>lc)?rcIn:lcIn;
			max=(maxIn==rcIn)?rc:lc;
		}

		if(max>p) {
			heapArr[index]=max;
			heapArr[maxIn]=p;
			heapifyDown(maxIn);
		}
		
	}
	
}
