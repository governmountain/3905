package com.vuejs.plugin.model;

import java.util.*;

public class ComponentExample {
    private final String title;
    private final String description;
    private final String code;
    private final String language;
    private final List<String> tags;
    
    public ComponentExample(String title, String description, String code) {
        this(title, description, code, "vue", Collections.emptyList());
    }
    
    public ComponentExample(String title, String description, String code, 
                            String language, List<String> tags) {
        this.title = title;
        this.description = description;
        this.code = code;
        this.language = language != null ? language : "vue";
        this.tags = tags != null ? tags : Collections.emptyList();
    }
    
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCode() { return code; }
    public String getLanguage() { return language; }
    public List<String> getTags() { return tags; }
    
    public static ComponentExample basicUsage(String code) {
        return new ComponentExample(
            "基础用法",
            "最基本的使用方式",
            code
        );
    }
    
    public static ComponentExample withTitle(String title, String code) {
        return new ComponentExample(
            title,
            "",
            code
        );
    }
    
    public static ComponentExample advanced(String title, String description, String code) {
        return new ComponentExample(
            title,
            description,
            code,
            "vue",
            Collections.singletonList("advanced")
        );
    }
}
