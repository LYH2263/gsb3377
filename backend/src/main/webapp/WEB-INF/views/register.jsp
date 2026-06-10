<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 - 学生管理系统</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Microsoft YaHei', sans-serif;
            min-height: 100vh; display: flex; align-items: center; justify-content: center;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            background-size: 400% 400%; animation: gradientShift 8s ease infinite;
        }
        @keyframes gradientShift { 0%{background-position:0% 50%}50%{background-position:100% 50%}100%{background-position:0% 50%} }
        .register-container {
            width: 460px; background: rgba(255,255,255,0.95); border-radius: 16px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3); padding: 40px; backdrop-filter: blur(10px);
        }
        .register-header { text-align: center; margin-bottom: 28px; }
        .register-header .icon-circle {
            width: 72px; height: 72px; background: linear-gradient(135deg, #10b981, #34d399);
            border-radius: 50%; display: flex; align-items: center; justify-content: center;
            margin: 0 auto 16px; box-shadow: 0 4px 16px rgba(16,185,129,0.4);
        }
        .register-header .icon-circle i { font-size: 32px; color: #fff; }
        .register-header h1 { font-size: 24px; color: #1a1a2e; font-weight: 700; }
        .register-header p { color: #8b8fa3; font-size: 14px; margin-top: 6px; }
        .form-group { margin-bottom: 16px; position: relative; }
        .form-group label { display: block; font-size: 14px; font-weight: 600; color: #374151; margin-bottom: 5px; }
        .form-group .optional { color: #9ca3af; font-weight: 400; font-size: 12px; }
        .input-wrapper { position: relative; }
        .input-wrapper i { position: absolute; left: 14px; top: 50%; transform: translateY(-50%); color: #9ca3af; font-size: 16px; transition: color 0.2s; }
        .input-wrapper input {
            width: 100%; padding: 11px 14px 11px 42px; border: 2px solid #e5e7eb; border-radius: 10px;
            font-size: 14px; color: #1f2937; outline: none; transition: border-color 0.2s, box-shadow 0.2s; background: #fff;
        }
        .input-wrapper input:focus { border-color: #10b981; box-shadow: 0 0 0 3px rgba(16,185,129,0.12); }
        .input-wrapper input:focus ~ i { color: #10b981; }
        .input-wrapper input:-webkit-autofill { -webkit-box-shadow: 0 0 0 1000px #fff inset; -webkit-text-fill-color: #1f2937; }
        .form-row { display: flex; gap: 12px; }
        .form-row .form-group { flex: 1; }
        .register-btn {
            width: 100%; padding: 13px; background: linear-gradient(135deg, #10b981, #34d399);
            color: #fff; border: none; border-radius: 10px; font-size: 16px; font-weight: 600;
            cursor: pointer; transition: transform 0.15s, box-shadow 0.15s; margin-top: 8px;
        }
        .register-btn:hover { transform: translateY(-1px); box-shadow: 0 6px 20px rgba(16,185,129,0.4); }
        .register-btn:active { transform: translateY(0); }
        .register-btn:disabled { opacity: 0.7; cursor: not-allowed; transform: none; }
        .register-footer { text-align: center; margin-top: 20px; font-size: 14px; color: #6b7280; }
        .register-footer a { color: #1a73e8; text-decoration: none; font-weight: 600; }
        .register-footer a:hover { text-decoration: underline; }
        .toast-container { position: fixed; top: 24px; right: 24px; z-index: 10000; display: flex; flex-direction: column; gap: 8px; }
        .toast { padding: 14px 20px; border-radius: 10px; color: #fff; font-size: 14px; font-weight: 500; box-shadow: 0 4px 16px rgba(0,0,0,0.15); animation: toastIn 0.3s ease; display: flex; align-items: center; gap: 10px; min-width: 280px; }
        .toast.success { background: #10b981; }
        .toast.error { background: #ef4444; }
        .toast-exit { animation: toastOut 0.3s ease forwards; }
        @keyframes toastIn { from { transform: translateX(100%); opacity: 0; } to { transform: translateX(0); opacity: 1; } }
        @keyframes toastOut { from { transform: translateX(0); opacity: 1; } to { transform: translateX(100%); opacity: 0; } }
    </style>
</head>
<body>
    <div class="toast-container" id="toastContainer"></div>
    <div class="register-container">
        <div class="register-header">
            <div class="icon-circle"><i class="fas fa-user-plus"></i></div>
            <h1>创建账号</h1>
            <p>填写以下信息完成注册</p>
        </div>
        <form id="registerForm" onsubmit="return false;">
            <div class="form-group">
                <label for="username">用户名 <span style="color:#ef4444">*</span></label>
                <div class="input-wrapper">
                    <input type="text" id="username" placeholder="3-20个字符" autocomplete="username">
                    <i class="fas fa-user"></i>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="password">密码 <span style="color:#ef4444">*</span></label>
                    <div class="input-wrapper">
                        <input type="password" id="password" placeholder="至少6位" autocomplete="new-password">
                        <i class="fas fa-lock"></i>
                    </div>
                </div>
                <div class="form-group">
                    <label for="confirmPassword">确认密码 <span style="color:#ef4444">*</span></label>
                    <div class="input-wrapper">
                        <input type="password" id="confirmPassword" placeholder="再次输入密码" autocomplete="new-password">
                        <i class="fas fa-lock"></i>
                    </div>
                </div>
            </div>
            <div class="form-group">
                <label for="nickname">昵称 <span class="optional">(选填)</span></label>
                <div class="input-wrapper">
                    <input type="text" id="nickname" placeholder="您的昵称">
                    <i class="fas fa-id-card"></i>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="email">邮箱 <span class="optional">(选填)</span></label>
                    <div class="input-wrapper">
                        <input type="email" id="email" placeholder="example@mail.com">
                        <i class="fas fa-envelope"></i>
                    </div>
                </div>
                <div class="form-group">
                    <label for="phone">手机号 <span class="optional">(选填)</span></label>
                    <div class="input-wrapper">
                        <input type="text" id="phone" placeholder="11位手机号">
                        <i class="fas fa-phone"></i>
                    </div>
                </div>
            </div>
            <button type="submit" class="register-btn" id="registerBtn" onclick="handleRegister()">
                <i class="fas fa-user-plus"></i> 注 册
            </button>
        </form>
        <div class="register-footer">
            已有账号？<a href="<%=request.getContextPath()%>/login">返回登录</a>
        </div>
    </div>
    <script>
        const recentMessages = new Set();
        function showToast(msg, type) {
            if (recentMessages.has(msg)) return;
            recentMessages.add(msg);
            setTimeout(() => recentMessages.delete(msg), 2000);
            const c = document.getElementById('toastContainer');
            const t = document.createElement('div');
            t.className = 'toast ' + type;
            const icon = type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle';
            t.innerHTML = '<i class="fas ' + icon + '"></i><span>' + msg + '</span>';
            c.appendChild(t);
            setTimeout(() => { t.classList.add('toast-exit'); setTimeout(() => t.remove(), 300); }, 3000);
        }
        function handleRegister() {
            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const nickname = document.getElementById('nickname').value.trim();
            const email = document.getElementById('email').value.trim();
            const phone = document.getElementById('phone').value.trim();
            const btn = document.getElementById('registerBtn');
            if (!username) { showToast('请输入用户名', 'error'); return; }
            if (username.length < 3 || username.length > 20) { showToast('用户名长度需在3-20个字符之间', 'error'); return; }
            if (!password) { showToast('请输入密码', 'error'); return; }
            if (password.length < 6) { showToast('密码长度不能少于6位', 'error'); return; }
            if (password !== confirmPassword) { showToast('两次输入的密码不一致', 'error'); return; }
            if (email && !/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(email)) { showToast('邮箱格式不正确', 'error'); return; }
            if (phone && !/^1[3-9]\d{9}$/.test(phone)) { showToast('手机号格式不正确', 'error'); return; }
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 注册中...';
            fetch('<%=request.getContextPath()%>/api/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password, confirmPassword, nickname, email, phone })
            })
            .then(r => r.json())
            .then(res => {
                if (res.code === 200) {
                    showToast('注册成功，即将跳转登录页', 'success');
                    setTimeout(() => { window.location.href = '<%=request.getContextPath()%>/login'; }, 1500);
                } else {
                    showToast(res.message, 'error');
                    btn.disabled = false;
                    btn.innerHTML = '<i class="fas fa-user-plus"></i> 注 册';
                }
            })
            .catch(() => {
                showToast('服务器错误，请稍后重试', 'error');
                btn.disabled = false;
                btn.innerHTML = '<i class="fas fa-user-plus"></i> 注 册';
            });
        }
        document.getElementById('registerForm').addEventListener('keydown', function(e) {
            if (e.key === 'Enter') { e.preventDefault(); handleRegister(); }
        });
    </script>
</body>
</html>
