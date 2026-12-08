package ma.app.dao;

/** Erreur d'accès aux données (enveloppe une SQLException). Non vérifiée. */
public class DonneesException extends RuntimeException {

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
