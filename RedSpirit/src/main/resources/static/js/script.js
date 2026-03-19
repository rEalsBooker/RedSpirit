// File: src/main/resources/static/js/script.js
/**
 * 红色精神实践展示平台 - 主脚本
 * 负责加载和渲染首页案例数据、用户认证管理
 */

// 默认红色占位图
const DEFAULT_IMAGE = 'https://placehold.co/600x400/DE2910/FFFFFF?text=RedSpirit';

// 用户状态管理 Key
const USER_STORAGE_KEY = 'redspirit_user';
const REMEMBER_USERNAME_KEY = 'redspirit_remember_username';

// DOM 加载完成后执行
document.addEventListener('DOMContentLoaded', function () {
    // 检查用户登录状态并更新UI
    checkLoginStatus();
    // 加载最新案例
    loadLatestCases();
    // 初始化模态框功能
    initAuthModals();
    // 加载记住的用户名
    loadRememberedUsername();
});

/**
 * 加载最新红色实践案例
 */
async function loadLatestCases() {
    const caseListContainer = document.getElementById('case-list');

    if (!caseListContainer) {
        console.error('找不到 #case-list 容器');
        return;
    }

    // 显示加载状态
    caseListContainer.innerHTML = `
        <div class="col-12 loading-container">
            <div class="loading-spinner"></div>
            <p class="loading-text">加载中，请稍候...</p>
        </div>
    `;

    try {
        // 使用 Axios 请求数据
        const response = await axios.get('/api/cases/latest');
        const cases = response.data;

        if (cases && cases.length > 0) {
            renderCases(cases, caseListContainer);
        } else {
            caseListContainer.innerHTML = `
                <div class="col-12 text-center py-5">
                    <i class="fas fa-inbox fa-3x text-muted mb-3"></i>
                    <p class="text-muted">暂无案例数据</p>
                </div>
            `;
        }
    } catch (error) {
        console.error('加载案例失败:', error);
        caseListContainer.innerHTML = `
            <div class="col-12 text-center py-5">
                <i class="fas fa-exclamation-triangle fa-3x text-danger mb-3"></i>
                <p class="text-danger">加载失败，请刷新页面重试</p>
            </div>
        `;
    }
}

/**
 * 渲染案例卡片
 * @param {Array} cases - 案例数据数组
 * @param {HTMLElement} container - 容器元素
 */
function renderCases(cases, container) {
    const cardsHTML = cases.map(caseItem => createCaseCard(caseItem)).join('');
    container.innerHTML = cardsHTML;

    // 为所有图片添加错误处理
    const images = container.querySelectorAll('.case-img');
    images.forEach(img => {
        img.addEventListener('error', function () {
            this.src = DEFAULT_IMAGE;
        });
    });
}

/**
 * 创建单个案例卡片的 HTML
 * @param {Object} caseItem - 案例对象
 * @returns {string} HTML 字符串
 */
function createCaseCard(caseItem) {
    // 格式化日期
    const dateStr = formatDate(caseItem.createTime);

    // 分类图标映射
    const categoryIcons = {
        '医疗': 'fa-hospital',
        '教育': 'fa-graduation-cap',
        '企业': 'fa-building'
    };
    const categoryIcon = categoryIcons[caseItem.category] || 'fa-flag';

    return `
        <div class="col-lg-4 col-md-6 col-12">
            <div class="case-card">
                <div class="card-img-wrapper">
                    <img src="${escapeHtml(caseItem.imgPath || DEFAULT_IMAGE)}" 
                         alt="${escapeHtml(caseItem.title)}" 
                         class="case-img"
                         loading="lazy">
                    <span class="card-category">
                        <i class="fas ${categoryIcon}"></i> ${escapeHtml(caseItem.category)}
                    </span>
                </div>
                <div class="card-body">
                    <h5 class="card-title">${escapeHtml(caseItem.title)}</h5>
                    <div class="card-meta">
                        <span><i class="far fa-calendar-alt"></i> ${dateStr}</span>
                        <a href="case-detail.html?id=${caseItem.cid}" class="btn-view">
                            查看详情 <i class="fas fa-arrow-right"></i>
                        </a>
                    </div>
                </div>
            </div>
        </div>
    `;
}

