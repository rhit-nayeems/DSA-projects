# Project Status

Last updated: 2026-04-03

## 1. Repository Overview

This repository is a portfolio bundle of five Java algorithm and data structure projects, plus a small amount of supporting automation for benchmarking and visualization.

It is not a single deployable application. Instead, it is a collection of self-contained academic-style implementations that were later extended with additive portfolio work:

- stronger algorithm variants
- benchmark harnesses
- CSV analysis outputs
- PNG and GIF artifacts for presentation

At the root level, the repository currently contains:

- `binary-search-tree-project/`
- `doublets-project/`
- `DoubletsData/`
- `editor-trees-project/`
- `graph-surfing-project/`
- `GraphSurfingData/`
- `sorting-races-project/`
- `tools/`
- `assets/`
- `run-all.ps1`
- `PORTFOLIO_UPGRADES.md`

## 2. Executive Status Summary

Overall status: functionally complete as a portfolio repository, with clear evidence of working implementations, additive benchmarking, and generated artifacts.

Current state by category:

- Core project implementations: present
- Portfolio extensions: present
- Analysis CSV outputs: present for all five projects
- Visual assets: present for three graph-based summaries and two demo GIFs
- Root-level orchestration: present via PowerShell
- Unified build/test system: absent
- Documentation quality: mixed
- Production hardening: absent

High-level assessment:

- The repository succeeds as a portfolio artifact for discussing algorithms, data structures, tradeoffs, and benchmarking methodology.
- The repository is not organized as a production software system with a shared build, CI, dependency management, or deployment model.
- Several projects contain strong interview discussion points, but also some limitations that should be described honestly if asked.

## 3. Repo-Level Workflow

### 3.1 Root Orchestration

The main root script is `run-all.ps1`.

Its job is to:

1. verify required commands exist
2. remove and recreate each subproject's `bin-advanced` directory
3. compile the selected advanced Java classes for each project
4. execute the benchmark or demo generator for each project
5. run the Python asset generation script

This script is a portfolio workflow, not a general build system. It does not compile every Java source file in the repository. It targets only the advanced comparison and analysis entry points.

### 3.2 Asset Generation

The file `tools/generate_portfolio_assets.py` is the shared visualization script.

Its responsibilities are:

- generate an editor-tree demo GIF
- generate a graph-surfing demo GIF
- read selected analysis CSV files
- produce line charts for selected benchmark outputs

Generated asset targets:

- `assets/demos/editor-tree-demo.gif`
- `assets/demos/graph-surfing-demo.gif`
- `assets/graphs/bst-avl-height.png`
- `assets/graphs/graph-scc-scaling.png`
- `assets/graphs/editor-rope-stress.png`

### 3.3 Tooling Requirements

Current tooling assumptions across the repo:

- Java compiler and runtime: `javac`, `java`
- Python: `python` or `py`
- Python libraries: `Pillow`, `matplotlib`
- Maven: required only for the JMH module under `sorting-races-project/jmh`

There is no root `pom.xml`, Gradle build, or CI workflow in the repository root.

## 4. Repository Inventory and Status

| Path | Purpose | Language / Tooling | Current Status |
|---|---|---|---|
| `binary-search-tree-project/` | BST implementation plus AVL comparison | Java | Implemented and benchmarked |
| `doublets-project/` | Word ladder search project | Java | Implemented and benchmarked |
| `DoubletsData/` | Dictionary files for Doublets | Text data | Present |
| `editor-trees-project/` | Balanced rank tree for text editing | Java | Implemented and benchmarked |
| `graph-surfing-project/` | Directed graph implementations and graph analysis | Java | Implemented and benchmarked |
| `GraphSurfingData/` | Wikipedia graph input data | Text data | Present |
| `sorting-races-project/` | Sorting implementations and benchmark harnesses | Java, Maven (JMH) | Implemented and benchmarked |
| `tools/` | Shared portfolio visualization script | Python | Present |
| `assets/` | Generated demos and graphs | Binary assets | Present |

