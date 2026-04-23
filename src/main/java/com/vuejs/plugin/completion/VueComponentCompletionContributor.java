package com.vuejs.plugin.completion;

import com.intellij.codeInsight.completion.*;
import com.intellij.codeInsight.lookup.LookupElement;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.openapi.project.Project;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import com.vuejs.plugin.detection.ComponentLibraryDetector;
import com.vuejs.plugin.metadata.ComponentMetadataRegistry;
import com.vuejs.plugin.model.*;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.util.*;

public class VueComponentCompletionContributor extends CompletionContributor {
    
    private static final String ELEMENT_PLUS_ICON = "ep";
    private static final String ELEMENT_UI_ICON = "el";
    private static final String ANTD_ICON = "ant";
    
    public VueComponentCompletionContributor() {
        extend(CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            new VueComponentCompletionProvider());
    }
    
    private static class VueComponentCompletionProvider extends CompletionProvider<CompletionParameters> {
        
        private final ComponentMetadataRegistry metadataRegistry = ComponentMetadataRegistry.getInstance();
        
        @Override
        protected void addCompletions(
            @NotNull CompletionParameters parameters,
            @NotNull ProcessingContext context,
            @NotNull CompletionResultSet result) {
            
            Project project = parameters.getPosition().getProject();
            ComponentLibraryDetector detector = project.getComponent(ComponentLibraryDetector.class);
            
            if (detector == null) {
                return;
            }
            
            Set<ComponentLibrary> detectedLibraries = detector.getDetectedLibraries();
            if (detectedLibraries.isEmpty()) {
                detectedLibraries = EnumSet.allOf(ComponentLibrary.class);
            }
            
            String prefix = getPrefix(parameters);
            int contextType = analyzeContext(parameters);
            
            switch (contextType) {
                case CONTEXT_TAG_START:
                    addComponentTagCompletions(result, detectedLibraries, prefix);
                    break;
                    
                case CONTEXT_ATTRIBUTE_NAME:
                    addAttributeCompletions(result, parameters, detectedLibraries, prefix);
                    break;
                    
                case CONTEXT_ATTRIBUTE_VALUE:
                    addAttributeValueCompletions(result, parameters, prefix);
                    break;
                    
                case CONTEXT_SLOT:
                    addSlotCompletions(result, parameters, prefix);
                    break;
                    
                default:
                    addDefaultCompletions(result, detectedLibraries, prefix);
            }
        }
        
        private String getPrefix(CompletionParameters parameters) {
            return CompletionUtil.findIdentifierPrefix(
                parameters.getPosition().getContainingFile(),
                parameters.getOffset(),
                CompletionUtil.DUMMY_IDENTIFIER_TRIMMED,
                com.intellij.codeInsight.completion.CompletionUtil.DUMMY_IDENTIFIER
            );
        }
        
        private int analyzeContext(CompletionParameters parameters) {
            String text = parameters.getPosition().getText();
            String fileText = parameters.getPosition().getContainingFile().getText();
            int offset = parameters.getOffset();
            
            if (isInsideStartTag(fileText, offset) && !isInsideAttribute(fileText, offset)) {
                return CONTEXT_TAG_START;
            }
            
            if (isInsideAttributeName(fileText, offset)) {
                return CONTEXT_ATTRIBUTE_NAME;
            }
            
            if (isInsideAttributeValue(fileText, offset)) {
                return CONTEXT_ATTRIBUTE_VALUE;
            }
            
            if (isInsideSlotDirective(fileText, offset)) {
                return CONTEXT_SLOT;
            }
            
            return CONTEXT_DEFAULT;
        }
        
        private static final int CONTEXT_DEFAULT = 0;
        private static final int CONTEXT_TAG_START = 1;
        private static final int CONTEXT_ATTRIBUTE_NAME = 2;
        private static final int CONTEXT_ATTRIBUTE_VALUE = 3;
        private static final int CONTEXT_SLOT = 4;
        
        private boolean isInsideStartTag(String text, int offset) {
            int lastLessThan = -1;
            for (int i = Math.min(offset - 1, text.length() - 1); i >= 0; i--) {
                if (text.charAt(i) == '>') {
                    return false;
                }
                if (text.charAt(i) == '<') {
                    lastLessThan = i;
                    break;
                }
            }
            
            if (lastLessThan == -1) {
                return false;
            }
            
            if (lastLessThan + 1 < text.length()) {
                char nextChar = text.charAt(lastLessThan + 1);
                return nextChar != '/' && nextChar != '!' && nextChar != '?';
            }
            
            return false;
        }
        