/**
 * 格式化日期
 * @param {string|Date} dateInput - 日期输入
 * @returns {string} 格式化后的日期字符串
 */
function formatDate(dateInput) {
    if (!dateInput) return '未知日期';

    const date = new Date(dateInput);
    if (isNaN(date.getTime())) return '未知日期';

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
}

/**
 * HTML 转义，防止 XSS 攻击
 * @param {string} text - 需要转义的文本
 * @returns {string} 转义后的文本
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 查看案例详情
 * @param {number} cid - 案例ID
 */
function viewCase(cid) {
    window.location.href = `case-detail.html?id=${cid}`;
}

// ============ 登录/注册模态框交互 ============

/**
 * 初始化模态框功能
 */
function initAuthModals() {
    // 密码显示/隐藏切换
    document.querySelectorAll('.toggle-password').forEach(button => {
        button.addEventListener('click', function () {
            const targetId = this.getAttribute('data-target');
            const input = document.getElementById(targetId);
            const icon = this.querySelector('i');

            if (input.type === 'password') {
                input.type = 'text';
                icon.classList.remove('fa-eye');
                icon.classList.add('fa-eye-slash');
            } else {
                input.type = 'password';
                icon.classList.remove('fa-eye-slash');
                icon.classList.add('fa-eye');
            }
        });
    });

    // 登录表单提交
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }

    // 注册表单提交
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', handleRegister);
        
        // 实时验证邮箱
        const emailInput = document.getElementById('regEmail');
        if (emailInput) {
            emailInput.addEventListener('input', function() {
                validateEmailField(this);
            });
            emailInput.addEventListener('blur', function() {
                validateEmailField(this);
            });
        }
        
        // 实时验证确认密码
        const confirmPasswordInput = document.getElementById('regConfirmPassword');
        if (confirmPasswordInput) {
            confirmPasswordInput.addEventListener('input', function() {
                validateConfirmPasswordField(this);
            });
            confirmPasswordInput.addEventListener('blur', function() {
                validateConfirmPasswordField(this);
            });
        }
    }

    // 模态框关闭时重置表单
    document.querySelectorAll('.modal').forEach(modal => {
        modal.addEventListener('hidden.bs.modal', function () {
            const form = this.querySelector('form');
            if (form) {
                form.reset();
                form.classList.remove('was-validated');
                form.querySelectorAll('.is-invalid, .is-valid').forEach(el => {
                    el.classList.remove('is-invalid', 'is-valid');
                });
                // 清除验证图标
                form.querySelectorAll('.validation-icon').forEach(el => {
                    el.innerHTML = '';
                });
            }
        });
    });
}

/**
 * 加载记住的用户名
 */
function loadRememberedUsername() {
    const rememberedUsername = localStorage.getItem(REMEMBER_USERNAME_KEY);
    const loginUsername = document.getElementById('loginUsername');
    const rememberMe = document.getElementById('rememberMe');
    
    if (rememberedUsername && loginUsername) {
        loginUsername.value = rememberedUsername;
        if (rememberMe) {
            rememberMe.checked = true;
        }
    }
}

/**
 * 验证邮箱字段
 * @param {HTMLInputElement} input - 邮箱输入框
 * @returns {boolean} 是否有效
 */
function validateEmailField(input) {
    // 邮箱正则：必须有完整的域名 (xxx@xxx.xxx)
    const emailRegex = /^[^\s@]+@[^\s@]+\.[a-zA-Z]{2,}$/;
    const isValid = input.value.trim() && emailRegex.test(input.value.trim());
    
    const icon = document.getElementById('regEmailIcon');
    const error = document.getElementById('regEmailError');
    
    if (input.value.trim() === '') {
        // 未输入
        input.classList.remove('is-valid', 'is-invalid');
        if (icon) icon.innerHTML = '';
        if (error) error.textContent = '请输入有效的邮箱地址（如：example@domain.com）';
        return false;
    }
    
    if (isValid) {
        input.classList.remove('is-invalid');
        input.classList.add('is-valid');
        if (icon) icon.innerHTML = '<i class="fas fa-check text-success"></i>';
        return true;
    } else {
        input.classList.remove('is-valid');
        input.classList.add('is-invalid');
        if (icon) icon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        if (error) error.textContent = '邮箱格式不正确，请输入完整邮箱（如：example@domain.com）';
        return false;
    }
}

