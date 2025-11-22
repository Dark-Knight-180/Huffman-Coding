public class PriorityQueueTest {

    private static void fail(String msg) {
        System.err.println("FAIL: " + msg);
        System.exit(1);
    }

    private static void assertEqualsInt(int expected, int actual, String msg) {
        if (expected != actual) {
            fail(msg + " - expected: " + expected + " but was: " + actual);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            fail(msg + " - condition was false");
        }
    }

    private static void assertNull(Object o, String msg) {
        if (o != null) {
            fail(msg + " - expected null but was: " + o);
        }
    }

    public static void main(String[] args) {
        PriorityQueue pq = new PriorityQueue();

        TreeNode n1 = new TreeNode('a', 5); // value as int for readability
        TreeNode n2 = new TreeNode('b', 3);
        TreeNode n3 = new TreeNode('c', 7);
        TreeNode n4 = new TreeNode('d', 3);

        pq.enqueue(n1);
        pq.enqueue(n2);
        pq.enqueue(n3);
        pq.enqueue(n4);

        // peek should give the first smallest frequency (n2)
        assertEqualsInt(3, pq.peek().getFrequency(), "peek frequency");
        assertEqualsInt((int) 'b', pq.peek().getValue(), "peek value");

        int[] expectedFreqs = { 3, 3, 5, 7 };
        int[] expectedVals = { (int) 'b', (int) 'd', (int) 'a', (int) 'c' };

        for (int i = 0; i < expectedFreqs.length; i++) {
            TreeNode t = pq.dequeue();
            assertEqualsInt(expectedFreqs[i], t.getFrequency(), "dequeue frequency at " + i);
            assertEqualsInt(expectedVals[i], t.getValue(), "dequeue value at " + i);
        }

        // empty queue after dequeues
        assertNull(pq.dequeue(), "dequeue on empty queue should return null");

        // toString ordering check (not strict exact string to avoid char-int formatting
        // differences)
        PriorityQueue pq2 = new PriorityQueue();
        pq2.enqueue(new TreeNode('x', 2));
        pq2.enqueue(new TreeNode('y', 1));
        String s = pq2.toString().trim();
        String expectedStart = ((int) 'y') + ":1"; // first entry should be 'y' with freq 1
        assertTrue(s.startsWith(expectedStart), "toString should list lowest-frequency node first");

        System.out.println("All PriorityQueue tests passed");
    }
}
