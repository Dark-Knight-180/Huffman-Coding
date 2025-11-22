import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

public class Compress implements IHuffConstants {

    Map<Integer, String> encodingTable;
    Map<Integer, Integer> freq;

    public Compress(Map<Integer, String> encodingTable, Map<Integer, Integer> freq) {
        this.encodingTable = encodingTable;
        this.freq = freq;
    }

    public int compressTreeFile(BitInputStream in, BitOutputStream out, int header, String flattenedTree) throws IOException{
        int totalBits = 0;
        out.writeBits(BITS_PER_INT, MAGIC_NUMBER);
        totalBits += BITS_PER_INT;
        out.writeBits(BITS_PER_INT, header);
        totalBits += BITS_PER_INT;
        out.writeBits(BITS_PER_INT, flattenedTree.length());
        totalBits += BITS_PER_INT;
        for (int i = 0; i < flattenedTree.length(); i++) {
            out.writeBits(1, Integer.parseInt(flattenedTree.substring(i, i + 1)));
            totalBits += 1;
        }
        totalBits += writeFile(in, out);
        return totalBits;
    }

    public int compressCountFile(BitInputStream bin, BitOutputStream bout, int header) throws IOException {
        int totalBits = 0;
        bout.writeBits(BITS_PER_INT, MAGIC_NUMBER);
        totalBits += BITS_PER_INT;
        bout.writeBits(BITS_PER_INT, header);
        totalBits += BITS_PER_INT;
        for (int i : freq.keySet()) {
            bout.writeBits(BITS_PER_INT, freq.get(i));
            totalBits += BITS_PER_INT;
        }
        totalBits += writeFile(bin, bout);
        return totalBits;
    }

    public int writeFile(BitInputStream bin, BitOutputStream bout) throws IOException {
        int bit = bin.readBits(BITS_PER_WORD);
        int totalBits = 0;
        while (bit != -1) {
            if (encodingTable.containsKey(bit)) {
                String code = encodingTable.get(bit);
                for (int i = 0; i < code.length(); i++) {
                    char strVal = code.charAt(i);
                    int val = 0;
                    if (strVal == '1') {
                        val = 1;
                    }
                    bout.writeBits(1, val);
                    totalBits += 1;
                }
            }
            bit = bin.readBits(BITS_PER_WORD);  
        }
        String eofCode = encodingTable.get(PSEUDO_EOF);
        for (int i = 0; i < eofCode.length(); i++) {
            char strVal = eofCode.charAt(i);
            int val = 0;
            if (strVal == '1') {
                val = 1;
            }
            bout.writeBits(1, val);
            totalBits += 1;
        }
        bout.close();
        return totalBits;
    }

}
