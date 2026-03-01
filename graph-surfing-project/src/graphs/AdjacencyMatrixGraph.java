package graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.Set;

public class AdjacencyMatrixGraph<T> extends Graph<T> {
	Map<T, Integer> keyToIndex;
	List<T> indexToKey;
	int[][] matrix;

	AdjacencyMatrixGraph(Set<T> keys) {
		int size = keys.size();
		this.keyToIndex = new HashMap<T, Integer>();
		this.indexToKey = new ArrayList<T>();
		this.matrix = new int[size][size];
		// need to populate keyToIndex and indexToKey with info from keys
		int i = 0;
		for (T key : keys) {
			this.indexToKey.add(key);
			this.keyToIndex.put(key, i);
			i++;
		}
	}

	@Override
	public int size() {
		// TODO Auto-generated method stub
		return this.indexToKey.size();
	}

	@Override
	public int numEdges() {
		// TODO Auto-generated method stub
		int count = 0;
		for (int i = 0; i < this.size(); i++) {
			for (int j = 0; j < this.size(); j++) {
				count += this.matrix[i][j];
			}
		}
		return count;
	}

	@Override
	public boolean addEdge(T from, T to) {
		// TODO Auto-generated method stub
		int i = getIndex(from);
		int j = getIndex(to);

		if (matrix[i][j] == 1) {
			return false;
		}

		matrix[i][j] = 1;
		return true;
	}

	@Override
	public boolean hasVertex(T key) {
		// TODO Auto-generated method stub
		return this.keyToIndex.containsKey(key);
	}

	@Override
	public boolean hasEdge(T from, T to) throws NoSuchElementException {
		// TODO Auto-generated method stub
		return matrix[getIndex(from)][getIndex(to)] == 1;
	}

	@Override
	public boolean removeEdge(T from, T to) throws NoSuchElementException {
		// TODO Auto-generated method stub
		int i = getIndex(from);
		int j = getIndex(to);

		if (matrix[i][j] == 0) {
			return false;
		}

		matrix[i][j] = 0;
		return true;
	}

	@Override
	public int outDegree(T key) {
		// TODO Auto-generated method stub
		int index = getIndex(key);
		int out = 0;
		for (int j = 0; j < matrix.length; j++) {
			if (matrix[index][j] == 1)
				out++;
		}
		return out;
	}

	@Override
	public int inDegree(T key) {
		// TODO Auto-generated method stub
		int index = getIndex(key);
		int in = 0;
		for (int i = 0; i < matrix.length; i++) {
			if (matrix[i][index] == 1)
				in++;
		}
		return in;
	}

	@Override
	public Set<T> keySet() {
		// TODO Auto-generated method stub
		return this.keyToIndex.keySet();
	}

	@Override
	public Set<T> successorSet(T key) {
		// TODO Auto-generated method stub
		Set<T> result = new HashSet<>();
		Iterator<T> itr = successorIterator(key);
		while (itr.hasNext())
			result.add(itr.next());
		return result;
	}

	@Override
	public Set<T> predecessorSet(T key) {
		// TODO Auto-generated method stub
		Set<T> result = new HashSet<>();
		Iterator<T> itr = predecessorIterator(key);
		while (itr.hasNext())
			result.add(itr.next());
		return result;
	}

	private int getIndex(T key) {
		// TODO Auto-generated method stub
		Integer idx = keyToIndex.get(key);
		if (idx == null) {
			throw new NoSuchElementException();
		}
		return idx;
	}

	@Override
	public Iterator<T> successorIterator(T key) {
		// TODO Auto-generated method stub
		return new SuccessorIterator(getIndex(key));
	}

	@Override
	public Iterator<T> predecessorIterator(T key) {
		// TODO Auto-generated method stub
		return new PredecessorIterator(getIndex(key));
	}

	private class SuccessorIterator implements Iterator<T> {

		private final int row;
		private int temp = 0;

		public SuccessorIterator(int row) {
			this.row = row;
		}

		@Override
		public boolean hasNext() {
			while (temp < matrix.length && matrix[row][temp] == 0) {
				temp++;
			}
			return temp < matrix.length;
		}

		@Override
		public T next() {
			if (!hasNext()) {
				throw new NoSuchElementException();
			}
			return indexToKey.get(temp++);
		}
	}

	private class PredecessorIterator implements Iterator<T> {
		private final int column;
		private int temp = 0;

		public PredecessorIterator(int column) {
			this.column = column;
		}

		@Override
		public boolean hasNext() {
			while (temp < matrix.length && matrix[temp][column] == 0) {
				temp++;
			}
			return temp < matrix.length;
		}

		@Override
		public T next() {
			if (!hasNext()) {
				throw new NoSuchElementException();
			}
			return indexToKey.get(temp++);
		}
	}

	@Override
	public Set<T> stronglyConnectedComponent(T key) {
		// TODO Auto-generated method stub
		if (!hasVertex(key)) {
			throw new NoSuchElementException();
		}

		Set<T> bw = DFS(key, false);
		Set<T> fw = DFS(key, true);

		fw.retainAll(bw);
		return fw;
	}

	@Override
	public List<T> shortestPath(T startLabel, T endLabel) {
		// TODO Auto-generated method stub

		if (!hasVertex(startLabel) || !hasVertex(endLabel)) {
			throw new NoSuchElementException();
		}

		Set<T> visited = new HashSet<>();
		Queue<T> queue = new ArrayDeque<>();
		Map<T, T> predecessors = new HashMap<>();

		queue.add(startLabel);
		visited.add(startLabel);

		while (!queue.isEmpty()) {

			T current = queue.poll();
			int temp = keyToIndex.get(current);

			if (current.equals(endLabel)) {
				return rebuildPath(predecessors, startLabel, endLabel);
			}

			for (int i = 0; i < matrix.length; i++) {
				if (matrix[temp][i] == 1) {
					T neighbor = indexToKey.get(i);
					
					if (!visited.contains(neighbor)) {
						
						visited.add(neighbor);
						predecessors.put(neighbor, current);
						queue.add(neighbor);
					}
				}
			}
		}

		return null;
	}

	private Set<T> DFS(T start, boolean forward) {

		Deque<T> stack = new ArrayDeque<>();
		Set<T> visited = new HashSet<>();
		stack.push(start);

		while (!stack.isEmpty()) {
			T current = stack.pop();

			if (!visited.contains(current)) {
				visited.add(current);
				int idx = keyToIndex.get(current);

				for (int i = 0; i < matrix.length; i++) {
					boolean add = false;

					if (forward) {
						if (matrix[idx][i] == 1) {
							add = true;
						}
					} else {
						if (matrix[i][idx] == 1) {
							add = true;
						}
					}

					if (add) {
						T neighbor = indexToKey.get(i);
						stack.push(neighbor);
					}
				}
			}
		}

		return visited;
	}

	private List<T> rebuildPath(Map<T, T> predecessors, T start, T end) {

		LinkedList<T> path = new LinkedList<>();

		for (T t = end; t != null; t = predecessors.get(t)) {
			path.addFirst(t);
		}

		if (!path.isEmpty() && path.getFirst().equals(start)) {
			return path;
		} else {
			return null;
		}
	}

}

