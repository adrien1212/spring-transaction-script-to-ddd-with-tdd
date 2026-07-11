package fr.adriencaubel.tstoddd.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "articles")
@Getter
@Setter
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String label;

    @ManyToOne
    private MaterialState materialState;

    @Column(nullable = false)
    private int stock;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "article_forbidden_regions", joinColumns = @JoinColumn(name = "article_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "region", nullable = false)
    private Set<Region> forbiddenRegions = new HashSet<>();

    protected Article() {}

    public Article(String label, MaterialState materialState, int stock) {
        this.label = label;
        this.materialState = materialState;
        this.stock = stock;
    }

    public void reserve(int quantity) {
        if(quantity <= 0) {
            throw new InvalidOrderQuantityException(quantity);
        }

        if(this.stock - quantity < 0) {
            throw new InsufficientStock(quantity);
        }

        if(!materialState.isAvailable()) {
            throw new ArticleNoLongerAvailableException();
        }

        this.stock -= quantity;
    }

    public void forbidIn(Region region) {
        forbiddenRegions.add(region);
    }

    public boolean isForbiddenIn(Region region) {
        return forbiddenRegions.contains(region);
    }
}
