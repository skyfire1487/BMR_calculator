# Android BMR Calculator Client

Android mobile application (Java / Gradle) for calculating Basal Metabolic Rate (BMR) and managing user health records with Create, View, and Modify screens backed by a PHP/MySQL HTTP API.

> **中文摘要**：以 Java 與 Gradle 開發的 Android 基礎代謝率（BMR）計算與紀錄管理 App，支援新增、瀏覽與修改紀錄，並串接 PHP／MySQL 後端 API。

## Activities

- `MainActivity.java` — app entry point
- `AddRecordActivity.java` — BMR calculation and record submission
- `ViewRecordsActivity.java` — list and inspect saved records
- `ModifyRecordActivity.java` — update or delete existing records

## Build

Open in Android Studio (paired with the companion `BMR_calculator_php` backend) or build with `./gradlew assembleDebug`.
