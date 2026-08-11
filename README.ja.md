# GameServer

> Java 21、Spring Boot、MySQL、Redis を使用した、サーバー権威型ゲームバックエンドの実践プロジェクトです。

<p align="left">
  <a href="./README.md">中文</a> | <b>日本語</b>
</p>

## プロジェクトの目的

GameServer は、プレイヤー認証からハンター、スキル、装備技、モンスター AI、Battle Engine、Redis PVE セッションまでを段階的に実装するプロジェクトです。

主な設計方針：

- **サーバー権威型**：クライアントは操作意図のみを送り、能力値、倍率、装備、解放状態、報酬はサーバー側で検証します。
- **長期状態と一時状態の分離**：MySQL はアカウントとキャラクター資産、Redis は Token、認証コード、QR ログイン、進行中の戦闘を保存します。
- **共通スキルと利用元の分離**：`skills` は共通定義のみを持ち、ハンター、装備、モンスターが個別の関連テーブルを持ちます。
- **業務処理と計算の分離**：Service は検証とオーケストレーション、Battle Engine は純粋なダメージ計算を担当します。

## 現在の状態

- 登録、JWT ログイン、Token 更新、ログアウト、メール認証、QR ログインを実装済み。
- 3 つのハンターセーブスロット、能力値、ゴールド、外観変更を実装済み。
- 6 テーブルのスキルモデル、装備技、モンスタースキルプールを実装済み。
- Redis を利用した PVE セッション、50 分タイムアウト、ターン処理、報酬精算を実装済み。
- Demo フロントエンドから主要フローを実行可能。
- Backend：30 tests passed / 0 failed、Frontend：Vite production build success。

## アーキテクチャ

```mermaid
flowchart TB
    Client["Frontend / Postman / Game Client"] --> Security["Spring Security + JWT Filter"]
    Security --> Controllers["REST Controllers"]

    Controllers --> Auth["Authentication Services"]
    Controllers --> Hunter["Hunter Services"]
    Controllers --> Loadout["Skill Loadout Query"]
    Controllers --> Monster["Monster Services"]
    Controllers --> PVE["PVE Battle Service"]

    Loadout --> HunterSkill["Hunter Skill Service"]
    Loadout --> EquipmentMove["Equipment Move Service"]
    PVE --> Resolver["Hunter Combat Skill Resolver"]
    Resolver --> HunterSkill
    Resolver --> EquipmentMove
    PVE --> MonsterAI["Monster AI / Skill Pool"]
    PVE --> Battle["Battle Service"]
    Battle --> Engine["Battle Engine\n純粋計算"]

    Auth --> Redis[("Redis\nToken / Code / QR")]
    PVE --> RedisBattle[("Redis\nPVE Session / Result / Event")]
    Auth --> MySQL[("MySQL")]
    Hunter --> MySQL
    HunterSkill --> MySQL
    EquipmentMove --> MySQL
    Monster --> MySQL
    PVE --> MySQL
```

## 全体フロー

### 認証

```text
メール認証コード → 登録 → BCrypt パスワード保存
→ ログイン → Access / Refresh Token 発行
→ Redis Token 保存 → JWT Filter → playerId を SecurityContext に保存
```

### スキルロードアウト

```text
ハンター取得
→ ハンター固有スキルと解放状態を確認
→ equipped=true の有効装備をサーバー側で取得
→ 装備技と解放状態を確認
→ hunterSkills / equipmentMoves を別々に返却
```

### PVE

```text
ハンターとモンスターを選択
→ Redis に戦闘セッションを作成
→ skillId または equipmentMoveId を送信
→ スキル元・現在装備・解放・enabled を検証
→ Battle Engine でダメージ計算
→ モンスター AI が有効スキルを重み付き選択
→ HP、勝敗、報酬、Redis セッションを更新
```

ダメージ処理：

```text
攻撃者 → 攻撃力 → スキル倍率 → 対象防御力
→ ダメージ → HP 更新 → 死亡判定 → レスポンス
```

## スキルデータモデル

| テーブル | 責務 |
| --- | --- |
| `skills` | 共通スキル定義とグローバル enabled |
| `hunter_skills` | ハンター固有スキルカタログ |
| `hunter_unlocked_skills` | ハンター固有スキルの解放記録 |
| `equipments` | 装備定義 |
| `hunter_equipments` | ハンターの所持・装備状態 |
| `equipment_moves` | 論理入力、装備技、コンボノード |
| `hunter_unlocked_equipment_moves` | 装備技の解放記録 |
| `monster_skills` | モンスタースキルプールと AI 重み |

解放状態はレコードの存在で表し、`enabled` は一時停止にのみ使用します。

## 主な API

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/players/register` | プレイヤー登録 |
| `POST` | `/api/players/login` | ログイン |
| `GET` | `/api/hunter/selectAll` | セーブスロット一覧 |
| `PATCH` | `/api/hunter/appearance` | 外観のみ変更 |
| `GET` | `/api/hunter-skills?slotId=1` | スキルと現在装備技を取得 |
| `GET` | `/api/monsters` | 有効モンスター一覧 |
| `POST` | `/api/pve-battles` | PVE 開始 |
| `POST` | `/api/pve-battles/{battleId}/attack` | 1 ターン攻撃 |
| `POST` | `/api/pve-battles/{battleId}/abandon` | 戦闘放棄 |

## 起動

必要環境：Java 21、MySQL 8.0+、Redis、Node.js 20+。

Backend：

```powershell
cd backend
.\gradlew.bat bootRun
```

Frontend：

```powershell
cd frontend
pnpm install
pnpm dev
```

Swagger：`http://localhost:8080/swagger-ui.html`

Demo：`http://localhost:5173/`

## テスト

```powershell
cd backend
.\gradlew.bat compileJava
.\gradlew.bat test

cd ..\frontend
pnpm build
```

## 現在の制限

- Redis PVE の分散ロック、冪等性、楽観的バージョン管理は未実装。
- MySQL 報酬トランザクションと Redis セッション終了の整合性対策は未実装。
- 戦闘ルームの装備スナップショット、ランタイムコンボ時間窓、スタミナ、クールダウンは未実装。
- PVP マッチングと戦闘ルームは未実装。

## ドキュメント

- [ドキュメント一覧](backend/docs/README.md)
- [2026-08-11 更新・リファクタリング記録](backend/docs/update-2026-08-11.md)
- [モジュール開発ガイド（中国語）](backend/docs/module-reference.md)
- [スキルシステム・移行ガイド](backend/docs/skill-ownership-and-ai-guide.md)
- [Battle Engine ガイド](backend/docs/battle-engine-guide.md)
- [PVE 開発ガイド](backend/docs/pve-battle-development-guide.md)
- [Frontend Demo ガイド](backend/docs/frontend-demo-guide.md)
