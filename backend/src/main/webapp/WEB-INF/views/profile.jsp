<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="layout/header.jsp"><jsp:param name="pageTitle" value="个人中心"/></jsp:include>
<jsp:include page="layout/sidebar.jsp"><jsp:param name="pageTitle" value="个人中心"/><jsp:param name="activePage" value="profile"/></jsp:include>

<div class="content-area">
    <div class="profile-card">
        <div class="profile-header">
            <div class="profile-avatar" id="profileAvatar">U</div>
            <div>
                <div class="profile-name" id="profileName">-</div>
                <div class="profile-role" id="profileRole">-</div>
            </div>
        </div>
        <div class="profile-body">
            <!-- Profile Info Section -->
            <div class="profile-section">
                <h3><i class="fas fa-user" style="margin-right:8px;color:#3b82f6;"></i>基本信息
                    <button class="btn btn-sm btn-primary" style="float:right;" onclick="openEditProfileModal()"><i class="fas fa-edit"></i> 编辑</button>
                </h3>
                <div class="profile-field">
                    <div class="profile-field-label">用户名</div>
                    <div class="profile-field-value" id="profileUsername">-</div>
                </div>
                <div class="profile-field">
                    <div class="profile-field-label">昵称</div>
                    <div class="profile-field-value" id="profileNickname">-</div>
                </div>
                <div class="profile-field">
                    <div class="profile-field-label">邮箱</div>
                    <div class="profile-field-value" id="profileEmail">-</div>
                </div>
                <div class="profile-field">
                    <div class="profile-field-label">手机号</div>
                    <div class="profile-field-value" id="profilePhone">-</div>
                </div>
                <div class="profile-field">
                    <div class="profile-field-label">角色</div>
                    <div class="profile-field-value" id="profileRoleText">-</div>
                </div>
                <div class="profile-field">
                    <div class="profile-field-label">注册时间</div>
                    <div class="profile-field-value" id="profileCreatedAt">-</div>
                </div>
            </div>

            <!-- Change Password Section -->
            <div class="profile-section">
                <h3><i class="fas fa-lock" style="margin-right:8px;color:#f59e0b;"></i>修改密码</h3>
                <div style="max-width:480px;">
                    <div class="form-group">
                        <label>原密码 <span class="required">*</span></label>
                        <input type="password" class="form-control" id="oldPassword" placeholder="请输入原密码" autocomplete="current-password">
                    </div>
                    <div class="form-group">
                        <label>新密码 <span class="required">*</span></label>
                        <input type="password" class="form-control" id="newPassword" placeholder="至少6位" autocomplete="new-password">
                    </div>
                    <div class="form-group">
                        <label>确认新密码 <span class="required">*</span></label>
                        <input type="password" class="form-control" id="confirmPassword" placeholder="再次输入新密码" autocomplete="new-password">
                    </div>
                    <button class="btn btn-warning" id="changePwdBtn" onclick="changePassword()">
                        <i class="fas fa-key"></i> 修改密码
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Edit Profile Modal -->
<div class="modal-overlay" id="editProfileModal">
    <div class="modal">
        <div class="modal-header">
            <h3>编辑个人信息</h3>
            <button class="modal-close" onclick="closeModal('editProfileModal')"><i class="fas fa-times"></i></button>
        </div>
        <div class="modal-body">
            <div class="form-group">
                <label>昵称 <span class="required">*</span></label>
                <input type="text" class="form-control" id="editNickname" placeholder="请输入昵称">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="email" class="form-control" id="editEmail" placeholder="example@mail.com">
            </div>
            <div class="form-group">
                <label>手机号</label>
                <input type="text" class="form-control" id="editPhone" placeholder="11位手机号">
            </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-outline" onclick="closeModal('editProfileModal')"><i class="fas fa-times"></i> 取消</button>
            <button class="btn btn-primary" id="saveProfileBtn" onclick="saveProfile()"><i class="fas fa-check"></i> 保存</button>
        </div>
    </div>
