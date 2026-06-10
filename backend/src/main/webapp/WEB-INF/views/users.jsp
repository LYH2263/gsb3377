<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="layout/header.jsp"><jsp:param name="pageTitle" value="用户管理"/></jsp:include>
<jsp:include page="layout/sidebar.jsp"><jsp:param name="pageTitle" value="用户管理"/><jsp:param name="activePage" value="users"/></jsp:include>

<div class="content-area">
    <div class="panel">
        <div class="toolbar">
            <div class="search-box">
                <i class="fas fa-search"></i>
                <input type="text" id="searchInput" placeholder="搜索用户名、昵称、邮箱、手机号..." oninput="handleSearch()">
            </div>
            <button class="btn btn-primary" onclick="openAddUserModal()">
                <i class="fas fa-plus"></i> 新增用户
            </button>
        </div>
        <div class="panel-body">
            <div style="overflow-x:auto;">
                <table class="data-table" id="userTable">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>用户名</th>
                            <th>昵称</th>
                            <th>邮箱</th>
                            <th>手机号</th>
                            <th>角色</th>
                            <th>状态</th>
                            <th>创建时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody id="userTableBody">
                        <tr><td colspan="9" class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</td></tr>
                    </tbody>
                </table>
            </div>
            <div class="pagination" id="userPagination"></div>
        </div>
    </div>
</div>

<!-- Add/Edit User Modal -->
<div class="modal-overlay" id="userModal">
    <div class="modal">
        <div class="modal-header">
            <h3 id="userModalTitle">新增用户</h3>
            <button class="modal-close" onclick="closeModal('userModal')"><i class="fas fa-times"></i></button>
        </div>
        <div class="modal-body">
            <input type="hidden" id="editUserId">
            <div class="form-group" id="usernameGroup">
                <label>用户名 <span class="required">*</span></label>
                <input type="text" class="form-control" id="userUsername" placeholder="3-20个字符" autocomplete="off">
            </div>
            <div class="form-group" id="passwordGroup">
                <label>密码 <span class="required">*</span></label>
                <input type="password" class="form-control" id="userPassword" placeholder="至少6位" autocomplete="new-password">
            </div>
            <div class="form-group">
                <label>昵称</label>
                <input type="text" class="form-control" id="userNickname" placeholder="请输入昵称">
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" class="form-control" id="userEmail" placeholder="example@mail.com">
                </div>
                <div class="form-group">
                    <label>手机号</label>
                    <input type="text" class="form-control" id="userPhone" placeholder="11位手机号">
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>角色</label>
                    <select class="form-control" id="userRole">
                        <option value="user">普通用户</option>
                        <option value="admin">管理员</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select class="form-control" id="userStatus">
                        <option value="1">启用</option>
                        <option value="0">禁用</option>
                    </select>
                </div>
            </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-outline" onclick="closeModal('userModal')"><i class="fas fa-times"></i> 取消</button>
            <button class="btn btn-primary" id="saveUserBtn" onclick="saveUser()"><i class="fas fa-check"></i> 保存</button>
        </div>
    </div>
</div>

