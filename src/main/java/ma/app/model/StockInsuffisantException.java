package ma.app.model;

public class StockInsuffisantException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public StockInsuffisantException(String message) {
        super(message);
    }
}