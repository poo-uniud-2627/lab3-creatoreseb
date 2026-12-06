package griglia;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class IteratoreGriglia<T> implements Iterator<T> {
    private final Griglia<T> griglia;
    private int riga = 0;
    private int colonna = 0;

    public IteratoreGriglia(Griglia<T> griglia) {
        this.griglia = griglia;
        avanzaAllaProssimaPiena();
    }

    private void avanzaAllaProssimaPiena() {
        while (riga < griglia.getRighe()) {
            while (colonna < griglia.getColonne()) {
                if (griglia.get(riga, colonna) != null) {
                    return;
                }
                colonna++;
            }
            riga++;
            colonna = 0;
        }
    }

    @Override
    public boolean hasNext() {
        return riga < griglia.getRighe();
    }

    @Override
    public T next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Non ci sono altri elementi nella griglia");
        }
        T valore = griglia.get(riga, colonna);
        colonna++;
        avanzaAllaProssimaPiena();
        return valore;
    }
}
