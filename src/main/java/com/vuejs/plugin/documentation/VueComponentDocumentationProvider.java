package com.vuejs.plugin.documentation;

import com.intellij.lang.documentation.DocumentationProviderEx;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.vuejs.plugin.metadata.ComponentExamplesProvider;
import com.vuejs.plugin.metadata.ComponentMetadataRegistry;
import com.vuejs.plugin.model.ComponentExample;
import com.vuejs.plugin.model.ComponentInfo;
import com.vuejs.plugin.model.ComponentLibrary;
import com.vuejs.plugin.model.ComponentProperty;
import com.vuejs.plugin.model.ComponentEvent;
import com.vuejs.plugin.model.ComponentSlot;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VueComponentDocumentationProvider extends DocumentationProviderEx {
    
    private static final Pattern COMPONENT_TAG_PATTERN = Pattern.compile("<(el-[a-z-]+|a-[a-z-]+)");
    private static final Pattern ATTRIBUTE_PATTERN = Pattern.compile(
        "(?:@|:|v-on:|v-bind:|#|v-slot:)?([a-zA-Z_][\\w-]*)(?:\\s*=)?"
    );
    
    private final ComponentMetadataRegistry metadataRegistry = ComponentMetadataRegistry.getInstance();
    private final ComponentExamplesProvider examplesProvider = ComponentExamplesProvider.getInstance();
    
    @Override
    public @Nullable String getQuickNavigateInfo(PsiElement element, PsiElement originalElement) {
        if (element == null) {
            return null;
        }
        
        PsiFile file = element.getContainingFile();
        if (file == null) {
            return null;
        }
        
        String fileName = file.getName();
        if (!fileName.endsWith(".vue") && 
            !fileName.endsWith(".js") && 
            !fileName.endsWith(".ts") &&
            !fileName.endsWith(".jsx") &&
            !fileName.endsWith(".tsx")) {
            return null;
        }
        
        int offset = element.getTextOffset();
        String fileText = file.getText();
        
        String componentName = findComponentAtOffset(fileText, offset);
        
        if (componentName != null) {
            ComponentInfo componentInfo = metadataRegistry.getComponentInfo(componentName);
            if (componentInfo != null) {
                return generateQuickInfo(componentInfo);
            }
        }
        
        return null;
    }
    
    private String generateQuickInfo(ComponentInfo componentInfo) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("<html><body style=\"font-family: Arial, sans-serif; font-size: 12px;\">");
        
        sb.append("<div style=\"font-weight: bold; font-size: 14px; color: #2c3e50; margin-bottom: 4px;\">");
        sb.append(componentInfo.getTagName());
        sb.append(" <span style=\"font-weight: normal; font-size: 11px; color: #7f8c8d;\">(");
        sb.append(componentInfo.getLibrary().getDisplayName());
        sb.append(")</span>");
        sb.append("</div>");
        
        sb.append("<div style=\"color: #34495e; margin-bottom: 8px;\">");
        sb.append(componentInfo.getDescription());
        sb.append("</div>");
        
        sb.append("<div style=\"border-top: 1px solid #ddd; padding-top: 6px; font-size: 11px; color: #7f8c8d;\">");
        
        if (!componentInfo.getProperties().isEmpty()) {
            long requiredCount = componentInfo.getProperties().stream()
                .filter(ComponentProperty::isRequired)
                .count();
            sb.append("<span>属性: </span><span style=\"color: #3498db;\">");
            sb.append(componentInfo.getProperties().size());
            sb.append("</span>");
            if (requiredCount > 0) {
                sb.append(" <span style=\"color: #e74c3c;\">(必需: ").append(requiredCount).append(")</span>");
            }
        }
        
        if (!componentInfo.getEvents().isEmpty()) {
            sb.append(" <span style=\"margin: 0 8px;\">|</span> ");
            sb.append("<span>事件: </span><span style=\"color: #2980b9;\">");
            sb.append(componentInfo.getEvents().size());
            sb.append("</span>");
        }
        
        if (!componentInfo.getSlots().isEmpty()) {
            sb.append(" <span style=\"margin: 0 8px;\">|</span> ");
            sb.append("<span>插槽: </span><span style=\"color: #27ae60;\">");
            sb.append(componentInfo.getSlots().size());
            sb.append("</span>");
        }
        
        List<ComponentExample> examples = examplesProvider.getExamples(componentInfo.getTagName());
        if (!examples.isEmpty()) {
            sb.append(" <span style=\"margin: 0 8px;\">|</span> ");
            sb.append("<span>示例: </span><span style=\"color: #f39c12;\">");
            sb.append(examples.size());
            sb.append("</span>");
        }
        
        sb.append("</div>");
        sb.append("</body></html>");
        
        return sb.toString();
    }
    
    @Override
    public @Nullable String generateDoc(PsiElement element, @Nullable PsiElement originalElement) {
        if (element == null) {
            return null;
        }
        
        PsiFile file = element.getContainingFile();
        if (file == null) {
            return null;
        }
        
        String fileName = file.getName();
        if (!fileName.endsWith(".vue") && 
            !fileName.endsWith(".js") && 
            !fileName.endsWith(".ts") &&
            !fileName.endsWith(".jsx") &&
            !fileName.endsWith(".tsx")) {
            return null;
        }
        
        int offset = element.getTextOffset();
        String fileText = file.getText();
        
        String componentName = findComponentAtOffset(fileText, offset);
        String attributeName = findAttributeAtOffset(fileText, offset);
        
        if (componentName != null) {
            return generateComponentDocumentation(componentName, attributeName);
        }
        
        return null;
    }
    
    private @Nullable String findComponentAtOffset(String text, int offset) {
        int tagStart = findPreviousTagStart(text, offset);
        if (tagStart == -1) {
            return null;
        }
        
        int endOfTagName = findEndOfTagName(text, tagStart + 1);
        if (endOfTagName <= tagStart + 1) {
            return null;
        }
        
        String tagName = text.substring(tagStart + 1, endOfTagName).trim();
        
        ComponentLibrary library = ComponentLibrary.fromComponentName(tagName).orElse(null);
        if (library == null) {
            return null;
        }
        
        return tagName;
    }
    
    private @Nullable String findAttributeAtOffset(String text, int offset) {
        int wordStart = offset;
        int wordEnd = offset;
        
        while (wordStart > 0 && isIdentifierChar(text.charAt(wordStart - 1))) {
            wordStart--;
        }
        
        while (wordEnd < text.length() && isIdentifierChar(text.charAt(wordEnd))) {
            wordEnd++;
        }
        
        if (wordStart >= wordEnd) {
            return null;
        }
        
        String word = text.substring(wordStart, wordEnd);
        
        int beforeStart = wordStart;
        while (beforeStart > 0 && 
               (text.charAt(beforeStart - 1) == '@' || 
                text.charAt(beforeStart - 1) == ':' ||
                text.charAt(beforeStart - 1) == '#')) {
            beforeStart--;
        }
        
        String prefix = text.substring(beforeStart, wordStart);
        if (!prefix.isEmpty()) {
            word = prefix + word;
        }
        
        return word;
    }
    
    private boolean isIdentifierChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '-' || ch == '_';
    }
    
    private int findPreviousTagStart(String text, int offset) {
        for (int i = Math.min(offset - 1, text.length() - 1); i >= 0; i--) {
            char ch = text.charAt(i);
            if (ch == '>') {
                return -1;
            }
            if (ch == '<') {
                if (i + 1 < text.length()) {
                    char nextChar = text.charAt(i + 1);
                    if (nextChar != '/' && nextChar != '!' && nextChar != '?') {
                        return i;
                    }
                }
            }
        }
        return -1;
    }
    
    private int findEndOfTagName(String text, int start) {
        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isWhitespace(ch) || ch == '>' || ch == '/') {
                return i;
            }
        }
        return text.length();
    }
    
    private @Nullable String generateComponentDocumentation(String componentName, String attributeName) {
        ComponentMetadataRegistry registry = ComponentMetadataRegistry.getInstance();
        ComponentInfo componentInfo = registry.getComponentInfo(componentName);
        
        if (componentInfo == null) {
            return null;
        }
        
        if (attributeName != null) {
            String attributeDoc = generateAttributeDocumentation(componentInfo, attributeName);
            if (attributeDoc != null) {
                return attributeDoc;
            }
        }
        
        return generateFullComponentDocumentation(componentInfo);
    }
    
    private @Nullable String generateAttributeDocumentation(ComponentInfo componentInfo, String attributeName) {
        String cleanAttributeName = attributeName;
        boolean isEvent = false;
        boolean isSlot = false;
        
        if (attributeName.startsWith("@")) {
            cleanAttributeName = attributeName.substring(1);
            isEvent = true;
        } else if (attributeName.startsWith("v-on:")) {
            cleanAttributeName = attributeName.substring(5);
            isEvent = true;
        } else if (attributeName.startsWith(":")) {
            cleanAttributeName = attributeName.substring(1);
        } else if (attributeName.startsWith("v-bind:")) {
            cleanAttributeName = attributeName.substring(7);
        } else if (attributeName.startsWith("#")) {
            cleanAttributeName = attributeName.substring(1);
            isSlot = true;
        } else if (attributeName.startsWith("v-slot:")) {
            cleanAttributeName = attributeName.substring(7);
            isSlot = true;
        }
        
        if (isEvent) {
            for (ComponentEvent event : componentInfo.getEvents()) {
                if (event.getName().equalsIgnoreCase(cleanAttributeName)) {
                    return generateEventDocumentation(componentInfo, event);
                }
            }
        }
        
        if (isSlot) {
            for (ComponentSlot slot : componentInfo.getSlots()) {
                if (slot.getName().equalsIgnoreCase(cleanAttributeName)) {
                    return generateSlotDocumentation(componentInfo, slot);
                }
            }
        }
        
        for (ComponentProperty property : componentInfo.getProperties()) {
            if (property.getName().equalsIgnoreCase(cleanAttributeName)) {
                return generatePropertyDocumentation(componentInfo, property);
            }
        }
        
        return null;
    }
    
    private String generatePropertyDocumentation(ComponentInfo componentInfo, ComponentProperty property) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("<html><body style=\"font-family: Arial, sans-serif; font-size: 12px; margin: 5px;\">");
        
        sb.append("<h2 style=\"margin: 0 0 5px 0; font-size: 14px; color: #2c3e50;\">");
        sb.append(componentInfo.getTagName()).append(" - ").append(property.getName());
        sb.append("</h2>");
        
        sb.append("<p style=\"margin: 3px 0; color: #7f8c8d; font-size: 11px;\">");
        sb.append(componentInfo.getLibrary().getDisplayName()).append(" 属性");
        sb.append("</p>");
        
        sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        
        sb.append("<table style=\"width: 100%; border-collapse: collapse; font-size: 12px;\">");
        
        sb.append("<tr><td style=\"padding: 3px 8px 3px 0; color: #7f8c8d; vertical-align: top;\">类型:</td>");
        sb.append("<td style=\"padding: 3px 0; color: #2c3e50; font-weight: bold;\">");
        sb.append(property.getType() != null ? property.getType() : "-");
        sb.append("</td></tr>");
        
        sb.append("<tr><td style=\"padding: 3px 8px 3px 0; color: #7f8c8d; vertical-align: top;\">默认值:</td>");
        sb.append("<td style=\"padding: 3px 0; color: #2c3e50;\">");
        sb.append(property.getDefaultValue() != null ? property.getDefaultValue() : "-");
        sb.append("</td></tr>");
        
        sb.append("<tr><td style=\"padding: 3px 8px 3px 0; color: #7f8c8d; vertical-align: top;\">必需:</td>");
        sb.append("<td style=\"padding: 3px 0; color: ").append(property.isRequired() ? "#e74c3c" : "#27ae60").append(";\">");
        sb.append(property.isRequired() ? "是" : "否");
        sb.append("</td></tr>");
        
        if (property.getPossibleValues() != null && !property.getPossibleValues().isEmpty()) {
            sb.append("<tr><td style=\"padding: 3px 8px 3px 0; color: #7f8c8d; vertical-align: top;\">可选值:</td>");
            sb.append("<td style=\"padding: 3px 0; color: #3498db;\">");
            sb.append(String.join(" | ", property.getPossibleValues()));
            sb.append("</td></tr>");
        }
        
        sb.append("</table>");
        
        sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        
        sb.append("<p style=\"margin: 5px 0; color: #2c3e50;\">");
        sb.append(property.getDescription());
        sb.append("</p>");
        
        if (componentInfo.getDocumentationUrl() != null) {
            sb.append("<p style=\"margin: 10px 0 0 0; font-size: 11px; color: #7f8c8d;\">");
            sb.append("详细文档: <a href=\"").append(componentInfo.getDocumentationUrl()).append("\" style=\"color: #3498db;\">");
            sb.append(componentInfo.getDocumentationUrl()).append("</a>");
            sb.append("</p>");
        }
        
        sb.append("</body></html>");
        
        return sb.toString();
    }
    
    private String generateEventDocumentation(ComponentInfo componentInfo, ComponentEvent event) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("<html><body style=\"font-family: Arial, sans-serif; font-size: 12px; margin: 5px;\">");
        
        sb.append("<h2 style=\"margin: 0 0 5px 0; font-size: 14px; color: #2c3e50;\">");
        sb.append(componentInfo.getTagName()).append(" - @").append(event.getName());
        sb.append("</h2>");
        
        sb.append("<p style=\"margin: 3px 0; color: #7f8c8d; font-size: 11px;\">");
        sb.append(componentInfo.getLibrary().getDisplayName()).append(" 事件");
        sb.append("</p>");
        
        sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        
        if (!event.getParameters().isEmpty()) {
            sb.append("<p style=\"margin: 3px 0; color: #7f8c8d;\">参数:</p>");
            sb.append("<ul style=\"margin: 5px 0 5px 20px; padding: 0; color: #3498db;\">");
            for (String param : event.getParameters()) {
                sb.append("<li>").append(param).append("</li>");
            }
            sb.append("</ul>");
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        }
        
        sb.append("<p style=\"margin: 5px 0; color: #2c3e50;\">");
        sb.append(event.getDescription());
        sb.append("</p>");
        
        if (componentInfo.getDocumentationUrl() != null) {
            sb.append("<p style=\"margin: 10px 0 0 0; font-size: 11px; color: #7f8c8d;\">");
            sb.append("详细文档: <a href=\"").append(componentInfo.getDocumentationUrl()).append("\" style=\"color: #3498db;\">");
            sb.append(componentInfo.getDocumentationUrl()).append("</a>");
            sb.append("</p>");
        }
        
        sb.append("</body></html>");
        
        return sb.toString();
    }
    
    private String generateSlotDocumentation(ComponentInfo componentInfo, ComponentSlot slot) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("<html><body style=\"font-family: Arial, sans-serif; font-size: 12px; margin: 5px;\">");
        
        sb.append("<h2 style=\"margin: 0 0 5px 0; font-size: 14px; color: #2c3e50;\">");
        sb.append(componentInfo.getTagName()).append(" - #").append(slot.getName());
        sb.append("</h2>");
        
        sb.append("<p style=\"margin: 3px 0; color: #7f8c8d; font-size: 11px;\">");
        sb.append(componentInfo.getLibrary().getDisplayName()).append(" 插槽");
        sb.append("</p>");
        
        sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        
        if (!slot.getParameters().isEmpty()) {
            sb.append("<p style=\"margin: 3px 0; color: #7f8c8d;\">作用域参数:</p>");
            sb.append("<ul style=\"margin: 5px 0 5px 20px; padding: 0; color: #27ae60;\">");
            for (String param : slot.getParameters()) {
                sb.append("<li>").append(param).append("</li>");
            }
            sb.append("</ul>");
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 8px 0;\"/>");
        }
        
        sb.append("<p style=\"margin: 5px 0; color: #2c3e50;\">");
        sb.append(slot.getDescription());
        sb.append("</p>");
        
        if (componentInfo.getDocumentationUrl() != null) {
            sb.append("<p style=\"margin: 10px 0 0 0; font-size: 11px; color: #7f8c8d;\">");
            sb.append("详细文档: <a href=\"").append(componentInfo.getDocumentationUrl()).append("\" style=\"color: #3498db;\">");
            sb.append(componentInfo.getDocumentationUrl()).append("</a>");
            sb.append("</p>");
        }
        
        sb.append("</body></html>");
        
        return sb.toString();
    }
    
    private String generateFullComponentDocumentation(ComponentInfo componentInfo) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("<html><body style=\"font-family: Arial, sans-serif; font-size: 12px; margin: 8px;\">");
        
        sb.append("<h1 style=\"margin: 0 0 8px 0; font-size: 16px; color: #2c3e50;\">");
        sb.append(componentInfo.getTagName());
        sb.append("</h1>");
        
        sb.append("<p style=\"margin: 3px 0; color: #7f8c8d; font-size: 11px;\">");
        sb.append(componentInfo.getLibrary().getDisplayName()).append(" 组件");
        sb.append("</p>");
        
        sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 10px 0;\"/>");
        
        sb.append("<p style=\"margin: 5px 0; color: #2c3e50; line-height: 1.4;\">");
        sb.append(componentInfo.getDescription());
        sb.append("</p>");
        
        if (!componentInfo.getProperties().isEmpty()) {
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 12px 0;\"/>");
            sb.append("<h3 style=\"margin: 0 0 8px 0; font-size: 13px; color: #2c3e50;\">属性</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse; font-size: 11px;\">");
            sb.append("<thead><tr style=\"background-color: #f5f5f5;\">");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">属性名</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">类型</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">默认</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">描述</th>");
            sb.append("</tr></thead><tbody>");
            
            for (ComponentProperty prop : componentInfo.getProperties()) {
                sb.append("<tr>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; font-weight: bold; color: ")
                    .append(prop.isRequired() ? "#e74c3c" : "#2c3e50").append(";\">")
                    .append(prop.getName()).append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; color: #3498db;\">")
                    .append(prop.getType() != null ? prop.getType() : "-").append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; color: #7f8c8d;\">")
                    .append(prop.getDefaultValue() != null ? prop.getDefaultValue() : "-").append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px;\">")
                    .append(prop.getDescription()).append("</td>");
                sb.append("</tr>");
            }
            
            sb.append("</tbody></table>");
        }
        
        if (!componentInfo.getEvents().isEmpty()) {
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 12px 0;\"/>");
            sb.append("<h3 style=\"margin: 0 0 8px 0; font-size: 13px; color: #2c3e50;\">事件</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse; font-size: 11px;\">");
            sb.append("<thead><tr style=\"background-color: #f5f5f5;\">");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">事件名</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">参数</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">描述</th>");
            sb.append("</tr></thead><tbody>");
            
            for (ComponentEvent event : componentInfo.getEvents()) {
                sb.append("<tr>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; font-weight: bold; color: #2980b9;\">@")
                    .append(event.getName()).append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; color: #3498db;\">")
                    .append(!event.getParameters().isEmpty() ? String.join(", ", event.getParameters()) : "-")
                    .append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px;\">")
                    .append(event.getDescription()).append("</td>");
                sb.append("</tr>");
            }
            
            sb.append("</tbody></table>");
        }
        
        if (!componentInfo.getSlots().isEmpty()) {
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 12px 0;\"/>");
            sb.append("<h3 style=\"margin: 0 0 8px 0; font-size: 13px; color: #2c3e50;\">插槽</h3>");
            sb.append("<table style=\"width: 100%; border-collapse: collapse; font-size: 11px;\">");
            sb.append("<thead><tr style=\"background-color: #f5f5f5;\">");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">插槽名</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">参数</th>");
            sb.append("<th style=\"border: 1px solid #ddd; padding: 4px 6px; text-align: left;\">描述</th>");
            sb.append("</tr></thead><tbody>");
            
            for (ComponentSlot slot : componentInfo.getSlots()) {
                sb.append("<tr>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; font-weight: bold; color: #27ae60;\">#")
                    .append(slot.getName()).append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px; color: #3498db;\">")
                    .append(!slot.getParameters().isEmpty() ? String.join(", ", slot.getParameters()) : "-")
                    .append("</td>");
                sb.append("<td style=\"border: 1px solid #ddd; padding: 4px 6px;\">")
                    .append(slot.getDescription()).append("</td>");
                sb.append("</tr>");
            }
            
            sb.append("</tbody></table>");
        }
        
        List<ComponentExample> examples = examplesProvider.getExamples(componentInfo.getTagName());
        if (!examples.isEmpty()) {
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 12px 0;\"/>");
            sb.append("<h3 style=\"margin: 0 0 8px 0; font-size: 13px; color: #2c3e50;\">");
            sb.append("使用示例 <span style=\"font-weight: normal; font-size: 11px; color: #7f8c8d;\">(");
            sb.append(examples.size()).append(" 个示例)</span></h3>");
            
            for (int i = 0; i < examples.size(); i++) {
                ComponentExample example = examples.get(i);
                
                sb.append("<div style=\"margin: 8px 0; padding: 10px; background-color: #fafafa; border: 1px solid #eaecef; border-radius: 4px;\">");
                
                sb.append("<div style=\"font-weight: bold; color: #2c3e50; margin-bottom: 6px; padding-bottom: 6px; border-bottom: 1px solid #eaecef;\">");
                sb.append("📝 ").append(example.getTitle());
                if (example.getDescription() != null && !example.getDescription().isEmpty()) {
                    sb.append(" <span style=\"font-weight: normal; font-size: 11px; color: #7f8c8d;\">");
                    sb.append(" - ").append(example.getDescription()).append("</span>");
                }
                sb.append("</div>");
                
                sb.append("<pre style=\"margin: 0; padding: 10px; background-color: #282c34; color: #abb2bf; border-radius: 4px; overflow-x: auto; font-size: 11px; line-height: 1.5; white-space: pre-wrap; word-break: break-all;\">");
                sb.append("<code>").append(escapeHtml(example.getCode())).append("</code>");
                sb.append("</pre>");
                
                sb.append("</div>");
            }
        }
        
        if (componentInfo.getDocumentationUrl() != null) {
            sb.append("<hr style=\"border: 0; border-top: 1px solid #ddd; margin: 12px 0;\"/>");
            sb.append("<p style=\"margin: 5px 0 0 0; font-size: 11px; color: #7f8c8d;\">");
            sb.append("官方文档: <a href=\"").append(componentInfo.getDocumentationUrl()).append("\" style=\"color: #3498db;\">");
            sb.append(componentInfo.getDocumentationUrl()).append("</a>");
            sb.append("</p>");
        }
        
        sb.append("</body></html>");
        
        return sb.toString();
    }
    
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#039;");
    }
    
    @Override
    public @Nullable PsiElement getCustomDocumentationElement(
        Editor editor, PsiFile file, @Nullable PsiElement contextElement, int targetOffset) {
        return contextElement;
    }
}
