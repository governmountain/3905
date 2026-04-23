package com.vuejs.plugin.model;

import java.util.*;

public class ComponentSlot {
    private final String name;
    private final String description;
    private final List<String> parameters;
    
    public ComponentSlot(String name, String description) {
        this(name, description, Collections.emptyList());
    }
    
    public ComponentSlot(String name, String description, List<String> parameters) {
        this.name = name;
        this.description = description;
        this.parameters = parameters != null ? parameters : Collections.emptyList();
    }
    
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<String> getParameters() { return parameters; }
    
    public String getLookupText() {
        if (name.equals("default")) {
            return "#default";
        }
        return "#" + name;
    }
    
    public String getTailText() {
        if (!parameters.isEmpty()) {
            return "(" + String.join(", ", parameters) + ")";
        }
        return "";
    }
}
