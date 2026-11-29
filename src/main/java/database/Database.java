package database;

import eccezioni.ErroreDatabaseException;
import modello.Bici;
import modello.Monopattino;
import modello.Stato;
import modello.Veicolo;
import servizio.FlottaService;
import modello.Noleggio;
import modello.Utente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {
    private static Database instance;
    private final Connection connection;

    private Database() throws ErroreDatabaseException {
        String url = "jdbc:sqlite:database/rossigo.db";
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get("database"));
            connection = DriverManager.getConnection(url);
            creaTabelle();
        } catch (SQLException | java.io.IOException e) {
            throw new ErroreDatabaseException("Errore nella connessione al database.", e);
        }
        System.out.println("Connected to database");
    }

    private void creaTabelle() throws SQLException {
        String sqlUtenti = """
            CREATE TABLE IF NOT EXISTS utenti (
                id TEXT PRIMARY KEY,
                nome TEXT NOT NULL,
                email TEXT NOT NULL,
                codiceFiscale TEXT NOT NULL,
                creditoInEuro REAL NOT NULL
            );
            """;

        String sqlVeicoli = """
            CREATE TABLE IF NOT EXISTS veicoli (
                codice TEXT PRIMARY KEY,
                livelloBatteriaPercentuale REAL NOT NULL,
                stato TEXT NOT NULL,
                marce INTEGER,
                tariffa REAL NOT NULL,
                haCestino INTEGER,
                velocitaMassima REAL,
                limitatoInZonaPedonale INTEGER,
                tipo TEXT NOT NULL
            )
            """;

        String sqlNoleggi = """
            CREATE TABLE IF NOT EXISTS noleggi (
                idUtente TEXT NOT NULL REFERENCES utenti(id),
                codiceVeicolo TEXT REFERENCES veicoli(codice),
                orarioInizio INTEGER NOT NULL,
                orarioFine INTEGER NOT NULL,
                PRIMARY KEY(idUtente, codiceVeicolo)
            )
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sqlUtenti);
            stmt.execute(sqlVeicoli);
            stmt.execute(sqlNoleggi);
        }
    }

    public static Database getInstance() throws ErroreDatabaseException {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public List<Noleggio> selectNoleggi() throws ErroreDatabaseException {
        List<Noleggio> noleggiAttivi = new ArrayList<>();
        FlottaService flotta = FlottaService.getInstance();
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }

        String query = "SELECT * FROM noleggi";
        try (PreparedStatement statement = connection.prepareStatement(query)){
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                Noleggio noleggio = new Noleggio(
                        flotta.getUtenti().get(rs.getString("idUtente")),
                        flotta.getVeicoli().get(rs.getString("codiceVeicolo")),
                        rs.getInt("orarioInizio"),
                        rs.getInt("orarioFine")
                );
                noleggiAttivi.add(noleggio);
            }


        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }
        return noleggiAttivi;
    }

    public List<Utente> selectUtenti() throws ErroreDatabaseException {
        List<Utente> utentiAttivi = new ArrayList<>();

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }

        String query = "SELECT * FROM utenti";
        try (PreparedStatement statement = connection.prepareStatement(query)){
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                Utente utente = new Utente(
                        rs.getString("id"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("codiceFiscale"),
                        rs.getDouble("creditoInEuro")
                );
                utentiAttivi.add(utente);
            }


        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }

        return utentiAttivi;
    }

    public List<Veicolo> selectVeicoli() throws ErroreDatabaseException {
        List<Veicolo> veicoliAttivi = new ArrayList<>();
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }

        String query = "SELECT * FROM veicoli";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                if (tipo.equals("Bici")) {
                    Bici bici = new Bici(
                            rs.getString("codice"),
                            rs.getDouble("livelloBatteriaPercentuale"),
                            Stato.valueOf(rs.getString("stato")),
                            rs.getInt("marce"),
                            rs.getBoolean("haCestino")
                    );
                    veicoliAttivi.add(bici);
                } else if (tipo.equals("Monopattino")) {
                    Monopattino monopattino = new Monopattino(
                            rs.getString("codice"),
                            rs.getDouble("livelloBatteriaPercentuale"),
                            Stato.valueOf(rs.getString("stato")),
                            rs.getBoolean("limitatoInZonaPedonale"),
                            rs.getDouble("velocitaMassima")
                    );
                    veicoliAttivi.add(monopattino);
                }
            }


        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }

        return veicoliAttivi;
    }

    public boolean insertUtente(String id, String nome, String email, String codiceFiscale, double creditoInEuro) throws ErroreDatabaseException {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }




        String query = "INSERT OR REPLACE INTO utenti(id, nome, email, codiceFiscale, creditoInEuro) VALUES ( ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)){
            statement.setString(1, id);
            statement.setString(2, nome);
            statement.setString(3, email);
            statement.setString(4, codiceFiscale);
            statement.setDouble(5, creditoInEuro);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }


        return true;

    }

    public boolean insertVeicolo(Veicolo v) throws ErroreDatabaseException {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }

        if(v instanceof Monopattino monopattino){
            String query = "INSERT OR REPLACE INTO veicoli(codice, livelloBatteriaPercentuale, stato, marce, tariffa, haCestino, velocitaMassima, limitatoInZonaPedonale, tipo) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try {
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, monopattino.getCodice());
                    statement.setDouble(2, monopattino.getLivelloBatteriaPercentuale());
                    statement.setString(3, monopattino.getStato().toString());
                    statement.setNull(4, Types.INTEGER);
                    statement.setDouble(5, monopattino.getTariffa());
                    statement.setNull(6, Types.BOOLEAN);
                    statement.setDouble(7, monopattino.getVelocitaMassima());
                    statement.setBoolean(8, monopattino.isLimitatoInZonaPedonale());
                    statement.setString(9, "Monopattino");
                    statement.executeUpdate();
                }
            } catch (SQLException e) {
                throw new ErroreDatabaseException("Error in query: " + query);
            }
            return true;
        } else if(v instanceof Bici bici){
            String query = "INSERT OR REPLACE INTO veicoli(codice, livelloBatteriaPercentuale, stato, marce, tariffa, haCestino, velocitaMassima, limitatoInZonaPedonale, tipo) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try {
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setString(1, bici.getCodice());
                    statement.setDouble(2, bici.getLivelloBatteriaPercentuale());
                    statement.setString(3, bici.getStato().toString());
                    statement.setInt(4, bici.getMarce());
                    statement.setDouble(5, bici.getTariffa());
                    statement.setBoolean(6, bici.isHaCestino());
                    statement.setNull(7, Types.DOUBLE);
                    statement.setNull(8, Types.BOOLEAN);
                    statement.setString(9, "Bici");
                    statement.executeUpdate();
                }
            } catch (SQLException e) {
                throw new ErroreDatabaseException("Error in query: " + query);
            }
            return true;
        } else {
            throw new ErroreDatabaseException("Veicolo non riconosciuto.");
        }
    }

    public boolean insertNoleggio(String id, String codice, int orarioInizio, int orarioFine) throws ErroreDatabaseException {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }




        String query = "INSERT OR REPLACE INTO noleggi(idUtente, codiceVeicolo, orarioInizio, orarioFine) VALUES ( ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id);
            statement.setString(2, codice);
            statement.setInt(3, orarioInizio);
            statement.setInt(4, orarioFine);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }


        return true;

    }

    public boolean deleteNoleggio(String idUtente, String codiceVeicolo) throws ErroreDatabaseException {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                throw new ErroreDatabaseException("Connection is null or invalid");
            }
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Connection is null or invalid");
        }

        String query = "DELETE FROM noleggi WHERE idUtente = ? AND codiceVeicolo = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, idUtente);
            statement.setString(2, codiceVeicolo);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new ErroreDatabaseException("Error in query: " + query);
        }

        return true;
    }
}
