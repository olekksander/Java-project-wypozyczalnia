package pl.wypozyczalnia.domena.model;

import java.util.Objects;

/**
 * Obiekt domenowy posiadający tożsamość. Dwie encje są równe wtedy
 * i tylko wtedy, gdy mają ten sam identyfikator - niezależnie od pozostałych pól.
 *
 * @param <ID> typ identyfikatora encji
 */
public abstract class Encja<ID> {

    private final ID id;

    protected Encja(ID id) {
        this.id = Objects.requireNonNull(id, "Identyfikator encji nie może być pusty");
    }

    public ID id() {
        return id;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id.equals(((Encja<?>) o).id);
    }

    @Override
    public final int hashCode() {
        return id.hashCode();
    }
}
