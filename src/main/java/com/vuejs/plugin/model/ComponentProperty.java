package com.vuejs.plugin.model;

import java.util.*;

public class ComponentProperty {
    private final String name;
    private final String type;
    private final String defaultValue;
    private final String description;
    private final boolean required;
    private final List<String> possibleValues;
    
    public ComponentProperty(String name, String type, String description) {
        this(name, type, null, description, false, Collections.emptyList());
    }
    
    public ComponentProperty(String name, String type, String defaultValue, 
                             String description, boolean required, List<String> possibleValues) {
        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.description = description;
        this.required = required;
        this.possibleValues = possibleValues != null ? possibleValues : Collections.emptyList();
    }
    
    public String getName() { return name; }
    public String getType() { return type; }
    public String getDefaultValue() { return defaultValue; }
    public String getDescription() { return description; }
    public boolean isRequired() { return required; }
    public List<String> getPossibleValues() { return possibleValues; }
    
    public String getLookupText() {
        StringBuilder sb = new StringBuilder(name);
        if (type != null && !type.isEmpty()) {
            sb.append(" (").append(type).append(")");
        }
        return sb.toString();
    }
    
    public String getTailText() {
        if (defaultValue != null && !defaultValue.isEmpty()) {
            return "default: " + defaultValue;
        }
        return "";
    }
}
