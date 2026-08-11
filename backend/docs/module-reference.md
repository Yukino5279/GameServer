# GameServer 完整模块开发手册

## 1. 分层规则

项目采用以下职责分层：

```text
Controller
→ 接收 HTTP 参数、执行 Bean Validation、获取当前 playerId

Service
→ 权限验证、业务编排、事务边界、跨 Repository 调用

Repository
→ MySQL 查询与持久化

Entity
→ 数据库长期状态

DTO / Record
→ 请求、响应、Redis 会话等边界数据

Battle Engine
→ 不访问数据库、不处理身份、只执行数学计算
```

Controller 不直接信任客户端提交的 playerId、hunterId、equipmentId、倍率、攻击、防御、HP 或奖励。

## 2. Authentication / Security 模块

### 职责

- 注册与邮箱验证码。
- BCrypt 密码哈希。
- 登录、Access Token、Refresh Token。
- Redis Token 有效性管理。
- 二维码登录状态机。
- Spring Security 无状态鉴权。

### 关键类

| 类 | 职责 |
| --- | --- |
| `PlayerAuthController` | 认证 HTTP 接口 |
| `PlayerAuthService` | 注册、登录、账号操作和 Token 签发 |
| `JwtService` | JWT 创建、解析与有效期 |
| `JwtTokenStoreService` | Redis Token 保存和删除 |
| `JwtAuthenticationFilter` | 验证 Bearer Token 并创建 Authentication |
| `EmailVerificationService` | 验证码、频率限制和校验 |
| `QrLoginSessionService` | QR Session 状态与 TTL |
| `SecurityConfig` | 白名单与鉴权规则 |
| `GetPlayerIdUtils` | 从 SecurityContext 获取当前 playerId |

### 登录流程

```text
POST /api/players/login
→ PlayerAuthService 查询邮箱
→ PasswordEncoder.matches
→ JwtService 签发 Access / Refresh Token
→ JwtTokenStoreService 保存到 Redis
→ 返回玩家与 Token
```

### 请求鉴权

```text
Authorization: Bearer token
→ JwtAuthenticationFilter 解析 email 与 playerId
→ 检查 JWT 签名和过期时间
→ 检查 Redis 中 Token 一致
→ SecurityContext 保存 Authentication
→ Controller 使用 GetPlayerIdUtils
```

### Redis 数据

- Access Token
- Refresh Token
- 邮件验证码
- 邮箱/IP 频率限制
- QR 登录状态

### 当前边界

- 安全业务接口应统一使用 SecurityContext 中的 playerId，不应信任请求体邮箱代表当前用户。
- QR 确认应校验确认者与扫码者一致，并考虑 Redis 原子状态更新。

## 3. Hunter 模块

### 职责

- 每个玩家最多三个猎人存档位。
- 创建、查询、删除猎人。
- 仅修改外观。
- 保存角色长期成长与金币。

### 关键类

| 类 | 职责 |
| --- | --- |
| `HunterController` | 猎人 API |
| `HunterAuthService` | 猎人创建、归属校验、删除和外观修改 |
| `HunterProfile` | 名称、性别、外观、等级经验、金币 |
| `HunterAttribute` | HP、攻击、防御、耐力等战斗属性 |
| `HunterProfileRepository` | 按 playerId、slotId 查询猎人 |
| `HunterAttributeRepository` | 查询猎人战斗属性 |

### 创建流程

```text
当前 playerId + slotId
→ 检查 slotId 为 1~3
→ 检查该玩家存档位为空
→ 保存 HunterProfile
→ 创建 HunterAttribute
→ 返回 HunterCreateResponse
```

### 外观修改

只允许修改 `appearance`，不能通过该接口修改金币、等级、属性或归属。

## 4. Skill 公共定义模块

### 职责

`skills` 只保存公共战斗数据：

- `skillId`
- `skillCode`
- `skillName`
- `damageMultiplier`
- `staminaCost`
- `cooldownMs`
- `enabled`

它不判断使用者是猎人、装备还是怪物。

### 关键类

| 类 | 职责 |
| --- | --- |
| `Skill` | 公共技能实体 |
| `SkillRepository` | 查询启用技能 |
| `SkillService` | 全局 enabled 校验 |

### 全局开关

所有来源最终都必须通过：

