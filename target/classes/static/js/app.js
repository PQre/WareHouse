// 应用程序主要逻辑
class WarehouseApp {
    constructor() {
        this.currentPage = 0;
        this.pageSize = 10;
        this.currentSection = 'home';
        this.init();
    }

    // 初始化应用程序
    async init() {
        try {
            // 检查用户认证状态
            await this.checkAuth();
            
            // 绑定事件监听器
            this.bindEvents();
            
            // 加载初始数据
            await this.loadInitialData();
            
            // 显示默认页面
            this.showSection('home');
        } catch (error) {
            console.error('应用初始化失败:', error);
            Utils.showError('应用初始化失败，请刷新页面重试');
        }
    }

    // 检查用户认证状态
    async checkAuth() {
        // 检查是否有JWT token
        const token = localStorage.getItem('authToken');
        if (!token) {
            // 如果没有token，跳转到登录页面
            window.location.href = '/login.html';
            return;
        }

        // 确保API客户端有正确的token
        window.api.setToken(token);

        try {
            // 验证token并获取用户信息
            const response = await window.AuthAPI.getCurrentUser();
            if (response.success && response.data) {
                const currentUser = response.data;
                document.getElementById('currentUser').textContent = currentUser.name || currentUser.username || '用户';
                console.log('✅ 当前登录用户:', currentUser.username, '角色:', currentUser.role);
            } else {
                throw new Error('Token无效');
            }
        } catch (error) {
            console.error('获取用户信息失败:', error);
            // 清除token并跳转到登录页面
            localStorage.removeItem('authToken');
            window.location.href = '/login.html';
        }
    }

    // 绑定事件监听器
    bindEvents() {
        // 搜索功能
        const searchInput = document.getElementById('searchInput');
        if (searchInput) {
            searchInput.addEventListener('input', this.debounce(this.handleGlobalSearch.bind(this), 300));
        }

        const productSearchInput = document.getElementById('productSearchInput');
        if (productSearchInput) {
            productSearchInput.addEventListener('input', this.debounce(this.handleProductSearch.bind(this), 300));
        }

        // 库存操作表单
        const inventoryForm = document.getElementById('inventoryOperationForm');
        if (inventoryForm) {
            inventoryForm.addEventListener('submit', this.handleInventoryOperation.bind(this));
        }

        // 添加商品表单
        const addProductForm = document.getElementById('addProductForm');
        if (addProductForm) {
            addProductForm.addEventListener('submit', this.handleAddProduct.bind(this));
        }

        // 移动端菜单
        this.bindMobileMenuEvents();
    }

    // 绑定移动端菜单事件
    bindMobileMenuEvents() {
        const menuButton = document.getElementById('mobileMenuButton');
        const mobileMenu = document.getElementById('mobileMenu');

        if (menuButton && mobileMenu) {
            menuButton.addEventListener('click', function() {
                mobileMenu.classList.toggle('active');
                
                const icon = this.querySelector('i');
                if (mobileMenu.classList.contains('active')) {
                    icon.classList.remove('fa-bars');
                    icon.classList.add('fa-times');
                } else {
                    icon.classList.remove('fa-times');
                    icon.classList.add('fa-bars');
                }
            });

            // 点击页面其他区域关闭菜单
            document.addEventListener('click', function(event) {
                const isClickInsideNav = document.querySelector('nav').contains(event.target);
                
                if (!isClickInsideNav && mobileMenu.classList.contains('active')) {
                    mobileMenu.classList.remove('active');
                    const icon = menuButton.querySelector('i');
                    icon.classList.remove('fa-times');
                    icon.classList.add('fa-bars');
                }
            });
        }
    }

    // 加载初始数据
    async loadInitialData() {
        try {
            // 加载商品选择器数据
            await this.loadProductSelector();
        } catch (error) {
            console.error('加载初始数据失败:', error);
        }
    }

    // 加载商品选择器
    async loadProductSelector() {
        try {
            const response = await ProductAPI.getAllProducts();
            if (response.success) {
                const productSelect = document.getElementById('productSelect');
                if (productSelect) {
                    productSelect.innerHTML = '<option value="">选择商品</option>';
                    response.data.forEach(product => {
                        const option = document.createElement('option');
                        option.value = product.id;
                        option.textContent = `${product.name} (库存: ${product.quantity})`;
                        productSelect.appendChild(option);
                    });
                }
            }
        } catch (error) {
            console.error('加载商品选择器失败:', error);
        }
    }