/**
 * 验证确认密码字段
 * @param {HTMLInputElement} input - 确认密码输入框
 * @returns {boolean} 是否有效
 */
function validateConfirmPasswordField(input) {
    const password = document.getElementById('regPassword');
    const isValid = input.value && password && input.value === password.value && input.value.length >= 6;
    
    const icon = document.getElementById('regConfirmPasswordIcon');
    const error = document.getElementById('regConfirmPasswordError');
    
    if (input.value === '') {
        // 未输入
        input.classList.remove('is-valid', 'is-invalid');
        if (icon) icon.innerHTML = '';
        return false;
    }
    
    if (!password || !password.value) {
        input.classList.remove('is-valid');
        input.classList.add('is-invalid');
        if (icon) icon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        if (error) error.textContent = '请先输入密码';
        return false;
    }
    
    if (input.value !== password.value) {
        input.classList.remove('is-valid');
        input.classList.add('is-invalid');
        if (icon) icon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        if (error) error.textContent = '两次输入的密码不一致';
        return false;
    }
    
    input.classList.remove('is-invalid');
    input.classList.add('is-valid');
    if (icon) icon.innerHTML = '<i class="fas fa-check text-success"></i>';
    return true;
}

/**
 * 处理登录表单提交
 * @param {Event} e - 提交事件
 */
