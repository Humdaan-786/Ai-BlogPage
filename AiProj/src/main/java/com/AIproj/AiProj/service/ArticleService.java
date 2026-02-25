package com.AIproj.AiProj.service;

import com.AIproj.AiProj.dto.*;
import com.AIproj.AiProj.entity.Article;
import com.AIproj.AiProj.entity.Category;
import com.AIproj.AiProj.entity.User;
import com.AIproj.AiProj.repository.ArticleRepository;
import com.AIproj.AiProj.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    public ArticleService(ArticleRepository articleRepository,
            UserRepository userRepository) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
    }

    // ─── Create ───────────────────────────────────────────────────────────────

    public ArticleResponse createArticle(ArticleRequest request, String authorEmail) {
        User author = findUserByEmail(authorEmail);

        Article article = Article.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .tags(request.getTags() != null ? request.getTags() : List.of())
                .author(author)
                .build();

        return toResponse(articleRepository.save(article));
    }

    // ─── Read ─────────────────────────────────────────────────────────────────

    public List<ArticleResponse> getAllArticles(String keyword, String categoryStr) {
        Category category = null;
        if (categoryStr != null && !categoryStr.isBlank()) {
            try {
                category = Category.valueOf(categoryStr.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }

        return articleRepository.searchArticles(
                (keyword != null && keyword.isBlank()) ? null : keyword,
                category).stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ArticleResponse getArticleById(Long id) {
        return toResponse(findArticleById(id));
    }

    public List<ArticleResponse> getMyArticles(String authorEmail) {
        User author = findUserByEmail(authorEmail);
        return articleRepository.findByAuthorId(author.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    public ArticleResponse updateArticle(Long id, ArticleRequest request, String requesterEmail) {
        Article article = findArticleById(id);
        assertOwner(article, requesterEmail);

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setCategory(request.getCategory());
        if (request.getTags() != null) {
            article.setTags(request.getTags());
        }

        return toResponse(articleRepository.save(article));
    }

    // ─── Delete ───────────────────────────────────────────────────────────────

    public void deleteArticle(Long id, String requesterEmail) {
        Article article = findArticleById(id);
        assertOwner(article, requesterEmail);
        articleRepository.delete(article);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Article findArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }

    private void assertOwner(Article article, String requesterEmail) {
        if (!article.getAuthor().getEmail().equals(requesterEmail)) {
            throw new RuntimeException("You are not authorized to modify this article");
        }
    }

    public ArticleResponse toResponse(Article article) {
        return ArticleResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .summary(article.getSummary())
                .category(article.getCategory())
                .tags(article.getTags())
                .authorUsername(article.getAuthor().getUsername())
                .authorId(article.getAuthor().getId())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }
}
