# Vue.js Component Completion Plugin

一个专为 Vue.js 开发者设计的 IntelliJ IDEA 插件，提供智能的组件补全、文档提示和开发辅助功能。

## 主要功能

### 🎯 智能组件补全
- **组件标签补全**：自动提示 Element Plus、Element UI、Ant Design Vue 等组件库的组件标签
- **属性补全**：根据当前组件类型提供相关属性的智能提示
- **事件补全**：提示 `@click`、`@change` 等事件
- **插槽补全**：提示 `#default`、`#prefix` 等插槽
- **属性值补全**：提供枚举类型属性的可选值列表

### 📚 文档提示
- **组件文档**：悬停时显示完整的组件文档信息
- **属性文档**：显示属性的类型、默认值、描述和可选值
- **事件文档**：显示事件的参数和描述
- **插槽文档**：显示插槽的作用域参数和描述

### 🔍 自动组件库检测
- **无需手动配置**：自动检测项目中使用的 UI 组件库
- **支持的组件库**：
  - Element Plus (`element-plus`)
  - Element UI (`element-ui`)
  - Ant Design Vue (`ant-design-vue`)

## 项目结构

```
vuejs-component-completion-plugin/
├── build.gradle                    # Gradle 构建配置
├── settings.gradle                 # Gradle 设置
├── README.md                       # 项目说明
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── vuejs/
        │           └── plugin/
        │               ├── action/                          # 动作类
        │               │   ├── DetectComponentLibrariesAction.java
        │               │   └── ShowComponentDocumentationAction.java
        │               ├── completion/                      # 补全功能
        │               │   └── VueComponentCompletionContributor.java
        │               ├── detection/                       # 组件库检测
        │               │   └── ComponentLibraryDetector.java
        │               ├── documentation/                   # 文档功能
        │               │   └── VueComponentDocumentationProvider.java
        │               ├── metadata/                        # 元数据
        │               │   └── ComponentMetadataRegistry.java
        │               ├── model/                           # 数据模型
        │               │   ├── ComponentLibrary.java
        │               │   ├── ComponentInfo.java
        │               │   ├── ComponentProperty.java
        │               │   ├── ComponentEvent.java
        │               │   └── ComponentSlot.java
        │               └── reference/                       # 引用处理
        │                   └── VueComponentReferenceContributor.java
        └── resources/
            └── META-INF/
                └── plugin.xml              # 插件配置
```

## 支持的组件

### Element Plus (`el-` 前缀)
- `el-button` - 按钮组件
- `el-input` - 输入框组件
- `el-table` - 表格组件
- `el-dialog` - 对话框组件
- `el-form` - 表单组件
- `el-select` - 下拉选择组件

### Element UI (`el-` 前缀)
- `el-button` - 按钮组件
- `el-input` - 输入框组件

### Ant Design Vue (`a-` 前缀)
- `a-button` - 按钮组件
- `a-input` - 输入框组件

## 使用示例

### 组件标签补全
```vue
<template>
  <div>
    <!-- 输入 "el-b" 会提示 el-button -->
    <el-butto  <!-- 自动补全为 el-button -->
    
    <!-- 输入 "a-b" 会提示 a-button -->
    <a-butto    <!-- 自动补全为 a-button -->
  </div>
</template>
```

### 属性补全
```vue
<template>
  <el-button 
    type="prim  <!-- 提示 primary、success、warning 等 -->
    size="smal   <!-- 提示 large、default、small -->
    :disabled="  <!-- 属性绑定提示 -->
  >
  </el-button>
</template>
```

### 事件补全
```vue
<template>
  <el-button
    @clic        <!-- 提示 @click 事件 -->
    @chan        <!-- 提示 @change 等相关事件 -->
  >
  </el-button>
</template>
```

### 插槽补全
```vue
<template>
  <el-input>
    <template #pre  <!-- 提示 #prefix、#suffix 等插槽 -->
    </template>
  </el-input>
</template>
```

## 构建和运行

### 环境要求
- JDK 11+
- IntelliJ IDEA 2023.2+
- Gradle

### 构建插件
```bash
# 构建插件
./gradlew buildPlugin

# 生成的插件在 build/distributions/ 目录下
```

### 运行开发版本
```bash
# 在沙盒环境中运行插件
./gradlew runIde
```

### 发布插件
```bash
# 验证插件
./gradlew verifyPlugin

# 构建可发布的版本
./gradlew buildPlugin
```

## 扩展开发

### 添加新的组件库支持
在 `ComponentLibraryDetector.java` 中添加新的组件库检测逻辑，然后在 `ComponentMetadataRegistry.java` 中添加组件定义。

### 添加新组件
在 `ComponentMetadataRegistry.java` 中的对应组件库初始化方法中添加新的 `ComponentInfo` 定义。

## 技术栈
- **语言**: Java 11
- **框架**: IntelliJ Platform SDK
- **构建工具**: Gradle
- **目标平台**: IntelliJ IDEA 2023.2+

## 许可证
MIT License

## 贡献
欢迎提交 Issue 和 Pull Request！