## 5. Detailed Project Status

## 5.1 Binary Search Tree Project

### Purpose

Implements a generic binary search tree and extends it with an AVL comparison for benchmarking balanced versus unbalanced tree behavior.

### Core Implementation

Primary source files:

- `binary-search-tree-project/src/BinarySearchTree.java`
- `binary-search-tree-project/src/BSTTesting.java`
- `binary-search-tree-project/src/BSTManualTesting.java`
- `binary-search-tree-project/src/BSTConcurrencyTesting.java`

Core characteristics:

- generic BST implementation using `T extends Comparable<T>`
- sentinel `NULL_NODE` pattern instead of raw `null` children
- recursive insert, remove, contains, size, and height
- in-order and pre-order traversal support
- iterator implementations with concurrent modification checks

### Portfolio Additions

Added files:

- `binary-search-tree-project/src/AVLTree.java`
- `binary-search-tree-project/src/BSTAdvancedComparison.java`

Added capabilities:

- standalone AVL tree insertion and balancing
- comparison harness measuring tree height and insertion time
- CSV export for repeatable analysis

### Current Outputs

Generated analysis file:

- `binary-search-tree-project/analysis/bst-avl-comparison.csv`

Generated visual:

- `assets/graphs/bst-avl-height.png`

### Current Status

Status: strong and interview-ready

What is clearly working:

- baseline BST implementation
- additive AVL implementation
- benchmark flow producing measurable output
- graph generation from benchmark data

Strengths:

- easy to explain from first principles
- clean story around balanced versus unbalanced trees
- direct measurement of height and insertion timing

Known limitations:

- the advanced comparison focuses on insertion and height only
- removal is implemented in the base BST but is not part of the AVL comparison
- not structured as a reusable library module

Recommended interview framing:

- emphasize why tree height matters
- explain AVL rotations at a high level
- describe the benchmark as “same shuffled inputs, compare resulting height and insertion cost”

## 5.2 Doublets Project

### Purpose

Implements a word ladder solver where each step changes one character and every intermediate word must exist in the dictionary.

### Core Implementation

Primary source files:

- `doublets-project/src/Doublets.java`
- `doublets-project/src/Links.java`
- `doublets-project/src/Chain.java`
- `doublets-project/src/ChainManager.java`
- `doublets-project/src/QueueChainManager.java`
- `doublets-project/src/StackChainManager.java`
- `doublets-project/src/PriorityQueueChainManager.java`

Core characteristics:

- dictionary-backed graph search over words
- precomputed one-letter neighbors for every word
- immutable-style chain extension using `Chain.addLast(...)`
- swappable frontier strategy via `ChainManager`
- BFS-like queue manager and DFS-like stack manager

### Portfolio Additions

Added files:

- `doublets-project/src/AStarDoubletsSolver.java`
- `doublets-project/src/DoubletsSearchComparison.java`

Added capabilities:

- true A* search
- cross-algorithm comparison of BFS, DFS, greedy best-first, and A*
- CSV export of path length, nodes expanded, frontier size, and elapsed time

### Data Inputs

Data directory:

- `DoubletsData/`

Available files:

- `english.cleaned.all.10.txt`
- `english.cleaned.all.20.txt`
- `english.cleaned.all.35.txt`
- `tiny.dictionary.txt`

Current benchmark dictionary:

- `english.cleaned.all.35.txt`
- entry count: 38 lines

This means the present benchmark dataset is very small and highly curated.

### Current Outputs

Generated analysis file:

- `doublets-project/analysis/doublets-search-comparison.csv`

### Current Status

Status: functionally complete, but dataset scale is limited

What is clearly working:

- dictionary parsing
- neighbor generation
- chain-based search
- comparative benchmark harness

Strengths:

- good example for search strategy tradeoffs
- easy to explain BFS versus DFS versus A*
- clean heuristic story using Hamming distance

Known limitations:

