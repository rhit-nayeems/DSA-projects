import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * Compares BFS, DFS, greedy best-first, and true A* on the same Doublets cases.
 */
public class DoubletsSearchComparison {

    private static final class SearchRun {
        final Chain chain;
        final int expanded;
        final int maxFrontier;
        final long nanos;

        SearchRun(Chain chain, int expanded, int maxFrontier, long nanos) {
            this.chain = chain;
            this.expanded = expanded;
            this.maxFrontier = maxFrontier;
            this.nanos = nanos;
        }
    }

    private static final class State {
        final String word;
        final int g;
        final int score;

        State(String word, int g, int score) {
            this.word = word;
            this.g = g;
            this.score = score;
        }
    }

    public static void main(String[] args) throws IOException {
        LinksInterface links = new Links("../DoubletsData/english.cleaned.all.35.txt");
        AStarDoubletsSolver astar = new AStarDoubletsSolver(links);

        String[][] cases = {
                {"bear", "head"},
                {"boat", "ship"},
                {"snowy", "flake"},
                {"iced", "warm"},
                {"slow", "fast"},
                {"awake", "sleep"},
                {"angry", "happy"}
        };

        StringBuilder csv = new StringBuilder();
        csv.append("case,algorithm,path_length,nodes_expanded,max_frontier,elapsed_ms\n");

        for (String[] c : cases) {
            String start = c[0];
            String end = c[1];
            String caseName = start + "->" + end;

            SearchRun bfs = bfs(links, start, end);
            SearchRun dfs = dfs(links, start, end);
            SearchRun greedy = greedyBestFirst(links, start, end);
            AStarDoubletsSolver.SearchResult aStarResult = astar.findChain(start, end);
            SearchRun aStar = new SearchRun(
                    aStarResult.chain,
                    aStarResult.nodesExpanded,
                    aStarResult.maxFrontier,
                    aStarResult.elapsedNanos);

            emitRow(csv, caseName, "BFS", bfs);
            emitRow(csv, caseName, "DFS", dfs);
            emitRow(csv, caseName, "GreedyBestFirst", greedy);
            emitRow(csv, caseName, "A*", aStar);

            System.out.printf("%s | BFS len=%s | DFS len=%s | Greedy len=%s | A* len=%s%n",
                    caseName,
                    lenString(bfs.chain),
                    lenString(dfs.chain),
                    lenString(greedy.chain),
                    lenString(aStar.chain));
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("doublets-search-comparison.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
    }

    private static void emitRow(StringBuilder csv, String caseName, String algo, SearchRun run) {
        csv.append(caseName).append(',')
                .append(algo).append(',')
                .append(run.chain == null ? "null" : run.chain.length()).append(',')
                .append(run.expanded).append(',')
                .append(run.maxFrontier).append(',')
                .append(String.format("%.3f", run.nanos / 1_000_000.0))
                .append('\n');
    }

    private static String lenString(Chain chain) {
        return chain == null ? "null" : String.valueOf(chain.length());
    }

    private static SearchRun bfs(LinksInterface links, String start, String end) {
        long t0 = System.nanoTime();
        if (!isValidInput(links, start, end)) {
            return new SearchRun(null, 0, 0, System.nanoTime() - t0);
        }

        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        int expanded = 0;
        int maxFrontier = 0;

        queue.add(start);
        visited.add(start);
        maxFrontier = 1;

        while (!queue.isEmpty()) {
            String cur = queue.poll();
            expanded++;
            if (cur.equals(end)) {
                return new SearchRun(rebuildChain(parent, end), expanded, maxFrontier, System.nanoTime() - t0);
            }

            Set<String> nexts = links.getCandidates(cur);
            if (nexts == null) {
                continue;
            }

            for (String n : nexts) {
                if (!visited.contains(n)) {
                    visited.add(n);
                    parent.put(n, cur);
                    queue.add(n);
                    if (queue.size() > maxFrontier) {
                        maxFrontier = queue.size();
                    }
                }
            }
        }

        return new SearchRun(null, expanded, maxFrontier, System.nanoTime() - t0);
    }

    private static SearchRun dfs(LinksInterface links, String start, String end) {
        long t0 = System.nanoTime();
        if (!isValidInput(links, start, end)) {
            return new SearchRun(null, 0, 0, System.nanoTime() - t0);
        }

        Deque<String> stack = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        int expanded = 0;
        int maxFrontier = 0;

        stack.push(start);
        visited.add(start);
        maxFrontier = 1;

        while (!stack.isEmpty()) {
            String cur = stack.pop();
            expanded++;
            if (cur.equals(end)) {
                return new SearchRun(rebuildChain(parent, end), expanded, maxFrontier, System.nanoTime() - t0);
            }

            Set<String> nexts = links.getCandidates(cur);
            if (nexts == null) {
                continue;
            }

            List<String> ordered = new ArrayList<>(nexts);
            Collections.sort(ordered, Comparator.reverseOrder());

            for (String n : ordered) {
                if (!visited.contains(n)) {
                    visited.add(n);
                    parent.put(n, cur);
                    stack.push(n);
                    if (stack.size() > maxFrontier) {
                        maxFrontier = stack.size();
                    }
                }
            }
        }

        return new SearchRun(null, expanded, maxFrontier, System.nanoTime() - t0);
    }

    private static SearchRun greedyBestFirst(LinksInterface links, String start, String end) {
        long t0 = System.nanoTime();
        if (!isValidInput(links, start, end)) {
            return new SearchRun(null, 0, 0, System.nanoTime() - t0);
        }

        PriorityQueue<State> pq = new PriorityQueue<>(Comparator
                .comparingInt((State s) -> s.score)
                .thenComparing(s -> s.word));

        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();

        int expanded = 0;
        int maxFrontier = 0;

        pq.add(new State(start, 1, hamming(start, end)));
        visited.add(start);
        maxFrontier = 1;

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            expanded++;
            if (cur.word.equals(end)) {
                return new SearchRun(rebuildChain(parent, end), expanded, maxFrontier, System.nanoTime() - t0);
            }

            Set<String> nexts = links.getCandidates(cur.word);
            if (nexts == null) {
                continue;
            }

            for (String n : nexts) {
                if (!visited.contains(n)) {
                    visited.add(n);
                    parent.put(n, cur.word);
                    pq.add(new State(n, cur.g + 1, hamming(n, end)));
                    if (pq.size() > maxFrontier) {
                        maxFrontier = pq.size();
                    }
                }
            }
        }

        return new SearchRun(null, expanded, maxFrontier, System.nanoTime() - t0);
    }

    private static boolean isValidInput(LinksInterface links, String start, String end) {
        if (start == null || end == null || start.length() != end.length()) {
            return false;
        }
        return links.exists(start) && links.exists(end);
    }

    private static int hamming(String a, String b) {
        int diff = 0;
        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) {
                diff++;
            }
        }
        return diff;
    }

    private static Chain rebuildChain(Map<String, String> parent, String end) {
        List<String> words = new ArrayList<>();
        String cur = end;
        while (cur != null) {
            words.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(words);
        Chain out = new Chain();
        for (String w : words) {
            out = out.addLast(w);
        }
        return out;
    }
}
