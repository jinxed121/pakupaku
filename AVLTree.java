
class AVLTree {

    private static class AVLNode {
        ScoreEntry data;
        AVLNode left, right;
        int height = 1;
        AVLNode(ScoreEntry data) { this.data = data; }
    }

    private AVLNode root;
    private int size = 0;

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public int height() { return height(root); }

    public void clear() {
        root = null;
        size = 0;
    }


    private int height(AVLNode n) { return n == null ? 0 : n.height; }

    private void updateHeight(AVLNode n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(AVLNode n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    //      y                x
    //     / \              / \
    //    x   C    -->     A   y
    //   / \                  / \
    //  A   B                B   C
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode b = x.right;
        x.right = y;
        y.left = b;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode b = y.left;
        y.left = x;
        x.right = b;
        updateHeight(x);
        updateHeight(y);
        return y;
    }


    private AVLNode rebalance(AVLNode n) {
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

    public boolean insert(ScoreEntry value) {
        if (value == null) throw new IllegalArgumentException("null element");
        if (contains(value)) return false;
        root = insert(root, value);
        size++;
        return true;
    }

    private AVLNode insert(AVLNode node, ScoreEntry value) {
        if (node == null) return new AVLNode(value);
        if (value.compareTo(node.data) < 0) node.left = insert(node.left, value);
        else node.right = insert(node.right, value);
        return rebalance(node);
    }

    public boolean contains(ScoreEntry value) {
        AVLNode cur = root;
        while (cur != null) {
            int cmp = value.compareTo(cur.data);
            if (cmp == 0) return true;
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return false;
    }

    public boolean remove(ScoreEntry value) {
        if (!contains(value)) return false;
        root = remove(root, value);
        size--;
        return true;
    }

    private AVLNode remove(AVLNode node, ScoreEntry value) {
        if (node == null) return null;
        int cmp = value.compareTo(node.data);
        if (cmp < 0) node.left = remove(node.left, value);
        else if (cmp > 0) node.right = remove(node.right, value);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            AVLNode successor = minNode(node.right);
            node.data = successor.data;
            node.right = remove(node.right, successor.data);
        }
        return rebalance(node);
    }

    private AVLNode minNode(AVLNode n) {
        while (n.left != null) n = n.left;
        return n;
    }


    public ScoreEntry lastEntry() {
        if (root == null) return null;
        AVLNode cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.data;
    }


    public void fillInOrder(ScoreEntry[] out) {
        fillInOrder(root, out, 0);
    }

    private int fillInOrder(AVLNode n, ScoreEntry[] out, int index) {
        if (n == null || index >= out.length) return index;
        index = fillInOrder(n.left, out, index);
        if (index < out.length) {
            out[index] = n.data;
            index++;
        }
        index = fillInOrder(n.right, out, index);
        return index;
    }
}