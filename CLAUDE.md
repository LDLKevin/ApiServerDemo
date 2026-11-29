# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 技術棧

Spring Boot 3.5（Java 21）+ MyBatis（`mybatis-spring-boot-starter` 3.0.x）+ MySQL，同時連接兩個 data source。Maven 專案，附 Maven Wrapper。

## 指令

```bash
./mvnw test                                                  # 建置 + 全部測試
./mvnw test -Dtest=MultiDataSourceIntegrationTest            # 單一測試類別
./mvnw test -Dtest=MultiDataSourceIntegrationTest#test19c2InsertIsRolledBack   # 單一測試方法
./mvnw spring-boot:run                                       # 啟動（port 8080）
curl localhost:8080/actuator/health                          # 兩個 data source 的連線狀態都會列出
```

- 測試是**連真實本機 MySQL 的整合測試**（不是 H2/Testcontainers），執行前兩個 MySQL（3306、3307）都必須在跑。
- 重置第二個資料庫的 schema 與測試資料（可重複執行）：
  `mysql -h 127.0.0.1 -P 3307 -u app_user -p --default-character-set=utf8mb4 < db/test19c2/init.sql`
- 若 PATH 上的 `java` 不是 21，以 `./mvnw` 執行即可（Maven 依 `JAVA_HOME` 使用 JDK 21）。

## 環境設定

- 連線資訊放在專案根目錄的 `.env`（`DB_URL_n` / `DB_USER_n` / `DB_PASSWORD_n`），透過 `application.yml` 的 `spring.config.import: optional:file:.env[.properties]` 載入。這是以**工作目錄**為基準的相對路徑，所以必須在專案根目錄啟動（IDE run configuration 也要把 working directory 設成專案根目錄）。`.env` 已加入 `.gitignore`。
- `.env` 是用 properties 格式解析，值不要加引號。

## 架構：兩個 data source

兩個 data source 以公司 DB 環境的 SID 命名：`EITCTYN2`（主要，`@Primary`）與 `TEST19C2`。依 Java 慣例，package／目錄／yml key／bean 名稱用小寫（`eitctyn2`、`test19c2`），類別名稱用 PascalCase（`Eitctyn2DataSourceConfig`、`Test19c2DataSourceConfig`），註解與文件中用大寫 SID。

| | EITCTYN2 | TEST19C2 |
|---|---|---|
| 資料庫 | `travel_planner` @ 3306（`DB_*_1`） | `my_db` @ 3307（`DB_*_2`） |
| 設定類別 | `config/datasource/Eitctyn2DataSourceConfig` | `config/datasource/Test19c2DataSourceConfig` |
| Mapper 介面 package | `com.example.apiserver.eitctyn2.mapper` | `com.example.apiserver.test19c2.mapper` |
| Mapper XML | `resources/mapper/eitctyn2/**/*.xml` | `resources/mapper/test19c2/**/*.xml` |
| Transaction manager | `Eitctyn2DataSourceConfig.TX_MANAGER`（`@Primary`） | `Test19c2DataSourceConfig.TX_MANAGER` |
| Schema 管理 | **由其他專案以 Flyway 管理，本專案只讀，不要改 schema 或寫入** | `db/test19c2/init.sql` |

重要規則：

- **mapper 歸屬看 package 決定**：每個 config 用 `@MapperScan(basePackages=..., sqlSessionFactoryRef=...)` 綁定自己的 `SqlSessionFactory`。新增 mapper 介面時放在對應的 package，XML 放在對應的 `mapper/<db>/` 目錄，`namespace` 填完整介面名稱。放錯 package 會連到錯的資料庫。
- **TEST19C2 的交易一定要指定 transaction manager**：`@Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)`。沒有指定時會套用 EITCTYN2 的 transaction manager，對 my_db 的 commit/rollback 等於沒作用（測試的 rollback 也一樣，參考 `MultiDataSourceIntegrationTest`）。
- **`application.yml` 裡的 `mybatis.*` 設定不會生效**，因為 `SqlSessionFactory` 是手動建立的。MyBatis 全域設定（例如 `mapUnderscoreToCamelCase`，目前已開啟）要改 `config/datasource/MyBatisSupport`。
- DataSource 是直接綁定 `HikariDataSource`（`app.datasource.<name>.*`），所以屬性名稱要用 `jdbc-url` 和 Hikari 的屬性名稱（`maximum-pool-size` 等），不是 `url`。
- 新增第三個 data source 時，照 TEST19C2 的寫法新增一組 config、mapper package、XML 目錄、`app.datasource.<name>` 設定和 `.env` 變數，**不要**加 `@Primary`。

## 程式碼慣例

- 依資料庫分頂層 package（`eitctyn2/`、`test19c2/`），底下再分 `mapper/`、`model/`、`service/`、`controller/`。共用元件放 `common/`。
- 錯誤回應統一用 `ProblemDetail`（`common/GlobalExceptionHandler`）：找不到資料丟 `NotFoundException` 回 404；unique key 衝突（`DuplicateKeyException`）回 409。
- 唯讀查詢的 DTO 用 Java `record`（MyBatis 透過建構子對應，欄位順序要和 SELECT 的欄位順序一致）。需要 `useGeneratedKeys` 回填 id 的 model 用可變的 JavaBean（例如 `Product`）。
