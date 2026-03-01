import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates a CSV comparing unbalanced BST vs AVL height and insertion time.
 */
public class BSTAdvancedComparison {

    public static void main(String[] args) throws IOException {
        int[] sizes = {1000, 5000, 10000, 25000, 50000, 100000};
        int trials = 5;
        Random random = new Random(42);

        StringBuilder csv = new StringBuilder();
        csv.append("size,trial,bst_height,avl_height,bst_insert_ms,avl_insert_ms,bst_size,avl_size\n");

        for (int size : sizes) {
            for (int trial = 1; trial <= trials; trial++) {
                int[] values = uniqueValues(size, random);

                BinarySearchTree<Integer> bst = new BinarySearchTree<>();
                long bstStart = System.nanoTime();
                for (int v : values) {
                    bst.insert(v);
                }
                long bstNanos = System.nanoTime() - bstStart;

                AVLTree<Integer> avl = new AVLTree<>();
                long avlStart = System.nanoTime();
                for (int v : values) {
                    avl.insert(v);
                }
                long avlNanos = System.nanoTime() - avlStart;

                csv.append(size).append(',')
                        .append(trial).append(',')
                        .append(bst.height()).append(',')
                        .append(avl.height()).append(',')
                        .append(String.format("%.3f", bstNanos / 1_000_000.0)).append(',')
                        .append(String.format("%.3f", avlNanos / 1_000_000.0)).append(',')
                        .append(bst.size()).append(',')
                        .append(avl.size()).append('\n');

                System.out.printf(
                        "size=%d trial=%d -> BST(h=%d, %.3fms) AVL(h=%d, %.3fms)%n",
                        size,
                        trial,
                        bst.height(),
                        bstNanos / 1_000_000.0,
                        avl.height(),
                        avlNanos / 1_000_000.0);
            }
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("bst-avl-comparison.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
    }

    private static int[] uniqueValues(int size, Random random) {
        ArrayList<Integer> values = new ArrayList<>(size * 2);
        for (int i = 0; i < size * 2; i++) {
            values.add(i);
        }
        Collections.shuffle(values, random);

        int[] out = new int[size];
        for (int i = 0; i < size; i++) {
            out[i] = values.get(i);
        }
        return out;
    }
}
