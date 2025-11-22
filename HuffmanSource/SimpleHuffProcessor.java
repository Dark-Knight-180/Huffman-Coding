/*  Student information for assignment:
 *
 *  On <MY|OUR> honor, <NAME1> (and <NAME2),
 *  this programming assignment is <MY|OUR> own work
 *  and <I|WE> have not provided this code to any other student.
 *
 *  Number of slip days used:
 *
 *  Student 1: Arnav Jain
 *  UTEID: aj37796
 *  email address: aj37769@my.utexas.edu
 * 
 *  Student 2: Garrison Byrom
 *  UTEID: gab3392
 *  email address:gab3392@eid.utexas.edu
 *
 *  Grader name:
 *  Section number:
 */

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.TreeMap;
import java.util.Map;

public class SimpleHuffProcessor implements IHuffProcessor {

    private IHuffViewer myViewer;
    private Map<Integer, String> encodingTable;
    private String flattenedTree;
    private int headerFormat;
    private int totalBitsSaved;
    private Map<Integer, Integer> freqMap;

    /**
     * Preprocess data so that compression is possible ---
     * count characters/create tree/store state so that
     * a subsequent call to compress will work. The InputStream
     * is <em>not</em> a BitInputStream, so wrap it int one as needed.
     * 
     * @param in           is the stream which could be subsequently compressed
     * @param headerFormat a constant from IHuffProcessor that determines what kind
     *                     of
     *                     header to use, standard count format, standard tree
     *                     format, or
     *                     possibly some format added in the future.
     * @return number of bits saved by compression or some other measure
     *         Note, to determine the number of
     *         bits saved, the number of bits written includes
     *         ALL bits that will be written including the
     *         magic number, the header format number, the header to
     *         reproduce the tree, AND the actual data.
     * @throws IOException if an error occurs while reading from the input file.
     */
    public int preprocessCompress(InputStream in, int headerFormat) throws IOException {
        BitInputStream bin = new BitInputStream(in);
        freqMap = new TreeMap<>();
        this.headerFormat = headerFormat;
        int totalBits = 0;
        for (int i = 0; i < ALPH_SIZE; i++) {
            freqMap.put(i, 0);
        }
        int bit = bin.readBits(BITS_PER_WORD);
        while (bit != -1) {
            totalBits += BITS_PER_WORD;
            freqMap.put(bit, freqMap.get(bit) + 1);
            bit = bin.readBits(BITS_PER_WORD);
        }
        HuffmanTree root = new HuffmanTree();
        PriorityQueue q = root.createQueue(freqMap);
        TreeNode tree = root.createTree(q);
        encodingTable = root.getEncodingTable(tree);
        flattenedTree = root.flattenTree(tree);
        int compressedBits = BITS_PER_INT * 2; // magic number + header format
        if (headerFormat == STORE_TREE) {
            compressedBits += BITS_PER_INT + flattenedTree.length();
        } else if (headerFormat == STORE_COUNTS) {
            compressedBits += freqMap.size() * BITS_PER_INT;
        }
        for (int key : freqMap.keySet()) {
            if (encodingTable.containsKey(key)) {
                compressedBits += freqMap.get(key) * encodingTable.get(key).length();
            }
        }
        compressedBits += encodingTable.get(PSEUDO_EOF).length();
        totalBitsSaved = totalBits - compressedBits;
        return totalBitsSaved;
    }

    /**
     * Compresses input to output, where the same InputStream has
     * previously been pre-processed via <code>preprocessCompress</code>
     * storing state used by this call.
     * <br>
     * pre: <code>preprocessCompress</code> must be called before this method
     * 
     * @param in    is the stream being compressed (NOT a BitInputStream)
     * @param out   is bound to a file/stream to which bits are written
     *              for the compressed file (not a BitOutputStream)
     * @param force if this is true create the output file even if it is larger than
     *              the input file.
     *              If this is false do not create the output file if it is larger
     *              than the input file.
     * @return the number of bits written.
     * @throws IOException if an error occurs while reading from the input file or
     *                     writing to the output file.
     */
    public int compress(InputStream in, OutputStream out, boolean force) throws IOException {
        if (totalBitsSaved < 0 && force == false) {
            throw new IOException("Compressed file has " + -totalBitsSaved + " more bits than" +
                    "uncompressed file. Select \"force compression\" option to compress.");
        }
        
        BitOutputStream bout = new BitOutputStream(out);
        BitInputStream bin = new BitInputStream(in);
        int bitsWritten = 0;
        Compress compressor = new Compress(encodingTable, freqMap);
        System.out.println(encodingTable);

        if (headerFormat == STORE_TREE) {
            bitsWritten = compressor.compressTreeFile(bin, bout, headerFormat, flattenedTree);
        } else if (headerFormat == STORE_COUNTS) {
            bitsWritten = compressor.compressCountFile(bin, bout, headerFormat);
        }
        return bitsWritten;
    }

    /**
     * Uncompress a previously compressed stream in, writing the
     * uncompressed bits/data to out.
     * 
     * @param in  is the previously compressed data (not a BitInputStream)
     * @param out is the uncompressed file/stream
     * @return the number of bits written to the uncompressed file/stream
     * @throws IOException if an error occurs while reading from the input file or
     *                     writing to the output file.
     */
    public int uncompress(InputStream in, OutputStream out) throws IOException {

        BitInputStream bin = new BitInputStream(in);
        BitOutputStream bout = new BitOutputStream(out);
        Uncompress uncompressor = new Uncompress(myViewer);
        int bitsWritten = uncompressor.start(bin, bout);
        bout.close();
        return bitsWritten;
    }

    public void setViewer(IHuffViewer viewer) {
        myViewer = viewer;
    }

    private void showString(String s) {
        if (myViewer != null) {
            myViewer.update(s);
        }
    }
}
