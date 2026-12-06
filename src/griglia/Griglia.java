// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
// Consegna 6: la Griglia<T>. Scadenza: domenica 29 novembre 2026. Il pezzo mancante: i campi e i corpi dei metodi.
package griglia;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;


/**
 * Una griglia di righe × colonne caselle, per qualunque tipo di valore T. Ogni casella è vuota o
 * contiene un valore (mai null). Le righe e le colonne si contano da 0, dall'alto e da sinistra.
 *
 * IL PEZZO MANCANTE: i campi e i corpi dei metodi segnati «scrivete qui». I contratti sono nei commenti.
 * Non cambiate le intestazioni dei metodi (nome, parametri, tipo restituito) né quella della classe.
 */
public class Griglia<T> implements Iterable<T>{
    // scrivete qui i campi che vi servono
    private final List<List<T>> griglia;


    // creazione dell'iteratore: scorre gli elementi della struttura dati
    
    @Override
    public Iterator<T> iterator() {
        List<T> piene = new ArrayList<>();  // caselle piene in una lista nuova
        for (int r = 0; r < getRighe(); r++) {
            for (int c = 0; c < getColonne(); c++) { // svolgo riga per riga
                T valore = get(r, c);
                if (valore != null) { //
                    piene.add(valore);
                }
            }
        }
    return piene.iterator();  // restituisco l'iterator della lista
    }

    /**
     * Una griglia con tutte le caselle vuote. Se righe < 1 o colonne < 1 lancia IllegalArgumentException.
     */

    public Griglia(int righe, int colonne) {
        // controllo che non siano < 1
        if (righe < 1 || colonne < 1) throw new IllegalArgumentException("righe e colonne devono essere maggiori di 1.\nrighe: " + righe + "\ncolonne: " + colonne);

        this.griglia = new ArrayList<>();
        for (int i = 0; i < righe; i++) {
            List<T> riga = new ArrayList<>();
            for (int j = 0; j < colonne; j++) {
                riga.add(null);
            }
            griglia.add(riga);
        }
    }

    // giusto per non riscriverli ogni volta
    private Exception lanciaErroreFuoriDallaGriglia(int riga, int colonna) {
        throw new IllegalArgumentException("riga " + riga + " o colonna " + colonna + " fuori dalla griglia " + getRighe() + "x" + getColonne());
    }
    private Exception lanciaErroreRigaNonRaggiungibile(int riga) {
        throw new IllegalArgumentException("riga " + riga + " irraggiungibile.\nn. di righe: " + getRighe());
    }
    private Exception lanciaErroreColonnaNonRaggiungibile(int colonna) {
        throw new IllegalArgumentException("colonna " + colonna + " irraggiungibile.\nn. di colonna: " + getColonne());
    }

    /** Quante righe ha la griglia. */
    public int getRighe() {
        return griglia.size();
    }

    /** Quante colonne ha la griglia. */
    public int getColonne() {
        return griglia.get(0).size();
    }

    /** Vero se la casella (riga, colonna) è dentro la griglia. */
    public boolean isDentro(int riga, int colonna) {
        if (riga < 0 || riga >= getRighe() || colonna < 0 || colonna >= getColonne()) return false;
        else return true;
    }

    /** Il valore nella casella, null se è vuota. Se la casella è fuori lancia IllegalArgumentException. */
    public T get(int riga, int colonna) {
        if (!isDentro(riga, colonna)) lanciaErroreFuoriDallaGriglia(riga, colonna);

        return griglia.get(riga).get(colonna);
    }

    /**
     * Mette valore nella casella, al posto di quello che c'era. Se la casella è fuori, o valore è null,
     * lancia IllegalArgumentException e non cambia niente.
     */
    public void metti(int riga, int colonna, T valore) {
        if (valore == null) throw new IllegalArgumentException("il valore è null");
        if (!isDentro(riga, colonna)) lanciaErroreFuoriDallaGriglia(riga, colonna);

        griglia.get(riga).set(colonna, valore);
    }

    /** Svuota la casella (se era già vuota non cambia niente). Se è fuori lancia IllegalArgumentException. */
    public void svuota(int riga, int colonna) {
        if (!isDentro(riga, colonna)) lanciaErroreFuoriDallaGriglia(riga, colonna);

        griglia.get(riga).set(colonna, null);
    }

