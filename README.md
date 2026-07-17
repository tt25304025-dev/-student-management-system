# 学生管理システム（College Student Management System）

![Java](https://img.shields.io/badge/Java-17-orange)
![Jakarta EE](https://img.shields.io/badge/Jakarta-Servlet%20%7C%20JSP-blue)
![Oracle](https://img.shields.io/badge/Database-Oracle-red)
![Tomcat](https://img.shields.io/badge/Server-Tomcat%2010-yellow)
![Maven](https://img.shields.io/badge/Build-Maven-brightgreen)

小規模な専門学校の業務を想定した、Web ベースの学生管理システムです。

本プロジェクトは、Jakarta EE、JDBC、Oracle Database を使用し、従来型のレイヤード MVC アーキテクチャに基づいて開発しました。

教職員はブラウザから、学生・教員・コース・履修登録・出席・試験成績などの情報を管理できます。Servlet と Filter のマッピングにはアノテーションを使用せず、`web.xml` による XML 設定を採用しています。


---

## 機能一覧

| 機能 | 状態 |
| ---- | ---- |
| 認証 | ✅ |
| ロールベース認可 | ✅ |
| ダッシュボード | ✅ |
| 学生管理 | ✅ |
| 教員管理 | ✅ |
| コース管理 | ✅ |
| 履修登録 | ✅ |
| 出席 | ✅ |
| 試験成績 | ✅ |
| レポート | ✅ |

### ロール権限

| 機能 | ADMIN | STAFF |
| ---- | ----- | ----- |
| ダッシュボード | 可 | 可 |
| 学生の閲覧／追加／更新 | 可 | 可 |
| 学生の削除 | 可 | 不可 |
| 教員 | 可 | 不可 |
| コースの閲覧 | 可 | 可 |
| コースの追加／編集／削除 | 可 | 不可 |
| 履修登録 | 可 | 不可 |
| 出席 | 可 | 可 |
| 成績の追加／更新 | 可 | 可 |
| 成績の削除 | 可 | 不可 |
| レポート | 可 | 不可 |

---

## 技術スタック

| 区分 | 技術 |
| ---- | ---- |
| 言語 | Java 17 |
| Web 層 | Jakarta Servlet、JSP、JSTL |
| データベース | Oracle Database |
| データアクセス | JDBC（PreparedStatement） |
| サーバー | Apache Tomcat 10 |
| ビルドツール | Maven |
| UI | HTML5、CSS3、Bootstrap 5、JavaScript |
| セキュリティ | BCrypt、セッション認証、ロールチェック |
| ロギング | SLF4J |
| テスト | JUnit 5 |

---

## プロジェクト統計

| 項目 | 値 |
| ---- | -- |
| 言語 | Java |
| Java バージョン | 17 |
| アーキテクチャ | MVC（Servlet / JSP / Service / DAO） |
| データベース | Oracle Database |
| テーブル数 | 7 |
| Oracle シーケンス数 | 7 |
| Servlet 数 | 11 |
| Filter 数 | 3 |
| JSP ページ数 | 28 |
| DAO クラス数 | 8 |
| Service クラス数 | 8 |
| ユーザーロール数 | 2（`ADMIN`、`STAFF`） |

---

## アーキテクチャ

本アプリケーションはレイヤード MVC 構成です。

```text
Browser
   |
   v
Filters（文字コード、認証、認可）
   |
   v
Servlet（Controller）
   |
   v
Service（バリデーション + 業務ルール）
   |
   v
DAO（JDBC）
   |
   v
Oracle Database
   |
   v
JSP View（JSTL / EL）
```

### 各レイヤーの責務

| レイヤー | 責務 |
| -------- | ---- |
| Filter | 文字コード設定、ログイン確認、ロール認可 |
| Controller（Servlet） | HTTP リクエスト受信、Service 呼び出し、View へのフォワード |
| Service | 入力検証と業務ルール |
| DAO | PreparedStatement によるデータベースアクセス |
| View（JSP） | JSTL / Expression Language による HTML 描画 |

### リクエスト処理の流れ

1. ユーザーが `/students` などの URL を開く
2. `CharacterEncodingFilter` が UTF-8 を設定
3. `AuthenticationFilter` がログインセッションを確認
4. `AuthorizationFilter` が `ADMIN` / `STAFF` 権限を確認
5. 対応する Servlet が GET または POST を処理
6. Service が入力を検証し、業務ルールを適用
7. DAO が PreparedStatement で SQL を実行
8. Servlet が `WEB-INF/views` 配下の JSP へフォワード

ログインの例：

```text
POST /login
 → LoginServlet
 → AuthService.login()
 → UserDAO.findByEmail()
 → BCrypt パスワード照合
 → セッション作成
 → /dashboard へリダイレクト
```

ベースパッケージ：`com.thushan.studentmanagement`

---

## データベース設計

### テーブル

| テーブル | 説明 |
| -------- | ---- |
| `SMS_USERS` | ログインアカウント（`ADMIN` / `STAFF`） |
| `SMS_STUDENTS` | 学生情報 |
| `SMS_TEACHERS` | 教員情報 |
| `SMS_COURSES` | コース一覧 |
| `SMS_ENROLLMENTS` | 学生のコース履修 |
| `SMS_ATTENDANCE` | 日次出席 |
| `SMS_RESULTS` | 試験点数と評定 |

### リレーション

```text
SMS_STUDENTS ──┐
               ├── SMS_ENROLLMENTS
SMS_COURSES  ──┘

SMS_STUDENTS ──┐
               ├── SMS_ATTENDANCE
SMS_COURSES  ──┘

SMS_STUDENTS ──┐
               ├── SMS_RESULTS
SMS_COURSES  ──┘
```

### キー・制約・インデックス

- 全テーブルに主キー（`USER_ID`、`STUDENT_ID`、`TEACHER_ID`、`COURSE_ID`、`ENROLLMENT_ID`、`ATTENDANCE_ID`、`RESULT_ID`）
- 履修登録・出席・成績から学生およびコースへの外部キー
- メール、学籍番号、社員番号、コースコードの一意制約
- 同一学生・コース・日付の出席は一意
- 学生＋コースごとに有効な履修（`ENROLLED`）は 1 件
- 点数は 0〜100 に制約
- ステータス、ロール、コース、出席日など、よく絞り込む列にインデックス

### Oracle シーケンス

| シーケンス | 用途 |
| ---------- | ---- |
| `SMS_USER_SEQ` | ユーザー |
| `SMS_STUDENT_SEQ` | 学生 |
| `SMS_TEACHER_SEQ` | 教員 |
| `SMS_COURSE_SEQ` | コース |
| `SMS_ENROLLMENT_SEQ` | 履修登録 |
| `SMS_ATTENDANCE_SEQ` | 出席 |
| `SMS_RESULT_SEQ` | 成績 |

SQL スクリプト：

```text
src/main/resources/database.sql
```

---

## スクリーンショット

### ダッシュボード

ログイン後のサマリーカードと最近の学生一覧。

![ダッシュボード](docs/screenshots/ダッシュボード.png)

### 学生

検索・フィルター・追加・更新・削除ができる学生一覧。

![学生](docs/screenshots/学生.png)

### 教員

教員管理（ADMIN のみ）。

![教員](docs/screenshots/教員.png)

### コース

コース一覧の閲覧と管理。

![コース](docs/screenshots/コース.png)

### 履修登録

学生をコースに登録（ADMIN のみ）。

![履修登録](docs/screenshots/履修登録.png)

### 出席

日次出席の登録と履歴閲覧。

![出席](docs/screenshots/出席.png)

### 成績

試験点数と自動評定計算。

![成績](docs/screenshots/成績.png)

### レポート

サマリー表とブラウザ印刷対応（ADMIN のみ）。

![レポート](docs/screenshots/レポート.png)

---

## プロジェクト構成

```text
student-management-system/
├── pom.xml
├── README.md
├── run.bat
├── stop.bat
├── docs/
│   └── screenshots/
└── src/
    ├── main/
    │   ├── java/com/thushan/studentmanagement/
    │   │   ├── controller/
    │   │   ├── dao/
    │   │   │   └── impl/
    │   │   ├── filter/
    │   │   ├── model/
    │   │   ├── service/
    │   │   ├── exception/
    │   │   └── util/
    │   ├── resources/
    │   │   ├── database.properties.example
    │   │   └── database.sql
    │   └── webapp/
    │       ├── assets/
    │       │   ├── css/
    │       │   ├── js/
    │       │   └── images/
    │       ├── index.jsp
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/
    │               ├── common/
    │               ├── student/
    │               ├── teacher/
    │               ├── course/
    │               ├── enrollment/
    │               ├── attendance/
    │               ├── result/
    │               └── report/
    └── test/java/com/thushan/studentmanagement/
```

Servlet マッピングと Filter は `src/main/webapp/WEB-INF/web.xml` に定義しています。

---

## インストール手順

### 前提条件

- JDK 17 以上
- Apache Maven 3.8+
- Apache Tomcat 10.x
- Oracle Database（XE でも可）
- Git（任意）

### 1. プロジェクトを開く

```bash
cd student-management-system
```

### 2. データベース接続を設定する

`database.properties.example` をコピーして `database.properties` を作成し、環境に合わせて編集します。

```bash
copy src\main\resources\database.properties.example src\main\resources\database.properties
```

例：

```properties
db.url=jdbc:oracle:thin:@localhost:1521:ORCL
db.username=student_admin
db.password=your_password
db.driver=oracle.jdbc.OracleDriver
```

`database.properties` は Git 管理対象外です（ローカル設定用）。

### 3. Oracle Database をセットアップする

アプリケーションユーザーを作成します（必要に応じて `SYSTEM` で実行）：

```sql
CREATE USER student_admin IDENTIFIED BY your_password;
GRANT CONNECT, RESOURCE, CREATE VIEW TO student_admin;
ALTER USER student_admin QUOTA UNLIMITED ON USERS;
```

`student_admin` で接続し、次を実行します。

```text
src/main/resources/database.sql
```

テーブル、シーケンス、インデックス、サンプルユーザー、サンプルデータが作成されます。

### 4. プロジェクトをビルドする

```bash
mvn clean package
```

単体テストの実行：

```bash
mvn test
```

### 5. Tomcat にデプロイする

WAR ファイルをコピーします。

```text
target/student-management-system.war
→ <TOMCAT_HOME>/webapps/
```

Tomcat を起動し、次の URL を開きます。

```text
http://localhost:8080/student-management-system/
```

IntelliJ IDEA や Eclipse で Tomcat 10 の実行構成からデプロイすることもできます。

### Windows での簡単起動

1. JDK 17 または 21 をインストールし、`JAVA_HOME` を設定  
   例：`C:\Program Files\Java\jdk-21`
2. Maven と Oracle Database をインストール
3. `database.properties.example` をコピーして `database.properties` を作成・編集
4. `run.bat` をダブルクリック

`run.bat` の動作：

- `JAVA_HOME` を使用（`PATH` 上の古い Java 8 を回避）
- WAR をビルド
- 初回実行時に必要なら Tomcat 10 を `tools\` にダウンロード
- アプリをデプロイして起動
- ブラウザを開く

停止は `stop.bat` を使用します。

> `java -version` が 1.8 と表示されても JDK 21 をインストール済みなら、実行前に `JAVA_HOME` を JDK 21 のフォルダに設定してください。

---

## 初期ログイン情報

| ロール | メール | パスワード |
| ------ | ------ | ---------- |
| ADMIN | `admin@college.com` | `Admin@123` |
| STAFF | `staff@college.com` | `Staff@123` |

パスワードは `SMS_USERS` に BCrypt ハッシュとして保存されています。

---

## バリデーション

- 必須項目チェック
- メール／電話番号の形式チェック
- 日付パースチェック
- 点数は 0〜100
- コース料金は負の値不可
- 学籍番号／メール／社員番号／コースコードの重複防止
- 有効な履修の重複防止
- 出席の重複防止（同一学生・コース・日付）

### 評定計算

| 点数 | 評定 |
| ---- | ---- |
| 75–100 | A |
| 65–74 | B |
| 55–64 | C |
| 40–54 | S |
| 0–39 | F |

---

## セキュリティ

実装済みのセキュリティ機能：

- BCrypt によるパスワードハッシュ
- セッションベース認証
- ロールベース認可フィルター
- PreparedStatement による SQL インジェクション対策
- サーバーサイド入力検証
- ログアウト時のセッション無効化
- セッションタイムアウト（30 分）
- `web.xml` での HttpOnly セッション Cookie 設定
- JSTL のエスケープ（`c:out`）による XSS リスク低減
- ユーザー向けエラーページでスタックトレース非表示

---

## 今後の改善案

- 一覧画面のページネーション
- マスタデータの論理削除
- 教員のコース担当割り当て
- レポートの CSV エクスポート
- コネクションプール（例：Tomcat JDBC プール）
- パスワードリセットフローの改善

---

## 既知の制限事項

- ローカルでの動作確認向けであり、マルチテナント本番用途ではない
- メール通知機能なし
- 学生書類のファイルアップロードなし
- レポートは表形式のみ（PDF 生成なし）
- STAFF の権限はパスベースでシンプル
- Oracle Database は手動インストール・設定が必要

---

## ドキュメント整備計画

`docs/` ディレクトリには現在スクリーンショットがあります。今後の追加候補：

```text
docs/
├── architecture.png
├── erd.png
├── workflow.png
├── class-diagram.png
├── sequence-login.png
└── screenshots/
```

これらの図は今後のドキュメント整備対象であり、現時点では未収録です。

---

## 学習成果

本プロジェクトを通じて、次の内容を実践しました。

- Tomcat 10 上での Java Servlet / JSP 開発
- Spring Boot を使わない MVC 構成
- Oracle のシーケンスと制約を使った JDBC
- セッションログインとロールベースアクセス制御
- サーバーサイドバリデーションとカスタム例外
- JUnit による基本的な単体テスト
- Maven WAR アプリケーションのパッケージングとデプロイ

---

## 作者

| 項目 | 内容 |
| ---- | ---- |
| **氏名** | Thushan Theekshana |
| **職種** | Java Backend Developer |
| **所在地** | Tokyo, Japan |
| **GitHub** | [tt25304025-dev](https://github.com/tt25304025-dev) |
| **LinkedIn** | [Thushan Rathnayaka](https://www.linkedin.com/in/thushan-rathnayaka-b82714263/) |

ご意見や改善提案がございましたら、GitHub Issue よりお知らせください。