# GameServer

> セキュリティ、拡張可能な戦闘ロジック、サーバー権威型の状態管理を重視した Java ゲームバックエンドです。

<p align="left">
  <a href="./README.md">中文</a> | <b>日本語</b>
</p>

## このプロジェクトを作る理由

GameServer は、プレイヤー認証からハンター、スキル、モンスター、PVE 戦闘へ段階的に拡張していく実践プロジェクトです。

単に API を作るだけでなく、実際のゲームバックエンドで重要になる課題を学ぶことを目的としています。具体的には、**クライアントを信頼しないこと**、**状態の責務を明確にすること**、**高頻度の一時データと長期資産を適切に分離すること**、そして継続的な機能追加でも保守しやすい構造を保つことです。

- **Security by Design**：パスワードの非平文保存、JWT 認証、Redis によるログイン状態・認証コード・レート制限管理。
- **サーバー権威型**：攻撃力、防御力、HP、スキル倍率、報酬はサーバー側で取得・計算し、クライアントは `skillId` などの意図だけを送信します。
- **再利用可能な戦闘コア**：Battle Engine はハンターやモンスターのエンティティに依存せず、将来の PVP/PVE で共用できます。
- **段階的な設計**：MySQL はプレイヤー、ハンター、スキル、モンスターなどの長期資産を保存し、Redis は QR ログイン、進行中の PVE、短期戦闘履歴を管理します。

## アーキテクチャ

```mermaid
flowchart TB
    Client["Client / Postman"] --> Security["Spring Security + JWT Filter"]
    Security --> Controllers["REST Controllers"]

    Controllers --> Auth["Authentication Service"]
    Controllers --> Hunter["Hunter Service"]
    Controllers --> Monster["Monster Service"]
    Controllers --> Pve["PVE Battle Service"]

    Pve --> Skills["Hunter Skill Service / Monster AI"]
    Skills --> Battle["Battle Service"]
    Battle --> Engine["Battle Engine\n純粋なダメージ計算"]

    Auth --> Redis[("Redis\nToken / QR / レート制限")]
    Pve --> Redis
    Auth --> MySQL[("MySQL\nプレイヤー / ハンター / スキル / モンスター")]
    Hunter --> MySQL
    Monster --> MySQL
    Skills --> MySQL
    Pve --> MySQL
```

## 実装済みモジュール

### プレイヤーとセキュリティ

- 登録、メール認証コード、ログイン、Token 更新、ログアウト、ニックネーム・パスワード変更、アカウント削除。
- BCrypt パスワードハッシュ、JWT ステートレス認証、Redis Token 管理。
- Redis を使った認証コードキャッシュと API レート制限。
- QR ログイン状態機械：`PENDING → SCAN → CONFIRMED → EXPIRED`。

### ハンターとスキル

- 3 つのハンターセーブスロット、作成、照会、削除、外観のみの変更。
- HP、攻撃力、防御力、スタミナ、魔人ゲージ、ランク経験値、ゴールド。
- `skills` はスキル定義を保存し、`hunter_skills` はハンターが習得済みで使用可能なスキルを限定します。

### モンスターと戦闘

- `monsters` は再利用可能なモンスターテンプレートで、基本ステータスと報酬を保存します。
- `monster_skills` はモンスターのスキルプールで、`MonsterAiService` が重みに従ってターンごとのスキルを選択します。
- Battle Engine の処理：攻撃力 → スキル倍率 → 対象防御力 → ダメージ → HP 変化 → 死亡状態。
- PVE は Redis に戦闘セッション、結果、ターンイベントを保存し、勝利時にサーバー側でゴールドと経験値を精算します。

## 技術スタック

| 分野 | 技術 |
| --- | --- |
| 言語・フレームワーク | Java 21、Spring Boot、Spring Web、Spring Validation |
| 永続化 | Spring Data JPA、MySQL |
| キャッシュ・短期状態 | Redis、Spring Data Redis |
| セキュリティ | Spring Security、JWT、BCrypt |
| API・テスト | Swagger/OpenAPI、Postman、JUnit 5、Mockito |
| ビルド | Gradle |

## ディレクトリ構成

```text
backend/
├── src/main/java/com/sbeam/gameserver/
│   ├── battle/        # ステートレスな戦闘計算コア
│   ├── controller/    # HTTP API
│   ├── entity/        # JPA エンティティと状態列挙型
│   ├── pojo/DTO/      # リクエスト、レスポンス、セッションモデル
│   ├── repository/    # MySQL データアクセス
│   └── service/       # 認証、ハンター、スキル、モンスター、PVE の業務処理
└── docs/              # SQL 初期化スクリプトと開発ドキュメント
```

## 次の予定

- [ ] PVE のスタミナ消費、クールダウン、ドロップ精算。
- [ ] Redis PVE セッションの並行実行ロックとタイムアウトのバックグラウンド掃除。
- [ ] PVP マッチング/ルームと戦闘状態同期。
- [ ] 管理者権限、およびスキル・モンスター設定管理 API。

## ドキュメント

- `backend/docs/battle-engine-guide.md`：Battle Engine の使い方。
- `backend/docs/monster-development-guide.md`：モンスターテンプレートと API。
- `backend/docs/skill-ownership-and-ai-guide.md`：ハンター・モンスターのスキルプール設計。
- `backend/docs/redis-pve-battle-guide.md`：Redis PVE セッションと報酬精算。