    // 显示指定部分
    showSection(sectionId) {
        // 隐藏所有部分
        const sections = document.querySelectorAll('.glassmorphism[id]');
        sections.forEach(section => {
            section.style.display = 'none';
        });

        // 显示指定部分
        const targetSection = document.getElementById(sectionId);
        if (targetSection) {
            targetSection.style.display = 'block';
        }

        // 更新侧边栏活动状态
        const links = document.querySelectorAll('.sidebar-link');
        links.forEach(link => {
            link.classList.remove('active');
        });

        const activeLink = document.querySelector(`.sidebar-link[onclick="showSection('${sectionId}')"]`);
        if (activeLink) {
            activeLink.classList.add('active');
        }

        // 更新当前部分
        this.currentSection = sectionId;

        // 加载部分数据
        this.loadSectionData(sectionId);
    }

    // 加载部分数据
    async loadSectionData(sectionId) {
        try {
            switch (sectionId) {
                case 'home':
                    await this.loadHomeData();
                    break;
                case 'inventory':
                    await this.loadInventoryData();
                    break;
                case 'inout':
                    await this.loadInventoryRecordsData();
                    break;
                case 'report':
                    await this.loadReportData();
                    break;
                case 'settings':
                    await this.loadSettingsData();
                    break;
            }
        } catch (error) {
            console.error(`加载${sectionId}数据失败:`, error);
            Utils.showError('数据加载失败，请重试');
        }
    }

    // 加载首页数据
    async loadHomeData() {
        try {
            // 加载统计数据
            const [productStats, inventoryStats, lowStockProducts] = await Promise.all([
                ProductAPI.getStatistics(),
                InventoryAPI.getStatistics(),
                ProductAPI.getLowStockProducts()
            ]);

            // 更新统计卡片
            this.updateStatisticsCards(productStats.data, inventoryStats.data);

            // 更新预警表格
            this.updateLowStockTable(lowStockProducts.data);
        } catch (error) {
            console.error('加载首页数据失败:', error);
            // 显示默认数据
            this.updateStatisticsCards({}, {});
            this.updateLowStockTable([]);
        }
    }

    // 更新统计卡片
    updateStatisticsCards(productStats, inventoryStats) {
        const cardsContainer = document.getElementById('statisticsCards');
        if (!cardsContainer) return;

        const totalProducts = productStats.totalProducts || 0;
        const totalStock = productStats.totalStock || 0;
        const todayIn = inventoryStats.todayInQuantity || 0;
        const todayOut = inventoryStats.todayOutQuantity || 0;
        const lowStockCount = productStats.lowStockCount || 0;

        cardsContainer.innerHTML = `
            <div class="glassmorphism p-6 rounded-xl card-hover">
                <div class="flex items-center justify-between">
                    <div>
                        <p class="text-gray-500">总库存量</p>
                        <p class="text-3xl font-bold">${Utils.formatNumber(totalStock)}</p>
                    </div>
                    <div class="w-12 h-12 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600">
                        <i class="fas fa-boxes text-xl"></i>
                    </div>
                </div>
            </div>
            
            <div class="glassmorphism p-6 rounded-xl card-hover">
                <div class="flex items-center justify-between">
                    <div>
                        <p class="text-gray-500">今日入库</p>
                        <p class="text-3xl font-bold">${Utils.formatNumber(todayIn)}</p>
                    </div>
                    <div class="w-12 h-12 rounded-full bg-green-100 flex items-center justify-center text-green-600">
                        <i class="fas fa-arrow-down text-xl"></i>
                    </div>
                </div>
            </div>
            
            <div class="glassmorphism p-6 rounded-xl card-hover">
                <div class="flex items-center justify-between">
                    <div>
                        <p class="text-gray-500">今日出库</p>
                        <p class="text-3xl font-bold">${Utils.formatNumber(todayOut)}</p>
                    </div>
                    <div class="w-12 h-12 rounded-full bg-blue-100 flex items-center justify-center text-blue-600">
                        <i class="fas fa-arrow-up text-xl"></i>
                    </div>
                </div>
            </div>
            
            <div class="glassmorphism p-6 rounded-xl card-hover">
                <div class="flex items-center justify-between">
                    <div>
                        <p class="text-gray-500">预警库存</p>
                        <p class="text-3xl font-bold">${Utils.formatNumber(lowStockCount)}</p>
                    </div>
                    <div class="w-12 h-12 rounded-full bg-yellow-100 flex items-center justify-center text-yellow-600">
                        <i class="fas fa-exclamation-triangle text-xl"></i>
                    </div>
                </div>
            </div>
        `;
    }

