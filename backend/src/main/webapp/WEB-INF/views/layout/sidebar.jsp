<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="currentUser" value="${sessionScope.currentUser}" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<aside class="sidebar">
    <div class="sidebar-brand">
        <div class="brand-icon"><i class="fas fa-graduation-cap"></i></div>
        <div class="brand-text">学生管理系统</div>
    </div>
    <nav class="sidebar-nav">
        <a href="${ctx}/dashboard" class="nav-item ${param.activePage == 'dashboard' ? 'active' : ''}">
            <i class="fas fa-tachometer-alt"></i><span>仪表盘</span>
        </a>
        <a href="${ctx}/students" class="nav-item ${param.activePage == 'students' ? 'active' : ''}">
            <i class="fas fa-user-graduate"></i><span>学生管理</span>
        </a>
        <c:if test="${currentUser.role == 'admin'}">
            <a href="${ctx}/users" class="nav-item ${param.activePage == 'users' ? 'active' : ''}">
                <i class="fas fa-users-cog"></i><span>用户管理</span>
            </a>
        </c:if>
        <a href="${ctx}/profile" class="nav-item ${param.activePage == 'profile' ? 'active' : ''}">
            <i class="fas fa-id-card"></i><span>个人中心</span>
        </a>
    </nav>
    <div class="sidebar-footer">
        <div style="display:flex;align-items:center;gap:10px;color:#64748b;font-size:12px;">
            <i class="fas fa-circle" style="font-size:8px;color:#22c55e;"></i>
            <span>${currentUser.nickname}</span>
        </div>
    </div>
</aside>

<div class="main-content">
    <header class="topbar">
        <div class="topbar-left">
            <h2>${param.pageTitle}</h2>
        </div>
        <div class="topbar-right">
            <div class="user-info" onclick="window.location.href='${ctx}/profile'">
                <div class="user-avatar" id="topbarAvatar">
                    ${currentUser.nickname != null && currentUser.nickname.length() > 0 ? currentUser.nickname.substring(0,1) : 'U'}
                </div>
                <div class="user-meta">
                    <div class="user-name" id="topbarNickname">${currentUser.nickname}</div>
                    <div class="user-role">${currentUser.role == 'admin' ? '管理员' : '普通用户'}</div>
                </div>
            </div>
            <a href="${ctx}/logout" class="logout-btn">
                <i class="fas fa-sign-out-alt"></i> 退出
            </a>
        </div>
    </header>
