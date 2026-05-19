package algoproject2;


import java.io.*;

public class Decompress {

    private final File file;

    public Decompress(File file) {
        this.file = file;
        decompress();
    }

    private void decompress() {

        try (FileInputStream fis = new FileInputStream(file)) {

            // ---- Extension ----
            int extLen = fis.read();
            byte[] extBytes = new byte[extLen];
            fis.read(extBytes);
            String extension = new String(extBytes);

            // ---- Tree size (bits) ----
            int treeSize =
                    (fis.read() << 24) |
                    (fis.read() << 16) |
                    (fis.read() << 8)  |
                     fis.read();

            // ---- Read tree bits ----
            int treeBytes = (int) Math.ceil(treeSize / 8.0);
            byte[] treeData = new byte[treeBytes];
            fis.read(treeData);

            StringBuilder treeBits = new StringBuilder();
            for (byte b : treeData) {
                treeBits.append(byteToBinary(b));
            }
            treeBits.setLength(treeSize);

            int[] index = {0};
            Node root = rebuildTree(treeBits.toString(), index);

            // ---- Output file ----
            String outPath = file.getPath()
                    .substring(0, file.getPath().lastIndexOf('.'))
                    + "." + extension;

            try (FileOutputStream fos = new FileOutputStream(outPath)) {

                long consumed = 1 + extLen + 4 + treeBytes;
                long total = file.length();

                Node current = root;

                // ---- Decode all bytes except last 2 (data byte + padding) ----
                while (consumed < total - 2) {
                    int data = fis.read();
                    consumed++;

                    String bits = byteToBinary((byte) data);
                    for (int i = 0; i < 8; i++) {
                        current = (bits.charAt(i) == '0')
                                ? current.getLeft()
                                : current.getRight();

                        if (current.isLeaf()) {
                            fos.write(current.getValue());
                            current = root;
                        }
                    }
                }

                // ---- Handle padding ----
                int lastByte = fis.read();
                int padding = fis.read();

                String lastBits = byteToBinary((byte) lastByte);
                int usefulBits = 8 - padding;

                for (int i = 0; i < usefulBits; i++) {
                    current = (lastBits.charAt(i) == '0')
                            ? current.getLeft()
                            : current.getRight();

                    if (current.isLeaf()) {
                        fos.write(current.getValue());
                        current = root;
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Rebuild Huffman tree (preorder)
    private Node rebuildTree(String bits, int[] index) {
        char flag = bits.charAt(index[0]++);

        if (flag == '1') {
            byte value = (byte) Integer.parseInt(
                    bits.substring(index[0], index[0] + 8), 2);
            index[0] += 8;
            return new Node(value, 0);
        }

        Node node = new Node();
        node.setLeft(rebuildTree(bits, index));
        node.setRight(rebuildTree(bits, index));
        return node;
    }

    private String byteToBinary(byte b) {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 7; i >= 0; i--) {
            sb.append((b >> i) & 1);
        }
        return sb.toString();
    }
}
