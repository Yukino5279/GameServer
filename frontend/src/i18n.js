const messages = {
  zh: {
    passport: '猎人通行证', season: 'THE FRONTIER / 边境计划', hero: '你的下一场冒险，', heroAccent: '从这里开始。',
    intro: '重返营地，整装出发。\n每一次启程，都有新的故事等待发生。',
    outpost: '北境前哨', altitude: '海拔 2,840 M', chapter: '01 / THE BEGINNING',
    welcome: '欢迎回来', subtitle: '登录你的账号，继续狩猎之旅。', emailTab: '邮箱登录', qrTab: '扫码登录',
    email: '邮箱地址', password: '密码', emailPlaceholder: '输入你的邮箱', passwordPlaceholder: '输入你的密码',
    show: '显示密码', hide: '隐藏密码', login: '登录', loading: '正在处理…', existing: '使用已有 GameServer 账号登录',
    secure: '你的凭据仅用于身份验证', footer: 'GAMESERVER · HUNTER ACCESS', phase: '登录模块 / DEMO 01',
    qrTitle: '使用手机相机扫描二维码', qrHint: '在手机网页登录并确认后，电脑将自动登录。',
    PENDING: '等待手机扫码', SCAN: '已扫码，请在手机上确认', EXPIRED: '二维码已过期', CANCELLED: '已在手机上取消',
    refresh: '刷新二维码', remaining: '有效时间', qrLabel: '手机登录二维码', qrError: '无法获取二维码，请重试',
    localWarning: '二维码地址为 localhost，手机无法访问。请配置后端 APP_FRONTEND_BASE_URL 为电脑的局域网地址。',
    mobileTitle: '确认电脑端登录', mobileIntro: '先登录你的账号，再授权电脑登录。', mobileHint: '请确认二维码来自你正在操作的电脑。',
    confirm: '确认登录', cancel: '取消登录', switchAccount: '切换账号', mobileLogin: '登录并继续', phone: '手机验证',
    approved: '已确认登录', approvedHint: '请返回电脑继续。手机上的登录会话会保留。',
    cancelled: '已取消登录', cancelledHint: '电脑未获得新的登录授权。你可以关闭此页面。',
    invalid: '二维码无效或已过期', invalidHint: '请在电脑上刷新二维码，再使用手机相机扫描。',
    back: '返回登录页', retry: '重试', connected: '身份验证完成', success: '登录成功', successHint: '你的猎人通行证已就绪。',
    nickname: '玩家', accountId: '玩家编号', next: '猎人存档页面将在下一阶段接入。', logout: '退出当前设备', change: '换个账号',
    NETWORK: '连接失败或超时，请检查后端服务后重试。', SESSION_EXPIRED: '登录已过期，请重新登录。',
    REQUEST_FAILED: '请求失败，请稍后重试。', qrLost: '连接中断时登录结果可能已被领取。若无法恢复，请刷新二维码。',
  },
  ja: {
    passport: 'ハンターパス', season: 'THE FRONTIER / フロンティア計画', hero: '次の冒険は、', heroAccent: 'ここから始まる。',
    intro: 'キャンプへ戻り、次の狩りへ。\n新しい物語が、あなたを待っています。',
    outpost: '北境の前哨基地', altitude: '標高 2,840 M', chapter: '01 / THE BEGINNING',
    welcome: 'おかえりなさい', subtitle: 'ログインして、狩りの続きを。', emailTab: 'メール', qrTab: 'QRコード',
    email: 'メールアドレス', password: 'パスワード', emailPlaceholder: 'メールアドレスを入力', passwordPlaceholder: 'パスワードを入力',
    show: 'パスワードを表示', hide: 'パスワードを隠す', login: 'ログイン', loading: '処理中…', existing: '登録済みの GameServer アカウントを使用',
    secure: '認証情報は本人確認に使用されます', footer: 'GAMESERVER · HUNTER ACCESS', phase: 'ログイン / DEMO 01',
    qrTitle: 'スマートフォンのカメラで読み取り', qrHint: 'スマホのブラウザでログインし、承認してください。',
    PENDING: '読み取りを待っています', SCAN: 'スマートフォンで承認してください', EXPIRED: '有効期限が切れました', CANCELLED: 'ログインがキャンセルされました',
    refresh: 'QRコードを更新', remaining: '有効時間', qrLabel: 'ログイン用QRコード', qrError: 'QRコードを取得できませんでした',
    localWarning: 'localhost はスマホから接続できません。バックエンドの APP_FRONTEND_BASE_URL にPCのLANアドレスを設定してください。',
    mobileTitle: 'PCへのログインを承認', mobileIntro: 'アカウントにログインしてから、PCのログインを承認します。', mobileHint: 'ご自身が操作中のPCのQRコードであることを確認してください。',
    confirm: 'ログインを承認', cancel: 'キャンセル', switchAccount: '別のアカウント', mobileLogin: 'ログインして続ける', phone: 'スマートフォン認証',
    approved: 'ログインを承認しました', approvedHint: 'PCに戻って続けてください。スマホのログインは保持されます。',
    cancelled: 'キャンセルしました', cancelledHint: '新しいログインは承認されていません。このページを閉じられます。',
    invalid: 'QRコードが無効です', invalidHint: 'PCでQRコードを更新し、もう一度読み取ってください。',
    back: 'ログイン画面へ', retry: '再試行', connected: '認証完了', success: 'ログイン成功', successHint: 'ハンターパスの準備ができました。',
    nickname: 'プレイヤー', accountId: 'プレイヤーID', next: 'ハンター選択画面は次の段階で追加予定です。', logout: 'この端末からログアウト', change: 'アカウントを変更',
    NETWORK: '接続に失敗しました。バックエンドを確認して再試行してください。', SESSION_EXPIRED: 'セッションが切れました。再度ログインしてください。',
    REQUEST_FAILED: 'リクエストに失敗しました。', qrLost: '通信切断時に結果が取得済みになる場合があります。復旧できない場合はQRコードを更新してください。',
  },
};
export let language = localStorage.getItem('gameserver.language') === 'ja' ? 'ja' : 'zh';
export const t = key => messages[language][key] || key;
export function setLanguage(value) {
  language = value === 'ja' ? 'ja' : 'zh';
  localStorage.setItem('gameserver.language', language);
  document.documentElement.lang = language === 'ja' ? 'ja' : 'zh-CN';
}

