package modello;

import org.apache.commons.lang3.Validate;

public abstract class Veicolo {
    protected String codice;
    protected double livelloBatteriaPercentuale;
    protected Stato stato;

    public abstract double getTariffa();

    public abstract double calcolaCosto(int minuti);
    public abstract double consumoBatteriaPerMinuto();

    public String getCodice() {
        return codice;
    }

    public Stato getStato() {
        return stato;
    }

    public void setStato(Stato stato) {
        this.stato = stato;
    }

    public double getLivelloBatteriaPercentuale() {
        return livelloBatteriaPercentuale;
    }

    public void setLivelloBatteriaPercentuale(double livelloBatteriaPercentuale) {
        this.livelloBatteriaPercentuale = livelloBatteriaPercentuale;
    }

    public Veicolo(String codice, double livelloBatteriaPercentuale, Stato stato) {
        Validate.isTrue(codice != null && codice.matches("(BK|SC)-\\d{4}"), "Formato codice non valido");
        this.codice = codice;
        this.livelloBatteriaPercentuale = livelloBatteriaPercentuale;
        this.stato = stato;
    }
}