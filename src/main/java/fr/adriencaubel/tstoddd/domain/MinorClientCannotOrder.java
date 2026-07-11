package fr.adriencaubel.tstoddd.domain;

public class MinorClientCannotOrder extends RuntimeException {
    public MinorClientCannotOrder() {
        super("Un client mineur ne peut pas commander");
    }
}
