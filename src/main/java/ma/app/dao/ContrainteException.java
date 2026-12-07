package ma.app.dao;

/** Violation d'une contrainte d'intégrité (ex. suppression d'un produit déjà vendu). */
public class ContrainteException extends DonneesException {

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}
