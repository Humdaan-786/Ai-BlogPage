package com.AIproj.AiProj.dto;

import com.AIproj.AiProj.entity.Category;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ArticleResponse {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private Category category;
    private List<String> tags;
    private String authorUsername;
    private Long authorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