- the user-facing CLI only exposes stack and queue search, not the A* path
- the priority queue manager in the original app is commented out
- the current dataset is too small for a compelling large-scale benchmark claim

Recommended interview framing:

- present this as a search-strategy comparison exercise
- be honest that the current checked-in dictionary is toy-sized
- emphasize the algorithmic difference, not raw benchmark scale

## 5.3 Graph Surfing Project

### Purpose

Implements graph data structures and algorithms over a directed Wikipedia “living people” graph, including shortest path and strongly connected component queries.

### Core Implementation

Primary source files:

- `graph-surfing-project/src/graphs/Graph.java`
- `graph-surfing-project/src/graphs/AdjacencyListGraph.java`
- `graph-surfing-project/src/graphs/AdjacencyMatrixGraph.java`
- `graph-surfing-project/src/graphs/WikiSurfing.java`
- `graph-surfing-project/src/graphs/PathsOnDemand.java`

Core characteristics:

- abstract `Graph<T>` API
- two concrete representations: adjacency list and adjacency matrix
- BFS shortest path
- SCC computation in the original graph classes via forward reachability intersect backward reachability
- loader for external Wikipedia graph files

### Portfolio Additions

Added files:

- `graph-surfing-project/src/graphs/SccAlgorithms.java`
- `graph-surfing-project/src/graphs/SccScalingBenchmark.java`

Added capabilities:

- Tarjan SCC implementation
- Kosaraju SCC implementation
- synthetic graph generation for scaling comparisons
- output verification ensuring all SCC implementations match

### Data Inputs

Data directory:

- `GraphSurfingData/`

Available files:

- `wiki-livingpeople-names.txt`
- `wiki-livingpeople-links.txt`

Observed dataset size:

- names file line count: 329,976
- links file line count: 329,967

This is the largest real dataset in the repository.

### Current Outputs

Generated analysis file:

- `graph-surfing-project/analysis/scc-scaling-results.csv`

Generated visual:

- `assets/graphs/graph-scc-scaling.png`

Generated visual demo:

- `assets/demos/graph-surfing-demo.gif`

### Current Status

Status: one of the strongest technical modules in the repo

What is clearly working:

- graph abstraction and two storage models
- shortest path computation
- original SCC computation
- independent Tarjan and Kosaraju implementations
- benchmark verification against the baseline SCC result

Strengths:

- clear representation tradeoff discussion
- algorithmic depth beyond basic CRUD
- meaningful use of both real and synthetic graph data

Known limitations:

- the SCC benchmark uses synthetic random graphs, not the full Wikipedia dataset
- the baseline SCC implementation is correct for “component containing a given node” but is not a classic Tarjan/Kosaraju full decomposition
- there is no shared benchmarking framework with the other Java subprojects

Recommended interview framing:

- emphasize the graph representation tradeoffs
- explain BFS shortest path in an unweighted directed graph
- explain why Tarjan and Kosaraju are more canonical SCC algorithms than forward/backward DFS intersection

## 5.4 Sorting Races Project

### Purpose

Compares built-in Java sorting with custom implementations under multiple input distributions.

### Core Implementation

Primary source files:

- `sorting-races-project/src/SortRunner.java`
- `sorting-races-project/src/QuickSort.java`
- `sorting-races-project/src/BinaryHeap.java`
- `sorting-races-project/src/AllBinaryHeapTest.java`

Core characteristics:

- benchmark harness for multiple sorting algorithms
- tests multiple distributions:
  - random
  - unique shuffled
  - almost sorted
  - reverse almost sorted
- compares:
  - `Arrays.sort(int[])`
  - `Arrays.sort(Integer[])`
  - TreeMap-based BST sort
  - custom quicksort
  - heap sort built on a custom binary heap

### Portfolio Additions

Added files:

- `sorting-races-project/src/SortingDistributionAnalyzer.java`
- `sorting-races-project/jmh/pom.xml`
- `sorting-races-project/jmh/src/main/java/SortingJmhBenchmark.java`
- `sorting-races-project/jmh/src/main/java/InputDistributionAnalysis.java`
- `sorting-races-project/jmh/README.md`

