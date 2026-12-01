package tree;

class Node<T> {
    enum Color {
        Red,
        Black
    }

    Node<T> left;
    Node<T> right;
    Node<T> parent;
    Color color;
    T value;

    Node(Color color, T value, Node<T> parent) {
        this.color = color;
        this.value = value;
        this.parent = parent;
    }

    boolean isRed() {
        return color == Color.Red;
    }
}