<jsp:include page="layout/footer.jsp"/>
<script>
    const currentUserId = ${sessionScope.currentUser.id};
    let currentPage = 1;
    const pageSize = 10;
    let searchKeyword = '';
    const searchHandler = debounce(() => { currentPage = 1; loadUsers(); }, 300);
    function handleSearch() { searchKeyword = document.getElementById('searchInput').value; searchHandler(); }

    function loadUsers() {
        const params = new URLSearchParams({ page: currentPage, size: pageSize });
        if (searchKeyword) params.append('keyword', searchKeyword);

        fetch(contextPath + '/api/users?' + params)
            .then(r => r.json())
            .then(res => {
                if (res.code === 200) {
                    renderTable(res.data.list);
                    const totalPages = Math.ceil(res.data.total / pageSize);
                    buildPagination('userPagination', currentPage, totalPages, res.data.total, 'goToPage');
                }
            })
            .catch(() => {});
    }

    function renderTable(list) {
        const tbody = document.getElementById('userTableBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-inbox"></i><p>暂无用户数据</p></div></td></tr>';
            return;
        }
        tbody.innerHTML = list.map(u => {
            const isSelf = u.id === currentUserId;
            return `
            <tr>
                <td>\${u.id}</td>
                <td><strong>\${escapeHtml(u.username)}</strong>\${isSelf ? ' <span class="badge badge-primary">我</span>' : ''}</td>
                <td>\${escapeHtml(u.nickname) || '-'}</td>
                <td>\${escapeHtml(u.email) || '-'}</td>
                <td>\${escapeHtml(u.phone) || '-'}</td>
                <td><span class="badge \${u.role === 'admin' ? 'badge-warning' : 'badge-primary'}">\${u.role === 'admin' ? '管理员' : '普通用户'}</span></td>
                <td><span class="badge \${u.status === 1 ? 'badge-success' : 'badge-danger'}">\${u.status === 1 ? '启用' : '禁用'}</span></td>
                <td>\${formatDateTime(u.createdAt)}</td>
                <td>
                    <div style="display:flex;gap:6px;">
                        <button class="btn btn-sm btn-primary btn-icon" title="编辑" onclick='editUser(\${JSON.stringify(u)})'><i class="fas fa-edit"></i></button>
                        \${isSelf ? '' : '<button class="btn btn-sm btn-danger btn-icon" title="删除" onclick="deleteUser(' + u.id + ',\'' + escapeHtml(u.username) + '\')"><i class="fas fa-trash"></i></button>'}
                    </div>
                </td>
            </tr>`;
        }).join('');
    }

    function goToPage(page) { currentPage = page; loadUsers(); }

    function openAddUserModal() {
        document.getElementById('userModalTitle').textContent = '新增用户';
        document.getElementById('editUserId').value = '';
        document.getElementById('userUsername').value = '';
        document.getElementById('userUsername').disabled = false;
        document.getElementById('userPassword').value = '';
        document.getElementById('userNickname').value = '';
        document.getElementById('userEmail').value = '';
        document.getElementById('userPhone').value = '';
        document.getElementById('userRole').value = 'user';
        document.getElementById('userRole').disabled = false;
        document.getElementById('userStatus').value = '1';
        document.getElementById('userStatus').disabled = false;
        document.getElementById('usernameGroup').style.display = '';
        document.getElementById('passwordGroup').style.display = '';
        openModal('userModal');
    }

    function editUser(u) {
        const isSelf = u.id === currentUserId;
        document.getElementById('userModalTitle').textContent = '编辑用户';
        document.getElementById('editUserId').value = u.id;
        document.getElementById('userUsername').value = u.username;
        document.getElementById('userUsername').disabled = true;
        document.getElementById('userPassword').value = '';
        document.getElementById('userNickname').value = u.nickname || '';
        document.getElementById('userEmail').value = u.email || '';
        document.getElementById('userPhone').value = u.phone || '';
        document.getElementById('userRole').value = u.role || 'user';
        document.getElementById('userRole').disabled = isSelf;
        document.getElementById('userStatus').value = u.status != null ? u.status : 1;
        document.getElementById('userStatus').disabled = isSelf;
        document.getElementById('usernameGroup').style.display = '';
        document.getElementById('passwordGroup').style.display = 'none';
        openModal('userModal');
    }

    function saveUser() {
        const id = document.getElementById('editUserId').value;
        const isEdit = !!id;
        const username = document.getElementById('userUsername').value.trim();
        const password = document.getElementById('userPassword').value;
        const nickname = document.getElementById('userNickname').value.trim();
        const email = document.getElementById('userEmail').value.trim();
        const phone = document.getElementById('userPhone').value.trim();
        const role = document.getElementById('userRole').value;
        const status = parseInt(document.getElementById('userStatus').value);

        if (!isEdit) {
            if (!username) { showToast('请输入用户名', 'error'); return; }
            if (username.length < 3 || username.length > 20) { showToast('用户名长度需在3-20个字符之间', 'error'); return; }
            if (!password) { showToast('请输入密码', 'error'); return; }
            if (password.length < 6) { showToast('密码长度不能少于6位', 'error'); return; }
        }
        if (email && !/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(email)) { showToast('邮箱格式不正确', 'error'); return; }
        if (phone && !/^1[3-9]\d{9}$/.test(phone)) { showToast('手机号格式不正确', 'error'); return; }

        const data = { nickname: nickname || username, email, phone, role, status };
        if (isEdit) {
            data.id = parseInt(id);
        } else {
            data.username = username;
            data.password = password;
        }

        const btn = document.getElementById('saveUserBtn');
        btn.disabled = true;

        fetch(contextPath + '/api/users', {
            method: isEdit ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        })
        .then(r => r.json())
        .then(res => {
            if (res.code === 200) {
                showToast(res.message, 'success');
                closeModal('userModal');
                loadUsers();
                if (isEdit && parseInt(id) === currentUserId) {
                    const topNick = document.getElementById('topbarNickname');
                    const topAvatar = document.getElementById('topbarAvatar');
                    if (topNick) topNick.textContent = data.nickname;
                    if (topAvatar) topAvatar.textContent = data.nickname.substring(0, 1);
                }
            } else {
                showToast(res.message, 'error');
            }
        })
        .catch(() => {})
        .finally(() => { btn.disabled = false; });
    }

    function deleteUser(id, username) {
        showConfirm('确定要删除用户 "' + username + '" 吗？', () => {
            fetch(contextPath + '/api/users/' + id, { method: 'DELETE' })
                .then(r => r.json())
                .then(res => {
                    if (res.code === 200) {
                        showToast('删除用户成功', 'success');
                        loadUsers();
                    } else {
                        showToast(res.message, 'error');
                    }
                })
                .catch(() => {});
        }, { type: 'danger', confirmText: '删除', subText: '此操作不可撤销' });
    }

    document.getElementById('userModal').addEventListener('click', function(e) {
        if (e.target === this) closeModal('userModal');
    });

    loadUsers();
</script>
