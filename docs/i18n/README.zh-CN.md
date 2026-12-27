# LaneDeck — 指南与概述

LaneDeck 是一款专为竞技游泳运动员、大师队及游泳教练设计的离线优先专业游泳伴侣应用。它集成了池畔 4 色指针配速时钟、临界游泳速度 (CSS) 计算、SWOLF 划水效率追踪以及湿手友好的训练卡组管理功能。

## 主要功能

- **池畔配速时钟**：针对明亮泳池环境及防水使用优化的模拟/数字 4 色指针定时器。
- **CSS (Critical Swim Speed) 计算器**：通过 400 米和 200 米计时测试即时计算 100 米阈值配速。
- **SWOLF 效率追踪器**：用于游泳高尔夫优化的实时划水次数计数及间歇计时。
- **湿手训练卡组管理器**：在水滴干扰下也能无缝管理自定义游泳训练和重复组。
- **快捷设置磁贴与小组件**：直接从通知栏或主屏幕即时启动配速时钟。
- **Gemini 白板 OCR 识别**：离线扫描教练白板，将手写内容转化为结构化的数字训练卡组。
- **双端收费架构**：功能完备的免费离线版本，并可通过可选的 Pro 升级解锁云端同步与高级分析功能。

## 功能矩阵

| 功能 | 免费版 (Free) | 专业版 (Pro) |
| :--- | :---: | :---: |
| 池畔配速时钟及快捷磁贴 | 支持 | 支持 |
| CSS & SWOLF 计算器 | 支持 | 支持 |
| 湿手训练卡组管理 | 支持 | 支持 |
| 白板 OCR 扫描 | 仅本地 | 云端增强 |
| 高级间歇分析 | 基础 | 完整 |
| 云端同步与备份 | 不支持 | 支持 |

## 构建说明

1. 确保已配置 JDK 17 及 Android SDK 35 (`ANDROID_HOME`)。
2. 运行调试构建：
   ```bash
   ./gradlew assembleFossDebug
   ```
3. 运行完整 QA 及验证：
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## 隐私政策

LaneDeck 是一款 100% 离线优先的应用，不收集任何遥测数据或追踪信息。请参阅 [Northfield Software LTD 隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck)。

## 许可协议

Copyright 2026 Northfield Software LTD. 遵循 Apache-2.0 许可证授权。
