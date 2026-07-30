# GameServer

> 一个以安全、可扩展战斗逻辑和服务端权威状态为核心的 Java 游戏后端。

<p align="left">
  <b>中文</b> | <a href="./README.ja.md">日本語</a>
</p>

## 为什么做这个项目？

GameServer 是一个从玩家认证逐步扩展到角色、技能、怪物与 PVE 战斗的实践项目。

目标不是只完成几个接口，而是练习真实游戏后端中最重要的工程问题：**客户端不可信**、**状态需要有明确归属**、**高频临时数据与长期资产应使用不同存储**，以及业务模块如何在持续迭代中保持可维护。

- **安全优先**：密码不明文保存，JWT 鉴权，Redis 管理登录态、验证码与限流。
- **服务端权威**：攻击、防御、HP、技能倍率和奖励均由服务端读取与结算，客户端只提交意图（例如 `skillId`）。
- **可复用战斗核心**：Battle Engine 不绑定猎人或怪物实体，后续 PVP/PVE 共用同一套伤害计算规则。
- **分层与演进**：MySQL 保存玩家、猎人、技能、怪物等长期资产；Redis 保存二维码登录、活跃 PVE 会话和短期战斗记录。

## 架构图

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
    Battle --> Engine["Battle Engine\n纯伤害计算"]

    Auth --> Redis[("Redis\nToken / QR / 限流")]
    Pve --> Redis
    Auth --> MySQL[("MySQL\n玩家 / 猎人 / 技能 / 怪物")]
    Hunter --> MySQL
    Monster --> MySQL
    Skills --> MySQL
    Pve --> MySQL
```

## 已实现模块

### 玩家与安全

- 注册、邮箱验证码、登录、刷新 Token、登出、昵称与密码修改、注销账号。
- BCrypt 密码哈希、JWT 无状态鉴权、Redis Token 管理。
- Redis 验证码缓存与接口限流。
- 二维码登录状态机：`PENDING → SCAN → CONFIRMED → EXPIRED`。

### 猎人与技能

- 三个猎人存档位、创建、查询、删除与仅修改外观。
- 猎人基础属性：HP、攻击、防御、耐力、魔人槽、等级经验与金币。
- `skills` 保存技能定义；`hunter_skills` 限定猎人已解锁且可使用的技能。

### 怪物与战斗

- `monsters` 作为可复用怪物模板，保存基础属性与奖励。
- `monster_skills` 作为怪物技能池，`MonsterAiService` 按权重选择本回合技能。
- Battle Engine 结算流程：攻击力 → 技能倍率 → 目标防御 → 伤害 → HP 变化 → 死亡状态。
- PVE 使用 Redis 保存战斗会话、结果与回合事件；胜利后由服务端结算金币与经验。

## 技术栈

| 范畴 | 技术 |
| --- | --- |
| 语言与框架 | Java 21、Spring Boot、Spring Web、Spring Validation |
| 数据持久化 | Spring Data JPA、MySQL |
| 缓存与短期状态 | Redis、Spring Data Redis |
| 安全 | Spring Security、JWT、BCrypt |
| API 与测试 | Swagger/OpenAPI、Postman、JUnit 5、Mockito |
| 构建 | Gradle |

## 当前目录

```text
backend/
├── src/main/java/com/sbeam/gameserver/
│   ├── battle/        # 无状态战斗计算核心
│   ├── controller/    # HTTP 接口
│   ├── entity/        # JPA 实体与状态枚举
│   ├── pojo/DTO/      # 请求、响应与会话模型
│   ├── repository/    # MySQL 数据访问
│   └── service/       # 认证、猎人、技能、怪物、PVE 业务编排
└── docs/              # SQL 初始化脚本与开发文档
```

## 下一步

- [ ] PVE 技能耐力消耗、冷却与掉落结算。
- [ ] Redis PVE 会话的并发锁与超时后台清理。
- [ ] PVP 匹配/房间与战斗状态同步。
- [ ] 管理员权限与技能、怪物配置管理接口。

## 文档

- `backend/docs/battle-engine-guide.md`：战斗引擎使用说明。
- `backend/docs/monster-development-guide.md`：怪物模板与接口说明。
- `backend/docs/skill-ownership-and-ai-guide.md`：猎人与怪物技能池设计。
- `backend/docs/redis-pve-battle-guide.md`：Redis PVE 会话与奖励结算。
