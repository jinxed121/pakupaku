import java.util.ArrayList;
import java.util.List;

class AVLNode<T> {
    T data;
    AVLNode<T> left, right;
    int height = 1;
    AVLNode(T data) { this.data = data; }
}

class AVLTree<T extends Comparable<? super T>> {

    private AVLNode<T> root;
    private int size = 0;

    private void updateHeight(AVLNode<T> n) {
        n.height = 1 + Math.max((n.left).height, (n.right).height);
    }

    private int balanceFactor(AVLNode<T> n) {
        return n == null ? 0 : (n.left).height - (n.right).height;
    }

    //      y                x
    //     / \              / \
    //    x   C    -->     A   y
    //   / \                  / \
    //  A   B                B   C
    private AVLNode<T> rotateRight(AVLNode<T> y) {
        AVLNode<T> x = y.left;
        AVLNode<T> b = x.right;
        x.right = y;
        y.left = b;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AVLNode<T> rotateLeft(AVLNode<T> x) {
        AVLNode<T> y = x.right;
        AVLNode<T> b = y.left;
        y.left = x;
        x.right = b;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private AVLNode<T> rebalance(AVLNode<T> n) {
        updateHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) {
            if (balanceFactor(n.left) < 0)
                n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0)
                n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
    }

    public void insert(T value) {
        root = insert(root, value);
        size++;
    }

    private AVLNode<T> insert(AVLNode<T> node, T value) {
        if (node == null) return new AVLNode<>(value);
        if (value.compareTo(node.data) < 0) node.left = insert(node.left, value);
        else node.right = insert(node.right, value);
        return rebalance(node);
    }

    public List<T> inOrder() {
        List<T> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(AVLNode<T> n, List<T> out) {
        if (n == null) return;
        inOrder(n.left, out);
        out.add(n.data);
        inOrder(n.right, out);
    }
}

