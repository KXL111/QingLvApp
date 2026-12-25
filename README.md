# 轻律 (QingLvApp)

轻量、通透的本地身体记录与训练打卡 Android 应用（Kotlin + Jetpack Compose + SQLite）。

## 功能特点

- **身体记录**：记录体重、体脂率及自定义指标，支持批量记录、单条编辑/删除、趋势迷你图与今日记录进度横幅。
- **今日训练**：推拉腿力量训练（含动作示范与肌群映射、同部位居家备选替换、组次与单只重量参数保存）及跑步机有氧记录。
- **趋势与打卡**：多周期指标曲线（支持拖拽查看）、月度打卡日历（区分无氧/有氧/双练）与连续打卡统计。
- **纯本地存储**：使用本地 SQLite，无需登录或联网。

## 技术栈

- Kotlin 1.9.24
- Jetpack Compose (BOM 2024.06.00) & Material 3
- Android Gradle Plugin 8.3.2 / Compile SDK 34 / Min SDK 26
- SQLiteOpenHelper & JUnit 4
