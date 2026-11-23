package eccezioni;

import java.sql.SQLException;

public class ErroreDatabaseException extends SQLException {
    public ErroreDatabaseException(String message) {
        super(message);
    }
}