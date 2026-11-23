import com.github.lalyos.jfiglet.FigletFont;
import database.Database;
import eccezioni.*;
import modello.Bici;
import modello.Monopattino;
import modello.Stato;
import modello.Veicolo;
import servizio.FlottaService;
import servizio.Noleggio;
import servizio.Utente;
import java.io.IOException;

import static java.lang.IO.println;

void main() {
    Database db = null;
    try {
        db = Database.getInstance();

    } catch (ErroreDatabaseException e) {
        System.err.println("Impossible to connect to database\n" + e.getMessage() + "\nExiting");
        System.exit(-1);
    }
    FlottaService flotta = null;
    try {
        flotta = new FlottaService();
    } catch (ErroreDatabaseException e) {
        println("Errore durante l'inizializzazione del servizio di gestione della flotta: " + e.getMessage() + "\n");
    }
    String result = null;
    try {
        result = db.selectUtenti();
    } catch (ErroreDatabaseException e) {
        println("Errore durante la selezione degli utenti dal database: " + e.getMessage() + "\n");
    }
    println("Risultato: " + result);
    try {
        String titolo = FigletFont.convertOneLine("RossiGO");
        println(titolo);
    } catch (IOException e) {
        println("RossiGO");
    }
    try {
        flotta.registraVeicolo(new Bici("BK-0042", 100, Stato.LIBERO, 5, true));
        flotta.registraVeicolo(new Monopattino("SC-0107", 9, Stato.LIBERO, true, 32));
        flotta.registraVeicolo(new Bici("BK-0099", 80, Stato.IN_USO, 6, false));
    } catch (BatteriaScaricaException e) {
        println("Batteria scarica, attualmente il veicolo è in carica ed è al " + e.getLivelloBatteria());
    } catch (VeicoloNonDisponibileException e) {
        println("Veicolo attualmente non disponibile. Lo stato attuale è: " + e.getVeicolo().getStato());
    }

    try {
        println("Registrazione utente e sblocco Bici...");
        Utente mario = new Utente("U1", "Mario Rossi", "mario@email.it", "RSSMRA80A01H501U", 15.0);
        flotta.registraUtente(mario);

        flotta.sbloccaVeicolo("BK-0042", "U1", 10, 11);
        println("Bici BK-0042 sbloccata correttamente per Mario.\n");
    } catch (Exception e) {
        println("Errore inatteso: " + e.getMessage() + "\n");
    }

    try {
        println("Sblocco Monopattino per utente esistente...");
        Utente anna = new Utente("U2", "Anna Verdi", "anna@email.it", "VRDNNI95C41F205X", 20.0);
        flotta.registraUtente(anna);
        flotta.sbloccaVeicolo("SC-0107", "U2", 10, 11);
        println("Monopattino SC-0107 sbloccato per Anna.\n");
    } catch (Exception e) {
        println("Errore: " + e.getMessage() + "\n");
    }

    try {
        println("Tentativo registrazione con Codice Fiscale errato...");
        Utente utenteErrato = new Utente("U3", "Luigi Bianchi", "luigi@email.it", "ERRATO12345", 10.0);
        flotta.registraUtente(utenteErrato);
        println("Registrazione riuscita per errore (non doveva passare).\n");
    } catch (CodiceFiscaleNonValidoException e) {
        println("Impossibile registrare l'utente: il codice fiscale fornito non è valido: " + e.getCodiceFiscale() + "\n");
    }

    try {
        println("Tentativo sblocco con credito a 0.50 €...");
        Utente utente = new Utente("U4", "Carla Neri", "carla@email.it", "NRCRL90A41L424K", 0.50);
        flotta.registraUtente(utente);

        flotta.sbloccaVeicolo("BK-0042", "U4", 10, 11);
        println("Sblocco riuscito nonostante il credito basso.\n");
    } catch (CreditoInsufficienteException e) {
        System.out.println("Sblocco rifiutato: credito insufficiente. Ricarica il tuo account per procedere. Attualmente hai: " + e.getCredito() + "\n");
    } catch (Exception e) {
        System.out.println("Altro errore: " + e.getMessage() + "\n");
    }

    try {
        println("Tentativo sblocco bici già occupata (BK-0099)...");
        flotta.sbloccaVeicolo("BK-0099", "U2", 10, 11);
        println("Sblocco riuscito su un mezzo occupato.\n");
    } catch (VeicoloNonDisponibileException e) {
        println("Spiacenti, questo mezzo è già in uso o in ricarica. Scegline un altro.\n");
    } catch (Exception e) {
        println("Altro errore: " + e.getMessage() + "\n");
    }

    try {
        println("Tentativo sblocco monopattino con batteria al 9% (SC-0107)...");
        flotta.sbloccaVeicolo("SC-0107", "U2", 10, 11);
        println("Sblocco riuscito con batteria scarica.\n");
    } catch (BatteriaScaricaException e) {
        println("Impossibile procedere: la batteria del mezzo è al " + e.getLivelloBatteria() + "%. Scegli un altro mezzo nelle vicinanze.\n");
    } catch (Exception e) {
        println("Altro errore: " + e.getMessage() + "\n");
    }

    for(Utente u : flotta.getUtenti()) {
        try {
            db.insertUtente(u.getId(), u.getNome(), u.getEmail(), u.getCodiceFiscale(), u.getCreditoInEuro());
        }
        catch (ErroreDatabaseException e) {
            println("Errore durante l'inserimento dell'utente nel database: " + e.getMessage() + "\n");
        }
    }

    for(Veicolo v : flotta.getVeicoli()) {
        if(v instanceof Bici) {
            try {
                db.insertBici(v.getCodice(), v.getLivelloBatteriaPercentuale(), v.getStato(), v.getMarce(), v.getTariffa(), ((Bici) v).isHaCestino(), Bici.class.getSimpleName());
            } catch (ErroreDatabaseException e) {
                println("Errore durante l'inserimento della bici nel database: " + e.getMessage() + "\n");
            }
        } else {
            try {
                db.insertMonopattino(v.getCodice(), v.getLivelloBatteriaPercentuale(), v.getStato(), v.getTariffa(), ((Monopattino) v).getVelocitaMassima(), ((Monopattino) v).isLimitatoInZonaPedonale(), Monopattino.class.getSimpleName());
            } catch (ErroreDatabaseException e) {
                println("Errore durante l'inserimento del monopattino nel database: " + e.getMessage() + "\n");
            }
        }
    }

    for(Utente u : flotta.getUtenti()) {
        println("Utente: " + u.getNome() + ", Credito: " + u.getCreditoInEuro() + "€");
    }

    for (Veicolo v : flotta.getVeicoli()) {
        println("Veicolo: " + v.getCodice() + ", Stato: " + v.getStato() + ", Batteria: " + v.getLivelloBatteriaPercentuale() + "%");
    }

    for(Noleggio n : flotta.getNoleggiAttivi()) {
        println("Noleggio: Utente " + n.getUtente().getNome() + ", Veicolo " + n.getVeicolo().getCodice() + ", Inizio: " + n.getOraInizio() + ", Fine: " + n.getOraFine());
    }

    for(Noleggio n : flotta.getNoleggiAttivi()) {
        try {
            db.insertNoleggio(n.getUtente().getId(), n.getVeicolo().getCodice(), n.getOraInizio(), n.getOraFine());
        } catch (ErroreDatabaseException e) {
            println("Errore durante l'inserimento del noleggio nel database: " + e.getMessage() + "\n");
        }
    }
}