async function handleLogin(e) {
    e.preventDefault();

    const form = e.target;
    const username = document.getElementById('loginUsername');
    const password = document.getElementById('loginPassword');
    const rememberMe = document.getElementById('rememberMe');

    // 清除之前的验证状态
    form.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));

    let isValid = true;

    // 验证用户名
    if (!username.value.trim()) {
        username.classList.add('is-invalid');
        isValid = false;
    }

    // 验证密码
    if (!password.value.trim()) {
        password.classList.add('is-invalid');
        isValid = false;
    }

    if (!isValid) {
        form.classList.add('was-validated');
        return;
    }

    // 发起登录请求
    const submitBtn = form.querySelector('button[type="submit"]');
    const originalText = submitBtn.innerHTML;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>登录中...';
    submitBtn.disabled = true;

    try {
        const response = await axios.post('/api/auth/login', {
            username: username.value.trim(),
            password: password.value
        });

        if (response.data.code === 200) {
            const userInfo = response.data.data;

            // 保存用户信息到 localStorage
            saveUserInfo(userInfo);
            
            // 处理"记住我"功能
            if (rememberMe && rememberMe.checked) {
                localStorage.setItem(REMEMBER_USERNAME_KEY, username.value.trim());
            } else {
                localStorage.removeItem(REMEMBER_USERNAME_KEY);
            }

            // 更新导航栏 UI
            updateNavbarUI(userInfo);

            showToast(`登录成功！欢迎回来，${userInfo.username}`, 'success');

            // 关闭模态框
            const modal = bootstrap.Modal.getInstance(document.getElementById('loginModal'));
            if (modal) modal.hide();

            console.log('登录成功:', userInfo);
        } else {
            showToast(response.data.message || '登录失败', 'error');
        }
    } catch (error) {
        console.error('登录失败:', error);
        const errorMsg = error.response?.data?.message || '登录失败，请检查用户名和密码';
        showToast(errorMsg, 'error');
    } finally {
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

/**
 * 处理注册表单提交
 * @param {Event} e - 提交事件
 */
async function handleRegister(e) {
    e.preventDefault();

    const form = e.target;
    const username = document.getElementById('regUsername');
    const email = document.getElementById('regEmail');
    const password = document.getElementById('regPassword');
    const confirmPassword = document.getElementById('regConfirmPassword');
    const agreeTerms = document.getElementById('agreeTerms');

    // 清除之前的验证状态
    form.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));

    let isValid = true;
    let firstInvalidField = null;

    // 验证用户名（3-16位）
    if (!username.value.trim() || username.value.length < 3 || username.value.length > 16) {
        username.classList.add('is-invalid');
        const usernameIcon = document.getElementById('regUsernameIcon');
        if (usernameIcon) usernameIcon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        if (!firstInvalidField) firstInvalidField = username;
        isValid = false;
    } else {
        username.classList.add('is-valid');
        const usernameIcon = document.getElementById('regUsernameIcon');
        if (usernameIcon) usernameIcon.innerHTML = '<i class="fas fa-check text-success"></i>';
    }

    // 验证邮箱格式 - 必须有完整域名
    const emailRegex = /^[^\s@]+@[^\s@]+\.[a-zA-Z]{2,}$/;
    if (!email.value.trim() || !emailRegex.test(email.value.trim())) {
        email.classList.add('is-invalid');
        const emailIcon = document.getElementById('regEmailIcon');
        if (emailIcon) emailIcon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        const emailError = document.getElementById('regEmailError');
        if (emailError) emailError.textContent = '请输入有效的邮箱地址（如：example@domain.com）';
        if (!firstInvalidField) firstInvalidField = email;
        isValid = false;
    } else {
        email.classList.add('is-valid');
        const emailIcon = document.getElementById('regEmailIcon');
        if (emailIcon) emailIcon.innerHTML = '<i class="fas fa-check text-success"></i>';
    }

    // 验证密码（至少6位）
    if (!password.value || password.value.length < 6) {
        password.classList.add('is-invalid');
        const passwordIcon = document.getElementById('regPasswordIcon');
        if (passwordIcon) passwordIcon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        if (!firstInvalidField) firstInvalidField = password;
        isValid = false;
    } else {
        password.classList.add('is-valid');
        const passwordIcon = document.getElementById('regPasswordIcon');
        if (passwordIcon) passwordIcon.innerHTML = '<i class="fas fa-check text-success"></i>';
    }

    // 验证确认密码 - 必须与密码一致
    if (!confirmPassword.value || confirmPassword.value !== password.value) {
        confirmPassword.classList.add('is-invalid');
        const confirmIcon = document.getElementById('regConfirmPasswordIcon');
        if (confirmIcon) confirmIcon.innerHTML = '<i class="fas fa-times text-danger"></i>';
        const confirmError = document.getElementById('regConfirmPasswordError');
        if (confirmError) {
            if (!confirmPassword.value) {
                confirmError.textContent = '请再次输入密码';
            } else {
                confirmError.textContent = '两次输入的密码不一致';
            }
        }
        if (!firstInvalidField) firstInvalidField = confirmPassword;
        isValid = false;
    } else {
        confirmPassword.classList.add('is-valid');
        const confirmIcon = document.getElementById('regConfirmPasswordIcon');
        if (confirmIcon) confirmIcon.innerHTML = '<i class="fas fa-check text-success"></i>';
    }

    // 验证同意协议
    if (!agreeTerms.checked) {
        agreeTerms.classList.add('is-invalid');
        if (!firstInvalidField) firstInvalidField = agreeTerms;
        isValid = false;
    }

    if (!isValid) {
        form.classList.add('was-validated');
        if (firstInvalidField) {
            firstInvalidField.focus();
        }
        showToast('请检查表单填写是否正确', 'error');
        return;
    }

    // 发起注册请求
    const submitBtn = form.querySelector('button[type="submit"]');
    const originalText = submitBtn.innerHTML;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>注册中...';
    submitBtn.disabled = true;

    try {
        // 获取选择的角色
        const roleSelect = document.getElementById('regRole');
        const selectedRole = roleSelect ? roleSelect.value : 'user';

        const response = await axios.post('/api/auth/register', {
            username: username.value.trim(),
            email: email.value.trim(),
            password: password.value,
            role: selectedRole
        });

        if (response.data.code === 200) {
            const userInfo = response.data.data;

            // 保存用户信息到 localStorage
            saveUserInfo(userInfo);

            // 更新导航栏 UI
            updateNavbarUI(userInfo);

            const roleText = selectedRole === 'admin' ? '管理员' : '普通用户';
            showToast(`注册成功！您已以${roleText}身份登录`, 'success');

            // 关闭注册模态框
            const registerModal = bootstrap.Modal.getInstance(document.getElementById('registerModal'));
            if (registerModal) registerModal.hide();

            console.log('注册成功:', userInfo);
        } else {
            showToast(response.data.message || '注册失败', 'error');
        }
    } catch (error) {
        console.error('注册失败:', error);
        const errorMsg = error.response?.data?.message || '注册失败，请稍后重试';
        showToast(errorMsg, 'error');
    } finally {
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

/**
 * 显示 Toast 提示
 * @param {string} message - 提示消息
 * @param {string} type - 类型：'success' 或 'error'
 */
function showToast(message, type = 'success') {
    // 创建或获取 toast 容器
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    // 创建 toast 元素
    const toastId = 'toast-' + Date.now();
    const iconClass = type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle';
    const bgClass = type === 'success' ? 'toast-success' : 'toast-error';

    const toastHtml = `
        <div id="${toastId}" class="toast ${bgClass}" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="toast-body d-flex align-items-center gap-2">
                <i class="fas ${iconClass}"></i>
                <span>${escapeHtml(message)}</span>
                <button type="button" class="btn-close btn-close-white ms-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `;

    container.insertAdjacentHTML('beforeend', toastHtml);

    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, { delay: 3000 });
    toast.show();

    // 自动移除
    toastElement.addEventListener('hidden.bs.toast', () => {
        toastElement.remove();
    });
}