        private boolean isInsideAttribute(String text, int offset) {
            int equalSignCount = 0;
            int quoteCount = 0;
            
            for (int i = findTagStart(text, offset); i < offset && i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch == '=') equalSignCount++;
                if (ch == '"' || ch == '\'') quoteCount++;
            }
            
            return equalSignCount > 0;
        }
        
        private boolean isInsideAttributeName(String text, int offset) {
            int tagStart = findTagStart(text, offset);
            if (tagStart == -1) return false;
            
            int equalSignPos = -1;
            for (int i = tagStart; i < offset && i < text.length(); i++) {
                if (text.charAt(i) == '=') {
                    equalSignPos = i;
                }
            }
            
            if (equalSignPos == -1) {
                return true;
            }
            
            int quoteCount = 0;
            for (int i = equalSignPos; i < offset && i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch == '"' || ch == '\'') quoteCount++;
            }
            
            return quoteCount % 2 == 0;
        }
        
        private boolean isInsideAttributeValue(String text, int offset) {
            int tagStart = findTagStart(text, offset);
            if (tagStart == -1) return false;
            
            int quoteCount = 0;
            for (int i = tagStart; i < offset && i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch == '"' || ch == '\'') quoteCount++;
            }
            
            return quoteCount % 2 == 1;
        }
        
        private boolean isInsideSlotDirective(String text, int offset) {
            int start = Math.max(0, offset - 50);
            String surroundingText = text.substring(start, Math.min(offset, text.length()));
            
            return surroundingText.contains("v-slot") ||
                   surroundingText.contains("#");
        }
        
        private int findTagStart(String text, int offset) {
            for (int i = Math.min(offset - 1, text.length() - 1); i >= 0; i--) {
                if (text.charAt(i) == '>') {
                    return -1;
                }
                if (text.charAt(i) == '<') {
                    return i;
                }
            }
            return -1;
        }
        
        private void addComponentTagCompletions(
            CompletionResultSet result,
            Set<ComponentLibrary> libraries,
            String prefix) {
            
            for (ComponentLibrary library : libraries) {
                Set<String> componentNames = metadataRegistry.getComponentNamesForLibrary(library);
                
                for (String tagName : componentNames) {
                    ComponentInfo componentInfo = metadataRegistry.getComponentInfo(tagName);
                    if (componentInfo == null) continue;
                    
                    if (!prefix.isEmpty() && !tagName.toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createComponentLookupElement(componentInfo);
                    result.addElement(element);
                }
            }
        }
        
        private LookupElement createComponentLookupElement(ComponentInfo componentInfo) {
            String tagName = componentInfo.getTagName();
            String libraryName = componentInfo.getLibrary().getDisplayName();
            
            LookupElementBuilder builder = LookupElementBuilder.create(tagName)
                .withLookupString(tagName)
                .withTypeText(libraryName, true)
                .withTailText(" " + componentInfo.getDescription())
                .withCaseSensitivity(false)
                .withInsertHandler((context, item) -> {
                    int offset = context.getTailOffset();
                    if (offset < context.getDocument().getTextLength() &&
                        context.getDocument().getCharsSequence().charAt(offset) == '>') {
                        return;
                    }
                    
                    String currentChar = offset < context.getDocument().getTextLength() ?
                        String.valueOf(context.getDocument().getCharsSequence().charAt(offset)) : "";
                    
                    if (!currentChar.equals(">")) {
                        context.getDocument().insertString(offset, ">");
                        context.getEditor().getCaretModel().moveToOffset(offset);
                    }
                });
            
            return builder;
        }
        
        private void addAttributeCompletions(
            CompletionResultSet result,
            CompletionParameters parameters,
            Set<ComponentLibrary> libraries,
            String prefix) {
            
            String currentComponent = findCurrentComponentName(parameters);
            if (currentComponent == null) {
                return;
            }
            
            ComponentInfo componentInfo = metadataRegistry.getComponentInfo(currentComponent);
            if (componentInfo == null) {
                return;
            }
            
            boolean isEventPrefix = prefix.startsWith("@") || prefix.startsWith("v-on:");
            boolean isSlotPrefix = prefix.startsWith("#") || prefix.startsWith("v-slot:");
            boolean isBindPrefix = prefix.startsWith(":") || prefix.startsWith("v-bind:");
            
            if (isEventPrefix) {
                String eventPrefix = prefix.startsWith("@") ? "@" : "v-on:";
                String actualPrefix = prefix.substring(eventPrefix.length());
                
                for (ComponentEvent event : componentInfo.getEvents()) {
                    if (!actualPrefix.isEmpty() && 
                        !event.getName().toLowerCase().startsWith(actualPrefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createEventLookupElement(event, eventPrefix);
                    result.addElement(element);
                }
            } else if (isSlotPrefix) {
                String slotPrefix = prefix.startsWith("#") ? "#" : "v-slot:";
                String actualPrefix = prefix.substring(slotPrefix.length());
                
                for (ComponentSlot slot : componentInfo.getSlots()) {
                    if (!actualPrefix.isEmpty() && 
                        !slot.getName().toLowerCase().startsWith(actualPrefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createSlotLookupElement(slot, slotPrefix);
                    result.addElement(element);
                }
            } else {
                for (ComponentProperty property : componentInfo.getProperties()) {
                    if (!prefix.isEmpty() && 
                        !property.getName().toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createPropertyLookupElement(property);
                    result.addElement(element);
                }
                
                for (ComponentEvent event : componentInfo.getEvents()) {
                    String eventLookup = "@" + event.getName();
                    if (!prefix.isEmpty() && !eventLookup.toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createEventLookupElement(event, "@");
                    result.addElement(element);
                }
                
                for (ComponentSlot slot : componentInfo.getSlots()) {
                    String slotLookup = "#" + slot.getName();
                    if (!prefix.isEmpty() && !slotLookup.toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createSlotLookupElement(slot, "#");
                    result.addElement(element);
                }
            }
        }
        
        private LookupElement createPropertyLookupElement(ComponentProperty property) {
            LookupElementBuilder builder = LookupElementBuilder.create(property.getName())
                .withLookupString(property.getName())
                .withTypeText(property.getType(), true)
                .withTailText(" " + property.getDescription())
                .withCaseSensitivity(false)
                .withBoldness(property.isRequired())
                .withInsertHandler((context, item) -> {
                    int offset = context.getTailOffset();
                    String currentText = context.getDocument().getText();
                    
                    if (offset + 1 < currentText.length() && currentText.charAt(offset) != '=') {
                        context.getDocument().insertString(offset, "=\"\"");
                        context.getEditor().getCaretModel().moveToOffset(offset + 2);
                    }
                });
            
            if (property.getPossibleValues() != null && !property.getPossibleValues().isEmpty()) {
                builder = builder.withTailText(
                    " (" + String.join(" | ", property.getPossibleValues()) + ")"
                );
            }
            
            if (property.getDefaultValue() != null && !property.getDefaultValue().isEmpty()) {
                builder = builder.withTypeText(
                    property.getType() + " = " + property.getDefaultValue(),
                    true
                );
            }
            
            return builder;
        }
        
        private LookupElement createEventLookupElement(ComponentEvent event, String prefix) {
            String lookupName = prefix + event.getName();
            
            LookupElementBuilder builder = LookupElementBuilder.create(lookupName)
                .withLookupString(lookupName)
                .withTypeText("Event", true)
                .withTailText(" " + event.getDescription())
                .withCaseSensitivity(false)
                .withInsertHandler((context, item) -> {
                    int offset = context.getTailOffset();
                    String currentText = context.getDocument().getText();
                    
                    if (offset + 1 < currentText.length() && currentText.charAt(offset) != '=') {
                        context.getDocument().insertString(offset, "=\"\"");
                        context.getEditor().getCaretModel().moveToOffset(offset + 2);
                    }
                });
            
            if (!event.getParameters().isEmpty()) {
                builder = builder.withTailText(
                    " (" + String.join(", ", event.getParameters()) + ")"
                );
            }
            
            return builder;
        }
        
        private LookupElement createSlotLookupElement(ComponentSlot slot, String prefix) {
            String lookupName = prefix + slot.getName();
            
            LookupElementBuilder builder = LookupElementBuilder.create(lookupName)
                .withLookupString(lookupName)
                .withTypeText("Slot", true)
                .withTailText(" " + slot.getDescription())
                .withCaseSensitivity(false)
                .withInsertHandler((context, item) -> {
                    int offset = context.getTailOffset();
                    String currentText = context.getDocument().getText();
                    
                    if (offset + 1 < currentText.length() && currentText.charAt(offset) != '>') {
                        context.getDocument().insertString(offset, ">");
                        context.getEditor().getCaretModel().moveToOffset(offset + 1);
                    }
                });
            
            if (!slot.getParameters().isEmpty()) {
                builder = builder.withTailText(
                    " (" + String.join(", ", slot.getParameters()) + ")"
                );
            }
            
            return builder;
        }
        
        private void addAttributeValueCompletions(
            CompletionResultSet result,
            CompletionParameters parameters,
            String prefix) {
            
            String currentComponent = findCurrentComponentName(parameters);
            String attributeName = findCurrentAttributeName(parameters);
            
            if (currentComponent == null || attributeName == null) {
                return;
            }
            
            ComponentInfo componentInfo = metadataRegistry.getComponentInfo(currentComponent);
            if (componentInfo == null) {
                return;
            }
            
            for (ComponentProperty property : componentInfo.getProperties()) {
                if (!property.getName().equalsIgnoreCase(attributeName)) {
                    continue;
                }
                
                List<String> possibleValues = property.getPossibleValues();
                if (possibleValues == null || possibleValues.isEmpty()) {
                    continue;
                }
                
                for (String value : possibleValues) {
                    if (!prefix.isEmpty() && !value.toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = LookupElementBuilder.create(value)
                        .withLookupString(value)
                        .withTypeText("Value", true)
                        .withCaseSensitivity(false);
                    
                    result.addElement(element);
                }
            }
        }
        
        private void addSlotCompletions(
            CompletionResultSet result,
            CompletionParameters parameters,
            String prefix) {
            
            String currentComponent = findCurrentComponentName(parameters);
            if (currentComponent == null) {
                return;
            }
            
            ComponentInfo componentInfo = metadataRegistry.getComponentInfo(currentComponent);
            if (componentInfo == null) {
                return;
            }
            
            for (ComponentSlot slot : componentInfo.getSlots()) {
                if (!prefix.isEmpty() && !slot.getName().toLowerCase().startsWith(prefix.toLowerCase())) {
                    continue;
                }
                
                LookupElement element = LookupElementBuilder.create(slot.getName())
                    .withLookupString(slot.getName())
                    .withTypeText("Slot", true)
                    .withTailText(" " + slot.getDescription())
                    .withCaseSensitivity(false);
                
                result.addElement(element);
            }
        }
        
        private void addDefaultCompletions(
            CompletionResultSet result,
            Set<ComponentLibrary> libraries,
            String prefix) {
            
            for (ComponentLibrary library : libraries) {
                Set<String> componentNames = metadataRegistry.getComponentNamesForLibrary(library);
                
                for (String tagName : componentNames) {
                    ComponentInfo componentInfo = metadataRegistry.getComponentInfo(tagName);
                    if (componentInfo == null) continue;
                    
                    if (!prefix.isEmpty() && !tagName.toLowerCase().startsWith(prefix.toLowerCase())) {
                        continue;
                    }
                    
                    LookupElement element = createComponentLookupElement(componentInfo);
                    result.addElement(element);
                }
            }
        }
        
        private String findCurrentComponentName(CompletionParameters parameters) {
            String fileText = parameters.getPosition().getContainingFile().getText();
            int offset = parameters.getOffset();
            
            int tagStart = findTagStart(fileText, offset);
            if (tagStart == -1) {
                return null;
            }
            
            int endOfTagName = findEndOfTagName(fileText, tagStart + 1);
            if (endOfTagName <= tagStart + 1) {
                return null;
            }
            
            String tagName = fileText.substring(tagStart + 1, endOfTagName).trim();
            
            for (ComponentLibrary library : ComponentLibrary.values()) {
                if (tagName.startsWith(library.getComponentPrefix())) {
                    return tagName;
                }
            }
            
            return null;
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
        
        private String findCurrentAttributeName(CompletionParameters parameters) {
            String fileText = parameters.getPosition().getContainingFile().getText();
            int offset = parameters.getOffset();
            
            int equalSignPos = -1;
            for (int i = offset; i >= 0; i--) {
                if (i < fileText.length() && fileText.charAt(i) == '=') {
                    equalSignPos = i;
                    break;
                }
            }
            
            if (equalSignPos == -1) {
                return null;
            }
            
            int attributeStart = -1;
            for (int i = equalSignPos - 1; i >= 0; i--) {
                char ch = fileText.charAt(i);
                if (Character.isWhitespace(ch) || ch == '<' || ch == '>') {
                    attributeStart = i + 1;
                    break;
                }
            }
            
            if (attributeStart == -1 || attributeStart >= equalSignPos) {
                return null;
            }
            
            String attributeName = fileText.substring(attributeStart, equalSignPos).trim();
            
            if (attributeName.startsWith("@")) {
                return attributeName.substring(1);
            }
            if (attributeName.startsWith("v-on:")) {
                return attributeName.substring(5);
            }
            if (attributeName.startsWith(":")) {
                return attributeName.substring(1);
            }
            if (attributeName.startsWith("v-bind:")) {
                return attributeName.substring(7);
            }
            if (attributeName.startsWith("#")) {
                return attributeName.substring(1);
            }
            if (attributeName.startsWith("v-slot:")) {
                return attributeName.substring(7);
            }
            
            return attributeName;
        }
    }
}
