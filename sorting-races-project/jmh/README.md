# Sorting Races JMH Benchmarks

## Purpose
This module benchmarks your project sorting implementations against Java built-ins across multiple input distributions.

## Includes
- `SortingJmhBenchmark`:
  - `Arrays.sort(int[])`
  - `Arrays.sort(Integer[])`
  - `QuickSort.quickSort(int[])`
  - `BinaryHeap.sort(Integer[])`
  - `SortRunner.bstSort(Integer[])`
- `InputDistributionAnalysis`:
  - `unique_ratio`
  - sampled inversion ratio (orderedness proxy)

## Run JMH
From `sorting-races-project/jmh`:

```bash
mvn -q -DskipTests package
java -jar target/sorting-races-jmh-1.0.0.jar
```

Example distribution-focused run:

```bash
java -jar target/sorting-races-jmh-1.0.0.jar SortingJmhBenchmark -p distribution=ALMOST_SORTED -p size=100000
```

## Generate distribution analysis CSV

```bash
mvn -q -DskipTests exec:java -Dexec.mainClass=InputDistributionAnalysis
```
