package com.clothes.feedback.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Objects;
import java.util.UUID;

@Document(collection = "favorite-products")
public class FavoriteProduct {

    @Id
    private UUID id;
    private Integer productId;
    private String userId;

    public FavoriteProduct() {
    }

    public FavoriteProduct(UUID id, Integer productId, String userId) {
        this.id = id;
        this.productId = productId;
        this.userId = userId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FavoriteProduct that = (FavoriteProduct) o;
        return Objects.equals(id, that.id)
                && Objects.equals(productId, that.productId)
                && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, userId);
    }

    @Override
    public String toString() {
        return "FavoriteProduct{"
                + "id=" + id
                + ", productId=" + productId
                + ", userId='" + userId + '\''
                + '}';
    }
}
