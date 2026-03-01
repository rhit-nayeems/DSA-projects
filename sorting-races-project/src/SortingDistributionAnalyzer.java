import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Generates input-distribution statistics used by the JMH benchmark setup.
 */
public class SortingDistributionAnalyzer {

    public static void main(String[] args) throws IOException {
        int[] sizes = {10000, 50000, 100000};
        String[] distributions = {"RANDOM", "UNIQUE_SHUFFLED", "ALMOST_SORTED", "REVERSE_ALMOST_SORTED"};

        StringBuilder csv = new StringBuilder();
        csv.append("distribution,size,unique_ratio,sampled_inversion_ratio\n");

        for (int size : sizes) {
            for (String dist : distributions) {
                int[] data = generateDistribution(size, dist, new Random(777));
                double uniqueRatio = uniqueRatio(data);
                double inversionRatio = sampledInversionRatio(data, 20000, new Random(7777));

                csv.append(dist).append(',')
                        .append(size).append(',')
                        .append(String.format("%.5f", uniqueRatio)).append(',')
                        .append(String.format("%.5f", inversionRatio)).append('\n');

                System.out.printf("dist=%s size=%d uniqueRatio=%.5f sampledInversionRatio=%.5f%n",
                        dist,
                        size,
                        uniqueRatio,
                        inversionRatio);
            }
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("sorting-input-distribution-analysis.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
    }

    static int[] generateDistribution(int size, String distribution, Random random) {
        int[] data = new int[size];

        if ("RANDOM".equals(distribution)) {
            for (int i = 0; i < size; i++) {
                data[i] = random.nextInt(Integer.MAX_VALUE);
            }
            return data;
        }

        if ("UNIQUE_SHUFFLED".equals(distribution)) {
            Integer[] temp = new Integer[size];
            for (int i = 0; i < size; i++) {
                temp[i] = i;
            }
            Collections.shuffle(Arrays.asList(temp), random);
            for (int i = 0; i < size; i++) {
                data[i] = temp[i];
            }
            return data;
        }

        for (int i = 0; i < size; i++) {
            data[i] = i;
        }

        int swaps = Math.max(1, size / 100);
        for (int i = 0; i < swaps; i++) {
            int a = random.nextInt(size);
            int b = random.nextInt(size);
            int t = data[a];
            data[a] = data[b];
            data[b] = t;
        }

        if ("REVERSE_ALMOST_SORTED".equals(distribution)) {
            reverse(data);
        }

        return data;
    }

    private static void reverse(int[] data) {
        int i = 0;
        int j = data.length - 1;
        while (i < j) {
            int t = data[i];
            data[i] = data[j];
            data[j] = t;
            i++;
            j--;
        }
    }

    private static double uniqueRatio(int[] data) {
        Set<Integer> seen = new HashSet<>();
        for (int value : data) {
            seen.add(value);
        }
        return ((double) seen.size()) / data.length;
    }

    private static double sampledInversionRatio(int[] data, int samples, Random random) {
        int inversions = 0;
        for (int i = 0; i < samples; i++) {
            int a = random.nextInt(data.length);
            int b = random.nextInt(data.length);
            if (a == b) {
                continue;
            }
            int lo = Math.min(a, b);
            int hi = Math.max(a, b);
            if (data[lo] > data[hi]) {
                inversions++;
            }
        }
        return ((double) inversions) / samples;
    }
}
