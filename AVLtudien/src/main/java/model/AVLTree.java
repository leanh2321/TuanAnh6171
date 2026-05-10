package model;

import java.util.List;

import model.Node;

public class AVLTree {
    private Node root;

    private int height(Node n) { return n == null ? 0 : n.height; }
    private int getBalance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }
    
    public Node getRoot() {
		return root;
	}
	public void setRoot(Node root) {
		this.root = root;
	}
	private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(String word, String meaning) {
        root = insert(root, word, meaning);
    }

    private Node insert(Node node, String word, String meaning) {
        if (node == null) return new Node(word, meaning);
        if (word.compareToIgnoreCase(node.word) < 0)
            node.left = insert(node.left, word, meaning);
        else if (word.compareToIgnoreCase(node.word) > 0)
            node.right = insert(node.right, word, meaning);
        else return node;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1 && word.compareToIgnoreCase(node.left.word) < 0) return rightRotate(node);
        if (balance < -1 && word.compareToIgnoreCase(node.right.word) > 0) return leftRotate(node);
        if (balance > 1 && word.compareToIgnoreCase(node.left.word) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && word.compareToIgnoreCase(node.right.word) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }
 
    public String search(String word) {
        Node curr = root;
        while (curr != null) {
            if (curr.word.equalsIgnoreCase(word)) return curr.meaning;
            curr = (word.compareToIgnoreCase(curr.word) < 0) ? curr.left : curr.right;
        }
        return "Không tìm thấy từ này!";
    }
 // Thêm vào class AVLTree
    public void getRandomWords(Node node, List<Node> result, int limit) {
        if (node == null || result.size() >= limit) return;
        
        // Duyệt ngẫu nhiên thay vì duyệt trái-phải cố định
        if (Math.random() > 0.5) {
            getRandomWords(node.left, result, limit);
            if (result.size() < limit) result.add(node);
            getRandomWords(node.right, result, limit);
        } else {
            getRandomWords(node.right, result, limit);
            if (result.size() < limit) result.add(node);
            getRandomWords(node.left, result, limit);
        }
    }
}