Added capabilities:

- simple CSV analysis of input distributions
- JMH benchmark harness for cleaner microbenchmarking
- distribution property analysis using unique ratio and sampled inversion ratio

### Current Outputs

Generated analysis file:

- `sorting-races-project/analysis/sorting-input-distribution-analysis.csv`

### Current Status

Status: functionally complete, benchmarking story is good, but implementation polish is mixed

What is clearly working:

- multiple sorting strategies
- multiple distribution generators
- CSV-based distribution analysis
- JMH module for more rigorous timing

Strengths:

- good interview topic for benchmarking pitfalls
- clear demonstration that input shape changes algorithm performance
- combines algorithm implementation with measurement discipline

Known limitations:

- the root `run-all.ps1` uses the lightweight analyzer, not the JMH benchmark
- the custom quicksort intends to use median-of-three logic, but its pivot handling is not fully aligned with the partition implementation
- benchmark reporting is spread between ad hoc timing and JMH timing rather than standardized in one path

Recommended interview framing:

- present this as an experiment in algorithm sensitivity to input distribution
- mention that JMH was added to make performance measurement less noisy and more defensible
- acknowledge that custom quicksort would be one of the first places to revisit if converting this into polished benchmark code

## 5.5 Editor Trees Project

### Purpose

Implements a balanced rank tree intended as a foundation for text editor operations.

### Core Implementation

Primary source files:

- `editor-trees-project/src/editortrees/EditTree.java`
- `editor-trees-project/src/editortrees/Node.java`
- `editor-trees-project/src/editortrees/TreeContainer.java`
- display/test support files under `editor-trees-project/src/editortrees/`

Core characteristics:

- each node stores a single character
- `rank` stores the size of the left subtree
- balance codes track AVL-like subtree tilt
- supports:
  - insert at end
  - insert at position
  - delete at position
  - get character by position
  - get substring by position and length
- tracks rotation count for balancing analysis

This project is conceptually the most sequence-editing-oriented module in the repo.

### Portfolio Additions

Added file:

- `editor-trees-project/src/editortrees/EditTreeRopeStress.java`

Added capabilities:

- benchmark framing around rope-like split and concat operations
- random-string stress benchmark across multiple sizes
- CSV export of split and concat timings

### Current Outputs

Generated analysis file:

- `editor-trees-project/analysis/editortree-rope-stress.csv`

Generated visual:

- `assets/graphs/editor-rope-stress.png`

Generated visual demo:

- `assets/demos/editor-tree-demo.gif`

### Current Status

Status: conceptually strong, but the rope benchmark is only approximate

What is clearly working:

- balanced rank-tree editing operations
- rotation-aware updates
- substring retrieval
- benchmark output generation

Strengths:

- excellent interview topic for indexed sequence editing
- good opportunity to explain why arrays are poor for repeated middle insertions
- strong data-structure discussion value

Known limitations:

- the “rope stress” split and concat are implemented by converting portions of the tree to strings and rebuilding trees from those strings
- because of that, the benchmark does not reflect a true native rope split/join implementation
- performance claims should therefore be described carefully

Recommended interview framing:

- describe the core structure as a balanced rank tree for editor operations
- describe the portfolio addition as a rope-like stress experiment, not a full rope implementation
- be honest that a production-quality rope would implement tree-native split and join rather than string reconstruction

## 6. Generated Artifacts Present in the Repository

### Analysis CSV Files

Present:

- `binary-search-tree-project/analysis/bst-avl-comparison.csv`
- `doublets-project/analysis/doublets-search-comparison.csv`
- `graph-surfing-project/analysis/scc-scaling-results.csv`
- `sorting-races-project/analysis/sorting-input-distribution-analysis.csv`
- `editor-trees-project/analysis/editortree-rope-stress.csv`

### Graph Assets

Present:

