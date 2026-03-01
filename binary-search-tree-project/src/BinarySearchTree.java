import java.util.ArrayList;
import java.util.Iterator;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
import java.util.Stack;

/**
 * 
 * Implementation of most of the Set interface operations using a Binary Search Tree
 *
 * @author Matt Boutell and <<< YOUR NAME HERE >>>.
 * @param <T>
 */

public class BinarySearchTree<T extends Comparable<T>> implements Iterable<T> {
	private Node root;
	private int modCount;

	// You will like NULL NODEs (a common software design pattern) once you get used to them.
	private final Node NULL_NODE = new Node();

	public BinarySearchTree() {
		root = NULL_NODE;
		modCount = 0;
	}

	public int size() {
		return root.size();
	}

	public int height() {
		return root.height();
	}

	// For manual tests only
	void setRoot(Node n) {
		this.root = n;
	}
	
	public void printPreOrder() {
		root.printPreOrder();
	}
	
	public void printInOrder() {
		root.printInOrder();
	}
	
	public void printPostOrder() {
		root.printPostOrder();
	}
	
	public boolean containsNonBST(T item) {
		return root.contains(item);
	}

	public ArrayList<T> toArrayList() {
		ArrayList<T> l = new ArrayList<>();
		root.toArrayList(l);
		return l;
	}

	public String toString() {
		return this.toArrayList().toString();
	}

	public boolean isEmpty() {
		return (this.root == NULL_NODE);
	}

	public Object[] toArray() {
		ArrayList<T> l = this.toArrayList();
		return l.toArray();
	}

	public boolean insert(T o) throws IllegalArgumentException {
		if (o == null) {
			throw new IllegalArgumentException();
		}
		BoolMut changed = new BoolMut(false);
		this.root = this.root.insert(o, changed);
		if (changed.value) {
			modCount++;
		}
		return changed.value;
	}

	public boolean remove(T element) throws IllegalArgumentException {
		if (element == null) {
			throw new IllegalArgumentException();
		}
		BoolMut changed = new BoolMut(false);
		this.root = this.root.remove(element, changed);
		if (changed.value) {
			modCount++;
		}
		return changed.value;
	}

	public boolean contains(T item) throws IllegalArgumentException {
		if (item == null) {
			throw new IllegalArgumentException();
		}
		return this.root.contains(item);
	}

	private class BoolMut {
		private boolean value;

		public BoolMut(boolean b) {
			this.value = b;
		}

		public void setTrue() {
			this.value = true;
		}

		public void setFalse() {
			this.value = false;
		}
	}
	
	// Not private, since we need access for manual testing.
	class Node {
		private T data;
		private Node left;
		private Node right;

		public Node() {
			this.data = null;
			this.left = null;
			this.right = null;
		}
		
		public Node insert(T element, BoolMut changed) {
			if (this == NULL_NODE) {
				changed.setTrue();
				return new Node(element);
			}

			if (this.data.equals(element)) {
				changed.setFalse();
				return this;
			}

			if (this.data.compareTo(element) > 0) {
				this.left = this.left.insert(element, changed);
			} else {
				this.right = this.right.insert(element, changed);
			}
			return this;
		}
		public Node remove(T item, BoolMut changed) {
			if (this == NULL_NODE) {
				return NULL_NODE;
			}

			if (this.data.equals(item)) {
				changed.setTrue();

				if ((this.left == NULL_NODE) && (this.right == NULL_NODE)) {
					return NULL_NODE;
				}

				if ((this.left == NULL_NODE) && (this.right != NULL_NODE)) {
					return this.right;
				}

				if ((this.left != NULL_NODE) && (this.right == NULL_NODE)) {
					return this.left;
				}

				if ((this.left != NULL_NODE) && (this.right != NULL_NODE)) {
					Node n = this.left.findMax();
					n.right = this.right;
					if (n == this.left) {
						return n;
					}
					n.left = this.left;
					return n;
				}
			}

			if (this.data.compareTo(item) > 0) {
				this.left = this.left.remove(item, changed);
			} else {
				this.right = this.right.remove(item, changed);
			}
			return this;

		}
		public void printPreOrder() {
			if (this == NULL_NODE) return;
			System.out.println(this.data.toString());
			left.printPreOrder();
			right.printPreOrder();
		}

		public void printInOrder() {
			if (this == NULL_NODE) return;
			left.printInOrder();
			System.out.println(this.data.toString());
			right.printInOrder();
		}

		public void printPostOrder() {
			if (this == NULL_NODE) return;
			left.printPostOrder();
			right.printPostOrder();
			System.out.println(this.data.toString());
		}

		public int size() {
			if (this == NULL_NODE) {
				return 0;
			}
			return (1 + left.size() + right.size());
		}

		public int height() {
			if (this == NULL_NODE) {
				return -1;
			}
			return (1 + Math.max(left.height(), right.height()));
		}

		public Node(T element) {
			this.data = element;
			this.left = NULL_NODE;
			this.right = NULL_NODE;
		}

		public T getData() {
			return this.data;
		}

		public Node getLeft() {
			return this.left;
		}


		public Node getRight() {
			return this.right;
		}
		
