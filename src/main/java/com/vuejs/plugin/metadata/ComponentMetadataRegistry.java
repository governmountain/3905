package com.vuejs.plugin.metadata;

import com.vuejs.plugin.model.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ComponentMetadataRegistry {
    private static final ComponentMetadataRegistry INSTANCE = new ComponentMetadataRegistry();
    
    private final Map<String, ComponentInfo> componentRegistry = new ConcurrentHashMap<>();
    private final Map<ComponentLibrary, Set<String>> libraryComponents = new ConcurrentHashMap<>();
    
    private ComponentMetadataRegistry() {
        initializeRegistry();
    }
    
    public static ComponentMetadataRegistry getInstance() {
        return INSTANCE;
    }
    
    private void initializeRegistry() {
        initializeElementPlusComponents();
        initializeElementUIComponents();
        initializeAntDesignVueComponents();
    }
    
    private void initializeElementPlusComponents() {
        ComponentLibrary library = ComponentLibrary.ELEMENT_PLUS;
        Set<String> componentNames = ConcurrentHashMap.newKeySet();
        
        ComponentInfo button = createElementPlusButton();
        componentRegistry.put(button.getTagName(), button);
        componentNames.add(button.getTagName());
        
        ComponentInfo input = createElementPlusInput();
        componentRegistry.put(input.getTagName(), input);
        componentNames.add(input.getTagName());
        
        ComponentInfo table = createElementPlusTable();
        componentRegistry.put(table.getTagName(), table);
        componentNames.add(table.getTagName());
        
        ComponentInfo dialog = createElementPlusDialog();
        componentRegistry.put(dialog.getTagName(), dialog);
        componentNames.add(dialog.getTagName());
        
        ComponentInfo form = createElementPlusForm();
        componentRegistry.put(form.getTagName(), form);
        componentNames.add(form.getTagName());
        
        ComponentInfo select = createElementPlusSelect();
        componentRegistry.put(select.getTagName(), select);
        componentNames.add(select.getTagName());
        
        libraryComponents.put(library, componentNames);
    }
    
    private ComponentInfo createElementPlusButton() {
        ComponentInfo info = new ComponentInfo(
            "Button", "el-button", ComponentLibrary.ELEMENT_PLUS,
            "基础按钮组件，提供不同的类型、尺寸和状态",
            "https://element-plus.org/zh-CN/component/button.html"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "default", 
            "按钮类型", false, Arrays.asList("primary", "success", "warning", "danger", "info", "text")));
        info.addProperty(new ComponentProperty("size", "string", null,
            "按钮尺寸", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("plain", "boolean", "false",
            "是否为朴素按钮", false, null));
        info.addProperty(new ComponentProperty("round", "boolean", "false",
            "是否为圆角按钮", false, null));
        info.addProperty(new ComponentProperty("circle", "boolean", "false",
            "是否为圆形按钮", false, null));
        info.addProperty(new ComponentProperty("loading", "boolean", "false",
            "是否为加载中状态", false, null));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("icon", "string", null,
            "图标类名", false, null));
        info.addProperty(new ComponentProperty("autofocus", "boolean", "false",
            "是否默认聚焦", false, null));
        
        info.addEvent(new ComponentEvent("click", "点击按钮时触发", 
            Arrays.asList("event: MouseEvent")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽，按钮内容"));
        info.addSlot(new ComponentSlot("icon", "自定义图标"));
        
        return info;
    }
    
    private ComponentInfo createElementPlusInput() {
        ComponentInfo info = new ComponentInfo(
            "Input", "el-input", ComponentLibrary.ELEMENT_PLUS,
            "通过鼠标或键盘输入字符",
            "https://element-plus.org/zh-CN/component/input.html"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "text",
            "输入框类型", false, Arrays.asList("text", "textarea", "password", "number", "email", "tel", "url")));
        info.addProperty(new ComponentProperty("v-model", "string / number", null,
            "绑定值", true, null));
        info.addProperty(new ComponentProperty("placeholder", "string", null,
            "占位符", false, null));
        info.addProperty(new ComponentProperty("size", "string", null,
            "输入框尺寸", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("clearable", "boolean", "false",
            "是否可清空", false, null));
        info.addProperty(new ComponentProperty("show-password", "boolean", "false",
            "是否显示切换密码图标", false, null));
        info.addProperty(new ComponentProperty("prefix-icon", "string", null,
            "输入框头部图标", false, null));
        info.addProperty(new ComponentProperty("suffix-icon", "string", null,
            "输入框尾部图标", false, null));
        info.addProperty(new ComponentProperty("maxlength", "number", null,
            "最大输入长度", false, null));
        info.addProperty(new ComponentProperty("show-word-limit", "boolean", "false",
            "是否显示输入字数统计", false, null));
        info.addProperty(new ComponentProperty("rows", "number", "2",
            "输入框行数（textarea的行高", false, null));
        info.addProperty(new ComponentProperty("autosize", "boolean / object", "false",
            "是否自适应内容高度", false, null));
        info.addProperty(new ComponentProperty("readonly", "boolean", "false",
            "是否只读", false, null));
        
        info.addEvent(new ComponentEvent("blur", "失焦时触发", 
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("focus", "聚焦时触发", 
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("change", "值改变时触发", 
            Arrays.asList("value: string | number")));
        info.addEvent(new ComponentEvent("input", "输入值时触发", 
            Arrays.asList("value: string | number")));
        info.addEvent(new ComponentEvent("clear", "点击清空按钮时触发"));
        
        info.addSlot(new ComponentSlot("prefix", "输入框头部内容"));
        info.addSlot(new ComponentSlot("suffix", "输入框尾部内容"));
        info.addSlot(new ComponentSlot("prepend", "输入框前置内容"));
        info.addSlot(new ComponentSlot("append", "输入框后置内容"));
        
        return info;
    }
    
    private ComponentInfo createElementPlusTable() {
        ComponentInfo info = new ComponentInfo(
            "Table", "el-table", ComponentLibrary.ELEMENT_PLUS,
            "用于展示多条结构类似的数据",
            "https://element-plus.org/zh-CN/component/table.html"
        );
        
        info.addProperty(new ComponentProperty("data", "array", null,
            "表格数据", true, null));
        info.addProperty(new ComponentProperty("height", "string / number", null,
            "表格高度", false, null));
        info.addProperty(new ComponentProperty("max-height", "string / number", null,
            "表格最大高度", false, null));
        info.addProperty(new ComponentProperty("stripe", "boolean", "false",
            "是否为斑马纹", false, null));
        info.addProperty(new ComponentProperty("border", "boolean", "false",
            "是否带有纵向边框", false, null));
        info.addProperty(new ComponentProperty("size", "string", null,
            "表格尺寸", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("fit", "boolean", "true",
            "列的宽度是否自撑开", false, null));
        info.addProperty(new ComponentProperty("show-header", "boolean", "true",
            "是否显示表头", false, null));
        info.addProperty(new ComponentProperty("highlight-current-row", "boolean", "false",
            "是否高亮当前行", false, null));
        info.addProperty(new ComponentProperty("empty-text", "string", "暂无数据",
            "空数据时显示的文本内容", false, null));
        info.addProperty(new ComponentProperty("default-sort", "object", null,
            "默认的排序列", false, null));
        info.addProperty(new ComponentProperty("tooltip-effect", "string", "dark",
            " tooltip 主题", false, Arrays.asList("dark", "light")));
        info.addProperty(new ComponentProperty("show-summary", "boolean", "false",
            "是否在表尾显示合计行", false, null));
        info.addProperty(new ComponentProperty("row-key", "string / function", null,
            "行数据的 Key", false, null));
        
        info.addEvent(new ComponentEvent("select", "当用户手动勾选数据行的 Checkbox 时触发", 
            Arrays.asList("selection: array", "row: object")));
        info.addEvent(new ComponentEvent("select-all", "当用户手动勾选全选 Checkbox 时触发", 
            Arrays.asList("selection: array")));
        info.addEvent(new ComponentEvent("cell-click", "当某个单元格被点击时触发", 
            Arrays.asList("row: object", "column: object", "cell: object", "event: Event")));
        info.addEvent(new ComponentEvent("row-click", "当某一行被点击时触发", 
            Arrays.asList("row: object", "column: object", "event: Event")));
        info.addEvent(new ComponentEvent("header-click", "当某一列的表头被点击时触发", 
            Arrays.asList("column: object", "event: Event")));
        info.addEvent(new ComponentEvent("sort-change", "当表格的排序条件发生变化的时候触发", 
            Arrays.asList("column: object", "prop: string", "order: string")));
        info.addEvent(new ComponentEvent("filter-change", "当表格的筛选条件发生变化的时候触发", 
            Arrays.asList("filters: object")));
        info.addEvent(new ComponentEvent("current-change", "当表格的当前行发生变化的时候触发", 
            Arrays.asList("currentRow: object", "oldCurrentRow: object")));
        info.addEvent(new ComponentEvent("selection-change", "当选择项发生变化时触发", 
            Arrays.asList("selection: array")));
        info.addEvent(new ComponentEvent("expand-change", "当用户对某一行展开或者收起的时候触发", 
            Arrays.asList("row: object", "expandedRows: array")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽"));
        info.addSlot(new ComponentSlot("append", "插入至表格最后一行之后的内容"));
        info.addSlot(new ComponentSlot("empty", "自定义空数据时显示的内容"));
        
        return info;
    }
    
    private ComponentInfo createElementPlusDialog() {
        ComponentInfo info = new ComponentInfo(
            "Dialog", "el-dialog", ComponentLibrary.ELEMENT_PLUS,
            "在保留当前页面状态的情况下，告知用户并承载相关操作",
            "https://element-plus.org/zh-CN/component/dialog.html"
        );
        
        info.addProperty(new ComponentProperty("visible", "boolean", "false",
            "是否显示 Dialog", true, null));
        info.addProperty(new ComponentProperty("title", "string", null,
            "Dialog 的标题", false, null));
        info.addProperty(new ComponentProperty("width", "string", "50%",
            "Dialog 的宽度", false, null));
        info.addProperty(new ComponentProperty("fullscreen", "boolean", "false",
            "是否为全屏 Dialog", false, null));
        info.addProperty(new ComponentProperty("top", "string", "15vh",
            "Dialog CSS 中的 margin-top 值", false, null));
        info.addProperty(new ComponentProperty("modal", "boolean", "true",
            "是否需要遮罩层", false, null));
        info.addProperty(new ComponentProperty("modal-append-to-body", "boolean", "true",
            "遮罩层是否插入至 body 元素上", false, null));
        info.addProperty(new ComponentProperty("append-to-body", "boolean", "false",
            "Dialog 自身是否插入至 body 元素上", false, null));
        info.addProperty(new ComponentProperty("lock-scroll", "boolean", "true",
            "是否在 Dialog 出现时将 body 滚动锁定", false, null));
        info.addProperty(new ComponentProperty("custom-class", "string", null,
            "Dialog 的自定义类名", false, null));
        info.addProperty(new ComponentProperty("close-on-click-modal", "boolean", "true",
            "是否可以通过点击 modal 关闭 Dialog", false, null));
        info.addProperty(new ComponentProperty("close-on-press-escape", "boolean", "true",
            "是否可以通过按下 ESC 关闭 Dialog", false, null));
        info.addProperty(new ComponentProperty("show-close", "boolean", "true",
            "是否显示关闭按钮", false, null));
        info.addProperty(new ComponentProperty("center", "boolean", "false",
            "是否居中布局", false, null));
        info.addProperty(new ComponentProperty("destroy-on-close", "boolean", "false",
            "关闭时销毁 Dialog 中的元素", false, null));
        info.addProperty(new ComponentProperty("draggable", "boolean", "false",
            "是否可拖拽", false, null));
        
        info.addEvent(new ComponentEvent("open", "Dialog 打开的回调"));
        info.addEvent(new ComponentEvent("opened", "Dialog 打开动画结束时的回调"));
        info.addEvent(new ComponentEvent("close", "Dialog 关闭的回调"));
        info.addEvent(new ComponentEvent("closed", "Dialog 关闭动画结束时的回调"));
        info.addEvent(new ComponentEvent("open-auto-focus", "Dialog 打开后的焦点移入"));
        info.addEvent(new ComponentEvent("close-auto-focus", "Dialog 关闭后的焦点移出"));
        
        info.addSlot(new ComponentSlot("default", "Dialog 的内容"));
        info.addSlot(new ComponentSlot("title", "Dialog 标题区的内容"));
        info.addSlot(new ComponentSlot("footer", "Dialog 按钮操作区的内容"));
        
        return info;
    }
    
    private ComponentInfo createElementPlusForm() {
        ComponentInfo info = new ComponentInfo(
            "Form", "el-form", ComponentLibrary.ELEMENT_PLUS,
            "用于表单校验和数据收集",
            "https://element-plus.org/zh-CN/component/form.html"
        );
        
        info.addProperty(new ComponentProperty("model", "object", null,
            "表单数据对象", true, null));
        info.addProperty(new ComponentProperty("rules", "object", null,
            "表单验证规则", false, null));
        info.addProperty(new ComponentProperty("inline", "boolean", "false",
            "行内表单模式", false, null));
        info.addProperty(new ComponentProperty("label-position", "string", "right",
            "标签的位置", false, Arrays.asList("left", "right", "top")));
        info.addProperty(new ComponentProperty("label-width", "string", null,
            "标签的宽度", false, null));
        info.addProperty(new ComponentProperty("label-suffix", "string", null,
            "标签后缀", false, null));
        info.addProperty(new ComponentProperty("hide-required-asterisk", "boolean", "false",
            "是否显示必填字段的标签旁边的红色星号", false, null));
        info.addProperty(new ComponentProperty("show-message", "boolean", "true",
            "是否显示校验错误信息", false, null));
        info.addProperty(new ComponentProperty("inline-message", "boolean", "false",
            "是否以行内形式展示校验信息", false, null));
        info.addProperty(new ComponentProperty("status-icon", "boolean", "false",
            "是否在输入框中显示校验结果反馈图标", false, null));
        info.addProperty(new ComponentProperty("validate-on-rule-change", "boolean", "true",
            "是否在 rules 属性改变后立即触发一次验证", false, null));
        info.addProperty(new ComponentProperty("size", "string", null,
            "用于控制该表单内组件的尺寸", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用该表单内的所有组件", false, null));
        
        info.addEvent(new ComponentEvent("validate", "任一表单项被校验后触发", 
            Arrays.asList("prop: string", "valid: boolean")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽，表单内容"));
        
        return info;
    }
    
    private ComponentInfo createElementPlusSelect() {
        ComponentInfo info = new ComponentInfo(
            "Select", "el-select", ComponentLibrary.ELEMENT_PLUS,
            "下拉选择器",
            "https://element-plus.org/zh-CN/component/select.html"
        );
        
        info.addProperty(new ComponentProperty("v-model", "string / number / boolean / array", null,
            "绑定值", true, null));
        info.addProperty(new ComponentProperty("multiple", "boolean", "false",
            "是否多选", false, null));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("value-key", "string", "value",
            "作为 value 唯一标识的键名", false, null));
        info.addProperty(new ComponentProperty("size", "string", null,
            "输入框尺寸", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("clearable", "boolean", "false",
            "是否可以清空选项", false, null));
        info.addProperty(new ComponentProperty("collapse-tags", "boolean", "false",
            "多选时是否将选中值按文字的形式展示", false, null));
        info.addProperty(new ComponentProperty("multiple-limit", "number", "0",
            "多选时用户最多可以选择的项目数", false, null));
        info.addProperty(new ComponentProperty("placeholder", "string", "请选择",
            "占位符", false, null));
        info.addProperty(new ComponentProperty("filterable", "boolean", "false",
            "是否可搜索", false, null));
        info.addProperty(new ComponentProperty("allow-create", "boolean", "false",
            "是否允许用户创建新条目", false, null));
        info.addProperty(new ComponentProperty("filter-method", "function", null,
            "自定义搜索方法", false, null));
        info.addProperty(new ComponentProperty("remote", "boolean", "false",
            "是否为远程搜索", false, null));
        info.addProperty(new ComponentProperty("remote-method", "function", null,
            "远程搜索方法", false, null));
        info.addProperty(new ComponentProperty("loading", "boolean", "false",
            "是否正在从远程获取数据", false, null));
        info.addProperty(new ComponentProperty("loading-text", "string", "加载中",
            "远程加载时显示的文字", false, null));
        info.addProperty(new ComponentProperty("no-match-text", "string", "无匹配数据",
            "搜索条件无匹配时显示的文字", false, null));
        info.addProperty(new ComponentProperty("no-data-text", "string", "无数据",
            "选项为空时显示的文字", false, null));
        info.addProperty(new ComponentProperty("popper-class", "string", null,
            "Select 下拉框的类名", false, null));
        info.addProperty(new ComponentProperty("reserve-keyword", "boolean", "false",
            "多选且可搜索时，是否在选中一个选项后保留当前的搜索关键词", false, null));
        info.addProperty(new ComponentProperty("default-first-option", "boolean", "false",
            "在输入框按下回车，选择第一个匹配项", false, null));
        info.addProperty(new ComponentProperty("teleported", "boolean", "true",
            "是否将下拉列表插入至 body 元素", false, null));
        info.addProperty(new ComponentProperty("automatic-dropdown", "boolean", "false",
            "对于不可搜索的 Select 在获得焦点时自动展开下拉列表", false, null));
        info.addProperty(new ComponentProperty("clear-icon", "string", "CircleClose",
            "自定义清空图标的类名", false, null));
        info.addProperty(new ComponentProperty("fit-input-width", "boolean", "false",
            "下拉框的宽度是否与输入框相同", false, null));
        info.addProperty(new ComponentProperty("suffix-icon", "string", "ArrowDown",
            "自定义后缀图标组件", false, null));
        info.addProperty(new ComponentProperty("tag-type", "string", "info",
            "标签类型", false, Arrays.asList("success", "info", "warning", "danger")));
        info.addProperty(new ComponentProperty("max-collapse-tags-tooltip", "boolean", "false",
            "折叠 tags 数量超过阈值时显示为省略的 tags 显示 tooltip", false, null));
        info.addProperty(new ComponentProperty("validate-event", "boolean", "true",
            "是否触发表单验证", false, null));
        
        info.addEvent(new ComponentEvent("change", "选中值发生变化时触发", 
            Arrays.asList("value: string | number | boolean | array")));
        info.addEvent(new ComponentEvent("visible-change", "下拉框出现/隐藏时触发", 
            Arrays.asList("visible: boolean")));
        info.addEvent(new ComponentEvent("remove-tag", "多选模式下移除 tag 时触发", 
            Arrays.asList("tag: string | number")));
        info.addEvent(new ComponentEvent("clear", "可清空的单选模式下用户点击清空按钮时触发"));
        info.addEvent(new ComponentEvent("blur", "失焦时触发", 
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("focus", "聚焦时触发", 
            Arrays.asList("event: FocusEvent")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽，Option 组件列表"));
        info.addSlot(new ComponentSlot("prefix", "Select 组件头部内容"));
        info.addSlot(new ComponentSlot("empty", "无选项时的列表"));
        
        return info;
    }
    
    private void initializeElementUIComponents() {
        ComponentLibrary library = ComponentLibrary.ELEMENT_UI;
        Set<String> componentNames = ConcurrentHashMap.newKeySet();
        
        ComponentInfo button = createElementUIButton();
        componentRegistry.put(button.getTagName(), button);
        componentNames.add(button.getTagName());
        
        ComponentInfo input = createElementUIInput();
        componentRegistry.put(input.getTagName(), input);
        componentNames.add(input.getTagName());
        
        libraryComponents.put(library, componentNames);
    }
    
    private ComponentInfo createElementUIButton() {
        ComponentInfo info = new ComponentInfo(
            "Button", "el-button", ComponentLibrary.ELEMENT_UI,
            "基础按钮组件，提供不同的类型、尺寸和状态",
            "https://element.eleme.cn/#/zh-CN/component/button"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "default",
            "按钮类型", false, Arrays.asList("primary", "success", "warning", "danger", "info", "text")));
        info.addProperty(new ComponentProperty("size", "string", null,
            "按钮尺寸", false, Arrays.asList("medium", "small", "mini")));
        info.addProperty(new ComponentProperty("plain", "boolean", "false",
            "是否为朴素按钮", false, null));
        info.addProperty(new ComponentProperty("round", "boolean", "false",
            "是否为圆角按钮", false, null));
        info.addProperty(new ComponentProperty("circle", "boolean", "false",
            "是否为圆形按钮", false, null));
        info.addProperty(new ComponentProperty("loading", "boolean", "false",
            "是否为加载中状态", false, null));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("icon", "string", null,
            "图标类名", false, null));
        info.addProperty(new ComponentProperty("autofocus", "boolean", "false",
            "是否默认聚焦", false, null));
        info.addProperty(new ComponentProperty("native-type", "string", "button",
            "原生 type 属性", false, Arrays.asList("button", "submit", "reset")));
        
        info.addEvent(new ComponentEvent("click", "点击按钮时触发",
            Arrays.asList("event: MouseEvent")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽，按钮内容"));
        
        return info;
    }
    
    private ComponentInfo createElementUIInput() {
        ComponentInfo info = new ComponentInfo(
            "Input", "el-input", ComponentLibrary.ELEMENT_UI,
            "通过鼠标或键盘输入字符",
            "https://element.eleme.cn/#/zh-CN/component/input"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "text",
            "输入框类型", false, Arrays.asList("text", "textarea", "password")));
        info.addProperty(new ComponentProperty("v-model", "string / number", null,
            "绑定值", true, null));
        info.addProperty(new ComponentProperty("placeholder", "string", null,
            "占位符", false, null));
        info.addProperty(new ComponentProperty("size", "string", null,
            "输入框尺寸", false, Arrays.asList("medium", "small", "mini")));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("clearable", "boolean", "false",
            "是否可清空", false, null));
        info.addProperty(new ComponentProperty("show-password", "boolean", "false",
            "是否显示切换密码图标", false, null));
        info.addProperty(new ComponentProperty("prefix-icon", "string", null,
            "输入框头部图标", false, null));
        info.addProperty(new ComponentProperty("suffix-icon", "string", null,
            "输入框尾部图标", false, null));
        info.addProperty(new ComponentProperty("rows", "number", "2",
            "输入框行数", false, null));
        info.addProperty(new ComponentProperty("autosize", "boolean / object", "false",
            "是否自适应内容高度", false, null));
        info.addProperty(new ComponentProperty("autocomplete", "string", "off",
            "原生 autocomplete 属性", false, null));
        info.addProperty(new ComponentProperty("name", "string", null,
            "原生 name 属性", false, null));
        info.addProperty(new ComponentProperty("readonly", "boolean", "false",
            "是否只读", false, null));
        info.addProperty(new ComponentProperty("max", "number", null,
            "设置输入框的最大值", false, null));
        info.addProperty(new ComponentProperty("min", "number", null,
            "设置输入框的最小值", false, null));
        info.addProperty(new ComponentProperty("step", "number", null,
            "设置输入框的步长", false, null));
        info.addProperty(new ComponentProperty("resize", "string", null,
            "控制是否能被用户缩放", false, Arrays.asList("none", "both", "horizontal", "vertical")));
        info.addProperty(new ComponentProperty("autofocus", "boolean", "false",
            "自动获取焦点", false, null));
        info.addProperty(new ComponentProperty("form", "string", null,
            "原生 form 属性", false, null));
        info.addProperty(new ComponentProperty("label", "string", null,
            "等价于原生 input aria-label 属性", false, null));
        info.addProperty(new ComponentProperty("tabindex", "string", null,
            "输入框的 tabindex", false, null));
        info.addProperty(new ComponentProperty("validate-event", "boolean", "true",
            "是否触发表单验证", false, null));
        
        info.addEvent(new ComponentEvent("blur", "失焦时触发",
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("focus", "聚焦时触发",
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("change", "值改变时触发",
            Arrays.asList("value: string | number")));
        info.addEvent(new ComponentEvent("input", "输入值时触发",
            Arrays.asList("value: string | number")));
        info.addEvent(new ComponentEvent("clear", "点击清空按钮时触发"));
        
        info.addSlot(new ComponentSlot("prefix", "输入框头部内容"));
        info.addSlot(new ComponentSlot("suffix", "输入框尾部内容"));
        info.addSlot(new ComponentSlot("prepend", "输入框前置内容"));
        info.addSlot(new ComponentSlot("append", "输入框后置内容"));
        
        return info;
    }
    
    private void initializeAntDesignVueComponents() {
        ComponentLibrary library = ComponentLibrary.ANT_DESIGN_VUE;
        Set<String> componentNames = ConcurrentHashMap.newKeySet();
        
        ComponentInfo button = createAntDesignButton();
        componentRegistry.put(button.getTagName(), button);
        componentNames.add(button.getTagName());
        
        ComponentInfo input = createAntDesignInput();
        componentRegistry.put(input.getTagName(), input);
        componentNames.add(input.getTagName());
        
        libraryComponents.put(library, componentNames);
    }
    
    private ComponentInfo createAntDesignButton() {
        ComponentInfo info = new ComponentInfo(
            "Button", "a-button", ComponentLibrary.ANT_DESIGN_VUE,
            "基础按钮组件，提供不同的类型、尺寸和状态",
            "https://www.antdv.com/components/button-cn"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "default",
            "按钮类型", false, Arrays.asList("primary", "ghost", "dashed", "link", "text", "default")));
        info.addProperty(new ComponentProperty("size", "string", "middle",
            "按钮尺寸", false, Arrays.asList("large", "middle", "small")));
        info.addProperty(new ComponentProperty("shape", "string", null,
            "按钮形状", false, Arrays.asList("circle", "round")));
        info.addProperty(new ComponentProperty("loading", "boolean | { delay: number }", "false",
            "设置按钮载入状态", false, null));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "按钮失效状态", false, null));
        info.addProperty(new ComponentProperty("ghost", "boolean", "false",
            "幽灵属性，使按钮背景透明", false, null));
        info.addProperty(new ComponentProperty("href", "string", null,
            "点击跳转的地址", false, null));
        info.addProperty(new ComponentProperty("target", "string", null,
            "相当于 a 标签的 target 属性", false, null));
        info.addProperty(new ComponentProperty("html-type", "string", "button",
            "设置 button 原生的 type 值", false, Arrays.asList("button", "submit", "reset")));
        info.addProperty(new ComponentProperty("block", "boolean", "false",
            "将按钮宽度调整为其父宽度", false, null));
        info.addProperty(new ComponentProperty("danger", "boolean", "false",
            "设置危险按钮", false, null));
        info.addProperty(new ComponentProperty("icon", "vNode | slot", null,
            "设置按钮的图标组件", false, null));
        
        info.addEvent(new ComponentEvent("click", "点击按钮时触发",
            Arrays.asList("event: MouseEvent")));
        
        info.addSlot(new ComponentSlot("default", "默认插槽，按钮内容"));
        info.addSlot(new ComponentSlot("icon", "设置按钮的图标组件"));
        
        return info;
    }
    
    private ComponentInfo createAntDesignInput() {
        ComponentInfo info = new ComponentInfo(
            "Input", "a-input", ComponentLibrary.ANT_DESIGN_VUE,
            "通过鼠标或键盘输入文本",
            "https://www.antdv.com/components/input-cn"
        );
        
        info.addProperty(new ComponentProperty("type", "string", "text",
            "输入框类型", false, Arrays.asList("text", "password", "hidden", "number", "email", "tel", "url")));
        info.addProperty(new ComponentProperty("v-model", "string | number", null,
            "绑定值", true, null));
        info.addProperty(new ComponentProperty("addon-after", "string | slot", null,
            "带标签的 input，设置后置标签", false, null));
        info.addProperty(new ComponentProperty("addon-before", "string | slot", null,
            "带标签的 input，设置前置标签", false, null));
        info.addProperty(new ComponentProperty("default-value", "string", null,
            "初始值", false, null));
        info.addProperty(new ComponentProperty("disabled", "boolean", "false",
            "是否禁用", false, null));
        info.addProperty(new ComponentProperty("id", "string", null,
            "输入框的 id", false, null));
        info.addProperty(new ComponentProperty("size", "string", "default",
            "输入框大小", false, Arrays.asList("large", "default", "small")));
        info.addProperty(new ComponentProperty("prefix", "string | slot", null,
            "带有前缀图标的 input", false, null));
        info.addProperty(new ComponentProperty("suffix", "string | slot", null,
            "带有后缀图标的 input", false, null));
        info.addProperty(new ComponentProperty("allow-clear", "boolean", "false",
            "可以点击清除图标删除内容", false, null));
        info.addProperty(new ComponentProperty("bordered", "boolean", "true",
            "是否有边框", false, null));
        info.addProperty(new ComponentProperty("maxlength", "number", null,
            "最大长度", false, null));
        info.addProperty(new ComponentProperty("show-count", "boolean", "false",
            "是否展示字数", false, null));
        info.addProperty(new ComponentProperty("value", "string | number", null,
            "输入框内容", false, null));
        info.addProperty(new ComponentProperty("placeholder", "string", null,
            "占位符", false, null));
        info.addProperty(new ComponentProperty("readonly", "boolean", "false",
            "是否只读", false, null));
        
        info.addEvent(new ComponentEvent("blur", "失焦时触发",
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("change", "输入框内容变化时触发",
            Arrays.asList("event: Event")));
        info.addEvent(new ComponentEvent("press-enter", "按下回车时触发",
            Arrays.asList("event: KeyboardEvent")));
        info.addEvent(new ComponentEvent("focus", "聚焦时触发",
            Arrays.asList("event: FocusEvent")));
        info.addEvent(new ComponentEvent("input", "输入值时触发",
            Arrays.asList("event: Event")));
        info.addEvent(new ComponentEvent("clear", "点击清除图标时触发"));
        
        info.addSlot(new ComponentSlot("prefix", "前缀图标"));
        info.addSlot(new ComponentSlot("suffix", "后缀图标"));
        info.addSlot(new ComponentSlot("addonBefore", "前置标签"));
        info.addSlot(new ComponentSlot("addonAfter", "后置标签"));
        
        return info;
    }
    
    public ComponentInfo getComponentInfo(String tagName) {
        return componentRegistry.get(tagName);
    }
    
    public Set<String> getComponentNamesForLibrary(ComponentLibrary library) {
        Set<String> names = libraryComponents.get(library);
        return names != null ? new HashSet<>(names) : Collections.emptySet();
    }
    
    public boolean hasComponent(String tagName) {
        return componentRegistry.containsKey(tagName);
    }
    
    public Set<String> getAllComponentNames() {
        return new HashSet<>(componentRegistry.keySet());
    }
}
