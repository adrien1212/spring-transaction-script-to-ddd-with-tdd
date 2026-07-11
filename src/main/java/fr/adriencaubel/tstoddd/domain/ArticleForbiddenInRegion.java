package fr.adriencaubel.tstoddd.domain;

public class ArticleForbiddenInRegion extends RuntimeException {
    public ArticleForbiddenInRegion(Region region) {
        super("Article interdit dans la region : " + region);
    }
}
