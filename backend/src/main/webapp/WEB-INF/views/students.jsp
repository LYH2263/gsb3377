<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="layout/header.jsp"><jsp:param name="pageTitle" value="学生管理"/></jsp:include>
<jsp:include page="layout/sidebar.jsp"><jsp:param name="pageTitle" value="学生管理"/><jsp:param name="activePage" value="students"/></jsp:include>

<div class="content-area">
    <div class="panel">
        <div class="toolbar">
            <div class="search-box">
                <i class="fas fa-search"></i>
                <input type="text" id="searchInput" placeholder="搜索学号、姓名、班级、专业..." oninput="handleSearch()">
            </div>
            <button class="btn btn-primary" onclick="openAddModal()">
                <i class="fas fa-plus"></i> 新增学生
            </button>
        </div>
        <div class="panel-body">
            <div style="overflow-x:auto;">
                <table class="data-table" id="studentTable">
                    <thead>
                        <tr>
                            <th>学号</th>
                            <th>姓名</th>
                            <th>性别</th>
                            <th>年龄</th>
                            <th>班级</th>
                            <th>专业</th>
                            <th>联系电话</th>
                            <th>状态</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody id="studentTableBody">
                        <tr><td colspan="9" class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</td></tr>
                    </tbody>
                </table>
            </div>
            <div class="pagination" id="studentPagination"></div>
        </div>
    </div>
</div>

<!-- Add/Edit Modal -->
<div class="modal-overlay" id="studentModal">
    <div class="modal">
        <div class="modal-header">
            <h3 id="studentModalTitle">新增学生</h3>
            <button class="modal-close" onclick="closeModal('studentModal')"><i class="fas fa-times"></i></button>
        </div>
        <div class="modal-body">
            <input type="hidden" id="editStudentId">
            <div class="form-row">
                <div class="form-group">
                    <label>学号 <span class="required">*</span></label>
                    <input type="text" class="form-control" id="studentNo" placeholder="请输入学号">
                </div>
                <div class="form-group">
                    <label>姓名 <span class="required">*</span></label>
                    <input type="text" class="form-control" id="studentName" placeholder="请输入姓名">
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>性别 <span class="required">*</span></label>
                    <select class="form-control" id="studentGender">
                        <option value="">请选择</option>
                        <option value="男">男</option>
                        <option value="女">女</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>年龄</label>
                    <input type="number" class="form-control" id="studentAge" placeholder="请输入年龄" min="1" max="150">
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>班级</label>
                    <input type="text" class="form-control" id="studentClass" placeholder="请输入班级">
                </div>
                <div class="form-group">
                    <label>专业</label>
                    <input type="text" class="form-control" id="studentMajor" placeholder="请输入专业">
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>联系电话</label>
                    <input type="text" class="form-control" id="studentPhone" placeholder="11位手机号">
                </div>
                <div class="form-group">
                    <label>邮箱</label>
                    <input type="email" class="form-control" id="studentEmail" placeholder="example@mail.com">
                </div>
            </div>
            <div class="form-group">
                <label>地址</label>
                <input type="text" class="form-control" id="studentAddress" placeholder="请输入地址">
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label>入学日期</label>
                    <input type="date" class="form-control" id="studentEnrollDate">
                </div>
                <div class="form-group">
                    <label>状态</label>
                    <select class="form-control" id="studentStatus">
                        <option value="1">在读</option>
                        <option value="0">离校</option>
                    </select>
                </div>
            </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-outline" onclick="closeModal('studentModal')"><i class="fas fa-times"></i> 取消</button>
            <button class="btn btn-primary" id="saveStudentBtn" onclick="saveStudent()"><i class="fas fa-check"></i> 保存</button>
        </div>
    </div>
</div>

