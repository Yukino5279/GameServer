# GameServer

> 基于 Java 21、Spring Boot、MySQL 与 Redis 的服务端权威型游戏后端实践项目。

<p align="left">
  <b>中文</b> | <a href="./README.ja.md">日本語</a>
</p>

## 项目目标

GameServer 从玩家认证开始，逐步扩展到猎人存档、技能与装备招式、怪物 AI、Battle Engine 和 Redis PVE 会话。项目重点不是堆叠接口，而是练习真实游戏服务器中的状态归属、客户端不可信、战斗校验、数据迁移和模块解耦。

核心原则：

- **服务端权威**：客户端只提交操作意图，属性、倍率、装备、解锁状态和奖励由服务端读取。
- **长期与临时状态分离**：MySQL 保存账号和角色资产，Redis 保存 Token、验证码、二维码登录和活跃战斗。
- **来源与公共定义分离**：`skills` 只保存公共战斗数据，猎人、装备和怪物分别维护自己的技能来源。
- **计算与业务分离**：Service 负责编排和权限校验，Battle Engine 只负责纯数学伤害计算。
- **可迁移设计**：玩家解锁记录不会因为技能临时禁用而丢失。

## 当前状态

- 玩家注册、JWT 登录、刷新、登出、二维码登录和账号管理已实现。
- 三个猎人存档位、猎人属性、金币和外观修改已实现。
- 六表技能模型、装备招式、怪物技能池及来源校验已完成。
- PVE 回合战斗、50 分钟任务超时、Redis 会话和奖励结算已实现。
- Demo 前端可图形化跑通登录、猎人、怪物、技能与 PVE 流程。
- 后端 `compileJava` 通过，完整测试为 **30 项、0 失败、0 错误**。
- 前端 Node 语法检查与 Vite 生产构建通过。

## 整体架构

```mermaid
flowchart TB
    Client["Frontend / Postman / Game Client"] --> Security["Spring Security + JWT Filter"]
    Security --> Controllers["REST Controllers"]

    Controllers --> Auth["Authentication Services"]
    Controllers --> Hunter["Hunter Services"]
    Controllers --> Loadout["Hunter Skill Query Service"]
    Controllers --> Monster["Monster Services"]
    Controllers --> PVE["PVE Battle Service"]

    Loadout --> HunterSkill["Hunter Skill Service"]
    Loadout --> EquipmentMove["Equipment Move Service"]
    PVE --> Resolver["Hunter Combat Skill Resolver"]
    Resolver --> HunterSkill
    Resolver --> EquipmentMove
    PVE --> MonsterAI["Monster AI / Monster Skill Service"]
    PVE --> BattleService["Battle Service"]
    BattleService --> Engine["Battle Engine\n纯数学计算"]

    Auth --> Redis[("Redis\nToken / 验证码 / QR")]
    PVE --> RedisBattle[("Redis\nPVE Session / Result / Event")]

    Auth --> MySQL[("MySQL")]
    Hunter --> MySQL
    HunterSkill --> MySQL
    EquipmentMove --> MySQL
    Monster --> MySQL
    MonsterAI --> MySQL
    PVE --> MySQL
```

## 完整业务流程

### 1. 玩家认证

```text
注册验证码 → 注册账号 → BCrypt 保存密码
→ 登录 → 签发 Access Token / Refresh Token
→ Redis 保存有效 Token
→ JwtAuthenticationFilter 验证请求
→ SecurityContext 保存 playerId
```

二维码登录状态：

```text
PENDING → SCAN → CONFIRMED → 客户端轮询获得 Token
                     └→ EXPIRED
```

### 2. 猎人存档

```text
JWT playerId → 查询三个存档位
→ 创建猎人 → 创建基础属性
→ 查询 / 修改外观 / 删除存档
```

猎人长期数据存放在 `hunter_profiles` 与 `hunter_attributes`，包括等级、经验、金币、HP、攻击、防御和耐力。

### 3. 技能与装备招式

```text
GET /api/hunter-skills?slotId=1
→ 根据 playerId 查找猎人
→ 查询猎人自身技能目录与解锁记录
→ HunterEquipmentProvider 查询 equipped=true 的全部有效装备
→ 查询当前装备的招式与解锁记录
→ 返回 hunterSkills 与 equipmentMoves 两组数据
```

技能来源校验：

