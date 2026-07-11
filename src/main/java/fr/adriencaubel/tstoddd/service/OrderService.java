package fr.adriencaubel.tstoddd.service;

import fr.adriencaubel.tstoddd.controller.dto.CreateOrderRequestModel;
import fr.adriencaubel.tstoddd.domain.Article;
import fr.adriencaubel.tstoddd.domain.ArticleForbiddenInRegion;
import fr.adriencaubel.tstoddd.domain.Client;
import fr.adriencaubel.tstoddd.domain.MinorClientCannotOrder;
import fr.adriencaubel.tstoddd.domain.Order;
import fr.adriencaubel.tstoddd.repository.ArticleRepository;
import fr.adriencaubel.tstoddd.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ArticleRepository articleRepository;
    private final ClientService clientService;
    private final ArticleService articleService;

    @Transactional
    public void createOrder(CreateOrderRequestModel requestModel) {
        // Règle 2 : Vérifier que le client existe
        if(!clientService.existsById(requestModel.clientId())) {
            throw new IllegalArgumentException("Client inconnu : " + requestModel.clientId());
        }

        Client client = clientService.findById(requestModel.clientId());

        // Récupérer l'article
        Article article = articleService.findById(requestModel.articleId());

        if (!client.isAdult()) {
            throw new MinorClientCannotOrder();
        }

        if (article.isForbiddenIn(client.getRegion())) {
            throw new ArticleForbiddenInRegion(client.getRegion());
        }

        // Règle 1+3 : Vérifier que l'article est disponible et décrémenter stock
        article.reserve(requestModel.quantity());

        // Créer la ligne de commande
        Order order = new Order(requestModel.clientId());
        order.addLine(article.getId(), requestModel.quantity());

        orderRepository.save(order);
        articleRepository.save(article);
    }
}
