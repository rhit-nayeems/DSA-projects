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

public class AdjacencyListGraph<T> extends Graph<T> {
	Map<T, Vertex> keyToVertex;
	private int count;

	private class Vertex {
		T key;
		List<Vertex> successors;
		List<Vertex> predecessors;

		Vertex(T key) {
			this.key = key;
			this.successors = new ArrayList<Vertex>();
			this.predecessors = new ArrayList<Vertex>();
		}
	}

	AdjacencyListGraph(Set<T> keys) {
		this.keyToVertex = new HashMap<T, Vertex>();
		for (T key : keys) {
			Vertex v = new Vertex(key);
			this.keyToVertex.put(key, v);
		}
	}

	@Override
	public int size() {
		// TODO Auto-generated method stub
		return keyToVertex.size();
	}

	@Override
	public int numEdges() {
		// TODO Auto-generated method stub
		return count;
	}

	@Override
	public boolean addEdge(T from, T to) {
		// TODO Auto-generated method stub

		if (this.hasEdge(from, to)) {
			return false;
		}

		Vertex v1 = getVertex(from);
		Vertex v2 = getVertex(to);

		v2.predecessors.add(v1);
		v1.successors.add(v2);

		count++;
		return true;
	}

	@Override
	public boolean hasVertex(T key) {
		// TODO Auto-generated method stub

		return this.keyToVertex.containsKey(key);
	}

	@Override
	public boolean hasEdge(T from, T to) throws NoSuchElementException {
		// TODO Auto-generated method stub

		Vertex v1 = getVertex(from);
		Vertex v2 = getVertex(to);
		return (v1.successors.contains(v2) && v2.predecessors.contains(v1));
	}

	@Override
	public boolean removeEdge(T from, T to) throws NoSuchElementException {
		// TODO Auto-generated method stub

		if (!hasEdge(from, to)) {
			return false;
		}

		Vertex v1 = getVertex(from);
		Vertex v2 = getVertex(to);

		v1.successors.remove(v2);
		v2.predecessors.remove(v1);
		count--;
		return true;
	}

	@Override
	public int outDegree(T key) {
		// TODO Auto-generated method stub

		return getVertex(key).successors.size();
	}

	@Override
	public int inDegree(T key) {
		// TODO Auto-generated method stub
		return getVertex(key).predecessors.size();
	}

	@Override
	public Set<T> keySet() {
		// TODO Auto-generated method stub
		return this.keyToVertex.keySet();
	}

	@Override
	public Set<T> successorSet(T key) {
		// TODO Auto-generated method stub
		Set<T> set = new HashSet<>();

		for (Vertex v : getVertex(key).successors) {
			set.add(v.key);
		}
		return set;
	}

	@Override
	public Set<T> predecessorSet(T key) {
		// TODO Auto-generated method stub

		Set<T> set = new HashSet<>();
		for (Vertex v : getVertex(key).predecessors) {
			set.add(v.key);
		}
		return set;
	}

	private Vertex getVertex(T key) {
		Vertex v = keyToVertex.get(key);
		if (v == null) {
			throw new NoSuchElementException();
		}
		return v;
	}

	@Override
	public Iterator<T> successorIterator(T key) {
		// TODO Auto-generated method stub
		return new SuccessorIterator(getVertex(key).successors);
	}

	@Override
	public Iterator<T> predecessorIterator(T key) {
		// TODO Auto-generated method stub
		return new PredecessorIterator(getVertex(key).predecessors);
	}

	private class SuccessorIterator implements Iterator<T> {

		private final Iterator<Vertex> itr;

		public SuccessorIterator(List<Vertex> s) {
			this.itr = s.iterator();
		}

		@Override
		public boolean hasNext() {
			return itr.hasNext();
		}

		@Override
		public T next() {
			return itr.next().key;
		}
	}

	private class PredecessorIterator implements Iterator<T> {
		private final Iterator<Vertex> itr;

		public PredecessorIterator(List<Vertex> pds) {
			this.itr = pds.iterator();
		}

		@Override
		public boolean hasNext() {
			return itr.hasNext();
		}

		@Override
		public T next() {
			return itr.next().key;
		}
	}

	@Override
	public Set<T> stronglyConnectedComponent(T key) {
		// TODO Auto-generated method stub
		if (!hasVertex(key)) {
			throw new NoSuchElementException();
		}

		Set<T> fw = DFS(key, true);
		Set<T> bw = DFS(key, false);

		fw.retainAll(bw);
		return fw;
	}

	@Override
	public List<T> shortestPath(T startLabel, T endLabel) {
		// TODO Auto-generated method stub
		
		if (!hasVertex(startLabel) || !hasVertex(endLabel)) {
			throw new NoSuchElementException();
		}

		Map<T, T> predecessors = new HashMap<>();
		Queue<T> queue = new ArrayDeque<>();
		Set<T> visited = new HashSet<>();

		queue.add(startLabel);
		visited.add(startLabel);

		while (!queue.isEmpty()) {
			T current = queue.poll();

			if (current.equals(endLabel)) {
				return rebuildPath(predecessors, startLabel, endLabel);
			}

			for (T neighbor : successorSet(current)) {
				if (!visited.contains(neighbor)) {
					visited.add(neighbor);
					predecessors.put(neighbor, current);
					queue.add(neighbor);
				}
			}
		}

		return null;
	}

	public Set<T> DFS(T start, boolean forward) {

		Set<T> visited = new HashSet<>();
		Deque<T> stack = new ArrayDeque<>();
		stack.push(start);

		while (!stack.isEmpty()) {
			T current = stack.pop();

			if (!visited.contains(current)) {
				
				visited.add(current);
				
				List<Vertex> neighbors;
				Vertex v = getVertex(current);

				if (forward) {
					neighbors = v.successors;
				} else {
					neighbors = v.predecessors;
				}

				for (Vertex n : neighbors) {
					stack.push(n.key);
				}
			}
		}

		return visited;
	}

	public List<T> rebuildPath(Map<T, T> predecessors, T start, T end) {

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
