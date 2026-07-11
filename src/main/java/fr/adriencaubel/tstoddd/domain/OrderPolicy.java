package fr.adriencaubel.tstoddd.domain;

import org.springframework.stereotype.Component;

@Component
public class OrderPolicy {
    public void checkThatClientCanOrder(Article article, Client client) {
        if (!client.isAdult()) {
            throw new MinorClientCannotOrder();
        }

        if (article.isForbiddenIn(client.getRegion())) {
            throw new ArticleForbiddenInRegion(client.getRegion());
        }
    }
}
