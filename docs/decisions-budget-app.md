# 记账 App 决策记录

grilling 强度：3 细问（用户选定）

## 已确定

| # | 结论 | 理由 |
|---|---|---|
| 1 | 拷打强度选「3 细问」 | 用户明确指定 |
| 2 | 只给用户自己用，单人单机 | 用户明确说明；不需要多用户、权限体系 |
| 3 | 纯本机存储，不做云同步 | 用户明确说明；免服务器、免账号、免持续费用 |
| 4 | 记账范围以「日常收支」为主 | 用户明确说明 |
| 5 | 界面走极简风 | 用户明确说明 |
| 6 | 交付形态是可直接安装的 APK | 用户明确说明；是否上架应用商店待确认 |
| 7 | 源码用 git 上传到用户的 GitHub | 用户明确说明 |
| 8 | 保留本决策记录文件 | 便于后续追溯取舍 |
| 9 | 账户只保留「微信 / 支付宝」两个选项 | 用户明确说明；够用且不拖慢记账 |
| 10 | 分类：默认分类 + 可自定义 | 用户明确说明 |
| 11 | 报表：月度概览 + 分类占比 + 搜索筛选 | 用户明确说明 |
| 12 | 备份：做导出 / 导入 | 用户明确说明 |
| 13 | GitHub 上传走 `gh` 一次性浏览器授权 | 用户选定方案 B |
| 14 | 技术方案选 A：Kotlin + Jetpack Compose + Room | 用户确认；官方原生栈，单平台单 App，维护成本最低 |
| 15 | GitHub 仓库公开，发布前检查无敏感信息 | 用户明确说明 |
| 16 | 项目文件放在 F 盘当前工作目录 | 用户明确说明 |

## 待定问题

- 分类体系：是否需要自定义分类，默认分类有哪些
- 最低支持系统版本：暂定 Android 8.0（API 26），覆盖绝大多数设备
- 仓库名：暂定 `budget-app`，创建前可改
- 签名方式：先交付 debug APK；长期更新需要自备 keystore（不提交进仓库）
- `gh auth login` 授权尚未完成，推送前需要用户操作一次

## 技术方案（architect）

选定方案 A：

- 技术栈：Kotlin + Jetpack Compose（Material 3）+ Room（SQLite）
- 构建：Gradle 9.9.3 + AGP 9.5.3，JDK 25（本机已装，Gradle 9.1+ 支持运行）
- 实际落地版本：AGP 9.3.0、Kotlin 2.5.0、KSP 2.3.15、Room 2.8.5、Compose BOM 2024.10.01
- compileSdk 37（已安装平台）、minSdk 26、targetSdk 36
- 图表：Compose Canvas 自绘环形图，不引入第三方图表库
- 备份：JSON 完整备份（可恢复）+ CSV 报表（给人看）
- 你得自己管的东西：无密钥、无服务器；仅发布签名 keystore 需自行保管

## 实现过程中的修正

| 问题 | 原因 | 处理 |
|---|---|---|
| AGP 拒绝构建 | 项目路径含中文（`F:\工作文件\...`），AGP 默认禁止 | 在 `gradle.properties` 加 `android.overridePathCheck=true` |
| Room 2.6.1 + KSP 报错 `unexpected jvm signature V` | Room 2.6.1 依赖 KSP 1.9.0 API，解析不了 Kotlin 2.5 字节码 | Room 升级到 2.8.5（依赖 KSP 2.0.10，兼容 KSP2） |
| 图标 `Backup` / `Category` 找不到 | 属 material-icons-extended，未引入 | 改用 core 包内的 `Settings` / `List` |
| 金额显示不一致 | `format` 省略整数的 `.00`，`formatPlain` 固定两位 | 统一为固定两位小数（单元测试抓到） |
| 悬浮按钮遮挡账目金额 | 列表未给右下角留空间 | 首页账目行加右侧 72dp 内边距，搜索页不加 |

## 迭代：账单三分类筛选 + 快捷输入

- 首页账单列表拆成「总账目 / 支出 / 收入」三个 Tab，由 `HomeListType` 驱动；
  `TransactionDao.observeInRange` 增加 `isExpense` 参数，用 `-1` 表示全部，SQL 层直接过滤。
- 原图表 Tab 改名「支出占比 / 收入占比」，避免和账单筛选 Tab 语义混淆。
- 「记一笔」金额框上方加 `2.5` / `8` / `10` 快捷金额，备注框下方加 `早饭` / `中饭` / `晚饭` 快捷备注，
  点击直接填入对应值，已选项高亮。
- 悬浮按钮遮挡改为列表底部留 88dp 内边距，替代原先的逐行右侧留白。

## 验证记录

- 单元测试 9 项全部通过（`MoneyTest` 5 项、`DateRangeTest` 4 项）
- 模拟器 `kkt35`（API 35）实测：记账、汇总、环形图、搜索筛选、分类管理、导出、导入恢复
- 备份恢复实测：导出 13 个分类 + 1 笔账目 → 清空数据库 → 导入 → 首页数据完全还原
- 三分类筛选实测：总账目 2 笔 / 支出 1 笔 / 收入 1 笔，切换即时生效
- 快捷输入实测：点击 `¥8` 与 `早饭` 后输入框正确填入并高亮；用 `2.5` 保存成功，支出汇总随之更新

## 环境下已查明的事实

- Android SDK 已安装，platforms android-34 / android-35 / android-37.0，build-tools 34.0.0 / 36.0.0
- 模拟器 AVD `kkt35`（android-35 default x86_64，3GB RAM）可用
- JDK 25 已安装，JAVA_HOME 已配置
- 未安装：Android Studio、Flutter；Gradle 由 wrapper 自带
- 网络：Gradle 发行版、Maven Central、Google Maven、GitHub 均可达
- Git 可用；`gh` 已安装（2.106.1），GitHub 授权待完成
