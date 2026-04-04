package com.clothes.feedback.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Objects;
import java.util.UUID;

@Document(collection = "product-reviews")
public class ProductReview {

    @Id
    private UUID id;

    private String userId;
    private Integer productId;
    private Integer rating;
    private String review;

    public ProductReview() {
    }

    public ProductReview(UUID id, String userId, Integer productId, Integer rating, String review) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.rating = rating;
        this.review = review;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ProductReview that = (ProductReview) o;
        return Objects.equals(id, that.id)
                && Objects.equals(userId, that.userId)
                && Objects.equals(productId, that.productId)
                && Objects.equals(rating, that.rating)
                && Objects.equals(review, that.review);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, productId, rating, review);
    }

    @Override
    public String toString() {
        return "ProductReview{"
                + "id=" + id
                + ", userId='" + userId + '\''
                + ", productId=" + productId
                + ", rating=" + rating
                + ", review='" + review + '\''
                + '}';
    }
}
