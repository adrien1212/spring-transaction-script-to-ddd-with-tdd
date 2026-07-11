package fr.adriencaubel.tstoddd.domain;

public class InvalidOrderQuantityException extends RuntimeException {
    public InvalidOrderQuantityException(int quantity) { super("La quantité doit être strictement positive : " + quantity); }
}
