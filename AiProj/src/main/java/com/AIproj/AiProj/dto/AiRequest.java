package com.AIproj.AiProj.dto;

import lombok.Data;

@Data
public class AiRequest {
    private String content;
    private String title;
    private String action; // IMPROVE, SUMMARIZE, SUGGEST_TAGS, GRAMMAR, CONCISE, TITLE
}
