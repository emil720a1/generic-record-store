package storage;

import model.Keyed;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.List;
import java.util.Objects;

public class Storage<T extends Keyed> implements Iterable<T> {
    private final Map<String, T> items = new HashMap<>();

    public boolean add(T item) {
        Objects.requireNonNull(item, "item must not be null");
        String key = Objects.requireNonNull(item.getKey(), "item key must not be null");
        return items.putIfAbsent(key, item) == null;
    }

    public T getByKey(String key) {
        return items.get(key);
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(
                new ArrayList<>(items.values()));
    }

    public List<T> sort(Comparator<T> comparator) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        List<T> sorted = new ArrayList<>(items.values());
        sorted.sort(comparator);
        return Collections.unmodifiableList(sorted);
    }

    @Override
    public Iterator<T> iterator() {
        return getAll().iterator();
    }
}
