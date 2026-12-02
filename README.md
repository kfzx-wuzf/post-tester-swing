# post-tester-swing

一个最小的 Swing HTTP 请求编辑窗口（Issue #1）。

编辑器是一个轻量 `JPanel`（`src/main/java/RequestEditor.java`），包含：

- 请求方法选择器（`JComboBox`，可选 `GET` / `POST`），默认 `GET`；
- URL 输入框（`JTextField`），默认为空。

`RequestEditor.main` 单独创建标准 `JDK` 的 `JFrame` 并显示该面板。
编辑器只负责编辑请求数据，**不会真正发送网络请求**，可随时读回当前方法和 URL。

## JDK 版本

- JDK 17（仅使用标准 JDK 与 Swing，无需额外依赖）

## 目录结构

```
src/main/java/RequestEditor.java      # 编辑器 JPanel + JFrame 入口
src/test/java/RequestEditorTest.java  # 可独立运行的离线测试类
```

## 编译

```bash
javac -d out/main src/main/java/RequestEditor.java
javac -cp out/main -d out/test src/test/java/RequestEditorTest.java
```

## 运行窗口

```bash
java -cp out/main RequestEditor
```

## 测试

测试只在 EDT 上构建 `JPanel`，断言默认 `GET` / 空 URL、以及改为 `POST`
和 URL 后的读回；不打开窗口、不访问网络，可在无显示环境下离线运行。

`RequestEditorTest` 是带 `main` 入口的独立 `*Test` 类，仅依赖标准 JDK：

```bash
java -cp out/main:out/test RequestEditorTest
```

测试全部通过时输出 `RequestEditorTest: 4 test(s) passed.` 并以 0 退出；
任一断言失败则抛出 `AssertionError` 并以非 0 状态退出。
