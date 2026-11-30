package ma.app.model;

public class DonneesException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}