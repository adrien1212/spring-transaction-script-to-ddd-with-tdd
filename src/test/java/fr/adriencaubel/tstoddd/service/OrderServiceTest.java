package fr.adriencaubel.tstoddd.service;

import fr.adriencaubel.tstoddd.controller.dto.CreateOrderRequestModel;
import fr.adriencaubel.tstoddd.domain.*;
import fr.adriencaubel.tstoddd.repository.ArticleRepository;
import fr.adriencaubel.tstoddd.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class OrderServiceTest {
    private final ArticleRepository articleRepository = mock(ArticleRepository.class);
    private final OrderRepository orderRepository = mock(OrderRepository.class);
    private final ClientService clientService = mock(ClientService.class);
    private final ArticleService articleService = mock(ArticleService.class);
    private final OrderService orderService = new OrderService(orderRepository, articleRepository, clientService, articleService);
    private final Client adultClient = new Client("Jane", LocalDate.now().minusYears(25), Region.FRANCE);

    @Test
    void should_throw_when_client_is_unknown() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        when(clientService.existsById(99L)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals("Client inconnu : 99", exception.getMessage());
        verify(articleService, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void should_throw_when_article_is_not_available() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Article article = new Article("pelle", new MaterialState("OUTOFSTOCK"), 10);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);

        ArticleNoLongerAvailableException exception = assertThrows(
                ArticleNoLongerAvailableException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(10, article.getStock());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void should_throw_when_stock_is_insufficient() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 4, 99L);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 3);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);

        InsufficientStock exception = assertThrows(
                InsufficientStock.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(3, article.getStock());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void should_create_order_and_decrease_stock_when_request_is_valid() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 5);
        article.setId(10L);
        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(request);

        assertEquals(3, article.getStock());
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleRepository).save(articleCaptor.capture());

        Order savedOrder = assertInstanceOf(Order.class, orderCaptor.getValue());
        assertEquals(99L, savedOrder.getClientId());
        assertEquals(1, savedOrder.getLines().size());
        assertEquals(10L, savedOrder.getLines().get(0).getArticleId());
        assertEquals(2, savedOrder.getLines().get(0).getQuantity());

        Article savedArticle = assertInstanceOf(Article.class, articleCaptor.getValue());
        assertEquals(3, savedArticle.getStock());
    }

    @Test
    void should_persist_order_and_article_when_order_is_created() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 5);
        article.setId(10L);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);

        orderService.createOrder(request);

        verify(orderRepository).save(any(Order.class));
        verify(articleRepository).save(article);
    }

    @Test
    void should_reject_order_when_client_is_minor() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Client minorClient = new Client("Tom", LocalDate.now().minusYears(17), Region.FRANCE);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 10);
        article.setId(10L);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(minorClient);
        when(articleService.findById(10L)).thenReturn(article);

        assertThrows(
                MinorClientCannotOrder.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepository, never()).save(any());
        verify(articleRepository, never()).save(any());
    }

    @Test
    void should_reject_order_when_article_is_forbidden_in_client_region() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Client adultClient = new Client("Jane", LocalDate.now().minusYears(25), Region.CORSE);
        Article article = new Article("produit reglemente", new MaterialState("AVAILABLE"), 10);
        article.setId(10L);
        article.forbidIn(Region.CORSE);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);

        assertThrows(
                ArticleForbiddenInRegion.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepository, never()).save(any());
        verify(articleRepository, never()).save(any());
    }

    @Test
    void should_create_order_when_client_is_adult_and_article_is_allowed_in_region() {
        CreateOrderRequestModel request = new CreateOrderRequestModel(10L, 2, 99L);
        Client adultClient = new Client("Jane", LocalDate.now().minusYears(25), Region.FRANCE);
        Article article = new Article("pelle", new MaterialState("AVAILABLE"), 10);
        article.setId(10L);

        when(clientService.existsById(99L)).thenReturn(true);
        when(clientService.findById(99L)).thenReturn(adultClient);
        when(articleService.findById(10L)).thenReturn(article);

        orderService.createOrder(request);

        verify(orderRepository).save(any(Order.class));
        verify(articleRepository).save(article);
    }
}
