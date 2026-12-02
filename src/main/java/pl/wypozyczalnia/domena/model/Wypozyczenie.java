package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Korzeń agregatu wypożyczenia. Stan zmienia się wyłącznie przez metody
 * biznesowe, które pilnują reguł - z zewnątrz nie da się ich obejść.
 */
public final class Wypozyczenie extends Encja<WypozyczenieId> {

    private final KlientId klientId;
    private final Okres okres;
    private final List<PozycjaWypozyczenia> pozycje;
    private StatusWypozyczenia status;

    private Wypozyczenie(WypozyczenieId id, KlientId klientId, Okres okres, List<PozycjaWypozyczenia> pozycje) {
        super(id);
        this.klientId = Objects.requireNonNull(klientId, "Wypożyczenie musi mieć klienta");
        this.okres = Objects.requireNonNull(okres, "Wypożyczenie musi mieć okres");
        this.pozycje = List.copyOf(pozycje);
        this.status = StatusWypozyczenia.ZAREZERWOWANE;
    }

    /**
     * Tworzy nową rezerwację. Musi obejmować co najmniej jeden egzemplarz,
     * a ten sam egzemplarz nie może wystąpić dwa razy.
     */
    public static Wypozyczenie zarezerwuj(WypozyczenieId id, KlientId klientId, Okres okres,
                                          List<PozycjaWypozyczenia> pozycje) {
        Objects.requireNonNull(pozycje, "Lista pozycji nie może być pusta");
        if (pozycje.isEmpty()) {
            throw new NieprawidloweDaneException("Rezerwacja musi obejmować co najmniej jeden egzemplarz sprzętu");
        }
        Set<SprzetId> unikalne = new HashSet<>();
        for (PozycjaWypozyczenia pozycja : pozycje) {
            if (!unikalne.add(pozycja.sprzetId())) {
                throw new NieprawidloweDaneException("Sprzęt " + pozycja.sprzetId() + " występuje w rezerwacji wielokrotnie");
            }
        }
        return new Wypozyczenie(id, klientId, okres, pozycje);
    }

    public KlientId klientId() {
        return klientId;
    }

    public Okres okres() {
        return okres;
    }

    public List<PozycjaWypozyczenia> pozycje() {
        return pozycje;
    }

    public StatusWypozyczenia status() {
        return status;
    }

    public Kwota wymaganaKaucja() {
        return pozycje.stream()
                .map(PozycjaWypozyczenia::kaucja)
                .reduce(Kwota.ZERO, Kwota::dodaj);
    }
}
