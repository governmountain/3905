package com.vuejs.plugin.metadata;

import com.vuejs.plugin.model.ComponentExample;

import java.util.*;

public class ComponentExamplesProvider {
    private static final ComponentExamplesProvider INSTANCE = new ComponentExamplesProvider();
    
    private final Map<String, List<ComponentExample>> examplesCache = new HashMap<>();
    
    private ComponentExamplesProvider() {
        initializeExamples();
    }
    
    public static ComponentExamplesProvider getInstance() {
        return INSTANCE;
    }
    
    private void initializeExamples() {
        examplesCache.put("el-button", createButtonExamples());
        examplesCache.put("el-input", createInputExamples());
        examplesCache.put("el-table", createTableExamples());
        examplesCache.put("el-dialog", createDialogExamples());
        examplesCache.put("el-form", createFormExamples());
        examplesCache.put("el-select", createSelectExamples());
    }
    
    public List<ComponentExample> getExamples(String tagName) {
        List<ComponentExample> examples = examplesCache.get(tagName);
        return examples != null ? examples : Collections.emptyList();
    }
    
    public boolean hasExamples(String tagName) {
        return examplesCache.containsKey(tagName) && !examplesCache.get(tagName).isEmpty();
    }
    
    private List<ComponentExample> createButtonExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-button>默认按钮</el-button>\n" +
            "  <el-button type=\"primary\">主要按钮</el-button>\n" +
            "  <el-button type=\"success\">成功按钮</el-button>\n" +
            "  <el-button type=\"warning\">警告按钮</el-button>\n" +
            "  <el-button type=\"danger\">危险按钮</el-button>\n" +
            "</template>"
        ));
        
        examples.add(new ComponentExample(
            "按钮尺寸",
            "使用 size 属性控制按钮大小",
            "<template>\n" +
            "  <el-button size=\"large\">大型按钮</el-button>\n" +
            "  <el-button>默认按钮</el-button>\n" +
            "  <el-button size=\"small\">小型按钮</el-button>\n" +
            "</template>"
        ));
        
        examples.add(new ComponentExample(
            "点击事件处理",
            "使用 @click 绑定点击事件",
            "<template>\n" +
            "  <el-button type=\"primary\" @click=\"handleClick\">\n" +
            "    点击我\n" +
            "  </el-button>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ElMessage } from 'element-plus'\n" +
            "\n" +
            "const handleClick = () => {\n" +
            "  ElMessage.success('按钮被点击了！')\n" +
            "}\n" +
            "</script>"
        ));
        
        examples.add(new ComponentExample(
            "加载状态",
            "使用 loading 属性设置加载中状态",
            "<template>\n" +
            "  <el-button type=\"primary\" :loading=\"loading\" @click=\"submitForm\">\n" +
            "    提交\n" +
            "  </el-button>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "import { ElMessage } from 'element-plus'\n" +
            "\n" +
            "const loading = ref(false)\n" +
            "\n" +
            "const submitForm = async () => {\n" +
            "  loading.value = true\n" +
            "  try {\n" +
            "    await new Promise(resolve => setTimeout(resolve, 2000))\n" +
            "    ElMessage.success('提交成功！')\n" +
            "  } finally {\n" +
            "    loading.value = false\n" +
            "  }\n" +
            "}\n" +
            "</script>"
        ));
        
        return examples;
    }
    
    private List<ComponentExample> createInputExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-input v-model=\"input\" placeholder=\"请输入内容\" />\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "const input = ref('')\n" +
            "</script>"
        ));
        
        examples.add(new ComponentExample(
            "密码输入框",
            "使用 show-password 属性显示切换密码图标",
            "<template>\n" +
            "  <el-input\n" +
            "    v-model=\"password\"\n" +
            "    type=\"password\"\n" +
            "    placeholder=\"请输入密码\"\n" +
            "    show-password\n" +
            "  />\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "const password = ref('')\n" +
            "</script>"
        ));
        
        examples.add(new ComponentExample(
            "文本域",
            "使用 type=\"textarea\" 创建文本域",
            "<template>\n" +
            "  <el-input\n" +
            "    v-model=\"textarea\"\n" +
            "    type=\"textarea\"\n" +
            "    placeholder=\"请输入内容\"\n" +
            "    :rows=\"4\"\n" +
            "    autosize\n" +
            "  />\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "const textarea = ref('')\n" +
            "</script>"
        ));
        
        return examples;
    }
    
    private List<ComponentExample> createTableExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-table :data=\"tableData\" style=\"width: 100%\">\n" +
            "    <el-table-column prop=\"date\" label=\"日期\" width=\"180\" />\n" +
            "    <el-table-column prop=\"name\" label=\"姓名\" width=\"180\" />\n" +
            "    <el-table-column prop=\"address\" label=\"地址\" />\n" +
            "  </el-table>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "const tableData = [\n" +
            "  {\n" +
            "    date: '2016-05-02',\n" +
            "    name: '王小虎',\n" +
            "    address: '上海市普陀区金沙江路 1518 弄'\n" +
            "  },\n" +
            "  {\n" +
            "    date: '2016-05-04',\n" +
            "    name: '王小虎',\n" +
            "    address: '上海市普陀区金沙江路 1517 弄'\n" +
            "  }\n" +
            "]\n" +
            "</script>"
        ));
        
        examples.add(new ComponentExample(
            "自定义列模板",
            "使用插槽自定义列内容",
            "<template>\n" +
            "  <el-table :data=\"tableData\" style=\"width: 100%\">\n" +
            "    <el-table-column prop=\"date\" label=\"日期\" width=\"180\" />\n" +
            "    <el-table-column prop=\"name\" label=\"姓名\" width=\"180\" />\n" +
            "    <el-table-column label=\"操作\" width=\"180\">\n" +
            "      <template #default=\"scope\">\n" +
            "        <el-button size=\"small\" type=\"primary\" @click=\"handleEdit(scope.row)\">\n" +
            "          编辑\n" +
            "        </el-button>\n" +
            "        <el-button size=\"small\" type=\"danger\" @click=\"handleDelete(scope.row)\">\n" +
            "          删除\n" +
            "        </el-button>\n" +
            "      </template>\n" +
            "    </el-table-column>\n" +
            "  </el-table>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ElMessage } from 'element-plus'\n" +
            "\n" +
            "const tableData = [\n" +
            "  { date: '2016-05-02', name: '王小虎', address: '上海市普陀区金沙江路 1518 弄' }\n" +
            "]\n" +
            "\n" +
            "const handleEdit = (row) => {\n" +
            "  ElMessage.info(`编辑: ${row.name}`)\n" +
            "}\n" +
            "\n" +
            "const handleDelete = (row) => {\n" +
            "  ElMessage.warning(`删除: ${row.name}`)\n" +
            "}\n" +
            "</script>"
        ));
        
        return examples;
    }
    
    private List<ComponentExample> createDialogExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-button type=\"text\" @click=\"dialogVisible = true\">\n" +
            "    点击打开 Dialog\n" +
            "  </el-button>\n" +
            "\n" +
            "  <el-dialog\n" +
            "    v-model=\"dialogVisible\"\n" +
            "    title=\"提示\"\n" +
            "    width=\"30%\"\n" +
            "  >\n" +
            "    <span>这是一段信息</span>\n" +
            "    <template #footer>\n" +
            "      <span class=\"dialog-footer\">\n" +
            "        <el-button @click=\"dialogVisible = false\">取消</el-button>\n" +
            "        <el-button type=\"primary\" @click=\"dialogVisible = false\">\n" +
            "          确定\n" +
            "        </el-button>\n" +
            "      </span>\n" +
            "    </template>\n" +
            "  </el-dialog>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "const dialogVisible = ref(false)\n" +
            "</script>"
        ));
        
        return examples;
    }
    
    private List<ComponentExample> createFormExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-form :model=\"form\" label-width=\"120px\">\n" +
            "    <el-form-item label=\"活动名称\">\n" +
            "      <el-input v-model=\"form.name\" />\n" +
            "    </el-form-item>\n" +
            "    <el-form-item label=\"活动区域\">\n" +
            "      <el-select v-model=\"form.region\" placeholder=\"请选择活动区域\">\n" +
            "        <el-option label=\"区域一\" value=\"shanghai\" />\n" +
            "        <el-option label=\"区域二\" value=\"beijing\" />\n" +
            "      </el-select>\n" +
            "    </el-form-item>\n" +
            "    <el-form-item>\n" +
            "      <el-button type=\"primary\" @click=\"onSubmit\">创建</el-button>\n" +
            "      <el-button>取消</el-button>\n" +
            "    </el-form-item>\n" +
            "  </el-form>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { reactive } from 'vue'\n" +
            "import { ElMessage } from 'element-plus'\n" +
            "\n" +
            "const form = reactive({\n" +
            "  name: '',\n" +
            "  region: ''\n" +
            "})\n" +
            "\n" +
            "const onSubmit = () => {\n" +
            "  ElMessage.success('提交成功!')\n" +
            "  console.log('submit!', form)\n" +
            "}\n" +
            "</script>"
        ));
        
        return examples;
    }
    
    private List<ComponentExample> createSelectExamples() {
        List<ComponentExample> examples = new ArrayList<>();
        
        examples.add(ComponentExample.basicUsage(
            "<template>\n" +
            "  <el-select v-model=\"value\" placeholder=\"请选择\">\n" +
            "    <el-option\n" +
            "      v-for=\"item in options\"\n" +
            "      :key=\"item.value\"\n" +
            "      :label=\"item.label\"\n" +
            "      :value=\"item.value\"\n" +
            "    />\n" +
            "  </el-select>\n" +
            "</template>\n" +
            "\n" +
            "<script setup>\n" +
            "import { ref } from 'vue'\n" +
            "\n" +
            "const value = ref('')\n" +
            "\n" +
            "const options = [\n" +
            "  { value: '选项1', label: '黄金糕' },\n" +
            "  { value: '选项2', label: '双皮奶' },\n" +
            "  { value: '选项3', label: '蚵仔煎' }\n" +
            "]\n" +
            "</script>"
        ));
        
        return examples;
    }
}
