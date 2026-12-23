<p align="center">
  <!--suppress HtmlRequiredAltAttribute -->
<img width="300" src="src/main/resources/img/airpower-bg.svg"/>
</p>

<p align="center">
  <img src="https://svg.hamm.cn?key=Lang&value=Java17&bg=green"/>
  <img src="https://img.shields.io/maven-metadata/v.svg?label=Maven%20Central&metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fcn%2Fhamm%2Fairpower-core%2Fmaven-metadata.xml"/>
</p>

<p align="center">
<a href="https://github.com/AirPowerTeam/AirPower-Core">GitHub</a> / <a href="https://gitee.com/air-power/AirPower-Core">Gitee</a> / <a href="https://central.sonatype.com/namespace/cn.hamm">Maven</a>
</p>

## 目录

- [一、这是个什么项目](#一这是个什么项目)
- [二、如何引入](#二如何引入)
- [三、包结构总览](#三包结构总览)
- [四、通用约定](#四通用约定)
- [五、功能使用说明](#五功能使用说明)
    - [5.1 统一响应与 JSON](#51-统一响应与-json)
    - [5.2 业务异常与断言](#52-业务异常与断言)
    - [5.3 参数校验](#53-参数校验)
    - [5.4 数据模型：字段过滤、脱敏、只读](#54-数据模型字段过滤脱敏只读)
    - [5.5 字典枚举](#55-字典枚举)
    - [5.6 树结构](#56-树结构)
    - [5.7 反射与描述注解](#57-反射与描述注解)
    - [5.8 CSV 导出](#58-csv-导出)
    - [5.9 AES 与 RSA 加解密](#59-aes-与-rsa-加解密)
    - [5.10 AccessToken 令牌](#510-accesstoken-令牌)
    - [5.11 HTTP 请求](#511-http-请求)
    - [5.12 文件操作](#512-文件操作)
    - [5.13 日期时间](#513-日期时间)
    - [5.14 数字、随机、字符串](#514-数字随机字符串)
    - [5.15 异步任务与链路追踪](#515-异步任务与链路追踪)
    - [5.16 主机名](#516-主机名)
- [六、典型接入方式](#六典型接入方式)
- [七、构建与测试](#七构建与测试)
- [八、注意事项](#八注意事项)

---

## 一、这是个什么项目

**AirPower-Core** 是 AirPower 系列的 Java 公共基础包，基于 **Java 17**，不依赖 Spring，提供一套可直接复用的通用能力：

| 类别     | 能力                                                                   |
|----------|------------------------------------------------------------------------|
| Web 基础 | 统一响应体 `Json`、链路追踪 `TraceUtil`、业务异常 `ServiceException`   |
| 数据校验 | Bean Validation 注解 `@Phone` / `@Dictionary`、`ValidateUtil` 谓词校验 |
| 模型处理 | `RootModel` 的字段白名单、只读字段排除、自动脱敏                       |
| 数据结构 | 字典枚举 `IDictionary`、树结构 `TreeUtil`                              |
| 导入导出 | 基于注解的 CSV 导出 `ExportUtil`                                       |
| 安全     | AES / RSA 加解密、HMAC AccessToken、常量时间比较                       |
| 基础设施 | HTTP 客户端、文件工具、时间/数字/随机/字符串工具、异步任务池           |

仓库地址：GitHub / Gitee（见页首链接），Maven 坐标 `cn.hamm:airpower-core`。

## 二、如何引入

使用 Maven 引入（当前版本 `20.0.0`）：

```xml
<dependency>
    <groupId>cn.hamm</groupId>
    <artifactId>airpower-core</artifactId>
    <version>20.0.0</version>
</dependency>
```

如果你的项目已经通过父 POM / BOM 统一管理了 `airpower-core` 版本，可以省略 `<version>`。

依赖说明：

- 运行时自带：`jackson-databind`、`jackson-datatype-jsr310`、`jakarta.validation-api`、`hibernate-validator`、Jakarta EL、
  `slf4j-api`。
- 编译期提供（provided，不会传递）：`lombok`、`jetbrains annotations`。使用本包注解式模型时，你的项目需自行引入 Lombok。
- 日志只依赖 `slf4j-api`，**日志实现由使用方决定**（例如引入 `logback-classic`）。

## 三、包结构总览

| 包                      | 主要类 / 注解                                                                         | 用途                 |
|-------------------------|---------------------------------------------------------------------------------------|----------------------|
| `cn.hamm.airpower.core` | `Json`、`StringUtil`、`NumberUtil`、`RandomUtil`、`TaskUtil`、`TraceUtil`、`HostUtil` | 响应封装与基础工具   |
| `...core.common`        | `RootModel`、`@Meta`、`@ReadOnly`、`IEntity`、`Constant`                              | 数据根模型与通用约定 |
| `...core.access`        | `AccessTokenUtil`                                                                     | 令牌签发与校验       |
| `...core.crypto`        | `AesUtil`、`RsaUtil`                                                                  | 对称 / 非对称加解密  |
| `...core.datetime`      | `DateTimeUtil`、`DateTimeFormatter`                                                   | 时间格式化与运算     |
| `...core.desensitize`   | `@Desensitize`、`DesensitizeType`、`DesensitizeUtil`、`@DesensitizeIgnore`            | 数据脱敏             |
| `...core.dictionary`    | `IDictionary`、`DictionaryUtil`、`@Dictionary`                                        | 字典枚举             |
| `...core.exception`     | `ServiceException`、`IException`                                                      | 业务异常与断言       |
| `...core.export`        | `ExportUtil`、`@Export`、`ExposeAll`                                                  | CSV 导出             |
| `...core.file`          | `FileUtil`                                                                            | 文件读写、压缩、删除 |
| `...core.http`          | `HttpUtil`、`HttpConstant`、`HttpMethod`、`UserAgentUtil`、`UserAgentDevice`           | HTTP 客户端、常量与 UA 解析（15 类设备与中文标签） |
| `...core.reflect`       | `ReflectUtil`、`@Description`、`IFunction`                                            | 反射与描述注解       |
| `...core.tree`          | `ITree`、`TreeUtil`                                                                   | 树结构构建           |
| `...core.validate`      | `ValidateUtil`、`@Phone`、`PatternConstant`                                           | 校验工具与正则       |

## 四、通用约定

1. **实例化方式**：所有 `*Util` 工具类统一声明为 `final` 且构造器私有，禁止继承与外部实例化；纯工具类（`StringUtil`、
   `NumberUtil` 等）全部走静态方法；需要保持状态的类（`Json`、`AesUtil`、`RsaUtil`、`HttpUtil`、
   `AccessTokenUtil`）统一用 `create()` 创建并支持链式调用。
2. **异常约定**：参数非法、业务失败统一抛 `ServiceException`（默认错误码 `500`，令牌相关为 `401`）；`ValidateUtil.valid()` 抛的是
   `jakarta.validation.ValidationException`，接入时需注意区分。
3. **时间约定**：未显式指定时区的方法一律使用 `ZoneId.systemDefault()`；JSON 中的时间统一输出 ISO-8601 字符串。
4. **集合约定**：对外返回的结构化结果（树、导出字段列表等）多为不可修改视图，需要修改请自行拷贝。
5. **字段白名单约定**：`RootModel.excludeNotMeta()` 采用 **fail-closed** 策略，字段及其 getter 上都没有 `@Meta` 一律清空。

## 五、功能使用说明

### 5.1 统一响应与 JSON

`Json` 是全局统一响应体，字段为 `code` / `message` / `data` / `traceId`。

| 方法                                                             | 说明                                               |
|------------------------------------------------------------------|----------------------------------------------------|
| `Json.success(String message)`                                   | 成功响应，`code=200`                               |
| `Json.data(Object data)`                                         | 携带数据的成功响应，默认提示“获取成功”             |
| `Json.data(Object data, String message)`                         | 携带数据并自定义提示                               |
| `Json.error(String message)`                                     | 错误响应，`code=500`                               |
| `Json.error(String message, int code)`                           | 指定错误码                                         |
| `Json.error(String message, int code, Object data)`              | 指定错误码与错误数据                               |
| `Json.error(IException<?> error)`                                | 由错误枚举生成错误响应（取枚举的 code 与 message） |
| `Json.error(IException<?> error, String message[, Object data])` | 覆盖错误文案 / 附加数据                            |
| `Json.show(int code, String message, Object data)`               | 完全自定义三段内容                                 |
| `Json.create()`                                                  | 新建一个默认响应对象，可用 Lombok setter 灵活赋值  |

```java
return Json.data(user, "获取成功");
return Json.error("用户不存在", 1004);
return Json.error(DemoError.NOT_FOUND);
```

`Json` 同时封装了配置好的 `ObjectMapper`：

| 方法                                                      | 说明                                                        |
|-----------------------------------------------------------|-------------------------------------------------------------|
| `Json.toString(Object obj)`                               | 序列化为 JSON 字符串                                        |
| `Json.parse(String json, Class<T> clazz)`                 | 反序列化为指定类                                            |
| `Json.parse(String json, TypeReference<T> ref)`           | 反序列化为泛型类型，如 `new TypeReference<List<User>>() {}` |
| `Json.parseList(String json, Class<? extends T[]> clazz)` | 反序列化为数组                                              |
| `Json.parse2Map(String json)`                             | 反序列化为 `Map<String, Object>`                            |
| `Json.parse2MapList(String json)`                         | 反序列化为 `List<Map<String, Object>>`                      |

序列化配置：忽略未知属性、忽略 `null` 值、空 Bean 不报错、注册 `JavaTimeModule` 且时间输出为 ISO-8601（不是时间戳数字）。解析失败统一抛
`ServiceException`；注意字面量 `"null"` 会被判为非法 JSON。

### 5.2 业务异常与断言

`ServiceException` 是运行时业务异常，默认错误码 `500`：

```java
throw new ServiceException("参数错误");                       // code=500
throw new ServiceException(1004, "用户不存在");              // 自定义 code
throw new ServiceException(1004, "详情", extraData);          // 携带返回给前端的数据
throw new ServiceException("包装底层异常", cause);            // cause 只进日志，不回传前端
throw new ServiceException(DemoError.NOT_FOUND);             // 复用错误枚举
```

`IException<T>` 让**错误枚举直接变成断言工具**，条件成立即抛 `ServiceException(this.code, message, data)`：

| 方法                                               | 触发异常的条件                                  |
|----------------------------------------------------|-------------------------------------------------|
| `show()` / `show(msg)` / `show(msg, data)`         | 无条件抛出                                      |
| `when(boolean)` / `when(boolean, msg[, data])`     | 条件为 `true`                                   |
| `whenNull(Object)`                                 | 对象为 `null`                                   |
| `whenNotNull(Object)`                              | 对象不为 `null`                                 |
| `whenEmpty(Object)`                                | `null`、空白文本、空集合、空数组、空 `Optional` |
| `whenEquals(a, b)` / `whenNotEquals(a, b)`         | 两者相同 / 不同                                 |
| `whenEqualsIgnoreCase` / `whenNotEqualsIgnoreCase` | 忽略大小写后相同 / 不同；任一为 `null` 直接抛   |
| `get()`                                            | 返回枚举自身，便于 `Supplier` 场景              |

```java
public enum DemoError implements IException<DemoError> {
    NOT_FOUND(1004, "数据不存在"),
    DUP_NAME(1005, "名称已存在");

    private final int code;
    private final String message;

    DemoError(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}

DemoError.NOT_FOUND.whenNull(user);                 // user 为 null 时抛 1004
DemoError.DUP_NAME.show("名称 " + name + " 已存在"); // 抛 1005 并覆盖文案
```

### 5.3 参数校验

#### 5.3.1 校验注解

`@Phone`：校验手机号或座机号，作用在字段 / getter 上，**空值直接通过**，非空校验请另配 `@NotNull`。

```java
@NotNull(message = "电话不能为空")
@Phone(message = "电话格式不正确")
private String phone;

@Phone(mobile = false)   // 只允许座机
private String tel;
```

`@Dictionary`：校验整数值是否在字典枚举范围内，配合 `IDictionary` 使用，空值通过。

```java
@Dictionary(value = Gender.class, message = "性别值不合法")
private Integer gender;
```

#### 5.3.2 `ValidateUtil` 谓词方法

`isXxx(String)` 系列均返回 `boolean`：

| 方法                                                      | 含义                                                 |
|-----------------------------------------------------------|------------------------------------------------------|
| `isNumber` / `isInteger`                                  | 数字（可带负号、小数） / 整数                        |
| `isNaturalNumber` / `isNaturalInteger`                    | 自然数（含小数） / 自然整数                          |
| `isLetter` / `isLetterOrNumber` / `isOnlyNumberAndLetter` | 字母 / 字母或数字 / 纯字母数字                       |
| `isChinese`                                               | 中文汉字                                             |
| `isEmail`                                                 | 邮箱                                                 |
| `isMobilePhone` / `isTelPhone`                            | 手机号 / 座机号                                      |
| `isNormalCode`                                            | 普通编码字符（字母、数字、汉字及 `@ # % - _ + / \`） |
| `isChina2Identity`                                        | 18 位二代身份证号（含校验位算法）                    |
| `validRegex(String value, Pattern pattern)`               | 通用正则匹配，超长输入（>256 字符）直接判否          |

#### 5.3.3 校验整个模型

```java
ValidateUtil.valid(model);                       // 按全部约束校验
ValidateUtil.valid(model, WhenCreate.class);     // 只校验指定分组
```

多字段违规时按属性路径排序后取第一条，抛 `jakarta.validation.ValidationException`。在 Web 层可捕获后转成统一响应：

```java
try {
    ValidateUtil.valid(model);
} catch (ValidationException e) {
    return Json.error(e.getMessage());
}
```

验证器是延迟初始化并缓存的；热部署场景可调用 `ValidateUtil.close()` 释放底层 `ValidatorFactory`，下次调用会自动重建。

`PatternConstant` 提供上述正则常量（`EMAIL`、`MOBILE_PHONE`、`TEL_PHONE`、`CHINESE`、`INTEGER` 等），可直接用于 `validRegex`
或自己的匹配逻辑。

### 5.4 数据模型：字段过滤、脱敏、只读

业务模型继承 `RootModel` 后，即可在**控制器返回前**对对象做原地处理（会直接改写对象字段值，且递归处理嵌套模型、集合、Map
中的模型）。

#### 5.4.1 字段白名单 `@Meta`

```java
public class UserModel extends RootModel {
    @Meta
    private Long id;

    @Meta
    private String name;   // 只有标记了 @Meta 的字段会保留

    private String password; // 未标记 → excludeNotMeta() 后被清空
}
```

| 方法                                                                                              | 说明                                                                     |
|---------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|
| `excludeNotMeta()`                                                                                | 清空所有未标 `@Meta` 的字段（字段上找不到时会继续查 getter）             |
| `excludeNotMeta(List<Class<? extends RootModel>> whiteList)`                                      | 白名单内的模型类保留其全部字段，不按 `@Meta` 过滤                        |
| `excludeNotMetaAndDesensitize(List<Class<? extends RootModel>> whiteList, boolean isDesensitize)` | 白名单类在过滤的同时按 `@Desensitize` 脱敏；白名单外的嵌套类只做字段过滤 |

#### 5.4.2 只读字段 `@ReadOnly`

```java
public class UserModel extends RootModel {
    @Meta
    private String name;

    @Meta
    @ReadOnly
    private Date createTime;   // 前端传来的值会被清掉，防止覆盖服务端数据
}

user.

excludeReadOnly();
```

#### 5.4.3 自动脱敏 `@Desensitize`

```java
public class UserModel extends RootModel {
    @Meta
    @Desensitize(DesensitizeType.MOBILE)     // 138****5678
    private String phone;

    @Meta
    @Desensitize(value = DesensitizeType.EMAIL, symbol = "#")
    private String email;

    @Meta
    @Desensitize(value = DesensitizeType.CHINESE_NAME, replace = true, symbol = "某")
    private String realName;                  // 整个字段替换为“某”
}
```

`DesensitizeType` 内置类型及默认保留位数：

| 类型           | 头 / 尾保留                                            | 说明                              |
|----------------|--------------------------------------------------------|-----------------------------------|
| `TELEPHONE`    | 运行时按号码长度取 4 / 4（短号 2 / 2），枚举下限 0 / 0 | 座机                              |
| `MOBILE`       | 3 / 4                                                  | 手机号                            |
| `ID_CARD`      | 6 / 4                                                  | 身份证                            |
| `BANK_CARD`    | 4 / 4                                                  | 银行卡                            |
| `CAR_NUMBER`   | 2 / 1                                                  | 车牌                              |
| `EMAIL`        | 2 / 2                                                  | 邮箱本地部分与域名各留 2 位       |
| `CHINESE_NAME` | 1 / 1                                                  | 中文名                            |
| `ADDRESS`      | 3 / 0                                                  | 地址只留前 3 位                   |
| `IP_V4`        | —                                                      | 中间两段整体替换                  |
| `CUSTOM`       | 0 / 0                                                  | 完全由调用方 `head` / `tail` 决定 |

`head` / `tail` 是**保留下限**，传更小的值也会被抬到该类型的默认位数，避免把敏感位暴露出来。`@Desensitize` 只对 `String`
字段生效，其它类型会保留原值并打印告警。

单独使用脱敏工具（无需继承 `RootModel`）：

```java
DesensitizeUtil.desensitize("13812345678", DesensitizeType.MOBILE, 3, 4); // 138****5678
DesensitizeUtil.desensitize("192.168.1.10", DesensitizeType.IP_V4, 0, 0); // 192.*.*.10
DesensitizeUtil.replace("abcdef", 2, 2, "*");                             // ab**ef
DesensitizeUtil.desensitizeIpv4Address("10.1.1.6");
```

> `@DesensitizeIgnore`（标记方法不脱敏）与 `@ExposeAll`（标记接口整体暴露指定模型类）是供**上层控制器切面**读取的标记注解，Core
> 本身不处理它们。

### 5.5 字典枚举

枚举实现 `IDictionary` 即可作为字典使用：

```java
public enum Gender implements IDictionary {
    MALE(1, "男"),
    FEMALE(2, "女");

    private final int key;
    private final String label;

    Gender(int key, String label) {
        this.key = key;
        this.label = label;
    }

    @Override public int getKey() { return key; }
    @Override public String getLabel() { return label; }
}
```

`IDictionary` 默认提供 `equalsKey(int)` / `notEqualsKey(int)`。

`DictionaryUtil` 常用方法：

| 方法                                                                  | 说明                                                                |
|-----------------------------------------------------------------------|---------------------------------------------------------------------|
| `getDictionary(Class<D>, int key)`                                    | 按 `key` 查字典项，找不到抛 `ServiceException`（data 中带可选列表） |
| `getDictionary(Class<D>, Function<D,Object> extractor, Object value)` | 按任意属性查找                                                      |
| `getDictionaryList(Class<D>)`                                         | 生成为前端准备的下拉列表：`[{key:1,label:"男"}, ...]`               |
| `getDictionaryList(Class<D>, IFunction<D,Object>... lambdas)`         | 自定义输出字段，字段名由 Lambda 方法名首字母小写得到                |

```java
Gender gender = DictionaryUtil.getDictionary(Gender.class, 1);
List<Map<String, Object>> options = DictionaryUtil.getDictionaryList(Gender.class);
// 自定义列：只输出 key 和 label，字段名由 Lambda 方法名首字母小写得到
List<Map<String, Object>> keysOnly = DictionaryUtil.getDictionaryList(
        Gender.class, IDictionary::getKey);
```

`key` 用于落库与传输，`label` 仅用于展示，改动 `label` 不影响历史数据。

### 5.6 树结构

节点实体同时实现 `IEntity<E>` 与 `ITree<E>`：

```java
public class Dept implements IEntity<Dept>, ITree<Dept> {
    private Long id;
    private Long parentId;
    private List<Dept> children = new ArrayList<>();

    @Override public Long getId() { return id; }
    @Override public Dept setId(Long id) { this.id = id; return this; }
    @Override public Long getParentId() { return parentId; }
    @Override public Dept setParentId(Long parentId) { this.parentId = parentId; return this; }
    @Override public List<Dept> getChildren() { return children; }
    @Override public Dept setChildren(List<Dept> children) { this.children = children; return this; }
}
```

| 方法                                                                            | 说明                                  |
|---------------------------------------------------------------------------------|---------------------------------------|
| `TreeUtil.buildTreeList(List<E> list)`                                          | 由平铺列表构建树，返回不可修改列表    |
| `TreeUtil.findByParentId(Long parentId, Function<Long,List<E>> loader)`         | 查直接子节点，返回可修改副本          |
| `TreeUtil.getChildrenIdList(long parentId, Function<Long,List<E>> loader)`      | 收集所有**后代** ID（不含自身）       |
| `TreeUtil.ensureNoChildrenBeforeDelete(long id, Function<Long,List<E>> loader)` | 存在直接子节点时抛 `ServiceException` |
| `TreeUtil.ROOT_ID`                                                              | 根节点 ID，常量 `0L`                  |

```java
List<Dept> tree = TreeUtil.buildTreeList(allDepts);               // parentId 为 null 或 0 视为根
Set<Long> descendantIds = TreeUtil.getChildrenIdList(1L, deptMapper::findByParentId);
TreeUtil.ensureNoChildrenBeforeDelete(1L, deptMapper::findByParentId);
```

数据不完整时（父节点缺失、成环、ID 为空、深度超过 200）只告警并剪枝，不抛异常；孤儿节点不会出现在结果中。

### 5.7 反射与描述注解

`@Description` 可标注类、字段、方法、参数，用于统一取展示文案；未标注时 `ReflectUtil.getDescription(...)` 回退到名字。

`ReflectUtil` 常用方法：

| 方法                                                                    | 说明                                                                                |
|-------------------------------------------------------------------------|-------------------------------------------------------------------------------------|
| `getFieldList(Class<?>)`                                                | 获取类及所有父类的字段列表（跳过 static / transient / synthetic），带缓存、不可修改 |
| `getDeclaredFields(Class<?>)`                                           | 获取当前类声明字段，带缓存                                                          |
| `getField(String name, Class<?>)`                                       | 按名称递归查找字段                                                                  |
| `getFieldValue(Object, Field)` / `setFieldValue(Object, Field, Object)` | 读写字段值；给基本类型设 `null` 会写成零值                                          |
| `clearFieldValue(Object, Field)`                                        | 清空字段值                                                                          |
| `getAnnotation(Class<A>, Class<?> / Method / Field)`                    | 递归查找注解（含接口链与父类）                                                      |
| `getDescription(Class<?> / Method / Field / Parameter)`                 | 取 `@Description` 文案                                                              |
| `getFieldGetter(Field)` / `candidateGetterNames(Field)`                 | Getter 名与候选名（兼容 `isXxx`）                                                   |
| `getLambdaFunctionName(IFunction<?,?>)`                                 | 从可序列化 Lambda 反查方法名                                                        |
| `newInstance(Class<T>)`                                                 | 通过无参构造创建 `RootModel` 实例                                                   |
| `isTheRootClass(Class<?>)`                                              | 是否为 `Object`                                                                     |

`IFunction<T,R>` 是 Serializable 的 `Function`，供需要从 Lambda 反查方法名的场景使用（如字典列配置）。

### 5.8 CSV 导出

在模型字段 / getter 上标注 `@Export`：

```java
public class UserExportModel extends RootModel {
    @Description("姓名")
    @Export(sort = 3)
    private String name;

    @Description("手机号")
    @Export(value = Export.Type.TEXT, sort = 2)
    private String phone;

    @Description("性别")
    @Export(value = Export.Type.DICTIONARY, sort = 1)
    @Dictionary(Gender.class)              // DICTIONARY 列必须同时标 @Dictionary
    private Integer gender;

    @Description("注册时间")
    @Export(value = Export.Type.DATETIME)
    private Long registerTime;

    private String password;               // 没有 @Export → 不导出
}
```

`@Export` 属性：`value`（`TEXT` 默认 / `DATETIME` / `NUMBER` / `DICTIONARY` / `BOOLEAN`）、`sort`（**数值越大越靠前**）、
`remove`（标记为移除）。

导出方式：

```java
// 方式一：一次性拿到 InputStream，适合直接作为下载响应
InputStream in = ExportUtil.toCsvInputStream(rows, UserExportModel.class);

// 方式二：流式写出到 OutputStream（方法内部不关闭流）
try (OutputStream out = response.getOutputStream()) {
    ExportUtil.writeCsv(rows, UserExportModel.class, out);
}
```

辅助方法：`getCsvHeaderList(fields)`、`getCsvValueList(list, fields)`、`getExportFieldList(clazz)`（按类缓存）、
`getCollectWithoutNull(collection, fieldClass)`（过滤 `null` 并按声明类型返回 `Set` / `List`）。

导出细节：内容带 UTF-8 BOM（Excel / WPS 打开中文不乱码）；表头取自 `@Description`；空值写 `-`；逗号、引号、换行会被替换；以
`= + - @` 开头的内容会加 `'` 前缀防公式注入；单列转换失败回退原始文本，不中断整表。

### 5.9 AES 与 RSA 加解密

#### AES

对称加密，算法固定为 `AES/CBC/PKCS5Padding`，密文为 Base64。

```java
byte[] key = "1234567890123456".getBytes(StandardCharsets.UTF_8); // 16 / 24 / 32 字节
AesUtil aes = AesUtil.create().setKey(key);                         // 也可用 setKey(base64Key)

String cipher = aes.encrypt("hello");
String plain = aes.decrypt(cipher);
```

默认 IV 为 `0000000000000000`，可用 `setIv(byte[])` 覆盖（必须 16 字节）。密钥非法、IV 非法、内容非 Base64 均抛
`ServiceException`。

#### RSA

非对称加密，算法固定为 `RSA/ECB/OAEPWithSHA-256AndMGF1Padding`，支持长文本分段加解密。

```java
RsaUtil rsa = RsaUtil.create().setKeySize(2048).setSignAlgorithm("SHA256withRSA");
KeyPair pair = rsa.generateKeyPair();

String publicPem = rsa.getPemPublicKey(pair);   // -----BEGIN PUBLIC KEY----- ...
String privatePem = rsa.getPemPrivateKey(pair); // -----BEGIN PRIVATE KEY----- ...

RsaUtil client = RsaUtil.create().setPublicKey(publicPem);
String cipher = client.publicKeyEncrypt("hello");

RsaUtil server = RsaUtil.create().setPrivateKey(privatePem);
String plain = server.privateKeyDecrypt(cipher);

String sign = server.privateKeySignature("hello");
boolean ok = client.publicKeyVerifySignature("hello", sign);
```

要点：

- `setKeySize(int)` 不得小于 `2048`，默认 `2048`；密钥实际长度必须与配置一致，否则抛异常。
- `setSignAlgorithm(String)` 仅允许 `SHA256withRSA`、`SHA384withRSA`、`SHA512withRSA`、`SHA3-256withRSA`、`SHA3-384withRSA`、
  `SHA3-512withRSA`。
- 密钥字符串支持纯 Base64 或带 PEM 头尾的完整文本；静态工具还有 `convertPublicKeyToPem`、`convertPrivateKeyToPem`、
  `wrapBase64Text`。

### 5.10 AccessToken 令牌

自包含令牌，三段内容经 Base64URL 编码：`过期时间.签名(Base64URL).负载(Base64URL)`，签名算法 `HMAC-SHA-256`，**密钥至少 32
个字符**。

```java
String secret = "0123456789abcdef0123456789abcdef"; // ≥ 32 字符，建议放环境变量

String token = AccessTokenUtil.create()
        .setPayloadId(1001L)                 // 便捷写入 id 负载
        .addPayload("role", "admin")
        .setExpireSecond(3600)               // 也可用 setExpireMillisecond(long)
        .build(secret);

VerifiedToken verified = AccessTokenUtil.create().verify(token, secret);
long id = verified.getPayloadId();           // 1001
Object role = verified.getPayload("role");   // "admin"
Map<String, Object> all = verified.getPayloads();
```

`addPayload` / `removePayload` 可增删任意负载，`build` 要求至少一个负载且必须设置过期时间；`verify`
校验签名（常量时间比较）、格式与过期时间，失败抛 `code=401` 的 `ServiceException`。

### 5.11 HTTP 请求

基于 JDK 11+ `java.net.http.HttpClient`，链式配置，返回 `HttpResponse<String>`。

```java
HttpResponse<String> response = HttpUtil.create()
        .setUrl("https://api.example.com/user")
        .addHeader("Authorization", "Bearer xxx")
        .addCookie("sid", "abc")
        .setTimeoutSecond(10)
        .post("{\"name\":\"hamm\"}");

Json body = Json.parse(response.body(), Json.class);
```

| 方法                                                                                                   | 说明                                            |
|--------------------------------------------------------------------------------------------------------|-------------------------------------------------|
| `create()` / `create(int timeout)`                                                                     | 使用共享客户端，无代理，默认超时 5 秒           |
| `create(ProxyConfig)` / `create(ProxyConfig, int timeout)`                                             | 使用独立客户端并走代理                          |
| `get()` / `post()` / `post(body)` / `put()` / `put(body)` / `patch()` / `patch(body)` / `delete()`     | 发起对应请求；`get()` 仅在当前方法为 GET 时可用 |
| `send()`                                                                                               | 按当前 `method` / `body` 直接发送               |
| `setUrl` / `setBody` / `setMethod` / `setContentType` / `addHeader` / `addCookie` / `setTimeoutSecond` | 链式配置                                        |

`ProxyConfig` 默认 `127.0.0.1:1080`、`Proxy.Type.SOCKS`，可 `setHost` / `setPort` / `setType`。

约定与限制：默认不跟随重定向；连接超时与请求超时都取 `timeoutSecond`；响应体上限 16 MB（超限中止读取并抛 `ServiceException`
）；Cookie 名值含 `; , = CR LF` 会拒绝；`HttpConstant` 提供常用 Header、ContentType、GrantType、状态码与代理头常量，
`HttpMethod` 为请求方法枚举。

### 5.12 文件操作

| 方法                                                                | 说明                                           |
|---------------------------------------------------------------------|------------------------------------------------|
| `getExtension(String fileName)`                                     | 取小写后缀，无后缀返回 `""`                    |
| `formatSize(long size)`                                             | 格式化为 `1.50KB` 这类可读大小                 |
| `createDirectories(String path)`                                    | 递归创建目录                                   |
| `getTodayDirectory()` / `formatDirectory(String)`                   | 今日目录（`yyyyMMdd/`）/ 补尾部分隔符          |
| `saveFile(dir, name, byte[] / String / InputStream, OpenOption...)` | 保存文件（InputStream 版本内部不关闭流）       |
| `assertSafeBaseDirectory(String)`                                   | 校验目录非空、绝对、非根目录                   |
| `assertDeletableDirectory(target, base)`                            | 校验待删目录位于基准目录之内且不是基准目录本身 |
| `deleteDirectory(String directory)`                                 | 递归删除目录（**不可撤销**）                   |
| `zip(String sourceDir, String zipFilePath)`                         | 压缩整个目录为 ZIP，抛 `IOException`           |

```java
FileUtil.createDirectories("/data/export");
FileUtil.saveFile("/data/export", "report.csv", csvBytes);

String dir = FileUtil.assertDeletableDirectory("/data/export/20261213", "/data/export").toString();
FileUtil.deleteDirectory(dir);

FileUtil.zip("/data/export", "/data/export.zip"); // 输出不能位于源目录内部
```

安全约束：保存目录必须是绝对且非根路径；文件名只允许 `[A-Za-z0-9._-]+` 且不含 `..`；目标路径不能是符号链接、必须仍在基准目录内。压缩会跳过符号链接、递归深度上限
200、累计输出上限 10 GB。

### 5.13 日期时间

`DateTimeFormatter` 内置模板：`YEAR`、`MONTH`、`DAY`、`HOUR`、`MINUTE`、`SECOND`、`FULL_DATE`（`yyyy-MM-dd`）、`FULL_TIME`（
`HH:mm:ss`）、`FULL_DATETIME`（`yyyy-MM-dd HH:mm:ss`）、`SHORT_DATETIME`（`MM-dd HH:mm`，不含年份）。

```java
DateTimeUtil.formatCurrent();                                          // 当前时间，默认模板
DateTimeUtil.formatCurrent(DateTimeFormatter.FULL_DATE);               // 2026-12-13
DateTimeUtil.format(System.currentTimeMillis(), "yyyy/MM/dd");        // 自定义模板
DateTimeUtil.format(millis, DateTimeFormatter.FULL_DATETIME, ZoneId.of("Asia/Shanghai"));

Date date = DateTimeUtil.parse("2026-12-13 10:00:00");
Date fromMillis = DateTimeUtil.parse(millis);

DateTimeUtil.addDays(7);              // 7 天后的 Date；也有 addHours/addMinutes/addMonths/addYears...
DateTimeUtil.getStartOfDay();         // 今天 00:00:00.000
DateTimeUtil.getStartOfMonth();       // 当月第一天
DateTimeUtil.getStartOfYear();        // 当年第一天
DateTimeUtil.friendlyFormatSecond(seconds); // “刚刚” / “3天前” / “2小时后”
```

字段读取方法：`getYear/getMonth/getDay/getHour/getMinute/getSecond(Date)` 与对应的 `getCurrentXxx()`，另有
`getLocalDateTime(long)`。`addXxx` 与 `getStartOfXxx` 均同时提供「指定 Date」和「当前时间」两个重载。模板非法、日期格式错误、时间为空等抛
`ServiceException`。

模板枚举自身也支持：`DateTimeFormatter.FULL_DATE.format(millis)`、`formatCurrent()`。

### 5.14 数字、随机、字符串

**NumberUtil**（基于 `BigDecimal` / `BigInteger`，避免浮点误差，越界抛 `ServiceException`）：

```java
NumberUtil.add(0.1, 0.2, 0.3);                              // 0.6
NumberUtil.subtract(10L, 3L, 2L);                           // 5
NumberUtil.multiply(2, 3, 4);                               // 24
NumberUtil.divide(10, 3);                                   // 3.33333333（默认保留 8 位，四舍五入）
NumberUtil.divide(10, 3, 2);                                // 3.33
NumberUtil.round(3.14159, 2, RoundingMode.HALF_UP);         // BigDecimal 3.14
NumberUtil.floor(-1.234, 2);                                // -1.24（向负无穷）
NumberUtil.ceil(1.231, 2);                                  // 1.24（向正无穷）
```

`divide` 的 `scale` 必须在 `0 ~ 8`，除数为 0、`NaN` / 无穷大输入都会抛异常；`long` 系列结果超出范围同样抛异常。

**RandomUtil**（基于 `SecureRandom`）：

```java
RandomUtil.randomString();              // 32 位字母数字
RandomUtil.randomNumbers(6);            // 6 位数字
RandomUtil.randomString("abcXYZ", 8);   // 从指定样本取字符
RandomUtil.randomBytes();               // 32 字节
RandomUtil.randomInt(1, 100);           // [1, 100)
RandomUtil.randomInt(1, 100, true, true); // [1, 100]
```

**StringUtil**：

```java
StringUtil.isEmpty(str);                    // null 或长度为 0
StringUtil.hasText(str);                    // 是否含非空白字符（含 NBSP 判断）
StringUtil.containsWhitespace(str);
StringUtil.trimAllWhitespace(str);          // 去掉所有位置的空白
StringUtil.capitalize("airpower");          // "Airpower"
StringUtil.uncapitalize("AirPower");        // "airPower"
StringUtil.equalsConstantTime(a, b);        // 恒定时间比较，适合令牌 / 签名
StringUtil.equalsIgnoreCaseConstantTime(a, b);
```

### 5.15 异步任务与链路追踪

`TaskUtil` 使用一个**全进程共享**的守护线程池（核心线程数 `max(2, CPU核数)`，最大线程数为其 2 倍，队列容量 1000）：

```java
TaskUtil.run(() -> {
    // 异步逻辑
}, () -> {
    // 更多任务
});

boolean idle = TaskUtil.isIdle();                              // 是否无在途任务
TaskUtil.shutdownAndAwait(10, TimeUnit.SECONDS);               // 关闭并等待排空
```

任务会自动继承提交线程的 TraceID 并在结束后清理；任务内部异常只记录日志，不抛给调用方。队列满时**拒绝执行**并抛
`ServiceException("任务系统繁忙，请稍后重试")`，不会回退到调用线程占用 Web 请求资源。

`TraceUtil` 把 TraceID 放在 SLF4J MDC（键 `X-Trace-ID`）：

```java
TraceUtil.setTraceId(null);     // 传空值时自动生成 UUID
String id = TraceUtil.getTraceId();
TraceUtil.resetTraceId();       // 定时任务等非请求入口先重置，避免沿用残留 ID
TraceUtil.clearTraceId();       // 线程复用场景任务结束后清理
```

要打印到日志，请在日志 pattern 中加入 `%X{X-Trace-ID}`。`HttpConstant.Header.TRACE_ID` 即该头名常量。

### 5.16 主机名

`HostUtil.getHostName()` 获取主机名，结果缓存；解析顺序为 `InetAddress.getLocalHost()` → 系统属性 `hostname` → 环境变量
`COMPUTERNAME` / `HOSTNAME`，都失败返回 `null`（容器中常见）。

## 六、典型接入方式

在 Spring Boot 类项目中，推荐按以下方式把 Core 接入全局链路：

```java
// 1) 请求入口设置/清理 TraceID（Filter 或拦截器）
TraceUtil.setTraceId(request.getHeader(HttpConstant.Header.TRACE_ID));
        try{
        chain.

doFilter(request, response);
}finally{
        TraceUtil.

clearTraceId();
}

// 2) 控制器返回前按模型处理输出
        user.

excludeNotMeta();        // 只留 @Meta 字段
user.

excludeReadOnly();       // 清理只读字段
user.

desensitize();           // 按 @Desensitize 脱敏
return Json.

data(user);

// 3) 全局异常处理统一转成 Json
@ExceptionHandler(ServiceException.class)
public Json handleService(ServiceException e) {
    return Json.error(e.getCode(), e.getMessage(), e.getData());
}

@ExceptionHandler(ValidationException.class)
public Json handleValidation(ValidationException e) {
    return Json.error(e.getMessage());
}
```

`@Scheduled` 等无上游 TraceID 的入口，任务开始前先调用 `TraceUtil.resetTraceId()`。

## 七、构建与测试

环境要求：JDK 17 + Maven。

```bash
mvn clean test      # 运行全部单元测试
mvn clean package   # 打包（同时生成 sources 与 javadoc jar）
```

## 八、注意事项

1. **异常分类**：`ServiceException` 是本包的业务异常；`ValidateUtil.valid()` 抛 `ValidationException`；`FileUtil.zip()` 抛受检
   `IOException`；`RsaUtil.getPrivateKey/getPublicKey` 声明 `throws Exception`，调用方需处理。
2. **原地修改**：`RootModel` 的四个处理方法直接改写对象字段，如需保留原始数据请先拷贝。
3. **元注解是“标记”**：`@Meta`、`@ReadOnly`、`@Desensitize` 由 Core 读取；`@ExposeAll`、`@DesensitizeIgnore` 由上层框架读取，单用
   Core 不会生效。
4. **密钥长度**：AccessToken 密钥至少 32 字符；AES 密钥必须 16/24/32 字节、IV 必须 16 字节；RSA 至少 2048 位且须与 `keySize`
   配置一致。
5. **文件安全**：`saveFile` / `deleteDirectory` 要求绝对路径且非根目录；文件名受白名单限制；`deleteDirectory` 递归删除不可撤销，务必先用
   `assertDeletableDirectory` 限定范围。
6. **时区**：未指定 `ZoneId` 的时间方法都使用系统默认时区，跨时区部署需显式传 `ZoneId`。
7. **不可变返回**：`buildTreeList`、`getExportFieldList`、`getFieldList` 等返回不可修改集合，修改前请自行拷贝。
8. **任务池**：`TaskUtil.shutdownAndAwait()` 会**永久关闭**共享池，仅适合应用停止或测试收尾阶段调用。
