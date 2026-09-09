# GameServer 登录前端

本阶段提供电脑邮箱登录、电脑二维码登录、手机扫码确认，以及登录成功/退出界面。使用现有账号；注册、猎人存档和战斗界面不在本次范围内。

技术：原生 JavaScript + Vite + 本地打包的 qrcode，无外部 CDN、第三方二维码服务或前端框架。中文/日文可切换，手机响应式布局。

## 运行

要求 Node.js 20.19+ 或 22.12+，以及 pnpm。提交的锁文件由 pnpm 11 生成，建议使用同一大版本。

```powershell
cd D:\Project\GameServer\frontend
pnpm install
pnpm dev
```

默认端口 5173；`/api` 代理到 `http://127.0.0.1:8080`。如需修改代理，复制 `.env.example` 为 `.env.local` 后设置 `API_PROXY_TARGET`。

电脑打开 `http://localhost:5173`。页面实际请求后端，不提供绕过认证的演示登录。

## 真机扫码（同一局域网）

1. 查询电脑局域网 IPv4，例如 `192.168.1.20`。电脑与手机连接同一可互访的网络。
2. 启动后端前设置二维码网页地址：
   ```powershell
   cd D:\Project\GameServer\backend
   $env:APP_FRONTEND_BASE_URL='http://192.168.1.20:5173'
   .\gradlew.bat bootRun
   ```
   也可在 IDEA 运行配置的环境变量中添加同名配置，然后重启后端。
3. 启动前端 `pnpm dev`，允许局域网访问电脑的 5173 端口。无需对手机开放 MySQL、Redis 或后端端口。
4. 电脑选择「扫码登录」。手机用系统相机扫描二维码，打开网页。
5. 手机输入已有账号密码后，点击「确认登录」。电脑自动登录，手机继续保持自己的会话。
6. 手机点击「取消登录」则电脑显示已取消，可刷新二维码重试。

二维码地址由后端 `app.frontend-base-url` 配置生成，默认 `http://localhost:5173`。默认地址只适合本机调试，手机无法访问，页面会显示提示。二维码使用 `/scan#token=...`；加载后凭据转入当前标签页 sessionStorage 并从地址栏移除。

这不是相机扫描 App；使用手机系统相机即可。若手机相机不识别网页二维码，可使用支持打开网页的扫码工具。

## 页面

| 路径 | 功能 |
|---|---|
| `/` | 邮箱/二维码登录；已有有效会话时展示账号与退出 |
| `/scan#token=...` | 手机登录、确认、取消；刷新页面可继续未完成扫码 |
| `/scan` | 无扫码上下文时提示链接无效 |

![电脑登录页](docs/screenshots/desktop.png)

![手机确认页](docs/screenshots/phone-confirm.png)

截图来自浏览器自动测试，账号与接口数据为测试数据。

## 文件职责

- `src/main.js`：页面、二维码生命周期、手机确认流程。
- `src/api.js`：同源请求、当前标签页会话、自动刷新、退出处理。
- `src/i18n.js`：中日文文案。
- `src/styles.css`：桌面/手机布局。
- `vite.config.js`：开发代理。
- `tests/login.spec.js`：浏览器交互测试（模拟 HTTP 响应，不依赖生产数据库）。

登录 Token 存在当前标签页的 sessionStorage，不写入 URL、日志或 localStorage。关闭标签页通常会清除；具体恢复行为由浏览器决定。语言偏好保存在 localStorage。不同设备的登录状态由后端独立保存。

## 构建与测试

```powershell
pnpm build
pnpm exec playwright install chromium
pnpm test
```

也可以使用本机 Chrome：

```powershell
$env:PLAYWRIGHT_CHANNEL='chrome'
pnpm test
```

构建产物在 `dist`。测试覆盖邮箱登录/错误提示、退出、刷新会话、二维码确认/过期/取消、手机登录后继续扫码、中日文切换及手机无横向溢出。

## 正式部署

使用 HTTPS，同源部署前端与 `/api`。静态服务器需将 `/scan` 回退到 `index.html`，`/api` 反向代理到后端。把后端 `APP_FRONTEND_BASE_URL` 设置为实际 HTTPS 域名。

`pnpm preview` 只预览构建后的静态文件，不能代替正式 API 反向代理。局域网 HTTP 仅用于受控开发环境。

原生 JavaScript 可读的 Token 存储适合当前 Demo；更高安全需求可后续改为 HttpOnly Cookie/BFF（同时设计 CSRF 防护）。服务端的口令登录限流、公开二维码创建限流也需在公开部署前补充。

## Review

后端协议变化、Redis 数据格式、兼容性及测试细节见 [登录模块改动说明](../backend/docs/login-ui-review-2026-09-06.md)。