// ============ 用户状态管理函数 ============

/**
 * 保存用户信息到 localStorage
 * @param {Object} userInfo - 用户信息对象
 */
function saveUserInfo(userInfo) {
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(userInfo));
}

/**
 * 获取当前登录用户信息
 * @returns {Object|null} 用户信息或 null
 */
function getCurrentUser() {
    const userStr = localStorage.getItem(USER_STORAGE_KEY);
    if (userStr) {
        try {
            return JSON.parse(userStr);
        } catch (e) {
            return null;
        }
    }
    return null;
}

/**
 * 清除用户登录状态
 */
function clearUserInfo() {
    localStorage.removeItem(USER_STORAGE_KEY);
}

/**
 * 检查登录状态并更新UI
 */
async function checkLoginStatus() {
    // 先检查本地存储
    const localUser = getCurrentUser();
    
    // 然后从服务器获取最新用户信息
    try {
        axios.defaults.withCredentials = true;
        const response = await axios.get('/api/auth/current');
        if (response.data.code === 200) {
            const serverUser = response.data.data;
            // 更新本地存储的用户信息（确保信息是最新的）
            saveUserInfo(serverUser);
            updateNavbarUI(serverUser);
        } else {
            // 服务器端未登录，清除本地信息
            clearUserInfo();
            updateNavbarUI(null);
        }
    } catch (error) {
        console.error('获取用户信息失败:', error);
        // 如果本地有用户信息，使用本地信息（可能是网络问题）
        if (localUser) {
            updateNavbarUI(localUser);
        } else {
            updateNavbarUI(null);
        }
    }
}

/**
 * 更新导航栏UI根据登录状态
 * @param {Object} userInfo - 用户信息
 */
function updateNavbarUI(userInfo) {
    const authButtons = document.getElementById('auth-buttons');
    const userInfoDiv = document.getElementById('user-info');
    const displayUsername = document.getElementById('display-username');
    const navAdmin = document.getElementById('nav-admin');

    if (userInfo) {
        // 已登录状态 - 使用 Bootstrap d-none 类来隐藏元素
        if (authButtons) {
            authButtons.classList.add('d-none');
            authButtons.classList.remove('d-flex');
        }
        if (userInfoDiv) {
            userInfoDiv.classList.remove('d-none');
            userInfoDiv.classList.add('d-flex');
        }
        if (displayUsername) {
            displayUsername.textContent = userInfo.username;
        }

        // 根据角色显示/隐藏后台管理
        if (navAdmin) {
            if (userInfo.role === 'admin') {
                navAdmin.classList.remove('d-none');
            } else {
                navAdmin.classList.add('d-none');
            }
        }
    } else {
        // 未登录状态
        if (authButtons) {
            authButtons.classList.remove('d-none');
            authButtons.classList.add('d-flex');
        }
        if (userInfoDiv) {
            userInfoDiv.classList.add('d-none');
            userInfoDiv.classList.remove('d-flex');
        }
        if (navAdmin) navAdmin.classList.add('d-none');
    }
}