```text
猎人自身技能：skills.enabled
             AND hunter_skills.enabled
             AND 默认可用或存在 hunter_unlocked_skills

装备招式：skills.enabled
         AND equipment_moves.enabled
         AND 服务端确认当前装备
         AND 默认可用或存在 hunter_unlocked_equipment_moves

怪物技能：skills.enabled
         AND monster_skills.enabled
         AND 属于当前怪物技能池
```

### 4. PVE 战斗

```mermaid
sequenceDiagram
    participant C as Client
    participant P as PveBattleService
    participant R as Skill Resolver
    participant B as BattleService
    participant E as BattleEngine
    participant M as MonsterAI
    participant Redis as Redis Session
    participant DB as MySQL

    C->>P: 创建战斗(slotId, monsterId)
    P->>DB: 读取猎人、属性、怪物模板
    P->>Redis: 保存 50 分钟战斗会话
    C->>P: 攻击(skillId 或 equipmentMoveId)
    P->>R: 校验技能来源、装备、解锁、全局开关
    R-->>P: 返回可信 skillId
    P->>B: 猎人攻击
    B->>DB: 读取技能倍率
    B->>E: 攻击力 × 倍率 - 防御
    E-->>P: 伤害、剩余 HP、死亡状态
    alt 怪物存活
        P->>M: 从启用技能池按权重选择技能
        P->>B: 怪物反击
        P->>Redis: 更新会话与事件
    else 怪物死亡
        P->>DB: 增加金币与经验
        P->>Redis: 保存结果并结束会话
    end
    P-->>C: PveBattleResponse
```

Battle Engine 的固定流程：

```text
攻击方 → 攻击力 → 技能倍率 → 目标防御
→ 实际伤害 → HP 变化 → 死亡判断 → 返回
```

## 模块总览

| 模块 | 主要职责 | 详细文档 |
| --- | --- | --- |
| Authentication / Security | 注册、JWT、Redis Token、邮件验证码、二维码登录 | [模块开发手册](backend/docs/module-reference.md) |
| Hunter | 存档位、属性、金币、外观与猎人归属校验 | [模块开发手册](backend/docs/module-reference.md) |
| Skill | 公共技能、猎人目录、解锁记录和全局开关 | [技能系统指南](backend/docs/skill-ownership-and-ai-guide.md) |
| Equipment Move | 当前装备、逻辑输入、装备招式与连招结构 | [技能系统指南](backend/docs/skill-ownership-and-ai-guide.md) |
| Monster | 怪物模板、技能池和加权 AI 选技 | [怪物开发指南](backend/docs/monster-development-guide.md) |
| Battle Engine | 与实体无关的伤害数学计算 | [战斗引擎指南](backend/docs/battle-engine-guide.md) |
| PVE | 战斗编排、Redis 会话、超时和奖励结算 | [PVE 开发指南](backend/docs/pve-battle-development-guide.md) |
| Frontend Demo | 图形化调用完整后端流程 | [前端 Demo 指南](backend/docs/frontend-demo-guide.md) |

## 数据库模型

### 玩家与猎人

- `players`
- `hunter_profiles`
- `hunter_attributes`

### 技能与装备

- `skills`：公共技能定义与全局开关。
- `hunter_skills`：猎人自身技能目录，不包含 `hunter_id`。
- `hunter_unlocked_skills`：猎人已解锁的自身技能。
- `equipments`：装备定义。
- `hunter_equipments`：猎人当前持有或装备的物品。
- `equipment_moves`：装备提供的逻辑招式与连招节点。
- `hunter_unlocked_equipment_moves`：猎人已解锁的装备招式。

### 怪物

- `monsters`：怪物模板、属性和奖励。
- `monster_skills`：怪物技能池、权重和局部开关。

PVE 活跃战斗不写入 MySQL，使用 Redis Hash、List 和 TTL 保存。

## API 总览

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| `POST` | `/api/players/register` | 注册玩家 |
| `POST` | `/api/players/login` | 登录并获得 Token |
| `POST` | `/api/players/refresh-token` | 刷新 Token |
| `POST` | `/api/players/qrcode-login` | 创建二维码登录会话 |
| `POST` | `/api/hunter/create` | 创建猎人 |
| `GET` | `/api/hunter/selectAll` | 查询三个存档位 |
| `PATCH` | `/api/hunter/appearance` | 仅修改猎人外观 |
| `GET` | `/api/hunter-skills?slotId=1` | 查询猎人技能与当前装备招式 |
| `GET` | `/api/monsters` | 查询启用怪物 |
| `POST` | `/api/pve-battles` | 创建 PVE 战斗 |
| `GET` | `/api/pve-battles/{battleId}` | 查询活跃战斗 |
| `POST` | `/api/pve-battles/{battleId}/attack` | 执行一回合攻击 |
| `POST` | `/api/pve-battles/{battleId}/abandon` | 放弃战斗 |