    // 更新预警表格
    updateLowStockTable(products) {
        const tableBody = document.getElementById('lowStockTable');
        if (!tableBody) return;

        if (products.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="5" class="px-6 py-4 text-center text-gray-500">暂无预警商品</td>
                </tr>
            `;
            return;
        }

        tableBody.innerHTML = products.map(product => `
            <tr>
                <td class="px-6 py-4 whitespace-nowrap">${product.id}</td>
                <td class="px-6 py-4 whitespace-nowrap">${product.name}</td>
                <td class="px-6 py-4 whitespace-nowrap text-red-500 font-medium">${product.quantity}</td>
                <td class="px-6 py-4 whitespace-nowrap">${product.safetyStock}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                    <button onclick="app.showStockUpdateModal(${product.id})" class="text-indigo-600 hover:text-indigo-900">补货</button>
                </td>
            </tr>
        `).join('');
    }

    // 加载库存管理数据
    async loadInventoryData() {
        try {
            const response = await ProductAPI.getAllProducts();
            if (response.success) {
                this.updateProductsTable(response.data);
            }
        } catch (error) {
            console.error('加载库存数据失败:', error);
            this.updateProductsTable([]);
        }
    }

    // 更新商品表格
    updateProductsTable(products) {
        const tableBody = document.getElementById('productsTable');
        if (!tableBody) return;

        if (products.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="6" class="px-6 py-4 text-center text-gray-500">暂无商品数据</td>
                </tr>
            `;
            return;
        }

        tableBody.innerHTML = products.map(product => `
            <tr>
                <td class="px-6 py-4 whitespace-nowrap">${product.id}</td>
                <td class="px-6 py-4 whitespace-nowrap">${product.name}</td>
                <td class="px-6 py-4 whitespace-nowrap ${product.quantity <= product.safetyStock ? 'text-red-500 font-medium' : ''}">${product.quantity}</td>
                <td class="px-6 py-4 whitespace-nowrap">${product.safetyStock}</td>
                <td class="px-6 py-4 whitespace-nowrap">${Utils.formatDate(product.createdAt)}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                    <button onclick="app.editProduct(${product.id})" class="text-indigo-600 hover:text-indigo-900 mr-3">编辑</button>
                    <button onclick="app.deleteProduct(${product.id})" class="text-red-600 hover:text-red-900">删除</button>
                </td>
            </tr>
        `).join('');
    }

    // 加载出入库记录数据
    async loadInventoryRecordsData() {
        try {
            const response = await InventoryAPI.getAllRecords(this.currentPage, this.pageSize);
            if (response.success) {
                this.updateInventoryRecordsTable(response.data.content);
                this.updateRecordsPagination(response.data);
            }
        } catch (error) {
            console.error('加载出入库记录失败:', error);
            this.updateInventoryRecordsTable([]);
        }
    }

    // 更新出入库记录表格
    updateInventoryRecordsTable(records) {
        const tableBody = document.getElementById('inventoryRecordsTable');
        if (!tableBody) return;

        if (records.length === 0) {
            tableBody.innerHTML = `
                <tr>
                    <td colspan="6" class="px-6 py-4 text-center text-gray-500">暂无记录数据</td>
                </tr>
            `;
            return;
        }

        tableBody.innerHTML = records.map(record => `
            <tr>
                <td class="px-6 py-4 whitespace-nowrap">${record.id}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                    <span class="px-2 py-1 rounded-full text-xs ${
                        record.operationType === 'IN' ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                    }">${record.operationType === 'IN' ? '入库' : '出库'}</span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap">${record.product?.name || '未知商品'}</td>
                <td class="px-6 py-4 whitespace-nowrap">${record.quantity}</td>
                <td class="px-6 py-4 whitespace-nowrap">${Utils.formatDate(record.operationTime)}</td>
                <td class="px-6 py-4 whitespace-nowrap">${record.operator?.username || '未知操作员'}</td>
            </tr>
        `).join('');
    }

