package fr.adriencaubel.tstoddd.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ArticleTest {
    @Test
    public void should_reject_a_reservation_when_stock_is_insufficient() {
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 5);

        Assertions.assertThrows(
                InsufficientStock.class,
                () -> article.reserve(10)
        );
    }

    @Test
    public void should_reject_a_reservation_when_stock_is_zero() {
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 5);

        Assertions.assertThrows(
                InvalidOrderQuantityException.class,
                () -> article.reserve(0)
        );
    }

    @Test
    public void should_reject_a_reservation_when_materiel_not_available() {
        Article article = new Article("pelle", new MaterialState("OUTOFSTOCK"), 5);

        Assertions.assertThrows(
                ArticleNoLongerAvailableException.class,
                () -> article.reserve(1)
        );
    }

    @Test
    public void should_decrease_stock_when_article_is_reserved() {
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 5);

        article.reserve(1);

        Assertions.assertEquals(4, article.getStock());
    }
}
