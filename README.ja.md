# GameServer - Backend Player Authentication & Security Cluster

<p align="left">
  <a href="./README.md">中文</a> | <b>日本語</b>
</p>

高負荷・高脅威の環境を想定した、独自の分散型ゲームサーバーシステム **「GameServer」** のコアとなるプレイヤー認証・安全防御モジュールです。

本モジュールでは、単に機能を満たすだけでなく、設計段階から堅牢性を組み込む **"Security by Design"** の思想に基づき、高并发なAPI限流、キャッシュ穿透対策、安全なセッション管理を Java/Spring Boot と Redis を用いて実装しています。

---

##  技術スタック (Tech Stack)

* **Core Framework:** Java / Spring Boot / Spring Data JPA
* **Database:** MySQL (データの永続化、インフラ最適化)
* **Caching & Security Control:** Redis (限流処理、セッション管理、検証コードキャッシュ)
* **Security Tools:** BCrypt (パスワードハッシュ化), JWT (ステートレス認可)
* **Containerization:** Docker / Docker Compose
* **API Testing & Docs:** Postman, Swagger, DBeaver, Another Redis Desktop

---

## 開発進捗とロードマップ (Roadmap)

### 1.  ユーザー基盤と工程最適化 (User Core & Foundation)
- [x] **データ構造の最適化**：`email` を一意の識別子として `players` テーブルを統合。DTO パターンによる機密データの露出防止、および `SpringBootTest`（全量インテグレーションテスト）による DB 通信の安定化。
- [x] **グローバル対応と自動監査**：フロントエンドのローカル時区への自動同期、および DB 側での作成/更新日時（`created_at`/`updated_at`）の自動挿入。
- [x] **ライフサイクルの完遂**：新規登録、ログイン、アカウント情報変更（パスワード/ニックネーム）、退会処理のビジネスロジックを全面実装。

### 2.  セキュリティ強化と流量制御 (Security & Anti-Hacking)
- [x] **暗号化防御**：**BCrypt** アルゴリズムを採用し、ソルト付きハッシュ化によるパスワード安全ストレージを実現。
- [x] **ステートレス認証**：**JWT 認証トークン**によるセッション管理、有効期限検証、トークン奪取防止の実装。ログアウト時の Redis セッション完全破棄。
- [x] **多段階限流（Anti-DDoS）**：`RequestUtils` を新設し、**Redis** による限流を実装（単一 IP：1秒>1回で429エラー、10分以内最大5回）。**SMTP リアルメール検証**（5分自動破棄）を導入し、キャッシュ穿透を根絶。

---

##  今後の拡張計画 (Next To Do)
- [ ] **高トラフィック制御**：**Redisson（トークンバケット）**を用いた精密な分散型限流の導入、および **JMeter** によるマルチスレッド高並列負荷テストの実施。
- [ ] **大規模データ防御・最適化**：**ブルームフィルター（Bloom Filter）**の自作による不正リクエスト遮断。数千万件規模に達した場合のテーブルパーティショニングとクエリ最適化の検証。
- [ ] **ゲーム通信トポロジー**：地域限定（リージョン）による遅延最小化、および『モンスターハンター』のような **P2P（ホスト・クライアント型）通信**における遅延・ジッタ最適化アーキテクチャの設計。