# 登录页与手机扫码登录：Review 说明（2026-09-06）

## 本次范围

新增独立前端，调整现有认证模块以支持手机与电脑同时在线、扫码授权与一次性领取。未修改技能、PVE、怪物 AI 或数据库表结构。应用补丁前保留并核对已有的 MonsterAiService 工作区修改。

本阶段使用已有账号。注册 UI、猎人选择 UI、战斗 UI、内置相机扫码器不在本次范围。

## 前端效果

- 电脑：深色冰蓝设计、山地插画（内联 SVG）、邮箱/扫码标签页、密码显示切换、加载和错误提示。
- 二维码：本地生成图片、五分钟有效期、等待扫码、等待确认、取消、过期和刷新。
- 手机：扫码打开网页，未登录先登录，随后显示昵称及掩码邮箱，确认或取消。
- 登录成功：从 `GET /api/players/me` 恢复真实账号，退出仅影响当前设备。
- 中文/日文切换、桌面与手机响应式布局；所有账号内容通过 textContent 渲染。
- API 默认同源请求；开发时 Vite 代理，无需放开任意 CORS 来源。
- 凭据存 sessionStorage；不放入 localStorage、不向外部二维码网站传输。
- 二维码扫描凭据使用 URL fragment，进入手机页后清除地址栏 fragment；电脑领取凭据从不进入二维码。

运行与效果截图见 [前端 README](../../frontend/README.md)。

## 整体流程

```mermaid
sequenceDiagram
    participant PC as 电脑网页
    participant API as 认证接口
    participant Redis as Redis
    participant Phone as 手机网页
    PC->>API: 创建二维码
    API->>Redis: 创建 PENDING + pollHash，TTL 5分钟
    API-->>PC: qrToken、qrContent、expireAt、pollToken
    PC->>PC: 只将 qrContent 渲染为二维码
    Phone->>Phone: 系统相机打开 /scan#token=...
    Phone->>API: 邮箱登录（未登录时）
    API-->>Phone: 手机自己的设备会话
    Phone->>API: scan + 手机 Bearer Token
    API->>Redis: 原子绑定扫码账号，状态 SCAN
    PC->>API: poll(qrToken, pollToken)
    API-->>PC: SCAN
    Phone->>API: confirm + 手机 Bearer Token
    API->>Redis: 验证同一账号，状态 CONFIRMED
    PC->>API: poll(qrToken, pollToken)
    API->>Redis: 校验 pollHash，原子读取并删除
    API-->>PC: 签发电脑自己的设备会话
```

取消只允许已扫码的同一账号执行。未扫码不能直接确认；其他账号不能覆盖已扫码账号。重复扫码、重复确认在同一账号/同一状态下幂等；已取消、已过期或已领取的二维码不能再确认。

## 后端文件改动

| 文件 | 改动 |
|---|---|
| `service/authentication/JwtService.java` | 增加 sessionId claim 与随机 jti；同账号不同设备及同秒刷新得到不同 Token |
| `service/authentication/JwtTokenStoreService.java` | 邮箱单 Token 改为设备会话；Redis Lua 原子刷新、当前设备退出、全账号撤销 |
| `security/JwtAuthenticationFilter.java` | 从 JWT 读取 sessionId 并验证对应 Redis Token，同时核对 playerId |
| `service/authentication/QrLoginSessionService.java` | HTTP(S) 扫码地址、独立 pollToken、Lua 状态机与一次性领取 |
| `service/authentication/PlayerAuthService.java` | 设备会话签发/刷新、退出当前设备、当前账号、取消扫码、消费扫码结果 |
| `controller/PlayerAuthController.java` | 增加 me/cancel；poll 接收 pollToken；logout 传入当前 Bearer Token |
| `config/SecurityConfig.java` | 未登录统一返回 JSON 401，无权限返回 JSON 403，以便前端刷新会话 |
| `pojo/DTO/authentication/response/QrLoginCreateResponseDTO.java` | 新增 pollToken，只返回创建二维码的浏览器 |
| `pojo/DTO/authentication/request/QrLoginPollRequest.java` | pollToken 非空校验 |

上述路径均相对于 `backend/src/main/java/com/sbeam/gameserver`。其余账号注册、验证码、昵称和密码接口保留原职责。

## 接口协议

| 接口 | 认证 | 请求/行为 |
|---|---|---|
| `POST /api/players/login` | 无 | 现有邮箱密码请求，创建新设备会话 |
| `POST /api/players/refresh-token` | 无 | 原 refreshToken；原子旋转当前设备 Token，旧 refreshToken 失效 |
| `GET /api/players/me` | Bearer | 当前玩家 id/email/nickname |
| `POST /api/players/logout` | Bearer | 不需要请求体，仅撤销当前设备 |
| `POST /api/players/qrcode-login` | 无 | 创建二维码，返回四个字段 |
| `POST /api/players/qrcode-login/scan` | Bearer | qrToken，绑定当前账号 |
| `POST /api/players/qrcode-login/confirm` | Bearer | qrToken，只允许同一扫码账号 |
| `POST /api/players/qrcode-login/cancel` | Bearer | qrToken，只允许同一扫码账号 |
| `POST /api/players/qrcode-login/poll` | 无 | qrToken + pollToken，确认后签发电脑设备会话 |

