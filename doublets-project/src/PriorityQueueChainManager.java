import java.util.PriorityQueue;

public class PriorityQueueChainManager extends ChainManager {
    private final PriorityQueue<Entry> queue;
    private final String target;

    public PriorityQueueChainManager(String target) {
        this.target = target;
        this.queue = new PriorityQueue<>();
    }

    @Override
    public void add(Chain chain) {
        queue.add(new Entry(chain));
    }

    @Override
    public Chain next() {
        if (queue.isEmpty()) return null;
        return queue.poll().chain;
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    private class Entry implements Comparable<Entry> {
        final Chain chain;
        final int totalValue;

        Entry(Chain chain) {
            this.chain = chain;
            String lastWord = chain.getLast();
            int diff = 0;
            for (int i = 0; i < target.length(); i++) {
                if (lastWord.charAt(i) != target.charAt(i)) diff++;
            }
            this.totalValue = chain.length() + diff;
        }

        @Override
        public int compareTo(Entry other) {
            return Integer.compare(this.totalValue, other.totalValue);
        }
    }
}
