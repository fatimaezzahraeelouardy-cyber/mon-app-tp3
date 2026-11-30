package ma.app.model;

public class ContrainteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ContrainteException(String message) {
        super(message);
    }

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}