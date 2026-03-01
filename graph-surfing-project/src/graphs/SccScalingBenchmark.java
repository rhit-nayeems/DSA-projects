package graphs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Generates scaling data comparing SCC implementations.
 */
public class SccScalingBenchmark {

    public static void main(String[] args) throws IOException {
        int[] sizes = {250, 500, 1000, 2000, 4000};
        int[] edgeFactors = {2, 4};
        int trials = 3;
        Random random = new Random(314159);

        StringBuilder csv = new StringBuilder();
        csv.append("size,edge_factor,trial,start,baseline_ms,tarjan_ms,kosaraju_ms,component_size\n");

        for (int size : sizes) {
            for (int edgeFactor : edgeFactors) {
                for (int trial = 1; trial <= trials; trial++) {
                    AdjacencyListGraph<Integer> graph = randomGraph(size, edgeFactor, random);
                    int start = random.nextInt(size);

                    long t0 = System.nanoTime();
                    Set<Integer> baseline = graph.stronglyConnectedComponent(start);
                    long baselineNanos = System.nanoTime() - t0;

                    long t1 = System.nanoTime();
                    Set<Integer> tarjan = SccAlgorithms.tarjanComponentContaining(graph, start);
                    long tarjanNanos = System.nanoTime() - t1;

                    long t2 = System.nanoTime();
                    Set<Integer> kosaraju = SccAlgorithms.kosarajuComponentContaining(graph, start);
                    long kosarajuNanos = System.nanoTime() - t2;

                    if (!baseline.equals(tarjan) || !baseline.equals(kosaraju)) {
                        throw new IllegalStateException("SCC mismatch for size=" + size + ", start=" + start);
                    }

                    csv.append(size).append(',')
                            .append(edgeFactor).append(',')
                            .append(trial).append(',')
                            .append(start).append(',')
                            .append(String.format("%.3f", baselineNanos / 1_000_000.0)).append(',')
                            .append(String.format("%.3f", tarjanNanos / 1_000_000.0)).append(',')
                            .append(String.format("%.3f", kosarajuNanos / 1_000_000.0)).append(',')
                            .append(baseline.size()).append('\n');

                    System.out.printf(
                            "n=%d edgeFactor=%d trial=%d start=%d -> baseline %.3fms, tarjan %.3fms, kosaraju %.3fms%n",
                            size,
                            edgeFactor,
                            trial,
                            start,
                            baselineNanos / 1_000_000.0,
                            tarjanNanos / 1_000_000.0,
                            kosarajuNanos / 1_000_000.0);
                }
            }
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("scc-scaling-results.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
    }

    private static AdjacencyListGraph<Integer> randomGraph(int n, int edgeFactor, Random random) {
        Set<Integer> keys = new HashSet<>();
        for (int i = 0; i < n; i++) {
            keys.add(i);
        }

        AdjacencyListGraph<Integer> graph = new AdjacencyListGraph<>(keys);
        int targetEdges = n * edgeFactor;
        int added = 0;
        while (added < targetEdges) {
            int from = random.nextInt(n);
            int to = random.nextInt(n);
            if (graph.addEdge(from, to)) {
                added++;
            }
        }

        return graph;
    }
}
