<div align="center">

# PlainCraft TACZ Gunsmith Render Safety

**防止 TaCZ 枪械工作台渲染空材料配方时触发除零崩溃的客户端安全补丁**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Loader Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![Version 0.1.0-local](https://img.shields.io/badge/Version-0.1.0--local-2F81F7?style=flat-square)
![Status 归档 / 未启用](https://img.shields.io/badge/%E7%8A%B6%E6%80%81-%E5%BD%92%E6%A1%A3%20%2F%20%E6%9C%AA%E5%90%AF%E7%94%A8-orange?style=flat-square)
![License 未声明](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-TaCZ-Gunsmith-Render-Safety?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-TaCZ-Gunsmith-Render-Safety/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-TaCZ-Gunsmith-Render-Safety?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-TaCZ-Gunsmith-Render-Safety/issues)

</div>

---

> [!WARNING]
> **状态：⚠️ 归档 / 当前整合包未启用**
>
> 当前「云游四海」整合包已不再包含 TaCZ 枪械模组，本仓库作为历史兼容补丁归档保留。

## 简介

`PlainCraft TACZ Gunsmith Render Safety` 是一个极简客户端 Mixin 安全补丁，用于修复 **TaCZ（Timeless and Classics Zero）** 枪械工作台界面在渲染含有空材料列表的配方时触发客户端崩溃的问题。

## 问题根因与修复逻辑

TaCZ 的 `com.tacz.guns.client.gui.GunSmithTableScreen.renderIngredient` 在轮播材料图标时，会调用 `Ingredient.getItems()` 并执行 `(int)(currentTimeMillis() / 1000) % items.length`。当某个枪包配方引用了标签解析结果为空的材料时，`getItems()` 返回空数组，导致取模运算抛出 `ArithmeticException: / by zero`。

本补丁通过 `@Pseudo` Mixin（[GunSmithTableScreenSafetyMixin.java](src/main/java/local/plaincraft/taczsafety/mixin/GunSmithTableScreenSafetyMixin.java)）在 `renderIngredient` 内 `@Redirect` 拦截 `Ingredient.getItems()`（Intermediary 签名 `net/minecraft/class_1856.method_8105()[Lnet/minecraft/class_1799;`）：

- 若返回值非空且长度大于 `0`，原样透传；
- 若返回 `null` 或空数组，则首次触发时打印日志提示，并返回包含单个 `ItemStack.EMPTY` 的数组，使槽位安全显示为不可用材料而不崩溃。

```mermaid
flowchart LR
    A["GunSmithTableScreen.renderIngredient"] --> B["拦截 Ingredient.getItems() (method_8105)"]
    B --> C{"返回数组是否为空?"}
    C -- "否" --> D["原样返回候选物品数组"]
    C -- "是" --> E["返回单元素 ItemStack.EMPTY 数组，避免 % 0 除零"]
```

## 模组信息与依赖

| 项目 | 值 |
| --- | --- |
| **Mod ID** | `plaincraft_tacz_gunsmith_render_safety` |
| **当前版本** | `0.1.0-local` |
| **运行环境** | `client`（仅客户端） |
| **维护状态** | `⚠️ 归档 / 当前整合包未启用` |
| **强制依赖** | `fabricloader >= 0.16.9`、`minecraft = 1.21.1`、`java >= 21` |
| **可选联动 (`suggests`)** | `tacz *`（Mixin 配置 `defaultRequire: 0` 且标记 `@Pseudo`） |
| **元数据与 Mixin** | [fabric.mod.json](src/main/resources/fabric.mod.json) · [plaincraft-tacz-gunsmith-render-safety.mixins.json](src/main/resources/plaincraft-tacz-gunsmith-render-safety.mixins.json) |

## 构建说明

本工程使用 **Gradle + Fabric Loom（Official Mojang Mappings）** 与 **JDK 21** 构建，无需额外的 TaCZ 编译期 JAR（通过 `@Pseudo` + Intermediary 目标签名注入）：

```powershell
.\gradlew build
```

构建产物输出至 `build/libs/plaincraft-tacz-gunsmith-render-safety-0.1.0-local.jar`。

## 目录结构

```text
plaincraft-tacz-gunsmith-render-safety/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   │   ├── bug_report.md
│   │   └── feature_request.md
│   └── PULL_REQUEST_TEMPLATE.md
├── src/main/
│   ├── java/local/plaincraft/taczsafety/mixin/
│   │   └── GunSmithTableScreenSafetyMixin.java
│   └── resources/
│       ├── fabric.mod.json
│       └── plaincraft-tacz-gunsmith-render-safety.mixins.json
├── .gitattributes
├── .gitignore
├── build.gradle
├── gradle.properties
└── settings.gradle
```

## 许可证

本仓库源码与构建配置中未包含 `LICENSE` 文件，[fabric.mod.json](src/main/resources/fabric.mod.json) 亦未声明 `license` 字段（**未声明**），仅限 PlainCraft /「云游四海」整合包归档参考。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
