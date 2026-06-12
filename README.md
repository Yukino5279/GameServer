# GameServer - Backend Player Authentication & Security Cluster

<p align="left">
  <b>中文</b> | <a href="./README.ja.md">日本語</a>
</p>

高负载・高威胁环境特化型，分布式游戏服务器系统 **「GameServer」** 的核心玩家认证与安全防御（Player Auth & Security）模块。

本模块不单单是为了实现功能，而是基于设计阶段就融入防御的 **"Security by Design"** 思想，利用 Java/Spring Boot 与 Redis 实现了高并发 API 限流、防缓存穿透、以及无状态的安全会话管理。

---

##  技术栈 (Tech Stack)

* **Core Framework:** Java / Spring Boot / Spring Data JPA
* **Database:** MySQL (数据持久化、索引与查询优化)
* **Caching & Security Control:** Redis (接口限流、登录态管理、验证码缓存)
* **Security Tools:** BCrypt (密码强盐哈希), JWT (Stateless 无状态鉴权)
* **Containerization:** Docker / Docker Compose
* **API Testing & Tools:** Postman, Swagger, DBeaver, Another Redis Desktop

---
##  开发进度与路线图 (Roadmap)

### 1.  用户体系与工程基底 (User Core & Foundation)
- [x] **架构底座搭建**：统一以 `email` 为唯一凭证优化 `players` 表结构，设计 DTO 隔离机密数据，并重构 `SpringBootTest` 全量集成测试确保 DB 通信稳定。
- [x] **全球化与自动化审计**：动态适配前端用户当地时区，通过数据库层自动触发并记录创建时间（`created_at`）与更新时间（`updated_at`）。
- [x] **用户生命周期闭环**：实现注册、登录、信息修改（密码/昵称）及彻底注销账号的完整业务链条。

### 2.  安全防御与身份鉴权 (Security & Auth)
- [x] **机密性防御**：引入 **BCrypt** 强盐哈希算法，拒绝密码明文落库。
- [x] **会话安全锁死**：实装无状态 **JWT 鉴权机制**，支持有效期验证与防 Token 截取，并在 Logout 时彻底销毁 Redis 中的 Session。
- [x] **多级限流限速 (Anti-DDoS)**：新设 `RequestUtils`，使用 **Redis** 实现多维防刷（单IP 1秒>1次触发429，10分钟上限5次验证码），接入 **SMTP 真实邮件服务**配置 5 分钟自动丢弃验证码，从源头阻断缓存穿透。

---

##  演进计划 (Next To Do)

- [ ] **高并发流量治理**：引入 **Redisson 令牌桶（RRateLimiter）** 进行全局限流，并使用 **JMeter** 进行多线程高并发瞬时压力测试。
- [ ] **海量数据安全防护**：重写**布隆过滤器（Bloom Filter）**拦截非法邮箱；研究千万级 `players` 大表的索引优化与分库分表策略。
- [ ] **游戏联机架构拓扑**：探究跨地域延迟分流，并针对类似《怪物猎人》的 **P2P 联机机制**（Player 1 作为 Host 主机）设计大厅系统，优化动态网络延迟与抖动。

