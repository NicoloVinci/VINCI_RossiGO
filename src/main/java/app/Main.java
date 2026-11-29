package app;

import com.github.lalyos.jfiglet.FigletFont;
import database.Database;
import de.vandermeer.asciitable.AsciiTable;
import eccezioni.*;
import modello.Bici;
import modello.Monopattino;
import modello.Stato;
import modello.Veicolo;
import servizio.FlottaService;
import modello.Noleggio;
import modello.Utente;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static java.lang.IO.println;

public class Main {
    static void main(String[] args) {
        Database db = null;
        try {
            db = Database.getInstance();

        } catch (ErroreDatabaseException e) {
            System.err.println("Impossibile connettersi al database.\nSto uscendo dall'applicazione.");
            System.exit(-1);
        }

        FlottaService flotta = null;
        try {
            flotta = FlottaService.getInstance();
        } catch (ErroreDatabaseException e) {
            println("Errore durante l'inizializzazione del servizio di gestione della flotta.\n");
        }
        List<Utente> utenti = new ArrayList<>();
        try {
            utenti = db.selectUtenti();
        } catch (ErroreDatabaseException e) {
            println("Errore durante il recupero degli utenti dal database.\n");
        }
        for (Utente u : utenti) {
            flotta.getUtenti().put(u.getId(), u);
        }
        List<Veicolo> veicoli = new ArrayList<>();
        try {
            veicoli = db.selectVeicoli();
        } catch (ErroreDatabaseException e) {
            println("Errore durante il recupero dei veicoli dal database.\n");
        }
        for (Veicolo v : veicoli) {
            flotta.getVeicoli().put(v.getCodice(), v);
        }
        List<Noleggio> noleggi = new ArrayList<>();
        try {
            noleggi = db.selectNoleggi();
        } catch (ErroreDatabaseException e) {
            println("Errore durante il recupero dei noleggi dal database.\n");
        }
        for (Noleggio n : noleggi) {
            flotta.getNoleggiAttivi().put(n.getVeicolo().getCodice(), n);
        }

        try {
            String titolo = FigletFont.convertOneLine("RossiGO");
            println(titolo);
        } catch (IOException e) {
            println("RossiGO");
        }

        println("Utenti attuali: ");
        AsciiTable at = new AsciiTable();
        for (Utente u : flotta.getUtenti().values()) {
            at.addRow(u.getId(), u.getNome(), u.getEmail(), u.getCodiceFiscale(), u.getCreditoInEuro());
            at.addRule();
        }
        println(at.render());
        println("\nVeicoli attuali: ");
        at = new AsciiTable();
        for (Veicolo v : flotta.getVeicoli().values()) {
            at.addRow(v.getCodice(), v.getLivelloBatteriaPercentuale(), v.getStato(), v instanceof Bici ? "Bici" : "Monopattino");
            at.addRule();
        }
        println(at.render());
        println("\nNoleggi attivi: ");
        at = new AsciiTable();
        for (Noleggio n : flotta.getNoleggiAttivi().values()) {
            at.addRow(n.getUtente().getId(), n.getVeicolo().getCodice(), n.getOraInizio(), n.getOraFine());
            at.addRule();
        }
        println(at.render());
        println();

        if(!flotta.getVeicoli().containsKey("BK-0042")) {
            flotta.registraVeicolo(new Bici("BK-0042", 100, Stato.LIBERO, 5, true));
        }
        if(!flotta.getVeicoli().containsKey("SC-0107")) {
            flotta.registraVeicolo(new Monopattino("SC-0107", 9, Stato.LIBERO, true, 32));
        }
        if(!flotta.getVeicoli().containsKey("BK-0099")) {
            flotta.registraVeicolo(new Bici("BK-0099", 80, Stato.IN_USO, 6, false));
        }
        if(!flotta.getVeicoli().containsKey("SC-0110")) {
            flotta.registraVeicolo(new Monopattino("SC-0110", 90, Stato.LIBERO, false, 25));
        }

        try {
            println("Registrazione utente e sblocco Bici...");
            if(!flotta.getUtenti().containsKey("U1")) {
                Utente mario = new Utente("U1", "Mario Rossi", "mario@email.it", "RSSMRA80A01H501U", 15.0);
                flotta.registraUtente(mario);
            }

            flotta.sbloccaVeicolo("BK-0042", "U1");
            println("Bici BK-0042 sbloccata correttamente per Mario.\n");
        } catch (Exception e) {
            println("Errore inatteso: " + e.getMessage() + "\n");
        }

        try {
            if(!flotta.getUtenti().containsKey("U2")) {
                Utente anna = new Utente("U2", "Anna Verdi", "anna@email.it", "VRDNNA95C41F205V", 20.0);
                flotta.registraUtente(anna);
            }
            println("Sblocco Monopattino per utente esistente...");
            flotta.sbloccaVeicolo("SC-0107", "U2");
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
            if(!flotta.getUtenti().containsKey("U4")) {
                Utente utente = new Utente("U4", "Carla Neri", "carla@email.it", "NRECRL90A41H501J", 0.50);
                flotta.registraUtente(utente);
            }

            flotta.sbloccaVeicolo("BK-0042", "U4");
            println("Sblocco riuscito nonostante il credito basso.\n");
        } catch (CreditoInsufficienteException e) {
            println("Sblocco rifiutato: credito insufficiente. Ricarica il tuo account per procedere. Attualmente hai: " + e.getCredito() + "\n");
        } catch (Exception e) {
            println("Altro errore: " + e.getMessage() + "\n");
        }

        try {
            println("Tentativo sblocco bici già occupata (BK-0099)...");
            flotta.sbloccaVeicolo("BK-0099", "U2");
            println("Sblocco riuscito su un mezzo occupato.\n");
        } catch (VeicoloNonDisponibileException e) {
            println("Spiacenti, questo mezzo è già in uso o in ricarica. Scegline un altro.\n");
        } catch (Exception e) {
            println("Altro errore: " + e.getMessage() + "\n");
        }

        try {
            println("Tentativo sblocco monopattino con batteria al 9% (SC-0107)...");
            flotta.sbloccaVeicolo("SC-0110", "U2");
            println("Sblocco riuscito con batteria scarica.\n");
        } catch (BatteriaScaricaException e) {
            println("Impossibile procedere: la batteria del mezzo è al " + e.getLivelloBatteria() + "%. Scegli un altro mezzo nelle vicinanze.\n");
        } catch (Exception e) {
            println("Altro errore: " + e.getMessage() + "\n");
        }

        try {
            flotta.sbloccaVeicolo("BK-0042", "U99");
        } catch (VeicoloNonDisponibileException e) {
            println("Veicolo non disponibile per il noleggio. Attualmente lo stato è: " + e.getVeicolo().getStato() + "\n");
        } catch (BatteriaScaricaException e) {
            println("Batteria scarica per terminare il noleggio. Attualmente la batteria è al: " + e.getLivelloBatteria() + "\n");
        } catch (CreditoInsufficienteException e) {
            println("Credito insufficiente per terminare il noleggio. Attualmente hai: " + e.getCredito() + "\n");
        } catch (UtenteNonTrovatoException e) {
            println("Utente non trovato: " + e.getIdUtente() + "\n");
        }

        try {
            flotta.terminaNoleggio("BK-0042", 15);
        } catch (CreditoInsufficienteException e) {
            println("Credito insufficiente per terminare il noleggio. Attualmente hai: " + e.getCredito() + "\n");
        } catch (BatteriaScaricaException e) {
            println("Batteria scarica per terminare il noleggio. Attualmente la batteria è al: " + e.getLivelloBatteria() + "\n");
        } catch (VeicoloNonDisponibileException e) {
            println("Veicolo non disponibile per terminare il noleggio. Attualmente lo stato è: " + e.getVeicolo().getStato() + "\n");
        } catch (ErroreDatabaseException e) {
            println("Errore durante la terminazione del noleggio.\n");
        }

        try {
            flotta.terminaNoleggio("SC-0110", 15);
        } catch (CreditoInsufficienteException e) {
            println("Credito insufficiente per terminare il noleggio. Attualmente hai: " + e.getCredito() + "\n");
        } catch (BatteriaScaricaException e) {
            println("Batteria scarica per terminare il noleggio. Attualmente la batteria è al: " + e.getLivelloBatteria() + "\n");
        } catch (VeicoloNonDisponibileException e) {
            println("Veicolo non disponibile per terminare il noleggio. Attualmente lo stato è: " + e.getVeicolo().getStato() + "\n");
        } catch (ErroreDatabaseException e) {
            println("Errore durante la terminazione del noleggio.\n");
        }

        for (Utente u : flotta.getUtenti().values()) {
            try {
                db.insertUtente(u.getId(), u.getNome(), u.getEmail(), u.getCodiceFiscale(), u.getCreditoInEuro());
            } catch (ErroreDatabaseException e) {
                println("Errore durante l'inserimento dell'utente nel database.\n");
            }
        }

        for (Veicolo v : flotta.getVeicoli().values()) {
            try {
                db.insertVeicolo(v);
            } catch (ErroreDatabaseException e) {
                println("Errore durante l'inserimento del veicolo nel database.\n");
            }
        }

        for (Noleggio n : flotta.getNoleggiAttivi().values()) {
            try {
                db.insertNoleggio(n.getUtente().getId(), n.getVeicolo().getCodice(), n.getOraInizio(), n.getOraFine());
            } catch (ErroreDatabaseException e) {
                println("Errore durante l'inserimento del noleggio nel database.\n");
            }
        }
    }
}