创建响应：
```json
{
  "qrToken": "43-character-random-token",
  "qrContent": "https://game.example/scan#token=43-character-random-token",
  "expireAt": "2026-09-06T00:05:00Z",
  "pollToken": "another-43-character-random-secret"
}
```

poll 状态为 PENDING / SCAN / CONFIRMED / CANCELLED / EXPIRED。只有成功消费 CONFIRMED 的请求返回 player 与 Token。手机只需要 qrToken；即使拿到二维码，也不能凭 qrToken 轮询领取电脑 Token。

## Redis 与兼容性

无需 SQL 迁移；新增认证 Redis v2 key：

- `auth:v2:{encodedEmail}:sessions:<sessionId>`：Hash，access/refresh，TTL 为 refresh 有效期。
- `auth:v2:{encodedEmail}:sessions`：ZSet，索引设备会话和到期时间；写入时移除已过期成员。
- `auth:qrcode-login:v2:<qrToken>`：Hash，status/pollHash/email，TTL 五分钟。
- 扫码、确认、取消不延长二维码 TTL。pollToken 在 Redis 中只保存 SHA-256 摘要。
- 密码修改与账号注销继续调用 deleteAllTokens，撤销该账号所有设备会话。
- 普通 logout 改为只退出当前设备。
- 旧 JWT 没有 sessionId，将无法通过新过滤器；升级后需要重新登录。
- 旧二维码协议失效；客户端必须一起升级并传 pollToken。
- Redis 旧 key 不批量清空，按原 TTL 自然过期；全账号撤销时也删除旧邮箱 Token key。

安全边界：二维码一旦成功消费便删除，随后签发设备 Token。如果此时发生服务器故障或网络丢包，本次二维码无法重复领取，请刷新二维码重试。这里选择“至多一次领取”，未实现可恢复的领取收据。

## 新配置与真机条件

`app.frontend-base-url` 默认 `http://localhost:5173`。手机开发测试设置环境变量 `APP_FRONTEND_BASE_URL=http://电脑局域网IP:5173`，然后重启后端。正式部署使用 HTTPS 域名。

手机只需能访问前端地址。Vite 代理访问后端，因此手机无需直接访问后端、MySQL 和 Redis。不从客户端 Host/Origin 自动拼接二维码地址。

## 测试

- `LoginFlowTest`：10 项单元测试，验证设备独立性、错误密码、当前设备退出、刷新与重放拒绝、扫码状态编排。
- `QrRedisIntegrationTest`：4 项真实 Redis 集成测试，验证 Lua 状态转换、账号绑定、pollToken、并发仅一个领取者、设备隔离与撤销。
- `LoginHttpIntegrationTest`：H2 + 真实 Redis + 随机 HTTP 端口，验证未登录 401、手机登录、扫码确认、电脑领取、两端在线、刷新重放与独立退出。
- 前端 `tests/login.spec.js`：8 项浏览器测试，使用模拟 API；不等同于真机摄像头测试。
- 页面已做桌面及手机尺寸截图检查。

运行后端专项测试：
```powershell
cd D:\Project\GameServer\backend
.\gradlew.bat test --tests 'com.sbeam.gameserver.service.authentication.*'
```

真实 Redis/HTTP 集成测试默认跳过，明确提供独立测试 Redis 端口后启用：
```powershell
$env:LOGIN_TEST_REDIS_PORT='16389'
.\gradlew.bat test --tests 'com.sbeam.gameserver.service.authentication.*' --rerun-tasks
```

测试只连接 127.0.0.1 指定端口。请使用专用实例；不设置生产 Redis 端口。测试会创建短期随机 key，设备会话会清理。HTTP 测试使用 H2，不访问生产 MySQL，不发送邮件。

## 建议 review 顺序

1. 看前端截图与运行方式，确认布局和手机流程。
2. 看 QrLoginSessionService：重点看绑定账号、pollHash 与一次性消费。
3. 看 JwtTokenStoreService / JwtService：重点看设备隔离、刷新 CAS、注销范围。
4. 看 PlayerAuthController / PlayerAuthService：核对前后端字段与接口兼容性。
5. 看三类后端测试及浏览器测试。
6. 部署前用真实手机和局域网地址跑一遍确认/取消/过期流程。

## 明确未做

- 注册/修改密码等账号设置 UI、猎人/PVE 页面。
- 手机 App、自定义摄像头扫描器、设备列表管理。
- 生产 MySQL 与真实 SMTP 联调、真机相机验证。
- 生产级 HttpOnly Cookie/BFF 改造、公开登录与二维码创建限流、异常领取恢复。

