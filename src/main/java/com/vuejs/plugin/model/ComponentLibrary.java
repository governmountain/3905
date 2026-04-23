package com.vuejs.plugin.model;

import java.util.*;

public enum ComponentLibrary {
    ELEMENT_PLUS("Element Plus", "element-plus", "el-", 
        Arrays.asList("element-plus"),
        Arrays.asList("element-plus/dist/index.css", "element-plus/theme-chalk/index.css")),
    
    ELEMENT_UI("Element UI", "element-ui", "el-",
        Arrays.asList("element-ui"),
        Arrays.asList("element-ui/lib/theme-chalk/index.css")),
    
    ANT_DESIGN_VUE("Ant Design Vue", "ant-design-vue", "a-",
        Arrays.asList("ant-design-vue"),
        Arrays.asList("ant-design-vue/dist/antd.css", "ant-design-vue/dist/antd.min.css"));
    
    private final String displayName;
    private final String npmPackage;
    private final String componentPrefix;
    private final List<String> packageNames;
    private final List<String> cssImports;
    
    ComponentLibrary(String displayName, String npmPackage, String componentPrefix,
                     List<String> packageNames, List<String> cssImports) {
        this.displayName = displayName;
        this.npmPackage = npmPackage;
        this.componentPrefix = componentPrefix;
        this.packageNames = packageNames;
        this.cssImports = cssImports;
    }
    
    public String getDisplayName() { return displayName; }
    public String getNpmPackage() { return npmPackage; }
    public String getComponentPrefix() { return componentPrefix; }
    public List<String> getPackageNames() { return packageNames; }
    public List<String> getCssImports() { return cssImports; }
    
    public static Optional<ComponentLibrary> fromComponentName(String componentName) {
        for (ComponentLibrary library : values()) {
            if (componentName.startsWith(library.getComponentPrefix())) {
                return Optional.of(library);
            }
        }
        return Optional.empty();
    }
}
