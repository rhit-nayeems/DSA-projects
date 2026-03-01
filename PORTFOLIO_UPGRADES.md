# Portfolio Upgrades

This repository now includes advanced, additive features across all five algorithm projects.

## 1) Binary Search Tree

### Added
- `binary-search-tree-project/src/AVLTree.java`
- `binary-search-tree-project/src/BSTAdvancedComparison.java`

### Output
- `binary-search-tree-project/analysis/bst-avl-comparison.csv`
- `assets/graphs/bst-avl-height.png`

### Run
```bash
cd binary-search-tree-project
javac -d bin-advanced src/BinarySearchTree.java src/AVLTree.java src/BSTAdvancedComparison.java
java -cp bin-advanced BSTAdvancedComparison
```

## 2) Doublets

### Added
- `doublets-project/src/AStarDoubletsSolver.java` (true A*)
- `doublets-project/src/DoubletsSearchComparison.java`

### Output
- `doublets-project/analysis/doublets-search-comparison.csv`

### Run
```bash
cd doublets-project
javac -d bin-advanced src/Chain.java src/ChainManager.java src/Doublets.java src/Links.java src/LinksInterface.java src/PriorityQueueChainManager.java src/QueueChainManager.java src/StackChainManager.java src/AStarDoubletsSolver.java src/DoubletsSearchComparison.java
java -cp bin-advanced DoubletsSearchComparison
```

## 3) Graph Surfing

### Added
- `graph-surfing-project/src/graphs/SccAlgorithms.java` (Tarjan + Kosaraju)
- `graph-surfing-project/src/graphs/SccScalingBenchmark.java`

### Output
- `graph-surfing-project/analysis/scc-scaling-results.csv`
- `assets/graphs/graph-scc-scaling.png`

### Run
```bash
cd graph-surfing-project
javac -d bin-advanced src/graphs/Graph.java src/graphs/AdjacencyListGraph.java src/graphs/AdjacencyMatrixGraph.java src/graphs/WikiSurfing.java src/graphs/PathsOnDemand.java src/graphs/SccAlgorithms.java src/graphs/SccScalingBenchmark.java
java -cp bin-advanced graphs.SccScalingBenchmark
```

## 4) Sorting Races

### Added
- `sorting-races-project/jmh/` JMH module:
  - `pom.xml`
  - `src/main/java/SortingJmhBenchmark.java`
  - `src/main/java/InputDistributionAnalysis.java`
- `sorting-races-project/src/SortingDistributionAnalyzer.java` (lightweight CSV analysis without JMH)

### Output
- `sorting-races-project/analysis/sorting-input-distribution-analysis.csv`

### Run (lightweight)
```bash
cd sorting-races-project
javac -d bin-advanced src/SortingDistributionAnalyzer.java
java -cp bin-advanced SortingDistributionAnalyzer
```

### Run (JMH)
```bash
cd sorting-races-project/jmh
mvn -q -DskipTests package
java -jar target/sorting-races-jmh-1.0.0.jar
```

## 5) Editor Trees

### Added
- `editor-trees-project/src/editortrees/EditTreeRopeStress.java`

### Output
- `editor-trees-project/analysis/editortree-rope-stress.csv`
- `assets/graphs/editor-rope-stress.png`

### Run
```bash
cd editor-trees-project
javac -d bin-advanced src/editortrees/Node.java src/editortrees/TreeContainer.java src/editortrees/DisplayableBinaryTree.java src/editortrees/DisplayableNodeWrapper.java src/editortrees/EditTree.java src/editortrees/EditTreeRopeStress.java
java -cp bin-advanced editortrees.EditTreeRopeStress
```

## Demo Assets

### Added
- `assets/demos/editor-tree-demo.gif`
- `assets/demos/graph-surfing-demo.gif`

### Regenerate all visuals
```bash
cd algorithms-projects
python tools/generate_portfolio_assets.py
```

## Suggested Resume Bullets

- Built and benchmarked advanced algorithmic variants (AVL, A*, Tarjan/Kosaraju) across five Java projects, with reproducible CSV and visual performance reports.
- Implemented cross-algorithm evaluation pipelines comparing correctness and scaling behavior under multiple input distributions and graph densities.
- Produced portfolio-ready demo media (GIF walkthroughs + benchmark charts) to communicate algorithm behavior and engineering tradeoffs clearly.
