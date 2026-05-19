package algoproject2;


	public class Node {

	    private byte value;
	    private int frequency;

	    private Node left;
	    private Node right;

	    // Used only for displaying the Huffman table
	    private String code;

	    // Constructor for leaf nodes
	    public Node(byte value, int frequency) {
	        this.value = value;
	        this.frequency = frequency;
	    }

	    // Constructor for internal nodes
	    public Node(int frequency, Node left, Node right) {
	        this.frequency = frequency;
	        this.left = left;
	        this.right = right;
	    }

	    public Node() {
	    }

	    public byte getValue() {
	        return value;
	    }

	    public int getFrequency() {
	        return frequency;
	    }

	    public Node getLeft() {
	        return left;
	    }

	    public Node getRight() {
	        return right;
	    }

	    public void setLeft(Node left) {
	        this.left = left;
	    }

	    public void setRight(Node right) {
	        this.right = right;
	    }

	    public void setCode(String code) {
	        this.code = code;
	    }

	    public String getCode() {
	        return code;
	    }

	    // Check if this node is a leaf
	    public boolean isLeaf() {
	        return left == null && right == null;
	    }
	}



