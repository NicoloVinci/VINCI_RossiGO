package modello;

public class Noleggio {
    private final Utente utente;
    private final Veicolo veicolo;
    private final int orarioInizio;
    private int orarioFine;

    public Noleggio(Utente utente, Veicolo veicolo, int orarioInizio, int orarioFine) {
        this.utente = utente;
        this.veicolo = veicolo;
        this.orarioInizio = orarioInizio;
        this.orarioFine = orarioFine;
    }

    public Veicolo getVeicolo() {
        return veicolo;
    }

    public Utente getUtente() {
        return utente;
    }

    public int getOraInizio() {
        return orarioInizio;
    }

    public int getOraFine() {
        return orarioFine;
    }

    public void setOraFine(int orarioFine) {
        this.orarioFine = orarioFine;
    }
}
