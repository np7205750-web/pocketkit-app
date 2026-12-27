# 贡献指南

感谢你愿意花时间。这个项目有意保持很小，所以规则也很简单。

## 提 Issue 之前

- 先说清楚**你期望什么**、**实际发生了什么**。崩溃请附 `adb logcat -d | grep pocketkit` 的输出。
- 功能请求请说明使用场景，而不是只给方案。例如「我在咖啡馆要连 Wi-Fi，需要算 WPA 口令」比「加个 WPA 功能」有用得多。

## 提 PR 之前

1. `bash scripts/test.sh` 必须全绿。
2. 能写测试的逻辑，就要写测试。纯逻辑请放进 `src/com/pocketkit/app/core/`，不要在 `android.*` 里做计算。
3. **不要引入第三方依赖**，除非在 Issue 里先达成一致。这是本项目最核心的取舍：零权限、零依赖、可审计。
4. 不要新增权限。如果需要权限，先开 Issue 讨论，并在 PR 里同步更新 README 的「为什么值得信任」一节。
5. 代码风格：4 空格缩进，类与公开方法写中文注释说明「为什么」，不必解释「是什么」。

## 新增一个工具

```java
public class MyTool extends Tool {
    @Override public String id() { return "my-tool"; }
    @Override public String title() { return "工具名"; }
    @Override public String subtitle() { return "一句话说明"; }
    @Override public View createView(MainActivity host) { /* 返回一个 View */ }
}
```

然后在 `MainActivity.tools` 数组里注册。首页会自动出现这张卡片。

## 提交信息

`类型: 简述`，例如 `fix: Base64 解码忽略换行`、`feat: 增加十六进制大小写选项`。
