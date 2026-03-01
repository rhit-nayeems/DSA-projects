$ErrorActionPreference = "Stop"

function Assert-Command {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Name
    )

    if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
        throw "Required command '$Name' was not found in PATH."
    }
}

function Reset-BinDir {
    param(
        [Parameter(Mandatory = $true)]
        [string]$ProjectDir
    )

    $binPath = Join-Path $ProjectDir "bin-advanced"
    if (Test-Path $binPath) {
        Remove-Item -Recurse -Force $binPath
    }
}

function Invoke-External {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Step,
        [Parameter(Mandatory = $true)]
        [string]$WorkingDir,
        [Parameter(Mandatory = $true)]
        [string]$Exe,
        [Parameter(Mandatory = $true)]
        [string[]]$Args
    )

    Write-Host ""
    Write-Host "==> $Step"
    Write-Host "    [$WorkingDir] $Exe $($Args -join ' ')"

    Push-Location $WorkingDir
    try {
        & $Exe @Args
        if ($LASTEXITCODE -ne 0) {
            throw "$Step failed with exit code $LASTEXITCODE."
        }
    }
    finally {
        Pop-Location
    }
}

$repoRoot = $PSScriptRoot
if (-not $repoRoot) {
    $repoRoot = Get-Location
}

Write-Host "Running all portfolio upgrade demos/benchmarks..."
Write-Host "Repo root: $repoRoot"

Assert-Command "javac"
Assert-Command "java"

$pythonCmd = $null
if (Get-Command "python" -ErrorAction SilentlyContinue) {
    $pythonCmd = "python"
}
elseif (Get-Command "py" -ErrorAction SilentlyContinue) {
    $pythonCmd = "py"
}
else {
    throw "Neither 'python' nor 'py' was found in PATH."
}

# 1) BST advanced comparison
$bstDir = Join-Path $repoRoot "binary-search-tree-project"
Reset-BinDir $bstDir
Invoke-External -Step "Compile BST advanced comparison" -WorkingDir $bstDir -Exe "javac" -Args @(
    "-d", "bin-advanced",
    "src/BinarySearchTree.java",
    "src/AVLTree.java",
    "src/BSTAdvancedComparison.java"
)
Invoke-External -Step "Run BST advanced comparison" -WorkingDir $bstDir -Exe "java" -Args @(
    "-cp", "bin-advanced",
    "BSTAdvancedComparison"
)

# 2) Doublets search comparison
$doubletsDir = Join-Path $repoRoot "doublets-project"
Reset-BinDir $doubletsDir
Invoke-External -Step "Compile Doublets comparison" -WorkingDir $doubletsDir -Exe "javac" -Args @(
    "-d", "bin-advanced",
    "src/Chain.java",
    "src/ChainManager.java",
    "src/Doublets.java",
    "src/Links.java",
    "src/LinksInterface.java",
    "src/PriorityQueueChainManager.java",
    "src/QueueChainManager.java",
    "src/StackChainManager.java",
    "src/AStarDoubletsSolver.java",
    "src/DoubletsSearchComparison.java"
)
Invoke-External -Step "Run Doublets comparison" -WorkingDir $doubletsDir -Exe "java" -Args @(
    "-cp", "bin-advanced",
    "DoubletsSearchComparison"
)

# 3) Graph Surfing SCC scaling
$graphDir = Join-Path $repoRoot "graph-surfing-project"
Reset-BinDir $graphDir
Invoke-External -Step "Compile Graph Surfing SCC benchmark" -WorkingDir $graphDir -Exe "javac" -Args @(
    "-d", "bin-advanced",
    "src/graphs/Graph.java",
    "src/graphs/AdjacencyListGraph.java",
    "src/graphs/AdjacencyMatrixGraph.java",
    "src/graphs/WikiSurfing.java",
    "src/graphs/PathsOnDemand.java",
    "src/graphs/SccAlgorithms.java",
    "src/graphs/SccScalingBenchmark.java"
)
Invoke-External -Step "Run Graph Surfing SCC benchmark" -WorkingDir $graphDir -Exe "java" -Args @(
    "-cp", "bin-advanced",
    "graphs.SccScalingBenchmark"
)

# 4) Sorting input distribution analysis
$sortingDir = Join-Path $repoRoot "sorting-races-project"
Reset-BinDir $sortingDir
Invoke-External -Step "Compile Sorting distribution analysis" -WorkingDir $sortingDir -Exe "javac" -Args @(
    "-d", "bin-advanced",
    "src/SortingDistributionAnalyzer.java"
)
Invoke-External -Step "Run Sorting distribution analysis" -WorkingDir $sortingDir -Exe "java" -Args @(
    "-cp", "bin-advanced",
    "SortingDistributionAnalyzer"
)

# 5) Editor Trees rope stress
$editorDir = Join-Path $repoRoot "editor-trees-project"
Reset-BinDir $editorDir
Invoke-External -Step "Compile Editor Trees rope stress" -WorkingDir $editorDir -Exe "javac" -Args @(
    "-d", "bin-advanced",
    "src/editortrees/Node.java",
    "src/editortrees/TreeContainer.java",
    "src/editortrees/DisplayableBinaryTree.java",
    "src/editortrees/DisplayableNodeWrapper.java",
    "src/editortrees/EditTree.java",
    "src/editortrees/EditTreeRopeStress.java"
)
Invoke-External -Step "Run Editor Trees rope stress" -WorkingDir $editorDir -Exe "java" -Args @(
    "-cp", "bin-advanced",
    "editortrees.EditTreeRopeStress"
)

# 6) Regenerate demos and graphs
Invoke-External -Step "Generate demo GIFs and graph images" -WorkingDir $repoRoot -Exe $pythonCmd -Args @(
    "tools/generate_portfolio_assets.py"
)

Write-Host ""
Write-Host "Completed successfully."
Write-Host "Generated outputs:"
Write-Host "  binary-search-tree-project/analysis/bst-avl-comparison.csv"
Write-Host "  doublets-project/analysis/doublets-search-comparison.csv"
Write-Host "  graph-surfing-project/analysis/scc-scaling-results.csv"
Write-Host "  sorting-races-project/analysis/sorting-input-distribution-analysis.csv"
Write-Host "  editor-trees-project/analysis/editortree-rope-stress.csv"
Write-Host "  assets/demos/*.gif"
Write-Host "  assets/graphs/*.png"