</div>

<jsp:include page="layout/footer.jsp"/>
<script>
    let profileData = {};

    function loadProfile() {
        fetch(contextPath + '/api/profile')
            .then(r => r.json())
            .then(res => {
                if (res.code === 200) {
                    profileData = res.data;
                    renderProfile(res.data);
                }
            })
            .catch(() => {});
    }

    function renderProfile(d) {
        document.getElementById('profileAvatar').textContent = (d.nickname || 'U').substring(0, 1);
        document.getElementById('profileName').textContent = d.nickname || d.username;
        document.getElementById('profileRole').textContent = d.role === 'admin' ? '管理员' : '普通用户';
        document.getElementById('profileUsername').textContent = d.username || '-';
        document.getElementById('profileNickname').textContent = d.nickname || '-';
        document.getElementById('profileEmail').textContent = d.email || '未设置';
        document.getElementById('profilePhone').textContent = d.phone || '未设置';
        document.getElementById('profileRoleText').textContent = d.role === 'admin' ? '管理员' : '普通用户';
        document.getElementById('profileCreatedAt').textContent = formatDateTime(d.createdAt);
    }

    function openEditProfileModal() {
        document.getElementById('editNickname').value = profileData.nickname || '';
        document.getElementById('editEmail').value = profileData.email || '';
        document.getElementById('editPhone').value = profileData.phone || '';
        openModal('editProfileModal');
    }

    function saveProfile() {
        const nickname = document.getElementById('editNickname').value.trim();
        const email = document.getElementById('editEmail').value.trim();
        const phone = document.getElementById('editPhone').value.trim();

        if (!nickname) { showToast('昵称不能为空', 'error'); return; }
        if (email && !/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(email)) { showToast('邮箱格式不正确', 'error'); return; }
        if (phone && !/^1[3-9]\d{9}$/.test(phone)) { showToast('手机号格式不正确', 'error'); return; }

        const btn = document.getElementById('saveProfileBtn');
        btn.disabled = true;

        fetch(contextPath + '/api/profile', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ nickname, email, phone })
        })
        .then(r => r.json())
        .then(res => {
            if (res.code === 200) {
                showToast('个人信息更新成功', 'success');
                closeModal('editProfileModal');
                profileData.nickname = nickname;
                profileData.email = email;
                profileData.phone = phone;
                renderProfile(profileData);
                const topNick = document.getElementById('topbarNickname');
                const topAvatar = document.getElementById('topbarAvatar');
                if (topNick) topNick.textContent = nickname;
                if (topAvatar) topAvatar.textContent = nickname.substring(0, 1);
            } else {
                showToast(res.message, 'error');
            }
        })
        .catch(() => {})
        .finally(() => { btn.disabled = false; });
    }

    function changePassword() {
        const oldPassword = document.getElementById('oldPassword').value;
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        if (!oldPassword) { showToast('请输入原密码', 'error'); return; }
        if (!newPassword) { showToast('请输入新密码', 'error'); return; }
        if (newPassword.length < 6) { showToast('新密码长度不能少于6位', 'error'); return; }
        if (newPassword !== confirmPassword) { showToast('两次输入的密码不一致', 'error'); return; }

        const btn = document.getElementById('changePwdBtn');
        btn.disabled = true;

        fetch(contextPath + '/api/profile/password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ oldPassword, newPassword, confirmPassword })
        })
        .then(r => r.json())
        .then(res => {
            if (res.code === 200) {
                showToast('密码修改成功', 'success');
                document.getElementById('oldPassword').value = '';
                document.getElementById('newPassword').value = '';
                document.getElementById('confirmPassword').value = '';
            } else {
                showToast(res.message, 'error');
            }
        })
        .catch(() => {})
        .finally(() => { btn.disabled = false; });
    }

    document.getElementById('editProfileModal').addEventListener('click', function(e) {
        if (e.target === this) closeModal('editProfileModal');
    });

    loadProfile();
</script>
