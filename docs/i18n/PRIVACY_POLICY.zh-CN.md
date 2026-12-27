# 隐私政策 — LaneDeck

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**软件包 ID：** `com.northfield.lanedeck`

## 1. 本地优先与离线架构
LaneDeck 旨在泳池畔完全离线运行，无需注册账户。训练卡组、临界游泳速度 (CSS) 测试记录、SWOLF 划水日志以及显示偏好均安全存储在您设备本地的加密 Room SQLite 数据库及 Jetpack DataStore 中。我们绝不收集任何分析数据、行为遥测或第三方广告标识符。

## 2. 可选的 Google 账号登录与云端战队同步
如果您选择在 Pro 与同步界面中通过 Google Credential Manager 登录：
- 身份验证采用 Google Identity Platform 租户隔离（`lane-deck-fw42h`）。
- 您登录的 UID 和电子邮箱仅用于在受租户锁定安全规则保护的命名 Cloud Firestore 数据库（`lane-deck`）内划分您的私有文档。
- 您可以随时退出登录；本地卡组仍可在离线状态下正常访问。

## 3. 可选的教练白板 OCR (Firebase AI Logic)
当 Pro 用户点击白板笔记或附加训练照片上的**导入至卡组**时，所选图像与教练速记提示将通过 TLS 严格发送至 Firebase AI Logic (`gemini-2.5-flash`)，专用于为您的卡组解析结构化训练块。图像绝不出售、用于广告或在后台扫描。若处于离线状态或未配置，LaneDeck 将自动回退至端侧确定性解析器。

## 4. Google Play 计费
订阅服务（`lanedeck_pro_monthly`、`lanedeck_pro_yearly`）及永久买断（`lanedeck_pro_lifetime`）均由 Google Play Billing Library v8 独家处理。Northfield Software LTD 从不接收或存储您的支付卡详细信息。

## 5. 导出与权限
- `POST_NOTIFICATIONS` 和 `FOREGROUND_SERVICE_SPECIAL_USE`：仅在您启动活跃的池畔出发计时器通知时使用。
- CSV、JSON 及防水踢板 PDF 导出文件将写入应用专属作用域文件或供用户显式分享；导出的电子表格已对 CSV 公式前缀进行中和处理。

## 6. 数据删除与支持
如需请求删除云端同步卡组或咨询隐私相关问题，请通过 `maanindersinghsidhu@gmail.com` 与我们联系，或致函 Northfield Software LTD, 89 Queens Head Road, Birmingham, UK。
