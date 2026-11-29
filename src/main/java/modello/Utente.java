package modello;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

public class Utente {
    private final String id;
    private final String nome;
    private final String email;
    private final String codiceFiscale;
    private double creditoInEuro;

    public Utente(String id, String nome, String email, String codiceFiscale, double creditoInEuro) {
        Validate.isTrue(!StringUtils.isBlank(nome), "Il nome non può essere vuoto");
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.codiceFiscale = codiceFiscale;
        this.creditoInEuro = creditoInEuro;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public double getCreditoInEuro() {
        return creditoInEuro;
    }

    public void setCreditoInEuro(double creditoInEuro) {
        this.creditoInEuro = creditoInEuro;
    }
}