package servizio;

import eccezioni.*;
import it.kamaladafrica.codicefiscale.CodiceFiscale;
import modello.Stato;
import modello.Veicolo;

import java.lang.reflect.Array;
import java.util.*;

public class FlottaService {
    private Map<String, Veicolo> veicoli;
    private Map<String, Utente> utenti;
    private Map<String, Noleggio> noleggiAttivi;

    public Collection<Veicolo> getVeicoli() {
        return veicoli.values();
    }

    public Collection<Utente> getUtenti() {
        return utenti.values();
    }

    public Collection<Noleggio> getNoleggiAttivi() {
        return noleggiAttivi.values();
    }

    public FlottaService() {
        this.veicoli = new HashMap<>();
        this.utenti = new HashMap<>();
        this.noleggiAttivi = new HashMap<>();
    }

    public void registraVeicolo(Veicolo v) throws BatteriaScaricaException, VeicoloNonDisponibileException {
        veicoli.put(v.getCodice(), v);
        if(v.getLivelloBatteriaPercentuale() < 15.0) {
            mettiInRicarica(v.getCodice());
            throw new BatteriaScaricaException("Batteria < 15%, il veicolo è in ricarica.", v.getLivelloBatteriaPercentuale());
        }
        if(v.getStato() == Stato.IN_USO || v.getStato() == Stato.IN_RICARICA) {
            throw new VeicoloNonDisponibileException("Veicolo attualmente in uso o in ricarica, impossibile registrarlo per un nuovo noleggio.", v);
        }
    }

    public void registraUtente(Utente u) throws CodiceFiscaleNonValidoException {

        try {
            CodiceFiscale.of(u.getCodiceFiscale());
        } catch(Exception e) {
            throw new CodiceFiscaleNonValidoException("Codice fiscale non valido.", u.getCodiceFiscale());
        }
        this.utenti.put(u.getId(), u);
    }

    public void sbloccaVeicolo(String codice, String idUtente, int oraInizio, int oraFine) throws VeicoloNonDisponibileException, BatteriaScaricaException, CreditoInsufficienteException, UtenteNonTrovatoException {
        Utente utente = utenti.get(idUtente);
        if(utente == null) {
            throw new UtenteNonTrovatoException("Utente inesistente.", utente);
        }
        if(utente.getCreditoInEuro() < 1.0) {
            throw new CreditoInsufficienteException("Credito non sufficiente per sbloccare il veicolo.", utente.getCreditoInEuro());
        }
        Veicolo veicolo = veicoli.get(codice);
        if(veicolo.getStato() == Stato.IN_RICARICA) {
            throw new VeicoloNonDisponibileException("Veicolo attualmente in ricarica, impossibile sbloccarlo.", veicolo);
        }
        if(veicolo.getStato() == Stato.LIBERO) {
            if(veicolo.getLivelloBatteriaPercentuale() >= 15.0) {
                veicolo.setStato(Stato.IN_USO);
                noleggiAttivi.put(codice, new Noleggio(utente, veicolo, oraInizio, oraFine));
            } else {
                mettiInRicarica(veicolo.getCodice());
                throw new BatteriaScaricaException("Batteria < 15%, il veicolo è in ricarica.", veicolo.getLivelloBatteriaPercentuale());
            }
        }
    }

    public void terminaNoleggio(String codice, int minutiUsati) throws VeicoloNonDisponibileException, CreditoInsufficienteException, BatteriaScaricaException, UtenteNonTrovatoException {
        Noleggio noleggio = noleggiAttivi.get(codice);
        noleggio.getVeicolo().setLivelloBatteriaPercentuale(noleggio.getVeicolo().getLivelloBatteriaPercentuale() - (minutiUsati * noleggio.getVeicolo().consumoBatteriaPerMinuto()));
        double costoTotale = noleggio.getVeicolo().calcolaCosto(minutiUsati) + 1.0;
        if(noleggio.getUtente().getCreditoInEuro() < costoTotale) {
            throw new CreditoInsufficienteException("Credito non sufficiente per sbloccare il veicolo.", noleggio.getUtente().getCreditoInEuro());
        } else {
            noleggiAttivi.remove(codice);
            noleggio.getUtente().setCreditoInEuro(noleggio.getUtente().getCreditoInEuro() - costoTotale);
            if(noleggio.getVeicolo().getLivelloBatteriaPercentuale() >= 15.0) {
                noleggio.getVeicolo().setStato(Stato.LIBERO);
            } else {
                mettiInRicarica(noleggio.getVeicolo().getCodice());
                throw new BatteriaScaricaException("Batteria < 15%, il veicolo è in ricarica.", noleggio.getVeicolo().getLivelloBatteriaPercentuale());
            }
        }
    }

    public void mettiInRicarica(String codice) {
        veicoli.get(codice).setStato(Stato.IN_RICARICA);
    }
}
