import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class HuffmanTree implements IHuffConstants {

    public PriorityQueue createQueue(Map<Integer, Integer> map) {
        PriorityQueue<TreeNode> q = new PriorityQueue<>();
        for (int i : map.keySet()) {
            if (map.get(i) != 0) {
                TreeNode node = new TreeNode(i, map.get(i));
                q.enqueue(node);
            }
        }
        TreeNode peof = new TreeNode(PSEUDO_EOF, 1);
        q.enqueue(peof);
        return q;
    }

    public PriorityQueue createQueueDecode(Map<Integer, Integer> map) {
        PriorityQueue<TreeNode> q = new PriorityQueue<>();
        for (int i : map.keySet()) {
            if (map.get(i) != 0) {
                TreeNode node = new TreeNode(i, map.get(i));
                q.enqueue(node);
            }
        }
        return q;
    }


    public TreeNode createTree(PriorityQueue<TreeNode> q) {
        final int VAL = -67;
        while (q.size() != 1) {
            TreeNode node1 = q.dequeue();
            TreeNode node2 = q.dequeue();
            TreeNode parent = new TreeNode(node1, VAL, node2);
            q.enqueue(parent);
        }
        TreeNode root = q.dequeue();
        return root;
    }

    public String flattenTree(TreeNode root) {
        return flattenTreeHelper(root);
    }

    private String flattenTreeHelper(TreeNode node) {
        if (node.isLeaf()) {
            return "1" + intToBitBinary(node.getValue());
        } else {
            return "0" + flattenTreeHelper(node.getLeft()) + flattenTreeHelper(node.getRight());
        }
    }

    private String intToBitBinary(int value) {
        String s = Integer.toBinaryString(value);
        while (s.length() < BITS_PER_WORD + 1)
            s = "0" + s;
        return s;
    }

    public Map<Integer, String> getEncodingTable(TreeNode root) {
        Map<Integer, String> encodingTable = new HashMap<Integer, String>();
        buildEncodingTable(root, "", encodingTable);
        return encodingTable;
    }

    private void buildEncodingTable(TreeNode node, String path, Map<Integer, String> table) {
        if (node.isLeaf()) {
            table.put(node.getValue(), path);
        } else {
            buildEncodingTable(node.getLeft(), path + "0", table);
            buildEncodingTable(node.getRight(), path + "1", table);
        }
    }

}