<jsp:include page="layout/footer.jsp"/>
<script>
    let currentPage = 1;
    const pageSize = 10;
    let searchKeyword = '';
    const searchHandler = debounce(() => { currentPage = 1; loadStudents(); }, 300);
    function handleSearch() { searchKeyword = document.getElementById('searchInput').value; searchHandler(); }

    function loadStudents() {
        const params = new URLSearchParams({ page: currentPage, size: pageSize });
        if (searchKeyword) params.append('keyword', searchKeyword);

        fetch(contextPath + '/api/students?' + params)
            .then(r => r.json())
            .then(res => {
                if (res.code === 200) {
                    renderTable(res.data.list);
                    const totalPages = Math.ceil(res.data.total / pageSize);
                    buildPagination('studentPagination', currentPage, totalPages, res.data.total, 'goToPage');
                }
            })
            .catch(() => {});
    }

    function renderTable(list) {
        const tbody = document.getElementById('studentTableBody');
        if (!list || list.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-inbox"></i><p>暂无学生数据</p></div></td></tr>';
            return;
        }
        tbody.innerHTML = list.map(s => `
            <tr>
                <td><strong>\${escapeHtml(s.studentNo)}</strong></td>
                <td>\${escapeHtml(s.name)}</td>
                <td>\${escapeHtml(s.gender)}</td>
                <td>\${s.age || '-'}</td>
                <td>\${escapeHtml(s.className) || '-'}</td>
                <td>\${escapeHtml(s.major) || '-'}</td>
                <td>\${escapeHtml(s.phone) || '-'}</td>
                <td><span class="badge \${s.status === 1 ? 'badge-success' : 'badge-danger'}">\${s.status === 1 ? '在读' : '离校'}</span></td>
                <td>
                    <div style="display:flex;gap:6px;">
                        <button class="btn btn-sm btn-primary btn-icon" title="编辑" onclick='editStudent(\${JSON.stringify(s)})'><i class="fas fa-edit"></i></button>
                        <button class="btn btn-sm btn-danger btn-icon" title="删除" onclick="deleteStudent(\${s.id}, '\${escapeHtml(s.name)}')"><i class="fas fa-trash"></i></button>
                    </div>
                </td>
            </tr>
        `).join('');
    }

    function goToPage(page) { currentPage = page; loadStudents(); }

    function openAddModal() {
        document.getElementById('studentModalTitle').textContent = '新增学生';
        document.getElementById('editStudentId').value = '';
        document.getElementById('studentNo').value = '';
        document.getElementById('studentName').value = '';
        document.getElementById('studentGender').value = '';
        document.getElementById('studentAge').value = '';
        document.getElementById('studentClass').value = '';
        document.getElementById('studentMajor').value = '';
        document.getElementById('studentPhone').value = '';
        document.getElementById('studentEmail').value = '';
        document.getElementById('studentAddress').value = '';
        document.getElementById('studentEnrollDate').value = '';
        document.getElementById('studentStatus').value = '1';
        openModal('studentModal');
    }

    function editStudent(s) {
        document.getElementById('studentModalTitle').textContent = '编辑学生';
        document.getElementById('editStudentId').value = s.id;
        document.getElementById('studentNo').value = s.studentNo || '';
        document.getElementById('studentName').value = s.name || '';
        document.getElementById('studentGender').value = s.gender || '';
        document.getElementById('studentAge').value = s.age || '';
        document.getElementById('studentClass').value = s.className || '';
        document.getElementById('studentMajor').value = s.major || '';
        document.getElementById('studentPhone').value = s.phone || '';
        document.getElementById('studentEmail').value = s.email || '';
        document.getElementById('studentAddress').value = s.address || '';
        document.getElementById('studentEnrollDate').value = s.enrollmentDate ? s.enrollmentDate.substring(0, 10) : '';
        document.getElementById('studentStatus').value = s.status != null ? s.status : 1;
        openModal('studentModal');
    }

    function saveStudent() {
        const id = document.getElementById('editStudentId').value;
        const studentNo = document.getElementById('studentNo').value.trim();
        const name = document.getElementById('studentName').value.trim();
        const gender = document.getElementById('studentGender').value;
        const age = document.getElementById('studentAge').value;
        const className = document.getElementById('studentClass').value.trim();
        const major = document.getElementById('studentMajor').value.trim();
        const phone = document.getElementById('studentPhone').value.trim();
        const email = document.getElementById('studentEmail').value.trim();
        const address = document.getElementById('studentAddress').value.trim();
        const enrollmentDate = document.getElementById('studentEnrollDate').value;
        const status = parseInt(document.getElementById('studentStatus').value);

        if (!studentNo) { showToast('请输入学号', 'error'); return; }
        if (!name) { showToast('请输入姓名', 'error'); return; }
        if (!gender) { showToast('请选择性别', 'error'); return; }
        if (email && !/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(email)) { showToast('邮箱格式不正确', 'error'); return; }
        if (phone && !/^1[3-9]\d{9}$/.test(phone)) { showToast('手机号格式不正确', 'error'); return; }

        const data = { studentNo, name, gender, className, major, phone, email, address, status };
        if (age) data.age = parseInt(age);
        if (enrollmentDate) data.enrollmentDate = enrollmentDate;
        if (id) data.id = parseInt(id);

        const btn = document.getElementById('saveStudentBtn');
        btn.disabled = true;

        const method = id ? 'PUT' : 'POST';
        fetch(contextPath + '/api/students', {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        })
        .then(r => r.json())
        .then(res => {
            if (res.code === 200) {
                showToast(res.message, 'success');
                closeModal('studentModal');
                loadStudents();
            } else {
                showToast(res.message, 'error');
            }
        })
        .catch(() => {})
        .finally(() => { btn.disabled = false; });
    }

    function deleteStudent(id, name) {
        showConfirm('确定要删除学生 "' + name + '" 吗？', () => {
            fetch(contextPath + '/api/students/' + id, { method: 'DELETE' })
                .then(r => r.json())
                .then(res => {
                    if (res.code === 200) {
                        showToast('删除学生成功', 'success');
                        loadStudents();
                    } else {
                        showToast(res.message, 'error');
                    }
                })
                .catch(() => {});
        }, { type: 'danger', confirmText: '删除', subText: '此操作不可撤销' });
    }

    document.getElementById('studentModal').addEventListener('click', function(e) {
        if (e.target === this) closeModal('studentModal');
    });

    loadStudents();
</script>
