package pl.wypozyczalnia.domena.model;

import pl.wypozyczalnia.domena.wyjatki.NiedozwolonaZmianaStanuException;
import pl.wypozyczalnia.domena.wyjatki.NieprawidloweDaneException;
import pl.wypozyczalnia.domena.wyjatki.NiewystarczajacaKaucjaException;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Korzeń agregatu wypożyczenia. Stan zmienia się wyłącznie przez metody
 * biznesowe, które pilnują reguł - z zewnątrz nie da się ich obejść.
 */
public final class Wypozyczenie extends Encja<WypozyczenieId> {

    public static final int PROCENT_OPLATY_ZA_SPOZNIENIE = 150;

    private final KlientId klientId;
    private final Okres okres;
    private final List<PozycjaWypozyczenia> pozycje;
    private StatusWypozyczenia status;
    private Kwota pobranaKaucja;
    private LocalDate dataZwrotu;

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

    /**
     * Wydaje sprzęt klientowi (reguła R7): tylko z rezerwacji, nie wcześniej
     * niż w pierwszym dniu okresu i po pobraniu pełnej kaucji.
     */
    public void wydaj(Kwota pobranaKaucja, LocalDate dataWydania) {
        wymagajStatusu(StatusWypozyczenia.ZAREZERWOWANE, "wydać sprzęt");
        Objects.requireNonNull(pobranaKaucja, "Pobrana kaucja nie może być pusta");
        if (dataWydania.isBefore(okres.od())) {
            throw new NiedozwolonaZmianaStanuException(
                    "Sprzęt można wydać najwcześniej " + okres.od() + ", a podano " + dataWydania);
        }
        Kwota wymagana = wymaganaKaucja();
        if (wymagana.jestWiekszaNiz(pobranaKaucja)) {
            throw new NiewystarczajacaKaucjaException(
                    "Wymagana kaucja to " + wymagana + ", pobrano " + pobranaKaucja);
        }
        this.pobranaKaucja = pobranaKaucja;
        this.status = StatusWypozyczenia.AKTYWNE;
    }

    /**
     * Przyjmuje zwrot sprzętu (reguła R9): możliwy tylko dla aktywnego wypożyczenia.
     * Zwraca rozliczenie kaucji z uwzględnieniem opłaty za spóźnienie (R8, R10).
     */
    public RozliczenieKaucji zwroc(LocalDate dataZwrotu) {
        wymagajStatusu(StatusWypozyczenia.AKTYWNE, "przyjąć zwrotu");
        Objects.requireNonNull(dataZwrotu, "Data zwrotu nie może być pusta");
        this.dataZwrotu = dataZwrotu;
        this.status = StatusWypozyczenia.ZWROCONE;
        return RozliczenieKaucji.rozlicz(pobranaKaucja, oplataZaSpoznienie(dataZwrotu));
    }

    /**
     * R8: za każdy dzień spóźnienia naliczana jest opłata równa 150% stawki dziennej
     * każdego wypożyczonego egzemplarza.
     */
    public Kwota oplataZaSpoznienie(LocalDate dataZwrotu) {
        int dniOpoznienia = okres.dniOpoznienia(dataZwrotu);
        return pozycje.stream()
                .map(p -> p.stawkaDzienna().procent(PROCENT_OPLATY_ZA_SPOZNIENIE).pomnoz(dniOpoznienia))
                .reduce(Kwota.ZERO, Kwota::dodaj);
    }

    /**
     * Czy to wypożyczenie blokuje dany egzemplarz w podanym okresie.
     * Zakończone wypożyczenia niczego nie blokują.
     */
    public boolean zajmuje(SprzetId sprzetId, Okres innyOkres) {
        return status != StatusWypozyczenia.ZWROCONE
                && okres.nakladaSieNa(innyOkres)
                && pozycje.stream().anyMatch(p -> p.sprzetId().equals(sprzetId));
    }

    private void wymagajStatusu(StatusWypozyczenia wymagany, String operacja) {
        if (status != wymagany) {
            throw new NiedozwolonaZmianaStanuException(
                    "Nie można " + operacja + " - wypożyczenie " + id() + " ma status " + status);
        }
    }

    public Optional<Kwota> pobranaKaucja() {
        return Optional.ofNullable(pobranaKaucja);
    }

    public Optional<LocalDate> dataZwrotu() {
        return Optional.ofNullable(dataZwrotu);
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
