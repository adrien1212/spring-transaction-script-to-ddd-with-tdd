package fr.adriencaubel.tstoddd.domain;

public class ArticleNoLongerAvailableException extends RuntimeException {
    public ArticleNoLongerAvailableException() {
        super("Article non disponible à la vente");
    }
}
