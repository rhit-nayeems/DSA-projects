package editortrees;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Rope-like split/concat stress benchmark built on top of EditTree.
 *
 * Note: this is an additive benchmarking utility intended for portfolio evidence.
 */
public class EditTreeRopeStress {

    public static final class SplitResult {
        public final EditTree left;
        public final EditTree right;

        public SplitResult(EditTree left, EditTree right) {
            this.left = left;
            this.right = right;
        }
    }

    public static SplitResult split(EditTree tree, int index) {
        if (index < 0 || index > tree.size()) {
            throw new IndexOutOfBoundsException("index=" + index + " size=" + tree.size());
        }

        if (tree.size() == 0) {
            return new SplitResult(new EditTree(), new EditTree());
        }

        String left = tree.get(0, index);
        String right = tree.get(index, tree.size() - index);
        return new SplitResult(new EditTree(left), new EditTree(right));
    }

    public static EditTree concat(EditTree left, EditTree right) {
        return new EditTree(left.toString() + right.toString());
    }

    public static void main(String[] args) throws IOException {
        int[] sizes = {1000, 5000, 10000, 20000, 40000};
        int iterations = 400;
        Random random = new Random(2026);

        StringBuilder csv = new StringBuilder();
        csv.append("size,iterations,avg_split_us,avg_concat_us,total_ms\n");

        for (int size : sizes) {
            EditTree tree = new EditTree(randomString(size, random));

            long totalSplitNanos = 0;
            long totalConcatNanos = 0;
            long benchStart = System.nanoTime();

            for (int i = 0; i < iterations; i++) {
                int pos = random.nextInt(tree.size() + 1);

                long splitStart = System.nanoTime();
                SplitResult parts = split(tree, pos);
                totalSplitNanos += System.nanoTime() - splitStart;

                long concatStart = System.nanoTime();
                tree = concat(parts.left, parts.right);
                totalConcatNanos += System.nanoTime() - concatStart;
            }

            long totalNanos = System.nanoTime() - benchStart;

            if (tree.size() != size) {
                throw new IllegalStateException("Tree size changed unexpectedly: expected=" + size + " actual=" + tree.size());
            }

            double avgSplitUs = (totalSplitNanos / (double) iterations) / 1_000.0;
            double avgConcatUs = (totalConcatNanos / (double) iterations) / 1_000.0;
            double totalMs = totalNanos / 1_000_000.0;

            csv.append(size).append(',')
                    .append(iterations).append(',')
                    .append(String.format("%.3f", avgSplitUs)).append(',')
                    .append(String.format("%.3f", avgConcatUs)).append(',')
                    .append(String.format("%.3f", totalMs)).append('\n');

            System.out.printf("size=%d iterations=%d -> avgSplit=%.3fus avgConcat=%.3fus total=%.3fms%n",
                    size,
                    iterations,
                    avgSplitUs,
                    avgConcatUs,
                    totalMs);
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("editortree-rope-stress.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
    }

    private static String randomString(int n, Random random) {
        String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 ";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return sb.toString();
    }
}