/**
 * 处理退出登录
 */
async function handleLogout() {
    try {
        await axios.post('/api/auth/logout');
    } catch (error) {
        console.error('退出登录请求失败:', error);
    }

    clearUserInfo();
    updateNavbarUI(null);
    showToast('已退出登录', 'success');

    // 如果在需要登录的页面，跳转到首页
    const currentPage = window.location.pathname;
    if (currentPage.includes('admin.html') || currentPage.includes('submit.html') || currentPage.includes('profile.html')) {
        window.location.href = 'index.html';
    }
}

/**
 * 处理投稿点击 - 检查登录权限
 */
function handleSubmitClick() {
    const user = getCurrentUser();

    if (!user) {
        // 未登录，提示并打开登录模态框
        showToast('请先登录后再进行投稿', 'error');
        const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
        loginModal.show();
        return;
    }

    // 已登录，跳转到投稿页面
    window.location.href = 'submit.html';
}

/**
 * 处理后台管理点击 - 检查管理员权限
 */
async function handleAdminClick() {
    // 先检查 localStorage 中的用户信息
    const user = getCurrentUser();
    console.log('当前用户信息:', user);

    if (!user) {
        // 未登录，提示并打开登录模态框
        showToast('请先登录后再访问后台管理', 'error');
        const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
        loginModal.show();
        return;
    }

    // 检查是否为管理员（先检查本地存储）
    if (user.role !== 'admin') {
        console.log('用户角色不是管理员:', user.role);
        showToast('您没有管理员权限，无法访问后台管理', 'error');
        return;
    }

    // 再次验证服务器端的用户信息（确保权限是最新的）
    try {
        axios.defaults.withCredentials = true;
        const response = await axios.get('/api/auth/current');
        console.log('服务器端用户信息:', response.data);
        if (response.data.code === 200) {
            const serverUser = response.data.data;
            if (serverUser.role !== 'admin') {
                console.log('服务器端验证：用户角色不是管理员:', serverUser.role);
                showToast('您没有管理员权限，无法访问后台管理', 'error');
                // 更新本地存储的用户信息
                saveUserInfo(serverUser);
                updateNavbarUI(serverUser);
                return;
            }
            // 是管理员，跳转到后台管理页面
            console.log('验证通过，跳转到后台管理页面');
            window.location.href = 'admin.html';
        } else {
            showToast('登录状态已过期，请重新登录', 'error');
            clearUserInfo();
            updateNavbarUI(null);
            const loginModal = new bootstrap.Modal(document.getElementById('loginModal'));
            loginModal.show();
        }
    } catch (error) {
        console.error('验证管理员权限失败:', error);
        // 如果本地存储显示是管理员，允许跳转（让 admin.html 页面自己验证）
        if (user.role === 'admin') {
            console.log('本地验证通过，跳转到后台管理页面（服务器验证失败）');
            window.location.href = 'admin.html';
        } else {
            showToast('验证管理员权限失败，请重试', 'error');
        }
    }
}

/**
 * 检查是否为管理员
 * @returns {boolean}
 */
function isAdmin() {
    const user = getCurrentUser();
    return user && user.role === 'admin';
}

/**
 * 检查是否已登录
 * @returns {boolean}
 */
function isLoggedIn() {
    return getCurrentUser() !== null;
}

/**
 * 格式化状态文本
 * @param {number} status - 状态值
 * @returns {object} 包含text和class的对象
 */
function formatStatus(status) {
    const statusMap = {
        0: { text: '待审核', class: 'bg-warning text-dark' },
        1: { text: '已通过', class: 'bg-success' },
        2: { text: '已驳回', class: 'bg-danger' }
    };
    return statusMap[status] || { text: '未知', class: 'bg-secondary' };
}