    // 更新记录分页
    updateRecordsPagination(pageData) {
        const paginationContainer = document.getElementById('recordsPagination');
        if (!paginationContainer) return;

        const { number: currentPage, totalPages, totalElements, size } = pageData;
        const startItem = currentPage * size + 1;
        const endItem = Math.min((currentPage + 1) * size, totalElements);

        paginationContainer.innerHTML = `
            <div class="text-sm text-gray-500">
                显示 ${startItem} 到 ${endItem} 条，共 ${totalElements} 条记录
            </div>
            <div class="flex space-x-1">
                <button onclick="app.goToRecordsPage(${currentPage - 1})" 
                        ${currentPage === 0 ? 'disabled' : ''} 
                        class="px-3 py-1 rounded border border-gray-300 bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50">
                    上一页
                </button>
                ${this.generatePageNumbers(currentPage, totalPages)}
                <button onclick="app.goToRecordsPage(${currentPage + 1})" 
                        ${currentPage >= totalPages - 1 ? 'disabled' : ''} 
                        class="px-3 py-1 rounded border border-gray-300 bg-white text-gray-700 hover:bg-gray-50 disabled:opacity-50">
                    下一页
                </button>
            </div>
        `;
    }

    // 生成页码按钮
    generatePageNumbers(currentPage, totalPages) {
        const pages = [];
        const maxVisible = 5;
        let start = Math.max(0, currentPage - Math.floor(maxVisible / 2));
        let end = Math.min(totalPages, start + maxVisible);

        if (end - start < maxVisible) {
            start = Math.max(0, end - maxVisible);
        }

        for (let i = start; i < end; i++) {
            const isActive = i === currentPage;
            pages.push(`
                <button onclick="app.goToRecordsPage(${i})" 
                        class="px-3 py-1 rounded border ${
                            isActive 
                                ? 'border-indigo-300 bg-indigo-50 text-indigo-600' 
                                : 'border-gray-300 bg-white text-gray-700 hover:bg-gray-50'
                        }">
                    ${i + 1}
                </button>
            `);
        }

        return pages.join('');
    }

    // 跳转到指定记录页面
    async goToRecordsPage(page) {
        if (page < 0) return;
        this.currentPage = page;
        await this.loadInventoryRecordsData();
    }

    // 加载报表数据
    async loadReportData() {
        // 这里可以加载图表数据
        console.log('加载报表数据');
    }

    // 加载设置数据
    async loadSettingsData() {
        // 这里可以加载设置数据
        console.log('加载设置数据');
    }

    // 处理全局搜索
    async handleGlobalSearch(event) {
        const keyword = event.target.value.trim();
        if (!keyword) {
            // 如果搜索为空，重新加载当前部分数据
            await this.loadSectionData(this.currentSection);
            return;
        }

        try {
            // 根据当前部分执行相应的搜索
            switch (this.currentSection) {
                case 'inventory':
                    await this.searchProducts(keyword);
                    break;
                default:
                    console.log('当前部分不支持搜索');
            }
        } catch (error) {
            console.error('搜索失败:', error);
            Utils.showError('搜索失败，请重试');
        }
    }

    // 处理商品搜索
    async handleProductSearch(event) {
        const keyword = event.target.value.trim();
        await this.searchProducts(keyword);
    }

    // 搜索商品
    async searchProducts(keyword) {
        try {
            if (!keyword) {
                await this.loadInventoryData();
                return;
            }

            const response = await ProductAPI.searchProducts(keyword);
            if (response.success) {
                this.updateProductsTable(response.data);
            }
        } catch (error) {
            console.error('搜索商品失败:', error);
            Utils.showError('搜索失败，请重试');
        }
    }

    // 处理库存操作
    async handleInventoryOperation(event) {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const operationData = {
            operationType: document.getElementById('operationType').value,
            productId: parseInt(document.getElementById('productSelect').value),
            quantity: parseInt(document.getElementById('quantity').value)
        };

        if (!operationData.productId || !operationData.quantity) {
            Utils.showError('请填写完整的操作信息');
            return;
        }

        try {
            Utils.showLoading();
            const response = await InventoryAPI.performOperation(operationData);
            
            if (response.success) {
                Utils.showSuccess('库存操作成功');
                event.target.reset();
                
                // 刷新相关数据
                await this.loadInventoryRecordsData();
                await this.loadProductSelector();
                
                // 如果当前在首页，刷新首页数据
                if (this.currentSection === 'home') {
                    await this.loadHomeData();
                }
            }
        } catch (error) {
            console.error('库存操作失败:', error);
            Utils.showError(error.message || '库存操作失败');
        } finally {
            Utils.hideLoading();
        }
    }