		public boolean contains(T z) {
			if (this == NULL_NODE) {
				return false;
			}
			if (this.data.equals(z)) {
				return true;
			}
			if (this.data.compareTo(z) > 0) {
				return this.left.contains(z);
			} else {
				return this.right.contains(z);
			}
			
		}
		public Node findMax() {
			if (this.right == NULL_NODE) {
				return this;
			}
			if (this.right.right == NULL_NODE) {
				Node n = this.right;
				this.right = NULL_NODE;
				return n;
			}
			return this.right.findMax();

		}

		public void toArrayList(ArrayList<T> ans) {
			// TODO Auto-generated method stub

			if (this == NULL_NODE) {
				return;
			}
			this.left.toArrayList(ans);
			ans.add((T) this.data);
			this.right.toArrayList(ans);

		}

		// For manual testing
		public void setLeft(Node left) {
			this.left = left;
		}
		
		public void setRight(Node right) {
			this.right = right;
		}
		
	}

	// TODO: Implement your 3 iterator classes here, plus any other inner helper classes you'd like. 
	 
	public Iterator<T> inefficientIterator() {
		return new ArrayListIterator();
	}

	public Iterator<T> preOrderIterator() {
		return new PreOrderIterator();
	}

	
	public Iterator<T> iterator() {
		// TODO Auto-generated method stub
		return new InOrderIterator();
	}

	/*
	 * Iterator for pre-order traversal of the Binary Search Tree (root .. left ..
	 * right). Uses a stack for traversal.
	 */
	private class PreOrderIterator implements Iterator<T> {

		private final ArrayList<T> elements;
		private int index;
		private int expectedModCount;
		private int lastReturnedIndex;
		private boolean canRemove;

		PreOrderIterator() {
			this.elements = new ArrayList<>();
			Stack<Node> stk = new Stack<>();
			if (root != NULL_NODE) {
				stk.push(root);
			}
			while (!stk.isEmpty()) {
				Node node = stk.pop();
				elements.add(node.data);
				if (node.right != NULL_NODE) {
					stk.push(node.right);
				}
				if (node.left != NULL_NODE) {
					stk.push(node.left);
				}
			}
			this.index = 0;
			this.expectedModCount = BinarySearchTree.this.modCount;
			this.lastReturnedIndex = -1;
			this.canRemove = false;
		}

		private void checkForConcurrentModification() {
			if (this.expectedModCount != BinarySearchTree.this.modCount) {
				throw new ConcurrentModificationException();
			}
		}

		@Override
		public boolean hasNext() {
			checkForConcurrentModification();
			return this.index < this.elements.size();
		}

		@Override
		public T next() {
			checkForConcurrentModification();
			if (!hasNext()) {
				throw new NoSuchElementException();
			}
			this.lastReturnedIndex = this.index;
			this.canRemove = true;
			return this.elements.get(this.index++);
		}

		@Override
		public void remove() {
			checkForConcurrentModification();
			if (!this.canRemove) {
				throw new IllegalStateException();
			}
			T valueToRemove = this.elements.remove(this.lastReturnedIndex);
			if (this.lastReturnedIndex < this.index) {
				this.index--;
			}
			BinarySearchTree.this.remove(valueToRemove);
			this.expectedModCount = BinarySearchTree.this.modCount;
			this.canRemove = false;
		}
	}
	/*
	 * Iterator for the Binary Search Tree that iterates over an ArrayList created
	 * from an in order traversal.
	 */

	private class ArrayListIterator implements Iterator<T> {

		ArrayList<T> elements;
        int index;

        ArrayListIterator() {
            this.elements = BinarySearchTree.this.toArrayList();
            index = 0;
        }

        @Override
        public boolean hasNext() {
            return (index < elements.size());
        }

        @Override
        public T next() throws NoSuchElementException {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            return elements.get(index++);
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
	}

	/*
	 * Iterator for in order traversal of the Binary Search Tree (left .. root ..
	 * right). Uses a stack for lazy traversal.
	 */

	private class InOrderIterator implements Iterator<T> {

		private final ArrayList<T> elements;
		private int index;
		private int expectedModCount;
		private int lastReturnedIndex;
		private boolean canRemove;

		InOrderIterator() {
			this.elements = BinarySearchTree.this.toArrayList();
			this.index = 0;
			this.expectedModCount = BinarySearchTree.this.modCount;
			this.lastReturnedIndex = -1;
			this.canRemove = false;
		}

		private void checkForConcurrentModification() {
			if (this.expectedModCount != BinarySearchTree.this.modCount) {
				throw new ConcurrentModificationException();
			}
		}

		@Override
		public boolean hasNext() {
			checkForConcurrentModification();
			return this.index < this.elements.size();
		}

		@Override
		public T next() throws NoSuchElementException {
			checkForConcurrentModification();
			if (!hasNext()) {
				throw new NoSuchElementException();
			}
			this.lastReturnedIndex = this.index;
			this.canRemove = true;
			return this.elements.get(this.index++);
		}

		@Override
		public void remove() {
			checkForConcurrentModification();
			if (!this.canRemove) {
				throw new IllegalStateException();
			}
			T valueToRemove = this.elements.remove(this.lastReturnedIndex);
			if (this.lastReturnedIndex < this.index) {
				this.index--;
			}
			BinarySearchTree.this.remove(valueToRemove);
			this.expectedModCount = BinarySearchTree.this.modCount;
			this.canRemove = false;
		}
	}


}

