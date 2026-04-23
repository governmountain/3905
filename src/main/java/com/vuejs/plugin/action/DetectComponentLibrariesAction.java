package com.vuejs.plugin.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.vuejs.plugin.detection.ComponentLibraryDetector;
import com.vuejs.plugin.model.ComponentLibrary;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class DetectComponentLibrariesAction extends AnAction {
    
    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }
        
        ComponentLibraryDetector detector = project.getComponent(ComponentLibraryDetector.class);
        if (detector == null) {
            Messages.showErrorDialog(
                project,
                "组件库检测器不可用",
                "错误"
            );
            return;
        }
        
        detector.detectLibraries();
        Set<ComponentLibrary> libraries = detector.getDetectedLibraries();
        
        if (libraries.isEmpty()) {
            Messages.showInfoMessage(
                project,
                "未检测到支持的UI组件库。支持的组件库包括：\n- Element Plus\n- Element UI\n- Ant Design Vue",
                "检测结果"
            );
        } else {
            StringBuilder message = new StringBuilder("检测到以下UI组件库：\n");
            for (ComponentLibrary library : libraries) {
                message.append("• ").append(library.getDisplayName()).append("\n");
            }
            message.append("\n插件已为这些组件库启用智能补全功能。");
            
            Messages.showInfoMessage(
                project,
                message.toString(),
                "检测结果"
            );
        }
    }
    
    @Override
    public void update(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        event.getPresentation().setEnabledAndVisible(project != null);
    }
}
