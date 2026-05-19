package algoproject2;


import java.io.*;

public class Compress {

    private final File file;
    private final int[] freq = new int[256];
    private final Node[] leaves = new Node[256];

    private Node root;

    public Compress(File file) {
        this.file = file;
        readFrequencies();
        buildHuffmanTree();
        generateCodes(root, "");
        writeCompressedFile();
    }

    // 1) Count byte frequencies
    private void readFrequencies() {
        try (FileInputStream fis = new FileInputStream(file)) {
            int b;
            while ((b = fis.read()) != -1) {
                freq[b & 0xFF]++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 2) Build Huffman tree using MinHeap (manual)
    private void buildHuffmanTree() {
        MinHeap heap = new MinHeap(512);

        for (int i = 0; i < 256; i++) {
            if (freq[i] > 0) {
                Node node = new Node((byte) i, freq[i]);
                heap.insert(node);
                leaves[i] = node;
            }
        }

        if (heap.getSize() == 1) {
            // Special case: only one unique byte
            Node only = heap.removeMin();
            root = new Node(only.getFrequency(), only, null);
            return;
        }

        while (heap.getSize() > 1) {
            Node a = heap.removeMin();
            Node b = heap.removeMin();
            Node parent = new Node(
                    a.getFrequency() + b.getFrequency(),
                    a, b
            );
            heap.insert(parent);
        }

        root = heap.removeMin();
    }

    // 3) Generate Huffman codes (preorder)
    private void generateCodes(Node node, String code) {
        if (node == null) return;

        if (node.isLeaf()) {
            node.setCode(code.length() == 0 ? "0" : code);
            return;
        }

        generateCodes(node.getLeft(), code + "0");
        generateCodes(node.getRight(), code + "1");
    }

    // 4) Write header + compressed data
    private void writeCompressedFile() {
        String outPath = file.getPath().substring(0, file.getPath().lastIndexOf('.')) + ".huff";
        File out = new File(outPath);

        try (FileOutputStream fos = new FileOutputStream(out)) {

            // ---- Extension ----
            String ext = getExtension(file.getName());
            fos.write(ext.length());
            fos.write(ext.getBytes());

            // ---- Tree (preorder bits) ----
            StringBuilder treeBits = new StringBuilder();
            buildTreeBits(root, treeBits);
            int treeBitLen = treeBits.length();

            // write tree size (4 bytes)
            fos.write((treeBitLen >> 24) & 0xFF);
            fos.write((treeBitLen >> 16) & 0xFF);
            fos.write((treeBitLen >> 8) & 0xFF);
            fos.write(treeBitLen & 0xFF);

            // write tree bits as bytes
            writeBitsAsBytes(treeBits.toString(), fos, false);

            // ---- Compressed data ----
            StringBuilder buffer = new StringBuilder();

            try (FileInputStream fis = new FileInputStream(file)) {
                int b;
                while ((b = fis.read()) != -1) {
                    buffer.append(leaves[b & 0xFF].getCode());

                    while (buffer.length() >= 8) {
                        int byteVal = Integer.parseInt(buffer.substring(0, 8), 2);
                        fos.write(byteVal);
                        buffer.delete(0, 8);
                    }
                }
            }

            // ---- Padding (last byte + padding count) ----
            int padding = 0;
            if (buffer.length() > 0) {
                padding = 8 - buffer.length();
                while (buffer.length() < 8) buffer.append('0');
                fos.write(Integer.parseInt(buffer.toString(), 2));
            } else {
                fos.write(0);
                padding = 8;
            }
            fos.write(padding);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Build tree bits: 0 = internal, 1 + 8 bits = leaf value
    private void buildTreeBits(Node node, StringBuilder bits) {
        if (node.isLeaf()) {
            bits.append('1');
            bits.append(byteToBinary(node.getValue()));
            return;
        }

        bits.append('0');
        buildTreeBits(node.getLeft(), bits);
        buildTreeBits(node.getRight(), bits);
    }

    private void writeBitsAsBytes(String bits, FileOutputStream fos, boolean withPadding) throws IOException {
        int i = 0;
        while (i + 8 <= bits.length()) {
            fos.write(Integer.parseInt(bits.substring(i, i + 8), 2));
            i += 8;
        }
        if (withPadding && i < bits.length()) {
            String last = bits.substring(i);
            while (last.length() < 8) last += "0";
            fos.write(Integer.parseInt(last, 2));
        }
    }

    private String byteToBinary(byte b) {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 7; i >= 0; i--) {
            sb.append((b >> i) & 1);
        }
        return sb.toString();
    }

    private String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        return (dot == -1) ? "" : name.substring(dot + 1);
    }
    public Node[] getLeaves() {
        return leaves;
    }

    public String getHeaderBits() {
        return buildHeaderString();
    }

    private String buildHeaderString() {
        StringBuilder sb = new StringBuilder();
        buildTreeBits(root, sb);
        return sb.toString();
    }

}
