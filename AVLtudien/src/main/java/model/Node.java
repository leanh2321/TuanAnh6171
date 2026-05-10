package model;

public class Node {
    public String word, meaning;
    public int height;
    public Node left, right;

    public Node(String w, String m) {
        word = w;
        meaning = m;
        height = 1;
    }
}
