package com.AIproj.AiProj.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiResponse {
    private String result;
    private List<String> suggestedTags;
    private String action;
}
