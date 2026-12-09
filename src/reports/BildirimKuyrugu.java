package reports;

public class BildirimKuyrugu {
	private class Node {
		String message;
		Node next;

		Node(String message) {
			this.message = message;
			this.next = null;
		}
	}

	private Node front;
	private Node rear;

	public BildirimKuyrugu() {
		this.front = null; //front=bas
		this.rear = null; //rear=son
	}
	//kuyruğun sonuna bildirim ekler.
	public void enqueue(String message) {
		Node newNode = new Node(message);
		if(this.rear == null) {
			this.front=this.rear=newNode;
			return;
		}
		this.rear.next = newNode;
		this.rear = newNode;	
	}
	//kuyruğun başından bildirim alır ve siler(FIFO) 
	public String dequeue() {
		if (this.front == null) {
			return null;
		}
		String geciciMesaj = this.front.message;
		this.front = this.front.next;

		if (this.front == null) {
			this.rear = null;
		}
		return geciciMesaj;
	}
	//bildirim kontrolü 
	public boolean BildirimVarMi() {
		return this.front != null;
	}
}
