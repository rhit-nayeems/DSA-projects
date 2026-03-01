import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
public class SortingJmhBenchmark {

    @Param({"10000", "50000", "100000"})
    public int size;

    @Param({"RANDOM", "UNIQUE_SHUFFLED", "ALMOST_SORTED", "REVERSE_ALMOST_SORTED"})
    public String distribution;

    private int[] baseInts;

    @Setup(Level.Trial)
    public void setup() {
        baseInts = generateDistribution(size, distribution, new Random(12345));
    }

    @Benchmark
    public void arraysSortInt(Blackhole bh) {
        int[] copy = baseInts.clone();
        Arrays.sort(copy);
        bh.consume(copy[0]);
        bh.consume(copy[copy.length - 1]);
    }

    @Benchmark
    public void arraysSortInteger(Blackhole bh) {
        Integer[] copy = toIntegerArray(baseInts);
        Arrays.sort(copy);
        bh.consume(copy[0]);
        bh.consume(copy[copy.length - 1]);
    }

    @Benchmark
    public void customQuickSort(Blackhole bh) {
        int[] copy = baseInts.clone();
        QuickSort.quickSort(copy);
        bh.consume(copy[0]);
        bh.consume(copy[copy.length - 1]);
    }

    @Benchmark
    public void customHeapSort(Blackhole bh) {
        Integer[] copy = toIntegerArray(baseInts);
        BinaryHeap.sort(copy, Integer.class);
        bh.consume(copy[0]);
        bh.consume(copy[copy.length - 1]);
    }

    @Benchmark
    public void treeSort(Blackhole bh) {
        Integer[] copy = toIntegerArray(baseInts);
        SortRunner.bstSort(copy);
        bh.consume(copy[0]);
        bh.consume(copy[copy.length - 1]);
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

        int swaps = Math.max(1, size / 100); // ~1% perturbation
        for (int i = 0; i < swaps; i++) {
            int a = random.nextInt(size);
            int b = random.nextInt(size);
            int tmp = data[a];
            data[a] = data[b];
            data[b] = tmp;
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

    private static Integer[] toIntegerArray(int[] in) {
        Integer[] out = new Integer[in.length];
        for (int i = 0; i < in.length; i++) {
            out[i] = in[i];
        }
        return out;
    }
}
