// API基础配置
const API_BASE_URL = '/api';
let authToken = localStorage.getItem('authToken');

// API请求工具函数
class ApiClient {
    constructor() {
        this.baseURL = API_BASE_URL;
        this.token = authToken;
    }

    // 设置认证令牌
    setToken(token) {
        this.token = token;
        localStorage.setItem('authToken', token);
    }

    // 清除认证令牌
    clearToken() {
        this.token = null;
        localStorage.removeItem('authToken');
    }

    // 获取请求头
    getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };
        if (this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }
        return headers;
    }

    // 通用请求方法
    async request(url, options = {}) {
        const config = {
            headers: this.getHeaders(),
            ...options
        };

        try {
            const response = await fetch(`${this.baseURL}${url}`, config);
            
            if (response.status === 401) {
                this.clearToken();
                window.location.href = '/login.html';
                return;
            }

            const data = await response.json();
            
            if (!response.ok) {
                throw new Error(data.message || '请求失败');
            }

            return data;
        } catch (error) {
            console.error('API请求错误:', error);
            throw error;
        }
    }

    // GET请求
    async get(url) {
        return this.request(url, { method: 'GET' });
    }

    // POST请求
    async post(url, data) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    // PUT请求
    async put(url, data) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    // PATCH请求
    async patch(url, data) {
        return this.request(url, {
            method: 'PATCH',
            body: JSON.stringify(data)
        });
    }

    // DELETE请求
    async delete(url) {
        return this.request(url, { method: 'DELETE' });
    }
}

// 创建API客户端实例
const api = new ApiClient();

// 商品相关API
const ProductAPI = {
    // 获取所有商品
    async getAllProducts() {
        return api.get('/products');
    },

    // 根据ID获取商品
    async getProductById(id) {
        return api.get(`/products/${id}`);
    },

    // 创建商品
    async createProduct(productData) {
        return api.post('/products', productData);
    },

    // 更新商品
    async updateProduct(id, productData) {
        return api.put(`/products/${id}`, productData);
    },

    // 删除商品
    async deleteProduct(id) {
        return api.delete(`/products/${id}`);
    },

    // 搜索商品
    async searchProducts(keyword) {
        return api.get(`/products/search?keyword=${encodeURIComponent(keyword)}`);
    },

    // 获取库存预警商品
    async getLowStockProducts() {
        return api.get('/products/low-stock');
    },

    // 获取零库存商品
    async getZeroStockProducts() {
        return api.get('/products/zero-stock');
    },

    // 更新商品库存
    async updateStock(id, quantity) {
        return api.patch(`/products/${id}/stock`, { quantity });
    },

    // 获取商品统计信息
    async getStatistics() {
        return api.get('/products/statistics');
    }
};

// 库存记录相关API
const InventoryAPI = {
    // 执行库存操作
    async performOperation(operationData) {
        return api.post('/inventory/operation', operationData);
    },

    // 获取所有库存记录（分页）
    async getAllRecords(page = 0, size = 10, sort = 'operationTime', direction = 'desc') {
        return api.get(`/inventory/records?page=${page}&size=${size}&sort=${sort}&direction=${direction}`);
    },

    // 根据ID获取库存记录
    async getRecordById(id) {
        return api.get(`/inventory/records/${id}`);
    },

    // 根据商品ID获取库存记录
    async getRecordsByProductId(productId, page = 0, size = 10) {
        return api.get(`/inventory/records/product/${productId}?page=${page}&size=${size}`);
    },

    // 根据操作类型获取库存记录
    async getRecordsByOperationType(operationType, page = 0, size = 10) {
        return api.get(`/inventory/records/type/${operationType}?page=${page}&size=${size}`);
    },

    // 根据日期范围获取库存记录
    async getRecordsByDateRange(startDate, endDate, page = 0, size = 10) {
        return api.get(`/inventory/records/date-range?startDate=${startDate}&endDate=${endDate}&page=${page}&size=${size}`);
    },

    // 根据操作员ID获取库存记录
    async getRecordsByOperatorId(operatorId, page = 0, size = 10) {
        return api.get(`/inventory/records/operator/${operatorId}?page=${page}&size=${size}`);
    },

    // 获取商品入库总量
    async getTotalInQuantity(productId) {
        return api.get(`/inventory/statistics/in/${productId}`);
    },

    // 获取商品出库总量
    async getTotalOutQuantity(productId) {
        return api.get(`/inventory/statistics/out/${productId}`);
    },

    // 获取库存操作统计信息
    async getStatistics() {
        return api.get('/inventory/statistics');
    },

    // 获取操作员统计信息
    async getOperatorStatistics(operatorId) {
        return api.get(`/inventory/statistics/operator/${operatorId}`);
    }
};

// 用户相关API
const UserAPI = {
    // 获取所有用户（分页）
    async getAllUsers(page = 0, size = 10, sort = 'id') {
        return api.get(`/users?page=${page}&size=${size}&sort=${sort}`);
    },

    // 根据ID获取用户
    async getUserById(id) {
        return api.get(`/users/${id}`);
    },

    // 创建用户
    async createUser(userData) {
        return api.post('/users', userData);
    },

    // 更新用户
    async updateUser(id, userData) {
        return api.put(`/users/${id}`, userData);
    },

    // 删除用户
    async deleteUser(id) {
        return api.delete(`/users/${id}`);
    },

    // 根据用户名搜索用户
    async searchUsersByUsername(username) {
        return api.get(`/users/search?username=${encodeURIComponent(username)}`);
    },

    // 根据角色获取用户
    async getUsersByRole(role, page = 0, size = 10) {
        return api.get(`/users/role/${role}?page=${page}&size=${size}`);
    },

    // 获取用户统计信息
    async getUserStatistics() {
        return api.get('/users/statistics');
    }
};

// 认证相关API
const AuthAPI = {
    // 用户登录
    async login(username, password) {
        const response = await api.post('/auth/login', { username, password });
        if (response.success && response.token) {
            api.setToken(response.token);
        }
        return response;
    },

    // 用户注册
    async register(userData) {
        return api.post('/auth/register', userData);
    },

    // 用户登出
    async logout() {
        try {
            await api.post('/auth/logout');
        } finally {
            api.clearToken();
        }
    },

    // 刷新令牌
    async refreshToken() {
        return api.post('/auth/refresh');
    },

    // 获取当前用户信息
    async getCurrentUser() {
        return api.get('/auth/me');
    }
};

// Utils类已在utils.js中定义，这里不再重复定义

// 导出API对象
window.ProductAPI = ProductAPI;
window.InventoryAPI = InventoryAPI;
window.UserAPI = UserAPI;
window.AuthAPI = AuthAPI;
window.api = api;