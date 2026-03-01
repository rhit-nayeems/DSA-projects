import java.util.Iterator;
import java.util.LinkedHashSet;

public class Chain implements Iterable<String> {
    private LinkedHashSet<String> set;
    private String str;

    public Chain() {
        this.set = new LinkedHashSet<>();
        this.str = null;
    }

    private Chain(LinkedHashSet<String> set, String newstr) {
        this.set = new LinkedHashSet<>(set);
        this.set.add(newstr);
        this.str = newstr;
    }

    public int length() {
        return this.set.size();
    }

    public boolean contains(String str) {
        return this.set.contains(str);
    }

    public Chain addLast(String str) {
        return new Chain(this.set, str);
    }

    public String getLast() {
        return str;
    }

    @Override
    public Iterator<String> iterator() {
        return set.iterator();
    }

    @Override
    public String toString() {
        return this.set.toString();
    }
}

