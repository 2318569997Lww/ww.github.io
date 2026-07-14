// API 配置
const API_BASE = '/api';
let currentUser = null;
let currentToken = localStorage.getItem('token') || '';

// ========== 通用函数 ==========
function showToast(msg) {
    let toast = document.querySelector('.toast');
    if (!toast) {
        toast = document.createElement('div');
        toast.className = 'toast';
        toast.style.cssText = 'position:fixed;bottom:80px;left:50%;transform:translateX(-50%);background:rgba(0,0,0,0.7);color:white;padding:8px 16px;border-radius:20px;font-size:14px;z-index:1000';
        document.body.appendChild(toast);
    }
    toast.textContent = msg;
    toast.style.display = 'block';
    setTimeout(() => {
        toast.style.display = 'none';
    }, 2000);
}

function getHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (currentToken) {
        headers['Authorization'] = 'Bearer ' + currentToken;
    }
    return headers;
}

async function request(method, url, data = null) {
    try {
        const options = { method, headers: getHeaders() };
        if (data) options.body = JSON.stringify(data);
        const response = await fetch(API_BASE + url, options);
        const result = await response.json();
        if (result.code !== 200) {
            console.log('请求返回:', result);
        }
        return result;
    } catch (error) {
        console.error('请求错误:', error);
        return null;
    }
}

function getUserId() {
    const userStr = localStorage.getItem('user');
    if (userStr) {
        try {
            const user = JSON.parse(userStr);
            return user.userId;
        } catch(e) {}
    }
    return null;
}

function goToPage(page) {
    window.location.href = page;
}

function goBack() {
    window.history.back();
}

function goToHome() {
    goToPage('/pages/home.html');
}

function goToFriends() {
    goToPage('/pages/friends.html');
}

function goToCharm() {
    goToPage('/pages/charm.html');
}

function goToProfile() {
    goToPage('/pages/profile.html');
}

function goToMoments() {
    goToPage('/pages/moments.html');
}

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/[&<>]/g, function(m) {
        if (m === '&') return '&amp;';
        if (m === '<') return '&lt;';
        if (m === '>') return '&gt;';
        return m;
    });
}

function formatTime(timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    const now = new Date();
    const diff = now - date;

    if (diff < 60000) return '刚刚';
    if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前';
    if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前';
    if (diff < 604800000) return Math.floor(diff / 86400000) + '天前';
    return date.toLocaleDateString();
}