    /** Vero se la casella è vuota. Se è fuori lancia IllegalArgumentException. */
    public boolean isVuota(int riga, int colonna) {
        if (!isDentro(riga, colonna)) lanciaErroreFuoriDallaGriglia(riga, colonna);

        if (get(riga, colonna) == null) return true;
        else return false;
    }

    /** Vero se nessuna casella è vuota. */
    public boolean isPiena() {
        for (int i = 0; i < getRighe(); i++) {
            for (int j = 0; j < getColonne(); j++) {
                if (isVuota(i, j)) return false;
            }
        }
        return true;
    }

    /**
     * I valori della riga, da sinistra a destra, con null per le caselle vuote. È una lista nuova: se poi
     * cambia la griglia, la lista non cambia; e se la lista si lascia cambiare, cambiarla non cambia la
     * griglia. Se la riga è fuori lancia IllegalArgumentException.
     */
    public List<T> riga(int riga) {
        if (riga < 0 || riga >= getRighe()) lanciaErroreRigaNonRaggiungibile(riga);
        
        List<T> copia = new ArrayList<>();
        for (T e : griglia.get(riga)) {
            copia.add(e);
        }
        return copia;
    }

    /**
     * I valori della colonna, dall'alto in basso, con null per le caselle vuote. È una lista nuova, come
     * per riga. Se la colonna è fuori lancia IllegalArgumentException.
     */
    public List<T> colonna(int colonna) {
        if (colonna < 0 || colonna >= getColonne()) lanciaErroreColonnaNonRaggiungibile(colonna);
        
        List<T> copia = new ArrayList<>();
        for (List<T> riga : griglia) {
            copia.add(riga.get(colonna));
        }
        return copia;
    }

    /**
     * Tutte le linee della griglia, ognuna una lista nuova come per riga (con null per le caselle vuote):
     * prima le righe (dalla 0), poi le colonne (dalla 0); se la griglia è quadrata, poi la diagonale da (0, 0) a
     * (righe - 1, colonne - 1) e quella da (0, colonne - 1) a (righe - 1, 0).
     */
    public List<List<T>> linee() {
        List<List<T>> linee = new ArrayList<>();
        // aggiungo le righe e le colonne
        for (int i = 0; i < getRighe(); i++) {
            linee.add(riga(i));
        }
        for (int j = 0; j < getColonne(); j++) {
            linee.add(colonna(j));
        }
        // controllo se la griglia è quadrata; se sì, aggiungo le due diagonali
        if (getRighe() == getColonne()) {
            List<T> diag1 = new ArrayList<>();
            for (int i = 0; i < getRighe(); i++) {
                diag1.add(get(i, i));
            }
            List<T> diag2 = new ArrayList<>();
            for (int i = 0; i < getRighe(); i++) {
                diag2.add(get(i, getRighe()-1-i));
            }
            linee.add(diag1);
            linee.add(diag2);
        }
        return linee;
    }

    /**
     * Il tris: guarda le linee nell'ordine di linee() e restituisce il valore della prima linea piena di valori
     * uguali (equals): ogni casella della linea è piena, e il suo valore è uguale a quello della prima casella.
     * Se nessuna linea è così, restituisce null.
     * Promette: non cambia la griglia.
     * Esempio: in una Griglia<Segno>, tris() è il segno che ha fatto tris, o null se nessuno l'ha fatto.
     */
    public T tris() {
        for (List<T> linea : linee()) {
            T valore = controllaTris(linea);
            if (valore != null) return valore;
        }
        return null;
    }

    // se la linea ha tutti i valori uguali, restituisce il valore iniziale
    private T controllaTris(List<T> linea) {
        if (linea.isEmpty()) return null;

        T primo = linea.getFirst();
        if (primo == null) return null;

        for (int i = 1; i < linea.size(); i++) {
            T corrente = linea.get(i);
            if (corrente == null || !corrente.equals(primo)) return null;
        }
        return primo;
    }


    /** La griglia riga per riga, con un punto per le caselle vuote e i valori scritti con il loro toString. */
    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        for (int r = 0; r < getRighe(); r++) {
            for (int c = 0; c < getColonne(); c++) {
                T x = get(r, c);
                s.append(c == 0 ? "" : " ").append(x == null ? "." : x.toString());
            }
            s.append("\n");
        }
        return s.toString();
    }
}
