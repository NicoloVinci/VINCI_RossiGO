package servizio;

import database.Database;
import eccezioni.*;
import it.kamaladafrica.codicefiscale.CodiceFiscale;
import modello.Noleggio;
import modello.Stato;
import modello.Utente;
import modello.Veicolo;

import java.time.LocalTime;
import java.util.*;

public class FlottaService {

    Database db = Database.getInstance();

    private Map<String, Veicolo> veicoli;
    private Map<String, Utente> utenti;
    private Map<String, Noleggio> noleggiAttivi;

    private static FlottaService instance;

    public Map<String, Veicolo> getVeicoli() {
        return veicoli;
    }

    public Map<String, Utente> getUtenti() {
        return utenti;
    }

    public Map<String, Noleggio> getNoleggiAttivi() {
        return noleggiAttivi;
    }

    private FlottaService() throws ErroreDatabaseException {
        this.veicoli = new HashMap<>();
        this.utenti = new HashMap<>();
        this.noleggiAttivi = new HashMap<>();
    }

    public static FlottaService getInstance() throws ErroreDatabaseException {
        if (instance == null) {
            instance = new FlottaService();
        }
        return instance;
    }

    public void registraVeicolo(Veicolo v) {
        veicoli.put(v.getCodice(), v);
    }

    public void registraUtente(Utente u) throws CodiceFiscaleNonValidoException {

        try {
            CodiceFiscale.of(u.getCodiceFiscale());
        } catch(Exception e) {
            throw new CodiceFiscaleNonValidoException("Codice fiscale non valido.", u.getCodiceFiscale());
        }
        this.utenti.put(u.getId(), u);
    }

    public void sbloccaVeicolo(String codice, String idUtente) throws VeicoloNonDisponibileException, BatteriaScaricaException, CreditoInsufficienteException, UtenteNonTrovatoException {
        if(!veicoli.containsKey(codice)) {
            throw new VeicoloNonDisponibileException("Veicolo inesistente.", null);
        }
        Utente utente = utenti.get(idUtente);
        if(utente == null) {
            throw new UtenteNonTrovatoException("Utente inesistente.", idUtente);
        }
        if(utente.getCreditoInEuro() < 1.0) {
            throw new CreditoInsufficienteException("Credito non sufficiente per sbloccare il veicolo.", utente.getCreditoInEuro());
        }
        Veicolo veicolo = veicoli.get(codice);
        if(veicolo.getStato() == Stato.IN_RICARICA) {
            throw new VeicoloNonDisponibileException("Veicolo attualmente in ricarica, impossibile sbloccarlo.", veicolo);
        }
        if (veicolo.getStato() != Stato.LIBERO) {
            throw new VeicoloNonDisponibileException("Veicolo non disponibile per il noleggio.", veicolo);
        }
        if (veicolo.getLivelloBatteriaPercentuale() < 15.0) {
            mettiInRicarica(veicolo.getCodice());
            throw new BatteriaScaricaException("Batteria < 15%, il veicolo è in ricarica.", veicolo.getLivelloBatteriaPercentuale());
        }
        veicolo.setStato(Stato.IN_USO);
        noleggiAttivi.put(codice, new Noleggio(utente, veicolo, LocalTime.now().toSecondOfDay() / 60, -1));

    }

    public void terminaNoleggio(String codice, int minutiUsati) throws CreditoInsufficienteException, BatteriaScaricaException, VeicoloNonDisponibileException, ErroreDatabaseException {
        if(!noleggiAttivi.containsKey(codice)) {
            throw new IllegalArgumentException("Nessun noleggio attivo per il veicolo con codice: " + codice);
        }
        Noleggio noleggio = noleggiAttivi.get(codice);
        noleggio.setOraFine(noleggio.getOraInizio() + minutiUsati);
        double costoTotale = noleggio.getVeicolo().calcolaCosto(minutiUsati) + 1.0;
        if(noleggio.getUtente().getCreditoInEuro() < costoTotale) {
            throw new CreditoInsufficienteException("Credito insufficiente per terminare il noleggio.", noleggio.getUtente().getCreditoInEuro());
        } else {
            db.deleteNoleggio(noleggio.getUtente().getId(), noleggio.getVeicolo().getCodice());
            noleggiAttivi.remove(codice);
            noleggio.getVeicolo().setLivelloBatteriaPercentuale(Math.max(0, noleggio.getVeicolo().getLivelloBatteriaPercentuale() - ((minutiUsati) * noleggio.getVeicolo().consumoBatteriaPerMinuto())));
            noleggio.getUtente().setCreditoInEuro(noleggio.getUtente().getCreditoInEuro() - costoTotale);
            if(noleggio.getVeicolo().getLivelloBatteriaPercentuale() >= 15.0) {
                noleggio.getVeicolo().setStato(Stato.LIBERO);
            } else {
                mettiInRicarica(noleggio.getVeicolo().getCodice());
                throw new BatteriaScaricaException("Batteria < 15%, il veicolo è in ricarica.", noleggio.getVeicolo().getLivelloBatteriaPercentuale());
            }
        }
    }

    public void mettiInRicarica(String codice) throws VeicoloNonDisponibileException {
        if(!veicoli.containsKey(codice)) {
            throw new VeicoloNonDisponibileException("Veicolo inesistente con codice: " + codice, null);
        }
        veicoli.get(codice).setStato(Stato.IN_RICARICA);
    }
}
