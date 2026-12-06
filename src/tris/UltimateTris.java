// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // Tris grande 3x3 contenente i nove tris piccoli 3x3
    private final Griglia<Griglia<Segno>> grande;
    // Giocatore del turno corrente (inizia sempre X)
    private Segno turno;
    // Tris piccolo obbligatorio per la prossima mossa; -1 su entrambi significa "dove si vuole"
    private int rigaProssima;
    private int colonnaProssima;

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        this.grande = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                this.grande.metti(r, c, new Griglia<>(3, 3));
            }
        }
        this.turno = Segno.X;
        this.rigaProssima = -1;
        this.colonnaProssima = -1;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        return grande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        return grande.get(rigaGrande, colonnaGrande).tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        Griglia<Segno> vincitoriPiccoli = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno v = grande.get(r, c).tris();
                if (v != null) {
                    vincitoriPiccoli.metti(r, c, v);
                }
            }
        }
        return vincitoriPiccoli.tris();
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if (getVincitore() != null) {
            return true;
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (isAperto(grande.get(r, c))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!grande.isDentro(rigaGrande, colonnaGrande) || !grande.isDentro(riga, colonna)) {
            return false;
        }
        if (getVincitore() != null) {
            return false;
        }

        Griglia<Segno> piccola = grande.get(rigaGrande, colonnaGrande);
        if (piccola.tris() != null || !piccola.isVuota(riga, colonna)) {
            return false;
        }

        if (rigaProssima != -1 && colonnaProssima != -1) {
            Griglia<Segno> mirato = grande.get(rigaProssima, colonnaProssima);
            if (isAperto(mirato) && (rigaGrande != rigaProssima || colonnaGrande != colonnaProssima)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException(
                    "Mossa non valida: (" + rigaGrande + ", " + colonnaGrande + ") [" + riga + ", " + colonna + "]");
        }

        grande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turno);
        rigaProssima = riga;
        colonnaProssima = colonna;
        turno = (turno == Segno.X) ? Segno.O : Segno.X;
    }

    // Vero se il tris piccolo non è stato vinto e ha almeno una casella vuota.
    private boolean isAperto(Griglia<Segno> piccola) {
        return piccola.tris() == null && !piccola.isPiena();
    }
}
