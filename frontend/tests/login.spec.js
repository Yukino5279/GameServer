import { test, expect } from '@playwright/test';

const player = { id: 7, email: 'hunter@example.com', nickname: 'Yukino' };
const auth = () => ({ player, accessToken: 'access', refreshToken: 'refresh',
  accessTokenExpireAt: new Date(Date.now() + 3600000).toISOString(),
  refreshTokenExpireAt: new Date(Date.now() + 7200000).toISOString() });
const qrToken = 'q'.repeat(43);
const pollToken = 'p'.repeat(43);

async function mock(page, handler = () => undefined) {
  await page.route('**/api/players/**', async route => {
    const path = new URL(route.request().url()).pathname.replace('/api/players', '');
    const override = handler(path, route.request());
    const data = override || {
      '/login': auth(), '/me': player, '/logout': { message: 'ok' },
      '/refresh-token': auth(),
      '/qrcode-login': { qrToken, pollToken, qrContent: 'https://game.example/scan#token=' + qrToken, expireAt: new Date(Date.now() + 300000).toISOString() },
      '/qrcode-login/poll': { status: 'PENDING' },
      '/qrcode-login/scan': { message: 'ok' }, '/qrcode-login/confirm': { message: 'ok' }, '/qrcode-login/cancel': { message: 'ok' },
    }[path];
    await route.fulfill({ status: data?.httpStatus || 200, json: data || {} });
  });
}

async function login(page) {
  await page.getByLabel('邮箱地址').fill(player.email);
  await page.getByLabel('密码', { exact: true }).fill('password');
  await page.getByRole('button', { name: /^登录/ }).click();
}

test('desktop password login, identity, reload and logout', async ({ page }) => {
  await mock(page);
  await page.goto('/');
  await page.screenshot({ path: 'test-results/screenshots/desktop.png', fullPage: true });
  await login(page);
  await expect(page.getByRole('heading', { name: '登录成功' })).toBeVisible();
  await expect(page.getByText('Yukino', { exact: true })).toBeVisible();
  await page.reload();
  await expect(page.getByRole('heading', { name: '登录成功' })).toBeVisible();
  await page.getByRole('button', { name: '退出当前设备' }).click();
  await expect(page.getByLabel('邮箱地址')).toBeVisible();
});

test('password visibility, validation and failed credentials', async ({ page }) => {
  await mock(page, path => path === '/login' ? { httpStatus: 400, message: '账号或密码错误' } : undefined);
  await page.goto('/');
  await page.getByRole('button', { name: '显示密码' }).click();
  await expect(page.getByLabel('密码', { exact: true })).toHaveAttribute('type', 'text');
  await login(page);
  await expect(page.getByRole('alert')).toHaveText('账号或密码错误');
  await expect(page.getByRole('button', { name: /^登录/ })).toBeEnabled();
});

test('QR polling secret is sent only to poll and confirmation logs in desktop', async ({ page }) => {
  let phase = 'PENDING';
  await mock(page, (path, request) => {
    if (path === '/qrcode-login/poll') {
      expect(request.postDataJSON()).toEqual({ qrToken, pollToken });
      return phase === 'CONFIRMED' ? { status: phase, ...auth() } : { status: phase };
    }
  });
  await page.goto('/');
  await page.getByRole('tab', { name: '扫码登录' }).click();
  await expect(page.locator('#qr-status')).toHaveText('等待手机扫码');
  await page.screenshot({ path: 'test-results/screenshots/desktop-qr.png', fullPage: true });
  phase = 'SCAN';
  await expect(page.locator('#qr-status')).toHaveText('已扫码，请在手机上确认');
  phase = 'CONFIRMED';
  await expect(page.getByRole('heading', { name: '登录成功' })).toBeVisible();
});

test('expired QR can be refreshed and cancelled QR stops polling', async ({ page }) => {
  let phase = 'EXPIRED';
  let polls = 0;
  await mock(page, path => {
    if (path === '/qrcode-login/poll') { polls++; return { status: phase }; }
  });
  await page.goto('/');
  await page.getByRole('tab', { name: '扫码登录' }).click();
  await expect(page.locator('#qr-overlay')).toHaveText('二维码已过期');
  phase = 'CANCELLED';
  await page.getByRole('button', { name: /刷新二维码/ }).click();
  await expect(page.locator('#qr-overlay')).toHaveText('已在手机上取消');
  const stopped = polls;
  await page.waitForTimeout(2500);
  expect(polls).toBe(stopped);
});

test('mobile scan survives login and refresh, confirms without logging phone out', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await mock(page, (path, request) => {
    if (path === '/qrcode-login/scan' || path === '/qrcode-login/confirm') {
      expect(request.headers().authorization).toBe('Bearer access');
      expect(request.postDataJSON()).toEqual({ qrToken });
    }
  });
  await page.goto('/scan#token=' + qrToken);
  await expect(page).toHaveURL(/\/scan$/);
  await login(page);
  await expect(page.getByRole('button', { name: '确认登录', exact: true })).toBeVisible();
  await page.reload();
  await expect(page.getByRole('button', { name: '确认登录', exact: true })).toBeVisible();
  await page.screenshot({ path: 'test-results/screenshots/phone-confirm.png', fullPage: true });
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.getByRole('button', { name: '确认登录', exact: true }).click();
  await expect(page.getByRole('heading', { name: '已确认登录' })).toBeVisible();
  expect(await page.evaluate(() => JSON.parse(sessionStorage.getItem('gameserver.auth.v2')).accessToken)).toBe('access');
});

test('mobile cancel and invalid link states', async ({ page }) => {
  await mock(page);
  await page.goto('/scan');
  await expect(page.getByRole('heading', { name: '二维码无效或已过期' })).toBeVisible();
  await page.goto('/scan#token=' + qrToken);
  await login(page);
  await page.getByRole('button', { name: '取消登录', exact: true }).click();
  await expect(page.getByRole('heading', { name: '已取消登录' })).toBeVisible();
});

test('Japanese and mobile layout', async ({ page }) => {
  await mock(page);
  await page.setViewportSize({ width: 375, height: 812 });
  await page.goto('/');
  await page.getByRole('button', { name: '中文 / 日本語' }).click();
  await expect(page.getByRole('heading', { name: 'おかえりなさい' })).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.screenshot({ path: 'test-results/screenshots/mobile-login-ja.png', fullPage: true });
});

test('expired access refreshes before restoring account', async ({ page }) => {
  let refreshed = false;
  await mock(page, path => { if (path === '/refresh-token') { refreshed = true; return auth(); } });
  await page.goto('/');
  await page.evaluate(data => {
    data.accessTokenExpireAt = new Date(Date.now() - 1000).toISOString();
    sessionStorage.setItem('gameserver.auth.v2', JSON.stringify(data));
  }, auth());
  await page.reload();
  await expect(page.getByRole('heading', { name: '登录成功' })).toBeVisible();
  expect(refreshed).toBe(true);
});
