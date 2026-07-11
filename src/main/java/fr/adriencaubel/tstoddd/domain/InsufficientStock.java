package fr.adriencaubel.tstoddd.domain;

public class InsufficientStock extends RuntimeException {
    public InsufficientStock(int quantity) {
        super("Stock insuffisant pour en réserver " + quantity);
    }
}