- `assets/graphs/bst-avl-height.png`
- `assets/graphs/graph-scc-scaling.png`
- `assets/graphs/editor-rope-stress.png`

### Demo GIF Assets

Present:

- `assets/demos/editor-tree-demo.gif`
- `assets/demos/graph-surfing-demo.gif`

## 7. Documentation Status

Current documentation quality is inconsistent.

Observed state:

- root-level `PORTFOLIO_UPGRADES.md` explains the additive portfolio work
- per-project `README.md` files are minimal placeholders
- there is no root architecture document other than this file

Documentation assessment:

- portfolio intent: documented
- project-level technical explanation: under-documented
- setup instructions: partial
- benchmark methodology explanation: partial

## 8. Build, Test, and Verification Status

### Build Status

Likely buildable with the stated toolchain because:

- root orchestration script exists
- advanced output directories and CSVs are already present
- JMH module has a valid `pom.xml`

### Test Status

Test classes are present in several subprojects, but there is no unified root-level test runner or recent verification record in the repository root.

Examples:

- BST test classes exist
- Doublets test classes exist
- Graph Surfing milestone tests exist
- Binary heap tests exist
- Editor tree milestone tests exist

### Verification Status for This Documentation Pass

This status file is based on:

- source inspection
- repository structure inspection
- presence of generated analysis files
- presence of generated asset files

This status file is not based on:

- a fresh full benchmark run
- a fresh full test run
- a clean-room rebuild of every project module

## 9. Key Strengths of the Repository

- Strong breadth across trees, graphs, search, sorting, and editor-oriented sequence structures
- Clear additive portfolio strategy rather than replacing baseline coursework implementations
- Reproducible analysis outputs written to CSV
- Visual assets suitable for demos or resume/portfolio discussion
- Several high-quality interview talking points about complexity, correctness, and benchmark methodology

## 10. Main Technical Limitations

- No unified build or dependency management across the repository
- Minimal per-project documentation
- Benchmark methodology differs between projects
- Some “advanced” claims are stronger than the checked-in implementation fully justifies
- Several modules remain assignment-structured rather than product-structured

Most important project-specific limitations:

- Doublets dataset is very small
- Sorting quicksort implementation deserves cleanup
- Editor-tree rope benchmark is not a tree-native rope implementation
- Graph SCC benchmark uses synthetic graphs rather than the full Wikipedia graph

## 11. Recommended Next Steps

If the goal is to improve this as a portfolio repository:

1. Expand each project README with problem statement, algorithm choices, complexity notes, and run instructions.
2. Add a root README that explains the five-project structure and points to benchmark outputs.
3. Standardize benchmarking conventions across projects.
4. Replace the editor-tree string-based split/join benchmark with true tree-native split/join.
5. Fix or simplify the custom quicksort pivot logic.
6. Expose A* in the Doublets interactive CLI or provide a dedicated advanced CLI entry point.
7. Add a lightweight root verification script for tests and builds.

If the goal is to use this in interviews:

1. Lead with the BST, graph, and editor-tree projects.
2. Use Doublets to discuss search strategies, not system scale.
3. Use Sorting Races to discuss benchmarking discipline and input sensitivity.
4. Be explicit about what was coursework baseline versus what you added for the portfolio.

## 12. Interview-Ready Positioning

The strongest accurate summary is:

“This repository collects five Java algorithm projects that I extended with more advanced algorithm variants, benchmark harnesses, and presentation assets. The core value is that I can explain the implementation tradeoffs, compare baseline and improved approaches, and show reproducible outputs rather than just source code.”

That statement is defensible from the current contents of the repository.

## 13. Final Status Judgment

Final judgment: complete and useful as an algorithms portfolio repository, but not yet polished as a production-grade engineering project.

What it is ready for now:

- interview discussion
- resume support
- algorithm walkthroughs
- design tradeoff conversations
- demonstration of benchmarking awareness

What it is not yet ready for:

- production deployment
- shared team development without additional tooling
- rigorous published benchmark claims without further cleanup and reruns
