package com.vuejs.plugin.detection;

import com.intellij.openapi.components.ProjectComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import com.vuejs.plugin.model.ComponentLibrary;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ComponentLibraryDetector implements ProjectComponent {
    private final Project project;
    private final Set<ComponentLibrary> detectedLibraries = ConcurrentHashMap.newKeySet();
    private final Map<ComponentLibrary, Boolean> libraryCache = new ConcurrentHashMap<>();
    
    public ComponentLibraryDetector(Project project) {
        this.project = project;
    }
    
    @Override
    public void projectOpened() {
        detectLibraries();
    }
    
    public void detectLibraries() {
        detectedLibraries.clear();
        libraryCache.clear();
        
        List<VirtualFile> packageJsonFiles = findPackageJsonFiles();
        
        for (VirtualFile packageJson : packageJsonFiles) {
            detectFromPackageJson(packageJson);
        }
        
        detectFromImportStatements();
    }
    
    private List<VirtualFile> findPackageJsonFiles() {
        List<VirtualFile> files = new ArrayList<>();
        
        Collection<VirtualFile> foundFiles = FilenameIndex.getVirtualFilesByName(
            project, "package.json", GlobalSearchScope.projectScope(project)
        );
        
        for (VirtualFile file : foundFiles) {
            if (isRelevantPackageJson(file)) {
                files.add(file);
            }
        }
        
        return files;
    }
    
    private boolean isRelevantPackageJson(VirtualFile file) {
        String path = file.getPath();
        return !path.contains("node_modules");
    }
    
    private void detectFromPackageJson(VirtualFile packageJsonFile) {
        try {
            String content = new String(packageJsonFile.contentsToByteArray());
            
            for (ComponentLibrary library : ComponentLibrary.values()) {
                for (String packageName : library.getPackageNames()) {
                    if (content.contains("\"" + packageName + "\"")) {
                        detectedLibraries.add(library);
                        libraryCache.put(library, true);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // Ignore errors
        }
    }
    
    private void detectFromImportStatements() {
        List<VirtualFile> vueFiles = findVueAndJsFiles();
        
        for (VirtualFile file : vueFiles) {
            try {
                String content = new String(file.contentsToByteArray());
                
                for (ComponentLibrary library : ComponentLibrary.values()) {
                    if (libraryCache.containsKey(library) && libraryCache.get(library)) {
                        continue;
                    }
                    
                    for (String cssImport : library.getCssImports()) {
                        if (content.contains("from '" + library.getNpmPackage() + "'") ||
                            content.contains("from \"" + library.getNpmPackage() + "\"") ||
                            content.contains("import '" + cssImport + "'") ||
                            content.contains("import \"" + cssImport + "\"")) {
                            detectedLibraries.add(library);
                            libraryCache.put(library, true);
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                // Ignore errors
            }
        }
    }
    
    private List<VirtualFile> findVueAndJsFiles() {
        List<VirtualFile> files = new ArrayList<>();
        
        Collection<VirtualFile> vueFiles = FilenameIndex.getVirtualFilesByName(
            project, ".vue", GlobalSearchScope.projectScope(project)
        );
        files.addAll(vueFiles);
        
        Collection<VirtualFile> jsFiles = FilenameIndex.getVirtualFilesByName(
            project, ".js", GlobalSearchScope.projectScope(project)
        );
        files.addAll(jsFiles);
        
        Collection<VirtualFile> tsFiles = FilenameIndex.getVirtualFilesByName(
            project, ".ts", GlobalSearchScope.projectScope(project)
        );
        files.addAll(tsFiles);
        
        return files;
    }
    
    public Set<ComponentLibrary> getDetectedLibraries() {
        return new HashSet<>(detectedLibraries);
    }
    
    public boolean isLibraryDetected(ComponentLibrary library) {
        return detectedLibraries.contains(library);
    }
    
    @Override
    public void disposeComponent() {
        detectedLibraries.clear();
        libraryCache.clear();
    }
    
    @Override
    public @NotNull String getComponentName() {
        return "ComponentLibraryDetector";
    }
}
