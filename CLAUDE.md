# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 技術棧

Spring Boot 3.5（Java 21）+ MyBatis（`mybatis-spring-boot-starter` 3.0.x）+ Oracle 19c（`ojdbc11`），同時連接兩個 data source。Maven 專案，附 Maven Wrapper。

## 指令

```bash
./mvnw test                                                  # 建置 + 全部測試
./mvnw test -Dtest=MultiDataSourceIntegrationTest            # 單一測試類別
./mvnw test -Dtest=MultiDataSourceIntegrationTest#test19c2InsertIsRolledBack   # 單一測試方法
./mvnw spring-boot:run                                       # 啟動（port 8080）
curl localhost:8080/actuator/health                          # 兩個 data source 的連線狀態都會列出
```

- 測試是**連 `.env` 指定的真實 Oracle 的整合測試**（不是 H2/Testcontainers），連不到資料庫時測試會失敗；只想確認能否編譯時用 `./mvnw -DskipTests package`。
- product 相關測試需要先在 TEST19C2 以 DB_USER_2 執行 `db/test19c2/init.sql`（Oracle 語法，可重複執行，只會重建 `APIDEMO_PRODUCTS`）。
- 若 PATH 上的 `java` 不是 21，以 `./mvnw` 執行即可（Maven 依 `JAVA_HOME` 使用 JDK 21）。

## 環境設定

- 連線資訊放在專案根目錄的 `.env`（`DB_URL_n` / `DB_USER_n` / `DB_PASSWORD_n`，範本為 `.env.example`；Oracle URL 用 SID 為 `jdbc:oracle:thin:@host:1521:SID`，用 service name 為 `jdbc:oracle:thin:@//host:1521/service`），透過 `application.yml` 的 `spring.config.import: optional:file:.env[.properties]` 載入。這是以**工作目錄**為基準的相對路徑，所以必須在專案根目錄啟動（IDE run configuration 也要把 working directory 設成專案根目錄）。`.env` 已加入 `.gitignore`。
- `.env` 是用 properties 格式解析，值不要加引號；Windows 路徑用 `/`，`\` 會被當成跳脫字元。
- Log：Spring Boot 預設的 Logback，console 與檔案同時輸出。檔案寫到 `${LOG_PATH:./logs}/spring.log`（`LOG_PATH` 在 `.env` 設定），輪替規則在 `application.yml` 的 `logging.logback.rollingpolicy`。目前所有等級寫在同一個檔案；`*.mapper` 的 package 設為 debug，會印出 SQL。

## 架構：兩個 data source

兩個 data source 以公司 DB 環境的 SID 命名：`EITCTYN2`（主要，`@Primary`）與 `TEST19C2`。依 Java 慣例，package／目錄／yml key／bean 名稱用小寫（`eitctyn2`、`test19c2`），類別名稱用 PascalCase（`Eitctyn2DataSourceConfig`、`Test19c2DataSourceConfig`），註解與文件中用大寫 SID。

| | EITCTYN2 | TEST19C2 |
|---|---|---|
| 資料庫 | Oracle SID `EITCTYN2`（`DB_*_1`） | Oracle SID `TEST19C2`（`DB_*_2`） |
| 設定類別 | `config/datasource/Eitctyn2DataSourceConfig` | `config/datasource/Test19c2DataSourceConfig` |
| Mapper 介面 package | `com.example.apiserver.eitctyn2.mapper` | `com.example.apiserver.test19c2.mapper` |
| Mapper XML | `resources/mapper/eitctyn2/**/*.xml` | `resources/mapper/test19c2/**/*.xml` |
| Transaction manager | `Eitctyn2DataSourceConfig.TX_MANAGER`（`@Primary`） | `Test19c2DataSourceConfig.TX_MANAGER` |
| 範例 | `UserMapper`/`TripMapper`（`USERS`/`TRIPS` 是從家用 MySQL 沿用的佔位範例，公司 DB 沒有這些表，需換成實際的表） | `ProductMapper` → `APIDEMO_PRODUCTS`（`db/test19c2/init.sql`） |

重要規則：

- **mapper 歸屬看 package 決定**：每個 config 用 `@MapperScan(basePackages=..., sqlSessionFactoryRef=...)` 綁定自己的 `SqlSessionFactory`。新增 mapper 介面時放在對應的 package，XML 放在對應的 `mapper/<db>/` 目錄，`namespace` 填完整介面名稱。放錯 package 會連到錯的資料庫。
- **TEST19C2 的交易一定要指定 transaction manager**：`@Transactional(transactionManager = Test19c2DataSourceConfig.TX_MANAGER)`。沒有指定時會套用 EITCTYN2 的 transaction manager，對 TEST19C2 的 commit/rollback 等於沒作用（測試的 rollback 也一樣，參考 `MultiDataSourceIntegrationTest`）。
- **`application.yml` 裡的 `mybatis.*` 設定不會生效**，因為 `SqlSessionFactory` 是手動建立的。MyBatis 全域設定（例如 `mapUnderscoreToCamelCase`，目前已開啟）要改 `config/datasource/MyBatisSupport`。
- DataSource 是直接綁定 `HikariDataSource`（`app.datasource.<name>.*`），所以屬性名稱要用 `jdbc-url` 和 Hikari 的屬性名稱（`maximum-pool-size` 等），不是 `url`。
- 新增第三個 data source 時，照 TEST19C2 的寫法新增一組 config、mapper package、XML 目錄、`app.datasource.<name>` 設定和 `.env` 變數，**不要**加 `@Primary`。

## 程式碼慣例

- 依資料庫分頂層 package（`eitctyn2/`、`test19c2/`），底下再分 `mapper/`、`model/`、`service/`、`controller/`。共用元件放 `common/`。
- 錯誤回應統一用 `ProblemDetail`（`common/GlobalExceptionHandler`）：找不到資料丟 `NotFoundException` 回 404；unique key 衝突（`DuplicateKeyException`）回 409。
- Oracle mapper 寫法：
  - `useGeneratedKeys` 一定要加 `keyColumn="ID"`，否則 ojdbc 回傳的是 ROWID 而不是 identity 值。
  - 沒有 MySQL 的 `ON UPDATE CURRENT_TIMESTAMP`，UPDATE 時要自己設 `UPDATED_AT = CURRENT_TIMESTAMP`。
  - 沒加引號的識別字一律是大寫，SQL 中的表名、欄位名用大寫書寫；`mapUnderscoreToCamelCase` 對應時不分大小寫，所以 `CREATED_AT` 仍會對應到 `createdAt`。
  - 測試連線用 `SELECT 1 FROM DUAL`。
  - `orai18n` 已加入，讓非 AL32UTF8 字元集（如 ZHT16BIG5、ZHT16MSWIN950）的中文能正確讀寫。
- 唯讀查詢的 DTO 用 Java `record`（MyBatis 透過建構子對應，欄位順序要和 SELECT 的欄位順序一致）。需要 `useGeneratedKeys` 回填 id 的 model 用可變的 JavaBean（例如 `Product`）。
