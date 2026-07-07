/**
 * 认证工具 — 所有页面共享
 */

/** 获取存储的 token */
function getToken() {
    return localStorage.getItem('auth_token');
}

/** 获取当前用户信息（解析缓存） */
function getCurrentUser() {
    try {
        const raw = localStorage.getItem('auth_user');
        return raw ? JSON.parse(raw) : null;
    } catch(e) { return null; }
}

/** 生成 Authorization 请求头 */
function authHeader() {
    const token = getToken();
    return token ? { 'Authorization': token } : {};
}

/** 带 auth 的 fetch 封装 */
function authFetch(url, options) {
    const opts = options || {};
    opts.headers = { ...(opts.headers || {}), ...authHeader() };
    return fetch(url, opts);
}

/** 检查是否已登录，未登录跳转 */
function checkAuth() {
    if (!getToken()) {
        window.location.href = '/login.html';
        return false;
    }
    return true;
}

/** 检查是否有指定权限 */
function hasPermission(perm) {
    const user = getCurrentUser();
    if (!user) return false;
    if (user.role === 'ADMIN') return true;
    const perms = (user.permissions || '').split(',').map(p => p.trim()).filter(Boolean);
    return perms.includes(perm);
}

/** 检查是否为管理员 */
function isAdmin() {
    const user = getCurrentUser();
    return user && user.role === 'ADMIN';
}

/** 退出登录 */
async function handleLogout() {
    const token = getToken();
    if (token) {
        try {
            await fetch('/api/auth/logout', { method: 'POST', headers: { 'Authorization': token } });
        } catch(e) {}
    }
    localStorage.removeItem('auth_token');
    localStorage.removeItem('auth_user');
    window.location.href = '/login.html';
}

/** 更新侧边栏用户信息 */
function updateSidebarUser() {
    const el = document.getElementById('sidebarUser');
    if (!el) return;
    const user = getCurrentUser();
    if (user) {
        el.innerHTML = '<i class="bi bi-person-circle"></i> ' + (user.displayName || user.username);
    }
}

/** 权限控制：显示/隐藏侧边栏菜单项 */
function applyPermissionMenu() {
    // 系统管理菜单只在管理员可见
    document.querySelectorAll('.menu-admin-only').forEach(el => {
        el.style.display = isAdmin() ? '' : 'none';
    });
    // 按权限隐藏菜单
    const permMap = {
        '.menu-book': 'book',
        '.menu-category': 'category',
        '.menu-user': 'user',
        '.menu-borrow': 'borrow',
        '.menu-ai': 'ai'
    };
    for (const [selector, perm] of Object.entries(permMap)) {
        document.querySelectorAll(selector).forEach(el => {
            el.style.display = hasPermission(perm) ? '' : 'none';
        });
    }
}

/** 页面统一的初始化 */
function initPage() {
    if (!checkAuth()) return;
    updateSidebarUser();
    applyPermissionMenu();
}
