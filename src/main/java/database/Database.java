package database;

import modello.Stato;

import java.sql.*;

public class Database {
    private static Database instance;
    private Connection connection;

    private Database() throws Exception {
        String url = "jdbc:sqlite:database/rossigo.db";
        connection = DriverManager.getConnection(url);
        System.out.println("Connected to database");
    }

    public static Database getInstance() throws Exception {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public String selectNoleggi() {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM noleggi";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("utente") + "\t";
                result += rs.getString("veicolo") + "\t";
                result += rs.getInt("orarioInizio") + "\t";
                result += rs.getInt("orarioFine") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

    public String selectUtenti() {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM utenti";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("id") + "\t";
                result += rs.getString("nome") + "\t";
                result += rs.getString("email") + "\t";
                result += rs.getString("codiceFiscale") + "\n";
                result += rs.getDouble("creditoInEuro") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

    public String selectVeicoli() {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM veicoli";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("codice") + "\t";
                result += rs.getDouble("livelloBatteriaPercentuale") + "\t";
                result += rs.getString("stato") + "\t";
                result += rs.getInt("marce") + "\n";
                result += rs.getDouble("tariffa") + "\n";
                result += rs.getBoolean("haCestino") + "\n";
                result += rs.getDouble("velocitaMassima") + "\n";
                result += rs.getBoolean("limitatoInZonaPedonale") + "\n";
                result += rs.getString("tipo") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

    public boolean insertUtente(String id, String nome, String email, String codiceFiscale, double creditoInEuro) {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return false;
        }



        String query = "INSERT INTO utenti(id, nome, email, codiceFiscale, creditoInEuro) VALUES ( ?, ?, ?, ?, ?)";

        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, id);
            statement.setString(2, nome);
            statement.setString(3, email);
            statement.setString(4, codiceFiscale);
            statement.setDouble(5, creditoInEuro);
            statement.executeUpdate();




        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return false;
        }


        return true;

    }

    public boolean insertVeicolo(String codice, double livelloBatteriaPercentuale, Stato stato, int marce, double tariffa, boolean haCestino, double velocitaMassima, boolean limitatoInZonaPedonale, String tipo) {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return false;
        }



        String query = "INSERT INTO veicoli(codice, livelloBatteriaPercentuale, stato, marce, tariffa, haCestino, velocitaMassima, limitatoInZonaPedonale, tipo) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, codice);
            statement.setDouble(2, livelloBatteriaPercentuale);
            statement.setString(3, stato.toString());
            statement.setInt(4, marce);
            statement.setDouble(5, tariffa);
            statement.setBoolean(6, haCestino);
            statement.setDouble(7, velocitaMassima);
            statement.setBoolean(8, limitatoInZonaPedonale);
            statement.setString(9, tipo);
            statement.executeUpdate();




        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return false;
        }


        return true;

    }

    public boolean insertNoleggi(String id, String codice, int orarioInizio, int orarioFine) {
        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return false;
        }



        String query = "INSERT INTO noleggi(id, codice, orarioInizio, orarioFine) VALUES ( ?, ?, ?, ?)";

        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, id);
            statement.setString(2, codice);
            statement.setInt(3, orarioInizio);
            statement.setInt(4, orarioFine);
            statement.executeUpdate();




        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return false;
        }


        return true;

    }

    public String selectVeicolo(String codiceVeicolo) {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM veicoli WHERE codice = ?";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, codiceVeicolo);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("codice") + "\t";
                result += rs.getDouble("livelloBatteriaPercentuale") + "\t";
                result += rs.getString("stato") + "\t";
                result += rs.getInt("marce") + "\n";
                result += rs.getDouble("tariffa") + "\n";
                result += rs.getBoolean("haCestino") + "\n";
                result += rs.getDouble("velocitaMassima") + "\n";
                result += rs.getBoolean("limitatoInZonaPedonale") + "\n";
                result += rs.getString("tipo") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

    public String selectUtente(String idUtente) {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM utenti WHERE id = ?";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, idUtente);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("id") + "\t";
                result += rs.getString("nome") + "\t";
                result += rs.getString("email") + "\t";
                result += rs.getString("codiceFiscale") + "\n";
                result += rs.getDouble("creditoInEuro") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

    public String selectNoleggio(String idUtente, String codiceVeicolo) {
        String result = "";

        //Controlliamo che il database sia ancora collegato
        try {
            if (connection == null || !connection.isValid(5)) {
                System.err.println("Connection is null or invalid");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Connection is null or invalid");
            return null;
        }

        String query = "SELECT * FROM noleggi WHERE id = ? AND codice = ?";
        try {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, idUtente);
            statement.setString(2, codiceVeicolo);
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                result += rs.getString("utente") + "\t";
                result += rs.getString("veicolo") + "\t";
                result += rs.getInt("orarioInizio") + "\t";
                result += rs.getInt("orarioFine") + "\n";
            }


        } catch (SQLException e) {
            System.err.println("Error in query: " + query);
            return null;
        }

        return result;
    }

}
