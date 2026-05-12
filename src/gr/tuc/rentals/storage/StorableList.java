package gr.tuc.rentals.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class StorableList<T extends Storable> implements Iterable<T> {

    private final List<T> items = new ArrayList<>();

    public void add(T item) {
        items.add(item);
    }

    public boolean remove(T item) {
        return items.remove(item);
    }

    public T findById(String id) {
        for (T item : items) {
            if (item.getId().equals(id)) return item;
        }
        return null;
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    public int size() { return items.size(); }

    public boolean isEmpty() { return items.isEmpty(); }

    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }
}
