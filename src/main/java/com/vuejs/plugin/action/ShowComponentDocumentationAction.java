package com.vuejs.plugin.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiUtilBase;
import com.vuejs.plugin.metadata.ComponentMetadataRegistry;
import com.vuejs.plugin.model.ComponentInfo;
import com.vuejs.plugin.model.ComponentLibrary;
import org.jetbrains.annotations.NotNull;

public class ShowComponentDocumentationAction extends AnAction {
    
    private static final String VUE_TAG_PATTERN = "<(el-[a-z-]+|a-[a-z-]+)";
    
    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        Editor editor = event.getData(PlatformDataKeys.EDITOR);
        
        if (project == null || editor == null) {
            return;
        }
        
        PsiFile psiFile = PsiUtilBase.getPsiFileInEditor(editor, project);
        if (psiFile == null) {
            return;
        }
        
        String componentName = findComponentAtCursor(editor, psiFile);
        
        if (componentName == null) {
            Messages.showInfoMessage(
                project,
                "请将光标定位到Vue组件标签上以查看其文档。",
                "组件文档"
            );
            return;
        }
        
        ComponentMetadataRegistry registry = ComponentMetadataRegistry.getInstance();
        ComponentInfo componentInfo = registry.getComponentInfo(componentName);
        
        if (componentInfo == null) {
            Messages.showInfoMessage(
                project,
                "未找到组件 \"" + componentName + "\" 的文档信息。",
                "组件文档"
            );
            return;
        }
        
