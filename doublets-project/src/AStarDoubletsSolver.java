import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * True A* search for Doublets.
 * g(n): path cost so far (number of words in chain)
 * h(n): Hamming distance to target
 * f(n): g(n) + h(n)
 */
public class AStarDoubletsSolver {

    private final LinksInterface links;

    public AStarDoubletsSolver(LinksInterface links) {
        this.links = links;
    }

    public static final class SearchResult {
        public final Chain chain;
        public final int nodesExpanded;
        public final int maxFrontier;
        public final long elapsedNanos;

        public SearchResult(Chain chain, int nodesExpanded, int maxFrontier, long elapsedNanos) {
            this.chain = chain;
            this.nodesExpanded = nodesExpanded;
            this.maxFrontier = maxFrontier;
            this.elapsedNanos = elapsedNanos;
        }
    }

    private static final class State {
        final String word;
        final int g;
        final int f;

        State(String word, int g, int f) {
            this.word = word;
            this.g = g;
            this.f = f;
        }
    }

    public SearchResult findChain(String start, String goal) {
        long startTime = System.nanoTime();

        if (start == null || goal == null || start.length() != goal.length()) {
            return new SearchResult(null, 0, 0, System.nanoTime() - startTime);
        }
        if (!links.exists(start) || !links.exists(goal)) {
            return new SearchResult(null, 0, 0, System.nanoTime() - startTime);
        }

        PriorityQueue<State> open = new PriorityQueue<>(Comparator
                .comparingInt((State s) -> s.f)
                .thenComparingInt(s -> s.g)
                .thenComparing(s -> s.word));

        Map<String, Integer> bestG = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> closed = new HashSet<>();

        int nodesExpanded = 0;
        int maxFrontier = 0;

        int g0 = 1;
        open.add(new State(start, g0, g0 + hamming(start, goal)));
        bestG.put(start, g0);
        maxFrontier = 1;

        while (!open.isEmpty()) {
            State cur = open.poll();
            if (closed.contains(cur.word)) {
                continue;
            }

            if (cur.word.equals(goal)) {
                Chain chain = buildChain(parent, goal);
                return new SearchResult(chain, nodesExpanded, maxFrontier, System.nanoTime() - startTime);
            }

            closed.add(cur.word);
            nodesExpanded++;

            Set<String> candidates = links.getCandidates(cur.word);
            if (candidates == null) {
                continue;
            }

            for (String next : candidates) {
                if (closed.contains(next)) {
                    continue;
                }

                int tentativeG = cur.g + 1;
                Integer oldBest = bestG.get(next);
                if (oldBest == null || tentativeG < oldBest) {
                    bestG.put(next, tentativeG);
                    parent.put(next, cur.word);
                    int f = tentativeG + hamming(next, goal);
                    open.add(new State(next, tentativeG, f));
                    if (open.size() > maxFrontier) {
                        maxFrontier = open.size();
                    }
                }
            }
        }

        return new SearchResult(null, nodesExpanded, maxFrontier, System.nanoTime() - startTime);
    }

    private Chain buildChain(Map<String, String> parent, String goal) {
        List<String> words = new ArrayList<>();
        String cur = goal;
        while (cur != null) {
            words.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(words);

        Chain chain = new Chain();
        for (String word : words) {
            chain = chain.addLast(word);
        }
        return chain;
    }

    private int hamming(String a, String b) {
        int diff = 0;
        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) {
                diff++;
            }
        }
        return diff;
    }
}