```text
SkillService.getEnabledSkill(skillId)
```

因此 `skills.enabled=false` 会同时阻止猎人、装备和怪物使用该技能。

## 5. Hunter Skill 模块

### 数据表

#### hunter_skills

猎人自身技能目录，不表示某个猎人已经拥有技能。

```text
hunter_skill_id
skill_id
unlock_required
enabled
```

#### hunter_unlocked_skills

```text
hunter_unlocked_skill_id
hunter_id
hunter_skill_id
unlocked_at
```

存在记录表示已经解锁。

### 关键类

| 类 | 职责 |
| --- | --- |
| `HunterSkill` | 猎人技能目录实体 |
| `HunterUnlockedSkill` | 猎人解锁记录 |
| `HunterSkillService` | 猎人技能可用性验证 |
| `HunterSkillQueryService` | 组装完整 Loadout |
| `HunterSkillController` | 查询技能与装备招式 |

### 验证公式

```text
skills.enabled=true
AND hunter_skills.enabled=true
AND (
  unlock_required=false
  OR hunter_unlocked_skills 存在记录
)
```

## 6. Equipment / Equipment Move 模块

### 数据职责

- `equipments`：装备定义。
- `hunter_equipments`：猎人当前持有或装备的物品。
- `equipment_moves`：装备提供的逻辑招式。
- `hunter_unlocked_equipment_moves`：猎人解锁的特定装备招式。

### input_command

只保存逻辑指令：

- `LIGHT_ATTACK`
- `HEAVY_ATTACK`
- `SPECIAL_ATTACK`
- `BLOCK`

不保存键盘、鼠标、Xbox、PlayStation 的物理按键。

### 关键类

| 类 | 职责 |
| --- | --- |
| `Equipment` | 装备定义 |
| `HunterEquipment` | 猎人装备状态 |
| `EquipmentMove` | 装备招式与连招节点 |
| `HunterUnlockedEquipmentMove` | 装备招式解锁记录 |
| `HunterEquipmentProvider` | 获取全部当前有效装备 ID |
| `EquipmentMoveService` | 招式、装备、解锁和技能校验 |

### 验证公式

```text
skills.enabled=true
AND equipment_moves.enabled=true
AND equipment_id 属于 HunterEquipmentProvider 返回值
AND (
  unlock_required=false
  OR hunter_unlocked_equipment_moves 存在记录
)
```

客户端即使伪造 `equipmentMoveId`，也不能绕过当前装备验证。

### 连招结构

- `previous_move_id`：前置招式。
- `input_window_ms`：允许接续前置招式的时间窗口。

当前只验证前置招式属于同一装备。运行时动作顺序和时间窗口需要未来战斗房间保存上一动作状态。

## 7. Monster 模块

### 职责

- 怪物模板查询。
- 怪物属性和奖励配置。
- 怪物技能池。
- AI 加权选技。

### 关键类

| 类 | 职责 |
| --- | --- |
| `Monster` | 怪物模板实体 |
| `MonsterSkill` | 怪物技能池关联 |
| `MonsterService` | 查询启用怪物 |
| `MonsterSkillService` | 过滤技能池和全局禁用技能 |
| `MonsterAiService` | 根据 weight 随机选择技能 |

### AI 流程

```text
monsterId
→ 查询 monster_skills.enabled=true
→ 过滤 skills.enabled=false
→ 合计正数 weight
→ ThreadLocalRandom 加权选择
→ 返回 skillId
```

## 8. Battle Engine 模块

### 职责

Battle Engine 只处理计算，不读取数据库，不知道猎人、装备、怪物或 PVE。

### 关键类

| 类 | 职责 |
| --- | --- |
| `Combatant` | 计算所需的战斗单位快照 |
| `BattleEngine` | 纯数学伤害计算 |
| `BattleCalculation` | 伤害、剩余 HP、死亡状态 |
| `BattleService` | 读取技能倍率并组装 BattleResponse |

### 公式

```text
理论伤害 = max(1, floor(攻击力 × 技能倍率) - 防御力)
实际伤害 = min(理论伤害, 目标当前 HP)
剩余 HP = 当前 HP - 实际伤害
```

`BattleService` 与 `BattleEngine` 不重复：前者负责数据库技能配置和响应组装，后者负责可测试、可复用的数学逻辑。

