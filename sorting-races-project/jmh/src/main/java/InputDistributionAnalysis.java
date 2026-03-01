import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Generates a simple CSV describing key properties of each benchmark input distribution.
 */
public class InputDistributionAnalysis {

    public static void main(String[] args) throws IOException {
        int[] sizes = {10000, 50000, 100000};
        String[] dists = {"RANDOM", "UNIQUE_SHUFFLED", "ALMOST_SORTED", "REVERSE_ALMOST_SORTED"};

        StringBuilder csv = new StringBuilder();
        csv.append("distribution,size,unique_ratio,sampled_inversion_ratio\n");

        for (int size : sizes) {
            for (String dist : dists) {
                int[] data = SortingJmhBenchmark.generateDistribution(size, dist, new Random(777));
                double uniqueRatio = uniqueRatio(data);
                double sampledInversionRatio = sampledInversionRatio(data, 20000, new Random(7777));

                csv.append(dist).append(',')
                        .append(size).append(',')
                        .append(String.format("%.5f", uniqueRatio)).append(',')
                        .append(String.format("%.5f", sampledInversionRatio)).append('\n');

                System.out.printf("dist=%s size=%d uniqueRatio=%.5f sampledInvRatio=%.5f%n",
                        dist,
                        size,
                        uniqueRatio,
                        sampledInversionRatio);
            }
        }

        Path outDir = Paths.get("analysis");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("sorting-input-distribution-analysis.csv");
        Files.writeString(outFile, csv.toString(), StandardCharsets.UTF_8);
        System.out.println("Wrote " + outFile.toAbsolutePath());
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
