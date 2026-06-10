/* ============ Toast System ============ */
const recentMessages = new Set();

function showToast(message, type = 'info') {
    if (recentMessages.has(message)) return;
    recentMessages.add(message);
    setTimeout(() => recentMessages.delete(message), 2000);

    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = 'toast ' + type;
    const icons = { success: 'fa-check-circle', error: 'fa-exclamation-circle', warning: 'fa-exclamation-triangle', info: 'fa-info-circle' };
    toast.innerHTML = '<i class="fas ' + (icons[type] || icons.info) + '"></i><span>' + escapeHtml(message) + '</span>';
    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('toast-exit');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

/* ============ Modal System ============ */
function openModal(modalId) {
    const overlay = document.getElementById(modalId);
    if (overlay) {
        overlay.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closeModal(modalId) {
    const overlay = document.getElementById(modalId);
    if (overlay) {
        overlay.classList.remove('active');
        document.body.style.overflow = '';
    }
}

function showConfirm(message, onConfirm, options = {}) {
    const type = options.type || 'warning';
    const confirmText = options.confirmText || '确认';
    const cancelText = options.cancelText || '取消';
    const subText = options.subText || '';

    let overlay = document.getElementById('confirmModal');
    if (overlay) overlay.remove();

    const iconClass = type === 'danger' ? 'fa-trash-alt' : 'fa-exclamation-triangle';

    overlay = document.createElement('div');
    overlay.id = 'confirmModal';
    overlay.className = 'modal-overlay confirm-modal';
    overlay.innerHTML = `
        <div class="modal">
            <div class="confirm-body">
                <div class="confirm-icon ${type}"><i class="fas ${iconClass}"></i></div>
                <div class="confirm-text">${escapeHtml(message)}</div>
                ${subText ? '<div class="confirm-sub">' + escapeHtml(subText) + '</div>' : ''}
            </div>
            <div class="modal-footer">
                <button class="btn btn-outline" onclick="closeModal('confirmModal')"><i class="fas fa-times"></i> ${cancelText}</button>
                <button class="btn btn-${type === 'danger' ? 'danger' : 'primary'}" id="confirmOkBtn"><i class="fas fa-check"></i> ${confirmText}</button>
            </div>
        </div>
    `;
    document.body.appendChild(overlay);

    requestAnimationFrame(() => overlay.classList.add('active'));

    document.getElementById('confirmOkBtn').onclick = () => {
        closeModal('confirmModal');
        if (onConfirm) onConfirm();
    };

    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) closeModal('confirmModal');
    });
}

/* ============ API Helper ============ */
async function apiRequest(url, options = {}) {
    const defaultOptions = {
        headers: { 'Content-Type': 'application/json' },
    };
    const mergedOptions = { ...defaultOptions, ...options };
    if (options.headers) {
        mergedOptions.headers = { ...defaultOptions.headers, ...options.headers };
    }

    try {
        const response = await fetch(url, mergedOptions);

        if (response.status === 401) {
            showToast('登录已过期，请重新登录', 'error');
            setTimeout(() => { window.location.href = contextPath + '/login'; }, 1500);
            throw new Error('Unauthorized');
        }

        const data = await response.json();

        if (data.code !== 200) {
            showToast(data.message || '操作失败', 'error');
            const error = new Error(data.message);
            error._isBusinessError = true;
            throw error;
        }

        return data;
    } catch (error) {
        if (error._isBusinessError) throw error;
        if (error.message === 'Unauthorized') throw error;
        showToast('服务器错误，请稍后重试', 'error');
        throw error;
    }
}

/* ============ Pagination Builder ============ */
function buildPagination(containerId, currentPage, totalPages, totalItems, onPageChange) {
    const container = document.getElementById(containerId);
    if (!container) return;

    let html = `<div class="pagination-info">共 ${totalItems} 条记录，第 ${currentPage}/${totalPages || 1} 页</div>`;
    html += '<div class="pagination-btns">';

    html += `<button class="page-btn" ${currentPage <= 1 ? 'disabled' : ''} onclick="${onPageChange}(${currentPage - 1})"><i class="fas fa-chevron-left"></i></button>`;

    const maxVisible = 5;
    let start = Math.max(1, currentPage - Math.floor(maxVisible / 2));
    let end = Math.min(totalPages, start + maxVisible - 1);
    if (end - start + 1 < maxVisible) start = Math.max(1, end - maxVisible + 1);

    if (start > 1) {
        html += `<button class="page-btn" onclick="${onPageChange}(1)">1</button>`;
        if (start > 2) html += '<span style="padding:0 4px;color:#9ca3af">...</span>';
    }
    for (let i = start; i <= end; i++) {
        html += `<button class="page-btn ${i === currentPage ? 'active' : ''}" onclick="${onPageChange}(${i})">${i}</button>`;
    }
    if (end < totalPages) {
        if (end < totalPages - 1) html += '<span style="padding:0 4px;color:#9ca3af">...</span>';
        html += `<button class="page-btn" onclick="${onPageChange}(${totalPages})">${totalPages}</button>`;
    }

    html += `<button class="page-btn" ${currentPage >= totalPages ? 'disabled' : ''} onclick="${onPageChange}(${currentPage + 1})"><i class="fas fa-chevron-right"></i></button>`;
    html += '</div>';

    container.innerHTML = html;
}

/* ============ Utility Functions ============ */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return dateStr;
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
}

function formatDateTime(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return dateStr;
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0')
        + ' ' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0');
}

function debounce(fn, delay) {
    let timer;
    return function(...args) {
        clearTimeout(timer);
        timer = setTimeout(() => fn.apply(this, args), delay);
    };
}
