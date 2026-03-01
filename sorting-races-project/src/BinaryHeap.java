import java.lang.reflect.Array;
import java.util.Comparator;

public class BinaryHeap<T extends Comparable<? super T>> {

	private static final int INITIAL_CAPACITY = 5;

	private T[] data;
	private Class<T> elemType;
	private int count;
	private Comparator<T> comparator;

	public BinaryHeap(Class<T> elemType) {
		this.elemType = elemType;
		this.count = 0;
		this.data = (T[]) Array.newInstance(this.elemType, INITIAL_CAPACITY);
		this.comparator = new AscendingOrder();
	}

	public BinaryHeap(T[] input, Class<T> elemType, boolean isMinHeap) {
		this.elemType = elemType;
		this.data = input;
		this.count = input.length - 1;
		if (isMinHeap) {
			this.comparator = new AscendingOrder();
		} else {
			this.comparator = new DescendingOrder();
		}
		this.buildHeap();
	}

	private void buildHeap(){
		for (int i = this.count / 2; i > 0; i--) {
			bubbleDown(i);
		}
	}

	public T deleteMin() {
		T root = peek();
		if (root == null) {
			return null;
		}

		data[1] = data[count--];
		bubbleDown(1);
		data[count + 1] = null;
		return root;
	}

	private void bubbleDown(int index) {
		int child;
		
		while (index * 2 <= count) {
			child = index * 2;

			if (child != count && comparator.compare(data[child + 1], data[child]) < 0) {
				child++;
			}

			if (comparator.compare(data[child], data[index]) < 0) {
				T temp = data[index];
				data[index] = data[child];
				data[child] = temp;
			} else {
				break;
			}
			index = child;
		}
	}

	public void insert(T element) {

		if (this.count == this.data.length - 1) {
			this.resize();
		}

		int i = this.count + 1;
		this.data[i] = element;
		this.bubbleUp(i);
		this.count++;
	}

	private void bubbleUp(int index) {
		while (index > 1) {
			int parent = index / 2;
			if (comparator.compare(data[parent], data[index]) > 0) {
				T tmp = data[parent];
				data[parent] = data[index];
				data[index] = tmp;
			}
			index = parent;
		}
	}

	public T peek() {
		return data[1];
	}

	private void resize() {
		T[] larger = (T[]) Array.newInstance(elemType, data.length * 2);
		for (int i = 1; i <= count; i++) {
			larger[i] = data[i];
		}
		data = larger;
	}

	public int size() {
		return count;
	}

	public int capacity() {
		return data.length;
	}

	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("[null");
		for (int i = 1; i <= this.count; i++) {
			sb.append(", ");
			sb.append(data[i].toString());
		}
		sb.append("]");
		return sb.toString();
	}
	public static <T extends Comparable<? super T>> void sort(T[] arr, Class<T> type) {
		
		BinaryHeap<T> tempHeap = new BinaryHeap<>(type);
		for (T elem : arr) {
			tempHeap.insert(elem);
		}
		for (int i = 0; i < arr.length; i++) {
			arr[i] = tempHeap.deleteMin();
		}
	}

	private class AscendingOrder implements Comparator<T> {
		
		public int compare(T a, T b) {
			return a.compareTo(b);
		}
	}

	private class DescendingOrder implements Comparator<T> {
		
		public int compare(T a, T b) {
			return b.compareTo(a);
		}
	}
}
