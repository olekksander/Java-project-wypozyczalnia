package pl.wypozyczalnia.infrastruktura;

import pl.wypozyczalnia.domena.model.Encja;
import pl.wypozyczalnia.domena.repozytorium.Repozytorium;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Repozytorium przechowujące encje w pamięci. Mapa po identyfikatorze daje
 * wyszukiwanie w czasie stałym, a LinkedHashMap zachowuje kolejność dodawania.
 */
public class RepozytoriumWPamieci<T extends Encja<ID>, ID> implements Repozytorium<T, ID> {

    private final Map<ID, T> encje = new LinkedHashMap<>();

    @Override
    public void zapisz(T encja) {
        Objects.requireNonNull(encja, "Nie można zapisać pustej encji");
        encje.put(encja.id(), encja);
    }

    @Override
    public Optional<T> znajdz(ID id) {
        return Optional.ofNullable(encje.get(id));
    }

    @Override
    public List<T> wszystkie() {
        return List.copyOf(encje.values());
    }
}
