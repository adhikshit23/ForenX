package exceptions;

/** Preserves JDBC failures instead of presenting them as empty query results. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String operation, Throwable cause) {
        super(operation + ": " + cause.getMessage(), cause);
    }
}