// ========== 登录页面 ==========
if (document.getElementById('loginBtn')) {
    let countdown = 0;
    let timer = null;

    window.sendCode = async function() {
        const phone = document.getElementById('phone').value;
        if (!phone || phone.length !== 11) {
            showToast('请输入正确的手机号');
            return;
        }

        try {
            const response = await fetch(`${API_BASE}/auth/send-code?phone=${phone}`, { method: 'POST' });
            const result = await response.json();
            if (result.code === 200 && result.data && result.data.code) {
                document.getElementById('code').value = result.data.code;
                showToast('验证码已发送');
            } else {
                showToast('发送失败');
            }
        } catch(e) {
            showToast('网络错误');
        }

        if (countdown > 0) return;
        countdown = 60;
        const btn = document.getElementById('sendCodeBtn');
        btn.disabled = true;
        timer = setInterval(() => {
            countdown--;
            btn.textContent = `${countdown}秒后重试`;
            if (countdown <= 0) {
                clearInterval(timer);
                btn.textContent = '获取验证码';
                btn.disabled = false;
            }
        }, 1000);
    };

    window.login = async function() {
        const phone = document.getElementById('phone').value;
        const code = document.getElementById('code').value;

        if (!phone || phone.length !== 11) {
            showToast('请输入正确的手机号');
            return;
        }
        if (!code || code.length !== 6) {
            showToast('请输入验证码');
            return;
        }

        try {
            const response = await fetch(`${API_BASE}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ phone, code })
            });
            const result = await response.json();
            if (result.code === 200 && result.data) {
                currentUser = result.data;
                currentToken = result.data.token;
                localStorage.setItem('token', currentToken);
                localStorage.setItem('user', JSON.stringify(currentUser));
                showToast('登录成功');
                setTimeout(() => {
                    window.location.href = '/pages/home.html';
                }, 500);
            } else {
                showToast(result.message || '登录失败');
            }
        } catch(e) {
            showToast('网络错误');
        }
    };
}

// ========== 首页（好友列表） ==========
async function loadFriendList() {
    const container = document.getElementById('friendList');
    if (!container) return;

    const userId = getUserId();
    if (!userId) {
        container.innerHTML = '<div class="empty">请先登录</div>';
        return;
    }

    const result = await request('GET', `/friendship/list?userId=${userId}`);
    if (result && result.code === 200 && result.data) {
        const friends = result.data;
        if (friends.length === 0) {
            container.innerHTML = '<div class="empty">暂无好友，去添加吧~</div>';
            return;
        }
        container.innerHTML = friends.map(friend => `
            <div class="friend-item" onclick="openChat(${friend.id}, '${escapeHtml(friend.nickname || friend.phone)}')">
                <div class="friend-avatar">👤</div>
                <div class="friend-info">
                    <div class="friend-name">${escapeHtml(friend.nickname || friend.phone)}</div>
                    <div class="friend-phone">${friend.phone}</div>
                </div>
                <div class="friend-charm">💎 ${friend.charmValue || 0}</div>
            </div>
        `).join('');
    } else {
        container.innerHTML = '<div class="empty">加载失败</div>';
    }
}

function openChat(friendId, friendName) {
    localStorage.setItem('chatFriendId', friendId);
    localStorage.setItem('chatFriendName', friendName);
    goToPage('/pages/chat.html');
}

function searchFriends() {
    const keyword = document.getElementById('searchInput')?.value.toLowerCase();
    const items = document.querySelectorAll('.friend-item');
    items.forEach(item => {
        const name = item.querySelector('.friend-name')?.textContent.toLowerCase();
        if (name && name.includes(keyword)) {
            item.style.display = 'flex';
        } else {
            item.style.display = 'none';
        }
    });
}

// ========== 聊天页面 ==========
async function loadMessages() {
    const container = document.getElementById('messageList');
    if (!container) return;

    const friendId = localStorage.getItem('chatFriendId');
    const friendName = localStorage.getItem('chatFriendName');
    const userId = getUserId();

    if (friendName) {
        const header = document.getElementById('chatFriendName');
        if (header) header.textContent = friendName;
    }

    if (!userId || !friendId) {
        container.innerHTML = '<div class="empty">无法加载聊天记录</div>';
        return;
    }

    const result = await request('GET', `/message/list?userId1=${userId}&userId2=${friendId}`);
    if (result && result.code === 200 && result.data) {
        const messages = result.data;
        if (messages.length === 0) {
            container.innerHTML = '<div class="empty">暂无消息，发送一条吧~</div>';
            return;
        }
        container.innerHTML = messages.map(msg => {
            const isOwn = msg.fromUserId == userId;
            return `
                <div class="message-item ${isOwn ? 'own' : 'other'}">
                    <div class="message-bubble">${escapeHtml(msg.content)}</div>
                </div>
            `;
        }).join('');
        container.scrollTop = container.scrollHeight;
    }
}

window.sendMessage = async function() {
    const input = document.getElementById('messageInput');
    const content = input.value.trim();
    if (!content) {
        showToast('请输入消息');
        return;
    }

    const toUserId = localStorage.getItem('chatFriendId');
    const fromUserId = getUserId();

    if (!fromUserId || !toUserId) {
        showToast('发送失败');
        return;
    }

    const result = await request('POST', '/message/send', {
        fromUserId: parseInt(fromUserId),
        toUserId: parseInt(toUserId),
        content: content,
        messageType: 1
    });

    if (result && result.code === 200) {
        input.value = '';
        loadMessages();
    } else {
        showToast(result?.message || '发送失败');
    }
};

// ========== 好友管理 ==========
async function loadFriendListPage() {
    const container = document.getElementById('friendListPage');
    if (!container) return;

    const userId = getUserId();
    if (!userId) {
        container.innerHTML = '<div class="empty">请先登录</div>';
        return;
    }

    // 获取待确认的好友申请
    const pendingResult = await request('GET', `/friendship/pending?userId=${userId}`);
    // 获取已确认的好友列表
    const friendsResult = await request('GET', `/friendship/list?userId=${userId}`);

    let html = '';

    // 显示待确认的申请
    if (pendingResult && pendingResult.code === 200 && pendingResult.data && pendingResult.data.length > 0) {
        html += '<div class="section-title" style="padding:12px 16px 4px;color:#999;font-size:14px">📋 待确认申请</div>';
        pendingResult.data.forEach(friend => {
            html += `
                <div class="friend-item">
                    <div class="friend-avatar">👤</div>
                    <div class="friend-info">
                        <div class="friend-name">${escapeHtml(friend.nickname || friend.phone)}</div>
                        <div class="friend-phone">${friend.phone}</div>
                    </div>
                    <button class="accept-btn" onclick="acceptFriend(${friend.id})" style="padding:6px 16px;background:#10b981;color:white;border:none;border-radius:20px;cursor:pointer">同意</button>
                </div>
            `;
        });
    }

    // 显示已确认的好友
    if (friendsResult && friendsResult.code === 200 && friendsResult.data && friendsResult.data.length > 0) {
        html += '<div class="section-title" style="padding:12px 16px 4px;color:#999;font-size:14px">👥 我的好友</div>';
        friendsResult.data.forEach(friend => {
            html += `
                <div class="friend-item">
                    <div class="friend-avatar">👤</div>
                    <div class="friend-info">
                        <div class="friend-name">${escapeHtml(friend.nickname || friend.phone)}</div>
                        <div class="friend-phone">${friend.phone}</div>
                    </div>
                    <div class="friend-charm">💎 ${friend.charmValue || 0}</div>
                </div>
            `;
        });
    }

    if (html === '') {
        html = '<div class="empty">暂无好友，点击➕添加好友</div>';
    }

    container.innerHTML = html;
}

window.acceptFriend = async function(friendId) {
    const userId = getUserId();
    const result = await request('POST', `/friendship/accept?userId=${userId}&friendId=${friendId}`);
    if (result && result.code === 200) {
        showToast('已添加为好友');
        loadFriendListPage();
    } else {
        showToast(result?.message || '操作失败');
    }
};

window.showAddFriend = function() {
    const modal = document.getElementById('addFriendModal');
    if (modal) modal.style.display = 'flex';
};

window.hideAddFriend = function() {
    const modal = document.getElementById('addFriendModal');
    if (modal) modal.style.display = 'none';
    const input = document.getElementById('friendPhone');
    if (input) input.value = '';
};

window.addFriend = async function() {
    const phone = document.getElementById('friendPhone')?.value;
    if (!phone || phone.length !== 11) {
        showToast('请输入正确的手机号');
        return;
    }

    const userId = getUserId();
    if (!userId) return;

    const userList = await request('GET', '/user/list');
    if (userList && userList.code === 200 && userList.data) {
        const friend = userList.data.find(u => u.phone === phone);
        if (!friend) {
            showToast('用户不存在');
            return;
        }

        if (friend.id == userId) {
            showToast('不能添加自己为好友');
            return;
        }

        const result = await request('POST', `/friendship/add?userId=${userId}&friendId=${friend.id}`);
        if (result && result.code === 200) {
            showToast('好友申请已发送');
            window.hideAddFriend();
            loadFriendListPage();
        } else {
            showToast(result?.message || '添加失败');
        }
    }
};

// ========== 魅力值商店 ==========
async function loadProducts() {
    const container = document.getElementById('productList');
    if (!container) return;

    const products = [
        { id: 1, charm: 100, price: 6, label: '100💎' },
        { id: 2, charm: 500, price: 28, label: '500💎 + 送50' },
        { id: 3, charm: 1000, price: 50, label: '1000💎 + 送150' },
        { id: 4, charm: 3000, price: 128, label: '3000💎 + 送500' }
    ];

    container.innerHTML = products.map(p => `
        <div class="product-card" onclick="createOrder(${p.id})">
            <div class="product-charm">💎 ${p.charm}</div>
            <div class="product-price">¥${p.price}</div>
            <button class="product-btn">立即充值</button>
        </div>
    `).join('');
}

async function loadCharmBalance() {
    const userId = getUserId();
    if (!userId) return;

    const result = await request('GET', `/user/get?id=${userId}`);
    if (result && result.code === 200 && result.data) {
        const balanceSpan = document.getElementById('charmBalance');
        if (balanceSpan) balanceSpan.textContent = result.data.charmValue;
    }
}

async function loadFriendsForSelect() {
    const select = document.getElementById('friendSelect');
    if (!select) return;

    const userId = getUserId();
    if (!userId) return;

    const result = await request('GET', `/friendship/list?userId=${userId}`);
    if (result && result.code === 200 && result.data) {
        const friends = result.data;
        select.innerHTML = '<option value="">选择好友</option>' +
            friends.map(f => `<option value="${f.id}">${f.nickname || f.phone}</option>`).join('');
    }
}

window.setGiftAmount = function(amount) {
    document.getElementById('giftAmount').value = amount;
};

window.sendGift = async function() {
    const toUserId = document.getElementById('friendSelect')?.value;
    let amount = document.getElementById('giftAmount')?.value;
    const giftName = document.getElementById('giftName')?.value || '礼物';

    if (!toUserId) {
        showToast('请选择好友');
        return;
    }
    if (!amount || amount <= 0) {
        showToast('请输入魅力值数量');
        return;
    }

    amount = parseInt(amount);
    const fromUserId = getUserId();

    if (!fromUserId) {
        showToast('请先登录');
        return;
    }

    const result = await request('POST', '/charm/gift', {
        fromUserId: parseInt(fromUserId),
        toUserId: parseInt(toUserId),
        charmAmount: amount,
        giftName: giftName
    });

    if (result && result.code === 200) {
        showToast(`🎁 成功送出 ${amount} 魅力值！`);
        loadCharmBalance();
        document.getElementById('giftAmount').value = '';
    } else {
        showToast(result?.message || '送礼失败');
    }
};

window.createOrder = async function(productId) {
    const userId = getUserId();
    if (!userId) {
        showToast('请先登录');
        return;
    }

    showToast('创建订单中...');
    const result = await request('POST', `/order/create?userId=${userId}&productId=${productId}`);

    if (result && result.code === 200 && result.data) {
        const order = result.data;
        if (confirm(`订单创建成功！\n订单号: ${order.orderNo}\n金额: ¥${order.payAmount}\n魅力值: ${order.charmAmount}\n\n模拟支付？`)) {
            const payResult = await request('POST', `/order/mock-pay?orderNo=${order.orderNo}`);
            if (payResult && payResult.code === 200) {
                showToast('充值成功！');
                loadCharmBalance();
            } else {
                showToast('支付失败');
            }
        }
    } else {
        showToast(result?.message || '创建订单失败');
    }
};

// ========== 个人中心 ==========
async function loadUserProfile() {
    const userId = getUserId();
    if (!userId) return;

    const result = await request('GET', `/user/get?id=${userId}`);
    if (result && result.code === 200 && result.data) {
        const user = result.data;
        const nicknameSpan = document.getElementById('nickname');
        const phoneSpan = document.getElementById('phone');
        if (nicknameSpan) nicknameSpan.textContent = user.nickname || user.phone;
        if (phoneSpan) phoneSpan.textContent = user.phone;

        const charmValueSpan = document.getElementById('charmValue');
        if (charmValueSpan) charmValueSpan.textContent = user.charmValue;
    }
}

window.showOrderHistory = async function() {
    const userId = getUserId();
    if (!userId) {
        showToast('请先登录');
        return;
    }

    showToast('加载中...');
    const result = await request('GET', `/order/my-orders?userId=${userId}`);

    if (result && result.code === 200 && result.data) {
        const orders = result.data;
        if (orders.length === 0) {
            showToast('暂无充值记录');
            return;
        }

        let html = '<div style="max-height:400px;overflow:auto">';
        html += '<h3 style="margin-bottom:16px">💰 充值记录</h3>';
        orders.forEach(order => {
            const statusText = order.status === 1 ? '✅ 成功' : order.status === 0 ? '⏳ 待支付' : '❌ 取消';
            const statusColor = order.status === 1 ? '#10b981' : order.status === 0 ? '#ff9800' : '#ef4444';
            html += `
                <div style="padding:12px;border-bottom:1px solid #eee">
                    <div style="display:flex;justify-content:space-between;margin-bottom:4px">
                        <span>💎 ${order.charmAmount} 魅力值</span>
                        <span style="color:${statusColor}">${statusText}</span>
                    </div>
                    <div style="display:flex;justify-content:space-between;font-size:12px;color:#999">
                        <span>¥ ${order.payAmount}</span>
                        <span>${new Date(order.createdAt).toLocaleString()}</span>
                    </div>
                </div>
            `;
        });
        html += '</div>';
        showModal(html);
    } else {
        showToast('加载失败');
    }
};

window.showCharmHistory = async function() {
    const userId = getUserId();
    if (!userId) {
        showToast('请先登录');
        return;
    }

    showToast('加载中...');
    const result = await request('GET', `/charm/my-transactions?userId=${userId}`);

    if (result && result.code === 200 && result.data) {
        const transactions = result.data;
        if (transactions.length === 0) {
            showToast('暂无魅力值流水');
            return;
        }

        let html = '<div style="max-height:400px;overflow:auto">';
        html += '<h3 style="margin-bottom:16px">📊 魅力值流水</h3>';
        transactions.forEach(t => {
            const typeMap = {
                'recharge': '💰 充值',
                'gift_out': '🎁 送出礼物',
                'gift_in': '🎁 收到礼物',
                'consume': '🛒 消费'
            };
            const typeText = typeMap[t.type] || t.type;
            const amountColor = t.amount > 0 ? '#10b981' : '#ef4444';
            const amountText = t.amount > 0 ? `+${t.amount}` : `${t.amount}`;

            html += `
                <div style="padding:12px;border-bottom:1px solid #eee">
                    <div style="display:flex;justify-content:space-between;margin-bottom:4px">
                        <span>${typeText}</span>
                        <span style="color:${amountColor};font-weight:bold">${amountText}</span>
                    </div>
                    <div style="display:flex;justify-content:space-between;font-size:12px;color:#999">
                        <span>余额: ${t.balanceAfter}</span>
                        <span>${new Date(t.createdAt).toLocaleString()}</span>
                    </div>
                    ${t.remark ? `<div style="font-size:11px;color:#999;margin-top:4px">${t.remark}</div>` : ''}
                </div>
            `;
        });
        html += '</div>';
        showModal(html);
    } else {
        showToast('加载失败');
    }
};

window.logout = function() {
    if (confirm('确定要退出登录吗？')) {
        localStorage.clear();
        showToast('已退出登录');
        setTimeout(() => {
            window.location.href = '/index.html';
        }, 500);
    }
};

function showModal(content) {
    const oldModal = document.querySelector('.custom-modal');
    if (oldModal) oldModal.remove();

    const modal = document.createElement('div');
    modal.className = 'custom-modal';
    modal.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0,0,0,0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 1000;
    `;

    const modalContent = document.createElement('div');
    modalContent.style.cssText = `
        background: white;
        border-radius: 16px;
        padding: 20px;
        max-width: 90%;
        max-height: 80%;
        overflow: auto;
        width: 320px;
    `;
    modalContent.innerHTML = content + `
        <div style="text-align:center;margin-top:16px">
            <button onclick="this.closest('.custom-modal').remove()" 
                style="padding:8px 24px;background:#667eea;color:white;border:none;border-radius:8px;cursor:pointer">
                关闭
            </button>
        </div>
    `;

    modal.appendChild(modalContent);
    document.body.appendChild(modal);

    modal.onclick = function(e) {
        if (e.target === modal) modal.remove();
    };
}

// ========== 朋友圈相关函数 ==========

// 加载朋友圈动态
async function loadMoments(page = 0) {
    const container = document.getElementById('momentsList');
    if (!container) return;

    const userId = getUserId();
    if (!userId) {
        if (container) container.innerHTML = '<div class="empty">请先登录</div>';
        return;
    }

    const result = await request('GET', `/moment/feed?userId=${userId}&page=${page}&size=10`);

    if (result && result.code === 200 && result.data) {
        const moments = result.data;
        if (moments.length === 0 && page === 0) {
            container.innerHTML = '<div class="empty-moments">暂无动态，发布第一条吧~</div>';
            return;
        }

        let html = '';
        moments.forEach(moment => {
            html += renderMoment(moment);
        });
        container.innerHTML = html;
    } else {
        container.innerHTML = '<div class="empty-moments">加载失败，请刷新</div>';
    }
}

// 渲染单条动态
function renderMoment(moment) {
    let imagesHtml = '';
    if (moment.images && moment.images.length > 0 && moment.images[0] !== '') {
        imagesHtml = '<div class="moment-images">';
        moment.images.forEach(img => {
            imagesHtml += `<img class="moment-image" src="${img}" onerror="this.style.display='none'">`;
        });
        imagesHtml += '</div>';
    }

    let commentsHtml = '';
    if (moment.comments && moment.comments.length > 0) {
        commentsHtml = '<div class="comments-section">';
        moment.comments.forEach(comment => {
            commentsHtml += `
                <div class="comment-item">
                    <span class="comment-user">${escapeHtml(comment.userNickname)}</span>
                    <span class="comment-content">${escapeHtml(comment.content)}</span>
                    <span class="comment-time">${formatTime(comment.createdAt)}</span>
                </div>
            `;
        });
        commentsHtml += '</div>';
    }

    const likedClass = moment.isLiked ? 'liked' : '';
    const likeText = moment.isLiked ? '❤️ 已赞' : '👍 点赞';

    return `
        <div class="moment-item" data-moment-id="${moment.id}">
            <div class="moment-header">
                <div class="moment-avatar" onclick="viewUserProfile(${moment.userId})">👤</div>
                <div class="moment-user-info">
                    <div class="moment-username" onclick="viewUserProfile(${moment.userId})">${escapeHtml(moment.userNickname)}</div>
                    <div class="moment-time">${formatTime(moment.createdAt)}</div>
                </div>
            </div>
            <div class="moment-content">${escapeHtml(moment.content)}</div>
            ${imagesHtml}
            <div class="moment-actions">
                <button class="action-btn ${likedClass}" onclick="toggleLike(${moment.id}, ${moment.isLiked})">${likeText}</button>
                <button class="action-btn" onclick="toggleComment(${moment.id})">💬 评论 (${moment.commentCount || 0})</button>
            </div>
            ${commentsHtml}
            <div class="comment-input-area" id="comment-area-${moment.id}" style="display:none">
                <input type="text" id="comment-input-${moment.id}" class="comment-input" placeholder="写评论...">
                <button class="comment-submit" onclick="submitComment(${moment.id})">发送</button>
            </div>
        </div>
    `;
}

// 点赞/取消点赞
window.toggleLike = async function(momentId, isLiked) {
    const userId = getUserId();
    if (!userId) return;

    const url = isLiked ? `/moment/unlike?momentId=${momentId}&userId=${userId}` : `/moment/like?momentId=${momentId}&userId=${userId}`;
    const result = await request('POST', url);

    if (result && result.code === 200) {
        loadMoments();
    } else {
        showToast(result?.message || '操作失败');
    }
};

// 显示/隐藏评论输入框
window.toggleComment = function(momentId) {
    const area = document.getElementById(`comment-area-${momentId}`);
    if (area && area.style.display === 'none') {
        area.style.display = 'flex';
    } else if (area) {
        area.style.display = 'none';
    }
};

// 提交评论
window.submitComment = async function(momentId) {
    const userId = getUserId();
    const input = document.getElementById(`comment-input-${momentId}`);
    const content = input.value.trim();

    if (!content) {
        showToast('请输入评论内容');
        return;
    }

    const result = await request('POST', `/moment/comment?momentId=${momentId}&userId=${userId}&content=${encodeURIComponent(content)}`);

    if (result && result.code === 200) {
        input.value = '';
        document.getElementById(`comment-area-${momentId}`).style.display = 'none';
        loadMoments();
        showToast('评论成功');
    } else {
        showToast(result?.message || '评论失败');
    }
};

// 查看用户资料并添加好友
window.viewUserProfile = async function(userId) {
    const currentUserId = getUserId();
    if (userId === currentUserId) {
        showToast('这是你自己');
        return;
    }

    const userResult = await request('GET', `/user/get?id=${userId}`);
    if (userResult && userResult.code === 200) {
        const user = userResult.data;
        if (confirm(`是否添加 ${user.nickname || user.phone} 为好友？`)) {
            const addResult = await request('POST', `/friendship/add?userId=${currentUserId}&friendId=${userId}`);
            if (addResult && addResult.code === 200) {
                showToast('好友申请已发送');
            } else {
                showToast(addResult?.message || '添加失败');
            }
        }
    }
};

// 显示推荐用户
window.showRecommendUsers = async function() {
    const userId = getUserId();
    const userList = await request('GET', '/user/list');
    const friendsList = await request('GET', `/friendship/list?userId=${userId}`);

    if (userList && userList.code === 200 && friendsList && friendsList.code === 200) {
        const allUsers = userList.data;
        const friends = friendsList.data;
        const friendIds = friends.map(f => f.id);
        friendIds.push(parseInt(userId));

        const recommendUsers = allUsers.filter(u => !friendIds.includes(u.id));

        let modalContent = '<div class="publish-container" style="background:white;border-radius:16px;padding:20px;max-width:350px"><h3 style="margin-bottom:16px;text-align:center">🌟 推荐用户</h3>';

        if (recommendUsers.length === 0) {
            modalContent += '<div style="text-align:center;padding:20px">暂无推荐用户</div>';
        } else {
            recommendUsers.forEach(user => {
                modalContent += `
                    <div class="friend-profile" style="display:flex;align-items:center;gap:12px;margin-bottom:12px;padding:8px;background:#f5f5f5;border-radius:12px">
                        <div class="avatar" style="width:44px;height:44px;border-radius:50%;background:linear-gradient(135deg,#667eea,#764ba2);display:flex;align-items:center;justify-content:center;font-size:20px">👤</div>
                        <div class="info" style="flex:1">
                            <div class="name" style="font-weight:600">${escapeHtml(user.nickname || user.phone)}</div>
                            <div class="phone" style="font-size:12px;color:#999">${user.phone}</div>
                        </div>
                        <button class="add-friend-btn" onclick="addFriendFromRecommend(${user.id})" style="padding:6px 16px;background:#667eea;color:white;border:none;border-radius:20px;cursor:pointer">添加</button>
                    </div>
                `;
            });
        }

        modalContent += '<button style="width:100%;margin-top:16px;padding:8px;background:#f0f0f0;border:none;border-radius:8px;cursor:pointer" onclick="closeModal()">关闭</button></div>';
        showModal(modalContent);
    }
};

// 从推荐添加好友
window.addFriendFromRecommend = async function(friendId) {
    const userId = getUserId();
    const result = await request('POST', `/friendship/add?userId=${userId}&friendId=${friendId}`);
    if (result && result.code === 200) {
        showToast('好友申请已发送');
        closeModal();
        window.showRecommendUsers();
    } else {
        showToast(result?.message || '添加失败');
    }
};

// 发布动态
window.publishMoment = async function() {
    const userId = getUserId();
    const content = document.getElementById('publishContent')?.value;

    if (!content) {
        showToast('请输入内容');
        return;
    }

    const result = await request('POST', '/moment/publish', {
        userId: userId,
        content: content,
        images: ''
    });

    if (result && result.code === 200) {
        showToast('发布成功');
        hidePublishModal();
        loadMoments();
    } else {
        showToast(result?.message || '发布失败');
    }
};

window.hidePublishModal = function() {
    const modal = document.getElementById('publishModal');
    if (modal) modal.style.display = 'none';
    const content = document.getElementById('publishContent');
    if (content) content.value = '';
};

window.showPublishModal = function() {
    const modal = document.getElementById('publishModal');
    if (modal) modal.style.display = 'flex';
};

window.closeModal = function() {
    const modal = document.querySelector('.publish-modal');
    if (modal) modal.remove();
    const customModal = document.querySelector('.custom-modal');
    if (customModal) customModal.remove();
};

// ========== 页面加载时执行 ==========
if (document.getElementById('friendList')) {
    loadFriendList();
}

if (document.getElementById('messageList')) {
    loadMessages();
    setInterval(loadMessages, 3000);
}

if (document.getElementById('productList')) {
    loadProducts();
    loadCharmBalance();
    loadFriendsForSelect();
}

if (document.getElementById('friendListPage')) {
    loadFriendListPage();
}

if (document.getElementById('profileCard')) {
    loadUserProfile();
}

if (document.getElementById('momentsList')) {
    loadMoments();
}

// 导出全局函数
window.goToHome = goToHome;
window.goToFriends = goToFriends;
window.goToCharm = goToCharm;
window.goToProfile = goToProfile;
window.goToMoments = goToMoments;
window.goBack = goBack;
window.openChat = openChat;
window.searchFriends = searchFriends;
window.loadMessages = loadMessages;
window.loadFriendList = loadFriendList;
window.loadFriendListPage = loadFriendListPage;
