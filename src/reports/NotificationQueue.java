package reports;

public class NotificationQueue {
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

	public NotificationQueue() {
		this.front = null; //fear=bas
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
		String tempMessage = this.front.message;
		this.front = this.front.next;

		if (this.front == null) {
			this.rear = null;
		}
		return tempMessage;
	}
	//bildirim kontrolü 
	public boolean hasNotification() {
		return this.front != null;
	}
}
