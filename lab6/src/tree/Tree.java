package tree;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Red-black tree. {@code null} children are treated as black leaves (NIL).
 */
public class Tree<T extends Comparable<T>> {
    private Node<T> root;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public boolean contains(T value) {
        return find(value) != null;
    }

    // ---------------------------------------------------------------- insert

    /**
     * @return false if the value is already in the tree
     */
    public boolean add(T value) {
        Node<T> parent = null;
        Node<T> current = root;
        int cmp = 0;
        while (current != null) {
            parent = current;
            cmp = value.compareTo(current.value);
            if (cmp == 0) {
                return false;
            }
            current = cmp < 0 ? current.left : current.right;
        }

        Node<T> node = new Node<>(Node.Color.Red, value, parent);
        if (parent == null) {
            root = node;
        } else if (cmp < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        size++;
        fixAfterInsert(node);
        return true;
    }

    private void fixAfterInsert(Node<T> node) {
        while (node != root && isRed(node.parent)) {
            Node<T> parent = node.parent;
            Node<T> grandparent = parent.parent;

            if (parent == grandparent.left) {
                Node<T> uncle = grandparent.right;
                if (isRed(uncle)) {
                    // case 1: red uncle -> recolor and move up
                    parent.color = Node.Color.Black;
                    uncle.color = Node.Color.Black;
                    grandparent.color = Node.Color.Red;
                    node = grandparent;
                } else {
                    if (node == parent.right) {
                        // case 2: "triangle" -> turn into "line"
                        node = parent;
                        rotateLeft(node);
                        parent = node.parent;
                    }
                    // case 3: "line" -> rotate grandparent
                    parent.color = Node.Color.Black;
                    grandparent.color = Node.Color.Red;
                    rotateRight(grandparent);
                }
            } else {
                Node<T> uncle = grandparent.left;
                if (isRed(uncle)) {
                    parent.color = Node.Color.Black;
                    uncle.color = Node.Color.Black;
                    grandparent.color = Node.Color.Red;
                    node = grandparent;
                } else {
                    if (node == parent.left) {
                        node = parent;
                        rotateRight(node);
                        parent = node.parent;
                    }
                    parent.color = Node.Color.Black;
                    grandparent.color = Node.Color.Red;
                    rotateLeft(grandparent);
                }
            }
        }
        root.color = Node.Color.Black;
    }

    // ---------------------------------------------------------------- delete

    /**
     * @return false if the value was not found
     */
    public boolean remove(T value) {
        Node<T> node = find(value);
        if (node == null) {
            return false;
        }
        size--;

        // a node with two children: copy the successor's value and delete the successor instead
        if (node.left != null && node.right != null) {
            Node<T> successor = minimum(node.right);
            node.value = successor.value;
            node = successor;
        }

        // now node has at most one child
        Node<T> child = node.left != null ? node.left : node.right;

        if (child != null) {
            replace(node, child);
            if (!node.isRed()) {
                fixAfterDelete(child);
            }
        } else if (node.parent == null) {
            root = null;
        } else {
            // leaf: use it as a phantom NIL during the fix-up, then detach it
            if (!node.isRed()) {
                fixAfterDelete(node);
            }
            replace(node, null);
        }
        return true;
    }

    private void fixAfterDelete(Node<T> node) {
        while (node != root && !isRed(node)) {
            Node<T> parent = node.parent;

            if (node == parent.left) {
                Node<T> sibling = parent.right;
                if (isRed(sibling)) {
                    // case 1: red sibling -> make it black
                    sibling.color = Node.Color.Black;
                    parent.color = Node.Color.Red;
                    rotateLeft(parent);
                    sibling = parent.right;
                }
                if (!isRed(sibling.left) && !isRed(sibling.right)) {
                    // case 2: both nephews black -> push the problem up
                    sibling.color = Node.Color.Red;
                    node = parent;
                } else {
                    if (!isRed(sibling.right)) {
                        // case 3: far nephew black -> rotate sibling
                        sibling.left.color = Node.Color.Black;
                        sibling.color = Node.Color.Red;
                        rotateRight(sibling);
                        sibling = parent.right;
                    }
                    // case 4: far nephew red -> rotate parent, done
                    sibling.color = parent.color;
                    parent.color = Node.Color.Black;
                    sibling.right.color = Node.Color.Black;
                    rotateLeft(parent);
                    node = root;
                }
            } else {
                Node<T> sibling = parent.left;
                if (isRed(sibling)) {
                    sibling.color = Node.Color.Black;
                    parent.color = Node.Color.Red;
                    rotateRight(parent);
                    sibling = parent.left;
                }
                if (!isRed(sibling.left) && !isRed(sibling.right)) {
                    sibling.color = Node.Color.Red;
                    node = parent;
                } else {
                    if (!isRed(sibling.left)) {
                        sibling.right.color = Node.Color.Black;
                        sibling.color = Node.Color.Red;
                        rotateLeft(sibling);
                        sibling = parent.left;
                    }
                    sibling.color = parent.color;
                    parent.color = Node.Color.Black;
                    sibling.left.color = Node.Color.Black;
                    rotateRight(parent);
                    node = root;
                }
            }
        }
        node.color = Node.Color.Black;
    }

    // ---------------------------------------------------------------- traversal

    public void inOrder(Consumer<T> action) {
        inOrder(root, action);
    }

    private void inOrder(Node<T> node, Consumer<T> action) {
        if (node == null) return;
        inOrder(node.left, action);
        action.accept(node.value);
        inOrder(node.right, action);
    }

    public void preOrder(Consumer<T> action) {
        preOrder(root, action);
    }

    private void preOrder(Node<T> node, Consumer<T> action) {
        if (node == null) return;
        action.accept(node.value);
        preOrder(node.left, action);
        preOrder(node.right, action);
    }

    public void postOrder(Consumer<T> action) {
        postOrder(root, action);
    }

    private void postOrder(Node<T> node, Consumer<T> action) {
        if (node == null) return;
        postOrder(node.left, action);
        postOrder(node.right, action);
        action.accept(node.value);
    }

    public List<T> toList() {
        List<T> result = new ArrayList<>();
        inOrder(result::add);
        return result;
    }

    // ---------------------------------------------------------------- display

    /**
     * Draws the tree top-down: root first, then children with branches (right child above left).
     * Red nodes are marked with (R), black with (B).
     */
    public String draw() {
        if (root == null) {
            return "(empty)";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(label(root)).append('\n');
        drawChildren(root, "", sb);
        return sb.toString();
    }

    private void drawChildren(Node<T> node, String prefix, StringBuilder sb) {
        if (node.left == null && node.right == null) {
            return;
        }
        drawChild(node.right, prefix, false, "R:", sb);
        drawChild(node.left, prefix, true, "L:", sb);
    }

    private void drawChild(Node<T> child, String prefix, boolean last, String side, StringBuilder sb) {
        sb.append(prefix).append(last ? "└── " : "├── ").append(side);
        if (child == null) {
            sb.append("nil\n");
            return;
        }
        sb.append(label(child)).append('\n');
        drawChildren(child, prefix + (last ? "    " : "│   "), sb);
    }

    private String label(Node<T> node) {
        return node.value + (node.isRed() ? "(R)" : "(B)");
    }

    // ---------------------------------------------------------------- validation

    /**
     * Checks all red-black properties; returns the black height.
     *
     * @throws IllegalStateException if the tree is broken
     */
    public int validate() {
        if (isRed(root)) {
            throw new IllegalStateException("root is red");
        }
        return validate(root);
    }

    private int validate(Node<T> node) {
        if (node == null) {
            return 1;
        }
        if (node.isRed() && (isRed(node.left) || isRed(node.right))) {
            throw new IllegalStateException("red node " + node.value + " has a red child");
        }
        if (node.left != null && (node.left.parent != node || node.left.value.compareTo(node.value) >= 0)) {
            throw new IllegalStateException("bad left child of " + node.value);
        }
        if (node.right != null && (node.right.parent != node || node.right.value.compareTo(node.value) <= 0)) {
            throw new IllegalStateException("bad right child of " + node.value);
        }
        int left = validate(node.left);
        int right = validate(node.right);
        if (left != right) {
            throw new IllegalStateException("different black heights under " + node.value);
        }
        return left + (node.isRed() ? 0 : 1);
    }

    // ---------------------------------------------------------------- helpers

    private Node<T> find(T value) {
        Node<T> current = root;
        while (current != null) {
            int cmp = value.compareTo(current.value);
            if (cmp == 0) {
                return current;
            }
            current = cmp < 0 ? current.left : current.right;
        }
        return null;
    }

    private Node<T> minimum(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private boolean isRed(Node<T> node) {
        return node != null && node.isRed();
    }

    /** Puts {@code replacement} in place of {@code node} in node's parent. */
    private void replace(Node<T> node, Node<T> replacement) {
        if (node.parent == null) {
            root = replacement;
        } else if (node == node.parent.left) {
            node.parent.left = replacement;
        } else {
            node.parent.right = replacement;
        }
        if (replacement != null) {
            replacement.parent = node.parent;
        }
    }

    private void rotateLeft(Node<T> node) {
        Node<T> pivot = node.right;
        node.right = pivot.left;
        if (pivot.left != null) {
            pivot.left.parent = node;
        }
        replace(node, pivot);
        pivot.left = node;
        node.parent = pivot;
    }

    private void rotateRight(Node<T> node) {
        Node<T> pivot = node.left;
        node.left = pivot.right;
        if (pivot.right != null) {
            pivot.right.parent = node;
        }
        replace(node, pivot);
        pivot.right = node;
        node.parent = pivot;
    }
}
