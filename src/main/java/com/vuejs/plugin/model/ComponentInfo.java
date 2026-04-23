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
    }
    
    public String getName() { return name; }
    public String getTagName() { return tagName; }
    public ComponentLibrary getLibrary() { return library; }
    public String getDescription() { return description; }
    public List<ComponentProperty> getProperties() { return properties; }
    public List<ComponentEvent> getEvents() { return events; }
    public List<ComponentSlot> getSlots() { return slots; }
    public String getDocumentationUrl() { return documentationUrl; }
    
    public void addProperty(ComponentProperty property) {
        properties.add(property);
    }
    
    public void addEvent(ComponentEvent event) {
        events.add(event);
    }
    
    public void addSlot(ComponentSlot slot) {
        slots.add(slot);
    }
}
