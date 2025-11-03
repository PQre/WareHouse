/**
 * 本地认证系统 - 无需网络连接
 * Local Authentication System - No Network Required
 */
class LocalAuth {
    constructor() {
        this.storageKey = 'warehouse_local_users';
        this.sessionKey = 'warehouse_current_user';
        this.initializeDefaultUsers();
    }

    /**
     * 初始化默认用户数据
     * Initialize default user data
     */
    initializeDefaultUsers() {
        const existingUsers = this.getStoredUsers();
        if (!existingUsers || existingUsers.length === 0) {
            const defaultUsers = [
                {
                    id: 1,
                    username: 'admin',
                    password: 'admin123',
                    role: 'ADMIN',
                    name: '系统管理员',
                    email: 'admin@warehouse.com',
                    status: 'ACTIVE',
                    createdAt: new Date().toISOString()
                },
                {
                    id: 2,
                    username: 'manager',
                    password: 'manager123',
                    role: 'MANAGER',
                    name: '仓库经理',
                    email: 'manager@warehouse.com',
                    status: 'ACTIVE',
                    createdAt: new Date().toISOString()
                },
                {
                    id: 3,
                    username: 'operator',
                    password: 'operator123',
                    role: 'OPERATOR',
                    name: '操作员',
                    email: 'operator@warehouse.com',
                    status: 'ACTIVE',
                    createdAt: new Date().toISOString()
                },
                {
                    id: 4,
                    username: 'user',
                    password: '123456',
                    role: 'USER',
                    name: '普通用户',
                    email: 'user@warehouse.com',
                    status: 'ACTIVE',
                    createdAt: new Date().toISOString()
                }
            ];
            
            localStorage.setItem(this.storageKey, JSON.stringify(defaultUsers));
            console.log('✅ 本地用户数据已初始化 | Local user data initialized');
        }
    }

    /**
     * 获取存储的用户数据
     * Get stored user data
     */
    getStoredUsers() {
        try {
            const users = localStorage.getItem(this.storageKey);
            return users ? JSON.parse(users) : [];
        } catch (error) {
            console.error('❌ 读取用户数据失败 | Failed to read user data:', error);
            return [];
        }
    }

    /**
     * 本地登录验证
     * Local login authentication
     * @param {string} username - 用户名
     * @param {string} password - 密码
     * @returns {Promise<Object>} 登录结果
     */
    async login(username, password) {
        return new Promise((resolve, reject) => {
            // 模拟网络延迟
            setTimeout(() => {
                try {
                    const users = this.getStoredUsers();
                    const user = users.find(u => 
                        u.username === username && 
                        u.password === password && 
                        u.status === 'ACTIVE'
                    );

                    if (user) {
                        // 创建会话信息
                        const sessionData = {
                            id: user.id,
                            username: user.username,
                            role: user.role,
                            name: user.name,
                            email: user.email,
                            loginTime: new Date().toISOString(),
                            token: this.generateToken(user)
                        };

                        // 保存会话到本地存储
                        sessionStorage.setItem(this.sessionKey, JSON.stringify(sessionData));
                        
                        console.log('✅ 本地登录成功 | Local login successful:', user.username);
                        resolve({
                            success: true,
                            user: sessionData,
                            message: '登录成功'
                        });
                    } else {
                        console.log('❌ 本地登录失败 | Local login failed: Invalid credentials');
                        reject(new Error('用户名或密码错误'));
                    }
                } catch (error) {
                    console.error('❌ 本地登录异常 | Local login error:', error);
                    reject(new Error('登录过程中发生错误'));
                }
            }, 500); // 模拟500ms网络延迟
        });
    }

    /**
     * 生成本地token
     * Generate local token
     */
    generateToken(user) {
        const timestamp = Date.now();
        const randomStr = Math.random().toString(36).substring(2);
        return `local_${user.id}_${timestamp}_${randomStr}`;
    }

    /**
     * 获取当前登录用户
     * Get current logged in user
     */
    getCurrentUser() {
        try {
            const sessionData = sessionStorage.getItem(this.sessionKey);
            return sessionData ? JSON.parse(sessionData) : null;
        } catch (error) {
            console.error('❌ 获取当前用户失败 | Failed to get current user:', error);
            return null;
        }
    }

    /**
     * 登出
     * Logout
     */
    logout() {
        sessionStorage.removeItem(this.sessionKey);
        console.log('✅ 本地登出成功 | Local logout successful');
        return { success: true, message: '登出成功' };
    }

    /**
     * 检查登录状态
     * Check login status
     */
    isLoggedIn() {
        const user = this.getCurrentUser();
        return user !== null;
    }

    /**
     * 添加新用户（管理员功能）
     * Add new user (admin function)
     */
    addUser(userData) {
        try {
            const users = this.getStoredUsers();
            const newUser = {
                id: Math.max(...users.map(u => u.id), 0) + 1,
                ...userData,
                createdAt: new Date().toISOString(),
                status: 'ACTIVE'
            };
            
            users.push(newUser);
            localStorage.setItem(this.storageKey, JSON.stringify(users));
            
            console.log('✅ 用户添加成功 | User added successfully:', newUser.username);
            return { success: true, user: newUser };
        } catch (error) {
            console.error('❌ 添加用户失败 | Failed to add user:', error);
            return { success: false, error: error.message };
        }
    }

    /**
     * 获取所有用户（管理员功能）
     * Get all users (admin function)
     */
    getAllUsers() {
        return this.getStoredUsers().map(user => ({
            ...user,
            password: '***' // 隐藏密码
        }));
    }

    /**
     * 重置为默认用户数据
     * Reset to default user data
     */
    resetToDefault() {
        localStorage.removeItem(this.storageKey);
        sessionStorage.removeItem(this.sessionKey);
        this.initializeDefaultUsers();
        console.log('✅ 已重置为默认用户数据 | Reset to default user data');
    }
}

// 创建全局实例
window.LocalAuth = new LocalAuth();

// 显示可用的测试账户信息
console.log('%c🔐 本地认证系统已加载 | Local Authentication System Loaded', 'color: #4f46e5; font-size: 16px; font-weight: bold;');
console.log('%c📋 可用测试账户 | Available Test Accounts:', 'color: #059669; font-size: 14px;');
console.log('%c┌─────────────┬─────────────┬──────────────┐', 'color: #6b7280;');
console.log('%c│   用户名    │    密码     │     角色     │', 'color: #6b7280;');
console.log('%c│  Username   │  Password   │     Role     │', 'color: #6b7280;');
console.log('%c├─────────────┼─────────────┼──────────────┤', 'color: #6b7280;');
console.log('%c│   admin     │  admin123   │    管理员    │', 'color: #059669;');
console.log('%c│  manager    │ manager123  │   仓库经理   │', 'color: #0891b2;');
console.log('%c│ operator    │operator123  │    操作员    │', 'color: #7c3aed;');
console.log('%c│   user      │   123456    │   普通用户   │', 'color: #dc2626;');
console.log('%c└─────────────┴─────────────┴──────────────┘', 'color: #6b7280;');