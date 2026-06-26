# GameServer - Backend Player Authentication & Security Cluster

<p align="left">
  <a href="./README.md">中文</a> | <b>日本語</b>
</p>

分散型ゲームサーバー **「GameServer」**

本プロジェクトは **Security by Design** の考え方を採用し、Java / Spring Boot と Redis を用いて、高負荷環境を想定した認証・認可基盤を構築しています。

主な実装内容は、APIレートリミット、キャッシュ保護、JWTによるステートレス認証、およびクロスデバイスQRコードログインです。

---

# 技術スタック (Tech Stack)

* **Core Framework:** Java / Spring Boot / Spring Data JPA
* **Database:** MySQL（データ永続化・インデックス最適化）
* **Cache & Session:** Redis（レートリミット・セッション管理・認証コードキャッシュ）
* **Security:** BCrypt（パスワードハッシュ化）、JWT（ステートレス認証）
* **Container:** Docker / Docker Compose
* **Development Tools:** Postman / Swagger / DBeaver / Another Redis Desktop

---

# 開発ロードマップ (Roadmap)

```text
                 Client

                    │

              RequestUtils

                    │

              Spring Security

                    │

              Authentication

                    │

        ┌───────────┼────────────┐

        │           │            │

    Player      Character(x) Monster(x)

        │           │            │

        └───────────┼────────────┘

                    │

                  Redis

                    │
                  MySQL
                 

```

## 1. ユーザー基盤 (User Core & Foundation)

* [x] **基盤設計**

  * `email` を一意キーとして players テーブルを設計
  * DTO による機密情報の分離
  * SpringBootTest を利用した統合テストの整備

* [x] **時刻管理**

  * ユーザーのタイムゾーンに対応
  * created_at / updated_at をデータベース側で自動管理

* [x] **ユーザーライフサイクル**

  * 新規登録
  * ログイン
  * プロフィール更新（パスワード・ニックネーム）
  * アカウント削除

---

## 2. セキュリティ・認証 (Security & Authentication)

* [x] **パスワード保護**

  * BCrypt を利用したソルト付きハッシュ化

* [x] **JWT認証**

  * ステートレス認証
  * 有効期限の検証
  * Logout 時に Redis のセッションを削除

* [x] **多段レートリミット**

  * RequestUtils を実装
  * Redis による IP 単位のアクセス制限
  * SMTP を利用したメール認証
  * 認証コードを5分で自動失効

---

## 3. クロスデバイスQRコード認証

```mermaid
sequenceDiagram

participant PC
participant Backend
participant Redis
participant Mobile

PC->>Backend: Create QR Code
Backend->>Redis: Save UUID (PENDING)
Backend-->>PC: QR Image

loop Polling
PC->>Backend: Query Status
Backend->>Redis: Read Status
Backend-->>PC: PENDING
end

Mobile->>Backend: Scan QR
Backend->>Redis: Update SCANNED

PC->>Backend: Poll Again
Backend-->>PC: SCANNED

Mobile->>Backend: Confirm Login
Backend->>Redis: CONFIRMED

Backend-->>PC: Issue JWT

      
```

* [x] **状態管理（State Machine）**

  * Redis を利用して

```
PENDING
 ↓
SCANNED
 ↓
CONFIRMED
 ↓
EXPIRED
```

の状態遷移を実装

* [x] **リアルタイム状態同期**

  * PC側でスキャン状態をリアルタイム取得
  * ユーザー名・アバターを表示

* [x] **デバイス分離**

  * 認証完了後にPC専用のJWTを新規発行
  * 端末間のセッションを分離

---

# Next To Do

* [ ] キャラクターモジュール
* [ ] モンスターモジュール
