package com.clothes.catalogue.repository;

import com.clothes.catalogue.model.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;


@Repository
public interface ProductRepository extends CrudRepository<Product, Integer> {

    @Query("""
                SELECT p FROM Product p
                WHERE (:title IS NULL OR p.title LIKE :title)
                  AND (:categories IS NULL OR p.category.id IN :categories)
            """)
    List<Product> findFilteredByCategories(
            @Param("title") String title,
            @Param("categories") List<Integer> categories
    );

    @Query(
            value = "SELECT * FROM catalogue.products WHERE title ILIKE :productFilter",
            nativeQuery = true
    )
    Iterable<Product> findAllByTitleLikeIgnoreCase(@Param("productFilter") String productFilter);

    @Query(
            value = """
                    SELECT * FROM catalogue.products
                    WHERE (:productFilter IS NULL OR title ILIKE CONCAT('%', :productFilter, '%'))
                      AND (:categoryFilter IS NULL OR category_id = :categoryFilter)
                    """,
            nativeQuery = true
    )
    List<Product> findFiltered(@Param("productFilter") String productFilter, @Param("categoryFilter") Integer categoryFilter);

    List<Product> findProductByCategoryIdIn(Set<Integer> categoryIds);
}
