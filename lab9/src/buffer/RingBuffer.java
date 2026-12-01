package buffer;

/**
 * Thread-safe ring buffer built on a linked list closed into a ring.
 * head == tail means the buffer is empty, so a ring of (capacity + 1) nodes is used.
 */
public class RingBuffer<T> {
    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private Node<T> head; // next element to take
    private Node<T> tail; // next free place to put

    public RingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        Node<T> first = new Node<>();
        Node<T> last = first;
        for (int i = 0; i < capacity; i++) {
            last.next = new Node<>();
            last = last.next;
        }
        last.next = first; // close the ring
        head = first;
        tail = first;
    }

    public synchronized void put(T value) throws InterruptedException {
        while (tail.next == head) { // full
            wait();
        }
        tail.value = value;
        tail = tail.next;
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (head == tail) { // empty
            wait();
        }
        T value = head.value;
        head.value = null;
        head = head.next;
        notifyAll();
        return value;
    }
}
