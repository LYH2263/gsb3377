<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="layout/header.jsp"><jsp:param name="pageTitle" value="仪表盘"/></jsp:include>
<jsp:include page="layout/sidebar.jsp"><jsp:param name="pageTitle" value="仪表盘"/><jsp:param name="activePage" value="dashboard"/></jsp:include>

<div class="content-area">
    <div class="stats-grid" id="statsGrid">
        <div class="stat-card">
            <div class="stat-icon blue"><i class="fas fa-users"></i></div>
            <div class="stat-info">
                <div class="stat-value" id="totalUsers">-</div>
                <div class="stat-label">用户总数</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon green"><i class="fas fa-user-graduate"></i></div>
            <div class="stat-info">
                <div class="stat-value" id="totalStudents">-</div>
                <div class="stat-label">学生总数</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon orange"><i class="fas fa-book-reader"></i></div>
            <div class="stat-info">
                <div class="stat-value" id="enrolledStudents">-</div>
                <div class="stat-label">在读学生</div>
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-icon red"><i class="fas fa-user-slash"></i></div>
            <div class="stat-info">
                <div class="stat-value" id="leftStudents">-</div>
                <div class="stat-label">已离校</div>
            </div>
        </div>
    </div>

    <div class="panel">
        <div class="panel-header">
            <div class="panel-title"><i class="fas fa-chart-bar" style="margin-right:8px;color:#3b82f6;"></i>系统概览</div>
        </div>
        <div class="panel-body" style="padding:32px;">
            <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:24px;">
                <div style="padding:24px;background:linear-gradient(135deg,#eff6ff,#dbeafe);border-radius:12px;">
                    <h4 style="color:#1d4ed8;margin-bottom:12px;font-size:15px;"><i class="fas fa-info-circle"></i> 快速入口</h4>
                    <div style="display:flex;flex-direction:column;gap:8px;">
                        <a href="${pageContext.request.contextPath}/students" style="color:#2563eb;font-size:14px;display:flex;align-items:center;gap:8px;">
                            <i class="fas fa-arrow-right" style="font-size:10px;"></i> 学生管理
                        </a>
                        <a href="${pageContext.request.contextPath}/profile" style="color:#2563eb;font-size:14px;display:flex;align-items:center;gap:8px;">
                            <i class="fas fa-arrow-right" style="font-size:10px;"></i> 个人中心
                        </a>
                    </div>
                </div>
                <div style="padding:24px;background:linear-gradient(135deg,#f0fdf4,#dcfce7);border-radius:12px;">
                    <h4 style="color:#15803d;margin-bottom:12px;font-size:15px;"><i class="fas fa-shield-alt"></i> 系统信息</h4>
                    <div style="font-size:13px;color:#374151;line-height:2;">
                        <div>系统版本：v1.0.0</div>
                        <div>技术架构：Servlet + JSP + MySQL</div>
                        <div>当前用户：${sessionScope.currentUser.nickname}</div>
                    </div>
                </div>
                <div style="padding:24px;background:linear-gradient(135deg,#fefce8,#fef9c3);border-radius:12px;">
                    <h4 style="color:#a16207;margin-bottom:12px;font-size:15px;"><i class="fas fa-bell"></i> 使用提示</h4>
                    <div style="font-size:13px;color:#374151;line-height:2;">
                        <div>支持学生信息的增删改查</div>
                        <div>管理员可管理所有用户</div>
                        <div>个人中心可修改密码</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="layout/footer.jsp"/>
<script>
    (function() {
        fetch(contextPath + '/api/dashboard')
            .then(r => r.json())
            .then(res => {
                if (res.code === 200) {
                    document.getElementById('totalUsers').textContent = res.data.totalUsers || 0;
                    document.getElementById('totalStudents').textContent = res.data.totalStudents || 0;
                    document.getElementById('enrolledStudents').textContent = res.data.enrolledStudents || 0;
                    document.getElementById('leftStudents').textContent = res.data.leftStudents || 0;
                }
            })
            .catch(() => {});
    })();
</script>
