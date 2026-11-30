package com.gabriel.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "external_product_reference", uniqueConstraints = @UniqueConstraint(
        name = "uq_external_product",
        columnNames = {"provider", "external_product_id"}
))
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalProduct extends CreatedAt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String provider;

    @Column(name = "external_product_id", nullable = false, length = 120)
    private String externalProductId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "source_price", precision = 12, scale = 2)
    private BigDecimal sourcePrice;

    @Column(name = "last_synced_at")
    private OffsetDateTime lastSyncedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public void update(String provider, String externalProductId, String title, String description,
                       String imageUrl, BigDecimal sourcePrice, Category category) {
        this.provider = provider;
        this.externalProductId = externalProductId;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.sourcePrice = sourcePrice;
        this.category = category;
        this.lastSyncedAt = OffsetDateTime.now();
    }
}
