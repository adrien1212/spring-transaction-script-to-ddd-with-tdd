package fr.adriencaubel.tstoddd.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderPolicyTest {

    private final OrderPolicy orderPolicy = new OrderPolicy();

    @Test
    void should_reject_order_when_client_is_minor() {
        Client client = new Client("Tom", LocalDate.now().minusYears(17), Region.FRANCE);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 10);

        assertThrows(
                MinorClientCannotOrder.class,
                () -> orderPolicy.checkThatClientCanOrder(article, client)
        );
    }

    @Test
    void should_reject_order_when_article_is_forbidden_in_client_region() {
        Client client = new Client("Jane", LocalDate.now().minusYears(25), Region.CORSE);
        Article article = new Article("produit reglemente", new MaterialState("AVAILABLE"), 10);
        article.forbidIn(Region.CORSE);

        assertThrows(
                ArticleForbiddenInRegion.class,
                () -> orderPolicy.checkThatClientCanOrder(article, client)
        );
    }

    @Test
    void should_allow_order_when_client_is_adult_and_article_is_allowed_in_region() {
        Client client = new Client("Jane", LocalDate.now().minusYears(25), Region.FRANCE);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 10);

        assertDoesNotThrow(
                () -> orderPolicy.checkThatClientCanOrder(article, client)
        );
    }
}