    // 处理添加商品
    async handleAddProduct(event) {
        event.preventDefault();
        
        const productData = {
            productCode: document.getElementById('productCode').value.trim(),
            productName: document.getElementById('productName').value.trim(),
            description: document.getElementById('productDescription').value.trim(),
            currentStock: parseInt(document.getElementById('initialStock').value) || 0,
            safeStock: parseInt(document.getElementById('safetyStock').value) || 0
        };

        if (!productData.productCode) {
            Utils.showError('请输入商品编码');
            return;
        }

        if (!productData.productName) {
            Utils.showError('请输入商品名称');
            return;
        }

        try {
            Utils.showLoading();
            const response = await ProductAPI.createProduct(productData);
            
            if (response.success) {
                Utils.showSuccess('商品添加成功');
                this.hideAddProductModal();
                event.target.reset();
                
                // 刷新商品数据
                await this.loadInventoryData();
                await this.loadProductSelector();
            }
        } catch (error) {
            console.error('添加商品失败:', error);
            Utils.showError(error.message || '添加商品失败');
        } finally {
            Utils.hideLoading();
        }
    }

    // 显示添加商品模态框
    showAddProductModal() {
        const modal = document.getElementById('addProductModal');
        if (modal) {
            modal.classList.remove('hidden');
        }
    }

    // 隐藏添加商品模态框
    hideAddProductModal() {
        const modal = document.getElementById('addProductModal');
        if (modal) {
            modal.classList.add('hidden');
        }
    }

    // 编辑商品
    async editProduct(productId) {
        // 这里可以实现编辑商品的功能
        console.log('编辑商品:', productId);
        Utils.showError('编辑功能暂未实现');
    }

    // 删除商品
    async deleteProduct(productId) {
        if (!confirm('确定要删除这个商品吗？')) {
            return;
        }

        try {
            Utils.showLoading();
            const response = await ProductAPI.deleteProduct(productId);
            
            if (response.success) {
                Utils.showSuccess('商品删除成功');
                await this.loadInventoryData();
                await this.loadProductSelector();
            }
        } catch (error) {
            console.error('删除商品失败:', error);
            Utils.showError(error.message || '删除商品失败');
        } finally {
            Utils.hideLoading();
        }
    }

    // 显示库存更新模态框
    showStockUpdateModal(productId) {
        const quantity = prompt('请输入补货数量:');
        if (quantity && !isNaN(quantity) && parseInt(quantity) > 0) {
            this.updateProductStock(productId, parseInt(quantity));
        }
    }

    // 更新商品库存
    async updateProductStock(productId, quantity) {
        try {
            Utils.showLoading();
            const response = await ProductAPI.updateStock(productId, quantity);
            
            if (response.success) {
                Utils.showSuccess('库存更新成功');
                
                // 刷新相关数据
                if (this.currentSection === 'home') {
                    await this.loadHomeData();
                } else if (this.currentSection === 'inventory') {
                    await this.loadInventoryData();
                }
            }
        } catch (error) {
            console.error('更新库存失败:', error);
            Utils.showError(error.message || '更新库存失败');
        } finally {
            Utils.hideLoading();
        }
    }

    // 显示用户管理
    showUserManagement() {
        Utils.showError('用户管理功能暂未实现');
    }

    // 防抖函数
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }
}

// 全局函数
function showSection(sectionId) {
    if (window.app) {
        window.app.showSection(sectionId);
    }
}

function showAddProductModal() {
    if (window.app) {
        window.app.showAddProductModal();
    }
}

function hideAddProductModal() {
    if (window.app) {
        window.app.hideAddProductModal();
    }
}

function showUserManagement() {
    if (window.app) {
        window.app.showUserManagement();
    }
}

function logout() {
    if (confirm('确定要退出登录吗？')) {
        // 清除JWT token
        localStorage.removeItem('authToken');
        window.api.clearToken();
        window.location.href = '/login.html';
    }
}

// 初始化应用程序
document.addEventListener('DOMContentLoaded', function() {
    // 增加延迟，确保所有脚本完全加载
    setTimeout(function() {
        window.app = new WarehouseApp();
    }, 200);
});