package graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Independent SCC implementations for comparison against the project implementation.
 */
public final class SccAlgorithms {

    private SccAlgorithms() {
    }

    public static <T> Set<T> tarjanComponentContaining(Graph<T> graph, T start) {
        requireVertex(graph, start);

        TarjanState<T> st = new TarjanState<>();
        for (T v : graph.keySet()) {
            if (!st.index.containsKey(v)) {
                strongConnect(graph, v, st);
            }
        }

        for (Set<T> comp : st.components) {
            if (comp.contains(start)) {
                return comp;
            }
        }
        return new HashSet<>();
    }

    private static final class TarjanState<T> {
        final Map<T, Integer> index = new HashMap<>();
        final Map<T, Integer> lowlink = new HashMap<>();
        final Deque<T> stack = new ArrayDeque<>();
        final Set<T> onStack = new HashSet<>();
        final List<Set<T>> components = new ArrayList<>();
        int nextIndex = 0;
    }

    private static <T> void strongConnect(Graph<T> graph, T v, TarjanState<T> st) {
        st.index.put(v, st.nextIndex);
        st.lowlink.put(v, st.nextIndex);
        st.nextIndex++;

        st.stack.push(v);
        st.onStack.add(v);

        for (T w : graph.successorSet(v)) {
            if (!st.index.containsKey(w)) {
                strongConnect(graph, w, st);
                st.lowlink.put(v, Math.min(st.lowlink.get(v), st.lowlink.get(w)));
            } else if (st.onStack.contains(w)) {
                st.lowlink.put(v, Math.min(st.lowlink.get(v), st.index.get(w)));
            }
        }

        if (st.lowlink.get(v).equals(st.index.get(v))) {
            Set<T> comp = new HashSet<>();
            T w;
            do {
                w = st.stack.pop();
                st.onStack.remove(w);
                comp.add(w);
            } while (!w.equals(v));
            st.components.add(comp);
        }
    }

    public static <T> Set<T> kosarajuComponentContaining(Graph<T> graph, T start) {
        requireVertex(graph, start);

        Deque<T> finishOrder = new ArrayDeque<>();
        Set<T> visited = new HashSet<>();

        for (T v : graph.keySet()) {
            if (!visited.contains(v)) {
                iterativePostOrder(graph, v, visited, finishOrder);
            }
        }

        Set<T> assigned = new HashSet<>();
        while (!finishOrder.isEmpty()) {
            T seed = finishOrder.pop();
            if (assigned.contains(seed)) {
                continue;
            }

            Set<T> comp = new HashSet<>();
            Deque<T> stack = new ArrayDeque<>();
            stack.push(seed);
            assigned.add(seed);

            while (!stack.isEmpty()) {
                T cur = stack.pop();
                comp.add(cur);
                Iterator<T> predIt = graph.predecessorIterator(cur);
                while (predIt.hasNext()) {
                    T pred = predIt.next();
                    if (!assigned.contains(pred)) {
                        assigned.add(pred);
                        stack.push(pred);
                    }
                }
            }

            if (comp.contains(start)) {
                return comp;
            }
        }

        return new HashSet<>();
    }

    private static <T> void iterativePostOrder(Graph<T> graph, T start, Set<T> visited, Deque<T> outOrder) {
        final class Frame {
            final T v;
            final Iterator<T> it;

            Frame(T v, Iterator<T> it) {
                this.v = v;
                this.it = it;
            }
        }

        Deque<Frame> stack = new ArrayDeque<>();
        visited.add(start);
        stack.push(new Frame(start, graph.successorIterator(start)));

        while (!stack.isEmpty()) {
            Frame top = stack.peek();
            if (top.it.hasNext()) {
                T n = top.it.next();
                if (!visited.contains(n)) {
                    visited.add(n);
                    stack.push(new Frame(n, graph.successorIterator(n)));
                }
            } else {
                stack.pop();
                outOrder.push(top.v);
            }
        }
    }

    private static <T> void requireVertex(Graph<T> graph, T v) {
        if (!graph.hasVertex(v)) {
            throw new NoSuchElementException("Missing vertex: " + v);
        }
    }
}
