package com.vuejs.plugin.model;

import java.util.*;

public class ComponentInfo {
    private final String name;
    private final String tagName;
    private final ComponentLibrary library;
    private final String description;
    private final List<ComponentProperty> properties;
    private final List<ComponentEvent> events;
    private final List<ComponentSlot> slots;
    private final String documentationUrl;
    private final List<ComponentExample> examples;
    
    public ComponentInfo(String name, String tagName, ComponentLibrary library,
                         String description, String documentationUrl) {
        this.name = name;
        this.tagName = tagName;
        this.library = library;
        this.description = description;
        this.documentationUrl = documentationUrl;
        this.properties = new ArrayList<>();
        this.events = new ArrayList<>();
        this.slots = new ArrayList<>();
        this.examples = new ArrayList<>();
    }
    
    public String getName() { return name; }
    public String getTagName() { return tagName; }
    public ComponentLibrary getLibrary() { return library; }
    public String getDescription() { return description; }
    public List<ComponentProperty> getProperties() { return properties; }
    public List<ComponentEvent> getEvents() { return events; }
    public List<ComponentSlot> getSlots() { return slots; }
    public String getDocumentationUrl() { return documentationUrl; }
    public List<ComponentExample> getExamples() { return examples; }
    
    public void addProperty(ComponentProperty property) {
        properties.add(property);
    }
    
    public void addEvent(ComponentEvent event) {
        events.add(event);
    }
    
    public void addSlot(ComponentSlot slot) {
        slots.add(slot);
    }
    
    public void addExample(ComponentExample example) {
        examples.add(example);
    }
    
    public void addExamples(List<ComponentExample> examplesList) {
        examples.addAll(examplesList);
    }
    
    public String getQuickInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(tagName);
        sb.append(" (").append(library.getDisplayName()).append(")");
        sb.append("\n\n");
        sb.append(description);
        
        if (!properties.isEmpty()) {
            sb.append("\n\n属性: ");
            List<String> requiredProps = new ArrayList<>();
            for (ComponentProperty prop : properties) {
                if (prop.isRequired()) {
                    requiredProps.add(prop.getName());
                }
            }
            if (!requiredProps.isEmpty()) {
                sb.append("必需 ").append(String.join(", ", requiredProps)).append("; ");
            }
            sb.append(properties.size()).append(" 个属性可用");
        }
        
        if (!events.isEmpty()) {
            sb.append(" | 事件: ").append(events.size()).append(" 个");
        }
        
        if (!slots.isEmpty()) {
            sb.append(" | 插槽: ").append(slots.size()).append(" 个");
        }
        
        return sb.toString();
    }
}