## 9. PVE 模块

### 职责

- 创建单人 PVE 战斗。
- 从数据库读取猎人和怪物快照。
- 调用技能来源校验。
- 编排猎人攻击和怪物反击。
- Redis 保存会话、结果和事件。
- 超时、放弃、胜负与奖励结算。

### 关键类

| 类 | 职责 |
| --- | --- |
| `PveBattleController` | PVE HTTP API |
| `PveBattleService` | 战斗业务编排 |
| `PveBattleSessionService` | Redis Session / Result / Event |
| `PveBattleSession` | Redis 会话不可变快照 |
| `HunterCombatSkillResolver` | 分流并验证猎人技能来源 |

### Redis Key

```text
pve:battle:session:{battleId}
pve:battle:result:{battleId}
pve:battle:events:{battleId}
```

### TTL

- 业务任务期限：50 分钟。
- 活跃 Session Redis TTL：55 分钟。
- Result / Event：24 小时。

### 攻击流程

```text
读取并验证 active session
→ 校验 playerId 是战斗所有者
→ 校验任务未超过 expiresAt
→ Resolver 校验技能或装备招式
→ 猎人攻击
→ 怪物死亡则结算奖励
→ 否则 MonsterAI 选技并反击
→ 更新或结束 Redis Session
→ 返回双方 HP 和伤害
```

### 当前风险

- 同一 battleId 的并发 attack 尚未加锁。
- Redis 与 MySQL 不能组成同一个本地事务。
- 需要后续增加幂等请求 ID、分布式锁或乐观版本号。

## 10. Frontend Demo 模块

### 职责

- 注册与登录。
- 保存 JWT。
- 查询、创建、修改和删除猎人。
- 查询怪物。
- 查询猎人技能与装备招式。
- 创建 PVE、执行回合并显示 HP 和日志。

### 关键文件

| 文件 | 职责 |
| --- | --- |
| `frontend/index.html` | 页面结构 |
| `frontend/styles.css` | Demo 样式 |
| `frontend/app.js` | 状态、API 调用和页面交互 |
| `frontend/vite.config.js` | `/api` 后端代理 |

前端只能用于 Demo 验证，不能作为服务端权限判断依据。

## 11. Exception / Validation 模块

### BusinessException

用于可预期业务错误，例如：

- 猎人不存在。
- 技能未解锁。
- 装备招式不属于当前装备。
- 战斗已结束或超时。

### GlobalExceptionHandler

负责把业务异常和参数校验错误转换为统一 HTTP Response。

### Bean Validation

Request DTO 使用：

- `@NotNull`
- `@Positive`
- `@Min` / `@Max`
- `@Valid`
- `@AssertTrue`

PVE 攻击通过 `@AssertTrue` 保证 `skillId` 与 `equipmentMoveId` 只能选择一个。

## 12. SQL 与迁移模块

### 初始化顺序

```text
create_skills.sql
create_hunter_skills.sql
create_equipment_moves.sql
create_monsters.sql
create_monster_skills.sql
```

### 迁移原则

- 先重命名旧表并保留备份。
- 先创建新目录和解锁表。
- 先复制旧数据，再做数量校验。
- 最后删除旧分类字段。
- 不使用 `enabled=false` 代替删除解锁记录。

## 13. 测试模块

测试范围包括：

- Battle Engine 边界和伤害计算。
- BattleService 技能倍率读取。
- HunterSkillService 默认、锁定、解锁和禁用。
- EquipmentMoveService 当前装备、解锁、伪造 move ID 和前置招式。
- MonsterSkillService 与 MonsterAI。
- SQL 迁移顺序和旧数据保护。
- Spring Boot / JPA 上下文。

执行：

```powershell
cd backend
.\gradlew.bat test
```

## 14. 新模块开发约定

新增模块时建议按顺序：

1. 明确长期状态和临时状态。
2. 定义 Entity 与数据库约束。
3. 创建 Repository。
4. 在 Service 中实现业务校验。
5. 创建 Request / Response DTO。
6. Controller 只处理 HTTP 边界。
7. 添加单元测试和异常场景。
8. 更新 SQL、迁移和文档。

不要把数据库实体直接作为所有接口响应，也不要让客户端提交可由服务端查询得到的敏感战斗数据。
