package com.AIproj.AiProj.repository;

import com.AIproj.AiProj.entity.Article;
import com.AIproj.AiProj.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByAuthorId(Long authorId);

    List<Article> findByCategory(Category category);

    @Query("SELECT DISTINCT a FROM Article a LEFT JOIN a.tags t WHERE " +
            "(:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%',:keyword,'%')) " +
            "OR LOWER(a.content) LIKE LOWER(CONCAT('%',:keyword,'%')) " +
            "OR LOWER(t) LIKE LOWER(CONCAT('%',:keyword,'%'))) " +
            "AND (:category IS NULL OR a.category = :category)")
    List<Article> searchArticles(@Param("keyword") String keyword,
            @Param("category") Category category);
}
