import java.util.ArrayList;

public class PriorityQueue<E extends Comparable<E>> {

    ArrayList<E> list;

    public PriorityQueue() {
        list = new ArrayList<E>();
    }

    public void enqueue(E val) {
        int i = size() - 1;

        while (i >= 0 && val.compareTo(list.get(i)) >= 0) {
            i--;
        }
        list.add(i + 1, val);
    }

    public int size() {
        return list.size();
    }

    public E dequeue() {
        if (list.size() == 0) {
            return null;
        }
        return list.remove(size() - 1);
    }

    public E peek() {
        return list.get(size() - 1);
    }

    public String toString() {
        return list.toString();
    }
}