        showComponentDocumentation(project, componentInfo);
    }
    
    private String findComponentAtCursor(Editor editor, PsiFile psiFile) {
        int offset = editor.getCaretModel().getOffset();
        String fileText = psiFile.getText();
        
        int startTagStart = findPreviousChar(fileText, offset, '<');
        if (startTagStart == -1) {
            return null;
        }
        
        int endOfTagName = findNextNonIdentifier(fileText, startTagStart + 1);
        if (endOfTagName <= startTagStart + 1) {
            return null;
        }
        
        String tagName = fileText.substring(startTagStart + 1, endOfTagName).trim();
        
        ComponentLibrary library = ComponentLibrary.fromComponentName(tagName).orElse(null);
        if (library == null) {
            return null;
        }
        
        return tagName;
    }
    
    private int findPreviousChar(String text, int fromIndex, char ch) {
        for (int i = Math.min(fromIndex, text.length() - 1); i >= 0; i--) {
            if (text.charAt(i) == ch) {
                return i;
            }
        }
        return -1;
    }
    
    private int findNextNonIdentifier(String text, int fromIndex) {
        for (int i = fromIndex; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '-') {
                return i;
            }
        }
        return text.length();
    }
    
    private void showComponentDocumentation(Project project, ComponentInfo componentInfo) {
        StringBuilder docBuilder = new StringBuilder();
        
        docBuilder.append("<html>");
        docBuilder.append("<head><style>");
        docBuilder.append("body { font-family: Arial, sans-serif; margin: 10px; }");
        docBuilder.append("h1 { font-size: 18px; color: #2c3e50; margin-top: 0; }");
        docBuilder.append("h2 { font-size: 14px; color: #34495e; margin-top: 15px; margin-bottom: 5px; }");
        docBuilder.append("p { margin: 5px 0; }");
        docBuilder.append("table { border-collapse: collapse; width: 100%; margin: 10px 0; }");
        docBuilder.append("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        docBuilder.append("th { background-color: #f5f5f5; font-weight: bold; }");
        docBuilder.append("tr:nth-child(even) { background-color: #f9f9f9; }");
        docBuilder.append(".badge { display: inline-block; padding: 2px 8px; border-radius: 4px; ");
        docBuilder.append("font-size: 12px; margin-right: 5px; }");
        docBuilder.append(".required { background-color: #e74c3c; color: white; }");
        docBuilder.append(".optional { background-color: #3498db; color: white; }");
        docBuilder.append(".lib-info { color: #7f8c8d; font-size: 12px; }");
        docBuilder.append("</style></head>");
        docBuilder.append("<body>");
        
        docBuilder.append("<h1>").append(componentInfo.getTagName()).append("</h1>");
        docBuilder.append("<p class=\"lib-info\">").append(componentInfo.getLibrary().getDisplayName())
            .append(" 组件库</p>");
        
        docBuilder.append("<p>").append(componentInfo.getDescription()).append("</p>");
        
        if (!componentInfo.getProperties().isEmpty()) {
            docBuilder.append("<h2>属性 (Properties)</h2>");
            docBuilder.append("<table>");
            docBuilder.append("<tr><th>属性名</th><th>类型</th><th>默认值</th><th>描述</th></tr>");
            for (var prop : componentInfo.getProperties()) {
                docBuilder.append("<tr>");
                docBuilder.append("<td><strong>").append(prop.getName()).append("</strong>");
                if (prop.isRequired()) {
                    docBuilder.append(" <span class=\"badge required\">必需</span>");
                }
                docBuilder.append("</td>");
                docBuilder.append("<td>").append(prop.getType() != null ? prop.getType() : "-").append("</td>");
                docBuilder.append("<td>").append(prop.getDefaultValue() != null ? prop.getDefaultValue() : "-").append("</td>");
                docBuilder.append("<td>").append(prop.getDescription()).append("</td>");
                docBuilder.append("</tr>");
            }
            docBuilder.append("</table>");
        }
        
        if (!componentInfo.getEvents().isEmpty()) {
            docBuilder.append("<h2>事件 (Events)</h2>");
            docBuilder.append("<table>");
            docBuilder.append("<tr><th>事件名</th><th>参数</th><th>描述</th></tr>");
            for (var event : componentInfo.getEvents()) {
                docBuilder.append("<tr>");
                docBuilder.append("<td><strong>@").append(event.getName()).append("</strong></td>");
                docBuilder.append("<td>");
                if (!event.getParameters().isEmpty()) {
                    docBuilder.append(String.join(", ", event.getParameters()));
                } else {
                    docBuilder.append("-");
                }
                docBuilder.append("</td>");
                docBuilder.append("<td>").append(event.getDescription()).append("</td>");
                docBuilder.append("</tr>");
            }
            docBuilder.append("</table>");
        }
        
        if (!componentInfo.getSlots().isEmpty()) {
            docBuilder.append("<h2>插槽 (Slots)</h2>");
            docBuilder.append("<table>");
            docBuilder.append("<tr><th>插槽名</th><th>参数</th><th>描述</th></tr>");
            for (var slot : componentInfo.getSlots()) {
                docBuilder.append("<tr>");
                docBuilder.append("<td><strong>#").append(slot.getName()).append("</strong></td>");
                docBuilder.append("<td>");
                if (!slot.getParameters().isEmpty()) {
                    docBuilder.append(String.join(", ", slot.getParameters()));
                } else {
                    docBuilder.append("-");
                }
                docBuilder.append("</td>");
                docBuilder.append("<td>").append(slot.getDescription()).append("</td>");
                docBuilder.append("</tr>");
            }
            docBuilder.append("</table>");
        }
        
        if (componentInfo.getDocumentationUrl() != null) {
            docBuilder.append("<p style=\"margin-top: 15px; font-size: 12px;\">");
            docBuilder.append("详细文档: <a href=\"").append(componentInfo.getDocumentationUrl()).append("\">")
                .append(componentInfo.getDocumentationUrl()).append("</a>");
            docBuilder.append("</p>");
        }
        
        docBuilder.append("</body></html>");
        
        Messages.showMessageDialog(
            project,
            docBuilder.toString(),
            componentInfo.getLibrary().getDisplayName() + " - " + componentInfo.getName() + " 组件文档",
            Messages.getInformationIcon()
        );
    }
    
    @Override
    public void update(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        Editor editor = event.getData(PlatformDataKeys.EDITOR);
        PsiFile psiFile = editor != null && project != null ? 
            PsiUtilBase.getPsiFileInEditor(editor, project) : null;
        
        boolean enabled = project != null && editor != null && psiFile != null &&
            (psiFile.getName().endsWith(".vue") || 
             psiFile.getName().endsWith(".js") || 
             psiFile.getName().endsWith(".ts") ||
             psiFile.getName().endsWith(".jsx") ||
             psiFile.getName().endsWith(".tsx"));
        
        event.getPresentation().setEnabledAndVisible(enabled);
    }
}