除注册、登录、刷新 Token、验证码和二维码轮询外，业务接口均需要：

```http
Authorization: Bearer <accessToken>
```

## 项目目录

```text
GameServer-ai/
├── frontend/
│   ├── index.html
│   ├── app.js
│   ├── styles.css
│   ├── package.json
│   └── vite.config.js
├── backend/
│   ├── src/main/java/com/sbeam/gameserver/
│   │   ├── battle/          # 纯战斗计算
│   │   ├── config/          # Security 与通用配置
│   │   ├── controller/      # REST API
│   │   ├── entity/          # JPA 实体
│   │   ├── exception/       # 业务异常
│   │   ├── pojo/DTO/        # Request / Response / Session
│   │   ├── repository/      # MySQL 数据访问
│   │   ├── security/        # JWT Filter
│   │   ├── service/         # 业务编排与校验
│   │   └── utils/           # 当前玩家与请求工具
│   ├── src/test/            # 单元测试与上下文测试
│   └── docs/                # SQL、架构与模块文档
├── README.md
└── README.ja.md
```

## 启动方式

### 依赖

- Java 21
- MySQL 8.0+
- Redis
- Node.js 20+（仅 Demo 前端）

后端配置至少需要数据库、Redis、JWT 和邮件参数。不要把真实密码或 JWT Secret 提交到 GitHub，生产环境应使用环境变量或外部配置。

### 后端

```powershell
cd backend
.\gradlew.bat bootRun
```

Swagger：

```text
http://localhost:8080/swagger-ui.html
```

### 前端

```powershell
cd frontend
pnpm install
pnpm dev
```

访问：

```text
http://localhost:5173/
```

## 数据库初始化与迁移

基础玩家与猎人表存在后，新技能系统按顺序执行：

```text
backend/docs/sql/create_skills.sql
backend/docs/sql/create_hunter_skills.sql
backend/docs/sql/create_equipment_moves.sql
backend/docs/sql/create_monsters.sql
backend/docs/sql/create_monster_skills.sql
```

已有旧技能数据时，先备份数据库，再执行：

```text
backend/docs/sql/migrate_skill_system_v2.sql
```

迁移脚本保留 `_legacy` 备份表并验证迁移数量，不会直接删除旧解锁数据。

## 测试与构建

后端：

```powershell
cd backend
.\gradlew.bat compileJava
.\gradlew.bat test
```

前端：

```powershell
cd frontend
pnpm build
```

当前验证结果：

```text
Backend compileJava: SUCCESS
Backend tests: 30 passed / 0 failed
Frontend Vite build: SUCCESS
```

## 当前限制

- Redis PVE 攻击尚未加入分布式锁或乐观版本控制。
- MySQL 奖励事务与 Redis 会话结束尚未实现跨存储一致性方案。
- 战斗房间装备快照、运行时连招前置动作和 `input_window_ms` 校验尚未实现。
- 耐力消耗、冷却、掉落、任务系统和 PVP 房间尚未完成。
- 客户端物理按键到 `input_command` 的映射由未来游戏客户端实现。

## 文档索引

- [文档总览](backend/docs/README.md)
- [2026-08-11 更新与技能系统重构记录](backend/docs/update-2026-08-11.md)
- [完整模块开发手册](backend/docs/module-reference.md)
- [技能系统与迁移指南](backend/docs/skill-ownership-and-ai-guide.md)
- [Battle Engine 使用指南](backend/docs/battle-engine-guide.md)
- [怪物模块开发指南](backend/docs/monster-development-guide.md)
- [PVE 战斗开发指南](backend/docs/pve-battle-development-guide.md)
- [Redis PVE 会话指南](backend/docs/redis-pve-battle-guide.md)
- [图形化 Demo 使用指南](backend/docs/frontend-demo-guide.md)

## 下一步

- [ ] 为 Redis PVE 增加并发锁、幂等请求和版本号。
- [ ] 设计奖励结算与 Redis 会话结束的一致性方案。
- [ ] 增加技能、装备招式和解锁记录的管理接口。
- [ ] 实现耐力、冷却、连招时间窗口和掉落。
- [ ] 实现 PVP 匹配、战斗房间和状态同步。
