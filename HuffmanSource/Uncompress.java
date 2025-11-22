import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.TreeMap;

public class Uncompress implements IHuffConstants {

    IHuffViewer viewer;
    Map<Integer, String> encodingTable;
    Map<Integer, Integer> freq;
    TreeNode codingTree;
    private int bitsRead;

    public Uncompress(IHuffViewer view) {
        viewer = view;
    }

    public int start(BitInputStream in, BitOutputStream out) throws IOException {
        viewer.showMessage("6Starting uncompression...");
        int magicNumber = in.readBits(BITS_PER_INT);
        if (magicNumber != MAGIC_NUMBER) {
            viewer.showError("Error Reading Compressed File. File did not start with the huff magic number.");
        }
        int header = in.readBits(BITS_PER_INT);
        if (header == STORE_COUNTS) {
            viewer.showMessage("Counts read successfully.");
            return readCounts(in, out);
        } else if (header == STORE_TREE) {
            viewer.showMessage("Tree read successfully.");
            int size = in.readBits(BITS_PER_INT);
            return readTree(in, out, size);
        }
        return 0;
    }

    public int readTree(BitInputStream bin, BitOutputStream out, int length) throws IOException {
        bitsRead = 0;
        codingTree = readTreeHelp(bin, length);
        return uncompressFile(bin, out, codingTree);
    }

    public TreeNode readTreeHelp(BitInputStream bin, int totalLength) throws IOException {
        if (bitsRead >= totalLength) {
            // Should not happen in a valid tree, but safe to return null or handle error
            return null;
        }

        int bit = bin.readBits(1);
        bitsRead++;

        if (bit == 0) {
            TreeNode left = readTreeHelp(bin, totalLength);
            TreeNode right = readTreeHelp(bin, totalLength);
            return new TreeNode(left, -1, right);
        } else {
            int val = bin.readBits(BITS_PER_WORD + 1);
            bitsRead += (BITS_PER_WORD + 1);
            return new TreeNode(val, 0);
        }
    }

    public int readCounts(BitInputStream in, BitOutputStream out) throws IOException {
        Map<Integer, Integer> map = new TreeMap<Integer, Integer>();
        for (int x = 0; x < ALPH_SIZE; x++) {
            int count = in.readBits(BITS_PER_INT);
            map.put(x, count);
        }
        map.put(PSEUDO_EOF, 1);
        HuffmanTree tree = new HuffmanTree();
        PriorityQueue pq = tree.createQueueDecode(map);
        TreeNode root = tree.createTree(pq);
        Map<Integer, String> encodingTable = tree.getEncodingTable(root);
        printFreqsAndCodes(map, encodingTable);
        int returned = uncompressFile(in, out, root);
        in.close();
        out.close();
        return returned;
    }

    public void printFreqsAndCodes(Map<Integer, Integer> freqMap, Map<Integer, String> encodingTable) {
        for (int key : freqMap.keySet()) {
            if (freqMap.get(key) != 0) {
                System.out.println("value: " + key + ", value as char: " + (char) key + ", frequency: " + freqMap.get(key) + ", new code " + encodingTable.get(key));
            }
        }
    }

    private String intToBitBinary(int value) {
        String s = Integer.toBinaryString(value);
        while (s.length() < BITS_PER_INT)
            s = "0" + s;
        return s;
    }


    public int uncompressFile(BitInputStream in, BitOutputStream out, TreeNode root) throws IOException {
        TreeNode current = root;
        int bitsWritten = 0;
        while (true) {
            int bit = in.readBits(1);
            if (bit == -1) {
                throw new IOException("Reached end of file without finding PSEUDO_EOF.");
            }

            if (bit == 0) {
                current = current.getLeft();
            } else {
                current = current.getRight();
            }

            if (current.isLeaf()) {
                int val = current.getValue();
                if (val == PSEUDO_EOF) {
                    return bitsWritten;
                } else {
                    out.writeBits(BITS_PER_WORD, val);
                    bitsWritten += BITS_PER_WORD;
                    current = root;
                }
            }
        }
    }
}