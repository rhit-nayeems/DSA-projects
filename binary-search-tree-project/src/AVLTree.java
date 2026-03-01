import java.util.ArrayList;
import java.util.List;

/**
 * Standalone AVL tree implementation for portfolio comparison.
 * This is additive and does not modify the original BinarySearchTree class.
 */
public class AVLTree<T extends Comparable<T>> {

    private static final class Node<T> {
        T key;
        Node<T> left;
        Node<T> right;
        int height;

        Node(T key) {
            this.key = key;
            this.height = 0;
        }
    }

    private Node<T> root;
    private int size;

    public boolean insert(T key) {
        if (key == null) {
            throw new IllegalArgumentException("key cannot be null");
        }
        boolean[] inserted = new boolean[] { false };
        root = insert(root, key, inserted);
        if (inserted[0]) {
            size++;
        }
        return inserted[0];
    }

    public boolean contains(T key) {
        if (key == null) {
            throw new IllegalArgumentException("key cannot be null");
        }
        Node<T> cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return true;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return false;
    }

    public int height() {
        return height(root);
    }

    public int size() {
        return size;
    }

    public List<T> toInOrderList() {
        ArrayList<T> out = new ArrayList<>();
        inOrder(root, out);
        return out;
    }

    private void inOrder(Node<T> node, List<T> out) {
        if (node == null) {
            return;
        }
        inOrder(node.left, out);
        out.add(node.key);
        inOrder(node.right, out);
    }

    private Node<T> insert(Node<T> node, T key, boolean[] inserted) {
        if (node == null) {
            inserted[0] = true;
            return new Node<>(key);
        }

        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, inserted);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, inserted);
        } else {
            return node;
        }

        updateHeight(node);
        return rebalance(node);
    }

    private Node<T> rebalance(Node<T> node) {
        int bf = balanceFactor(node);

        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private int height(Node<T> node) {
        return node == null ? -1 : node.height;
    }

    private void updateHeight(Node<T> node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balanceFactor(Node<T> node) {
        return height(node.left) - height(node.right);
    }
}
