package ma.app.dao;

/** Exception métier : le stock ne permet pas la vente demandée. */
public class StockInsuffisantException extends Exception {

    private final int stockDisponible;

    public StockInsuffisantException(int stockDisponible, int quantiteDemandee) {
        super("Stock insuffisant : " + stockDisponible + " disponible(s), " + quantiteDemandee + " demandé(s).");
        this.stockDisponible = stockDisponible;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }
}
