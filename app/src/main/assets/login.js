/**
 * 简单登录系统实现
 * 包含用户认证、注册和状态管理
 */

// 模拟用户数据库（实际项目中应使用后端服务或加密存储）
const users = [
  { username: 'admin', password: '123', role: 'admin' },
  { username: 'user', password: '456', role: 'user' }
];

// 模拟 localStorage（在 Node.js 环境中使用全局对象）
let storage = typeof window !== 'undefined' && window.localStorage 
  ? window.localStorage 
  : {
      data: {},
      setItem(key, value) {
        this.data[key] = value;
      },
      getItem(key) {
        return this.data[key] || null;
      },
      removeItem(key) {
        delete this.data[key];
      }
    };

/**
 * 用户登录函数
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @returns {Object} 登录结果对象
 */
function login(username, password) {
  // 输入验证
  if (!username || typeof username !== 'string' || username.trim() === '') {
    console.log('错误：用户名不能为空');
    return { success: false, message: '用户名不能为空' };
  }
  
  if (!password || typeof password !== 'string' || password.trim() === '') {
    console.log('错误：密码不能为空');
    return { success: false, message: '密码不能为空' };
  }

  // 查找用户
  const user = users.find(u => u.username === username.trim());
  
  if (!user) {
    console.log(`错误：用户 "${username}" 不存在`);
    return { success: false, message: `用户 "${username}" 不存在` };
  }
  
  // 验证密码
  if (user.password !== password) {
    console.log(`错误：密码不正确`);
    return { success: false, message: '密码不正确' };
  }
  
  // 登录成功，保存状态
  const token = generateToken();
  storage.setItem('auth_token', token);
  storage.setItem('current_user', JSON.stringify({
    username: user.username,
    role: user.role
  }));
  
  console.log(`登录成功：欢迎 ${user.username}！角色：${user.role}`);
  return { 
    success: true, 
    message: `登录成功：欢迎 ${user.username}！`,
    user: { username: user.username, role: user.role },
    token: token
  };
}

/**
 * 用户注册函数
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @param {string} role - 角色（可选，默认为'user'）
 * @returns {Object} 注册结果对象
 */
function register(username, password, role = 'user') {
  // 输入验证
  if (!username || typeof username !== 'string' || username.trim() === '') {
    console.log('错误：用户名不能为空');
    return { success: false, message: '用户名不能为空' };
  }
  
  if (!password || typeof password !== 'string' || password.trim() === '') {
    console.log('错误：密码不能为空');
    return { success: false, message: '密码不能为空' };
  }
  
  // 检查用户名是否已存在
  const existingUser = users.find(u => u.username === username.trim());
  if (existingUser) {
    console.log(`错误：用户名 "${username}" 已存在`);
    return { success: false, message: `用户名 "${username}" 已存在` };
  }
  
  // 创建新用户
  const newUser = {
    username: username.trim(),
    password: password,
    role: role
  };
  
  users.push(newUser);
  
  console.log(`注册成功：用户 "${username}" 已创建`);
  return { 
    success: true, 
    message: `注册成功：用户 "${username}" 已创建`,
    user: newUser
  };
}

/**
 * 获取当前登录用户信息
 * @returns {Object|null} 当前用户信息或 null
 */
function getCurrentUser() {
  const userData = storage.getItem('current_user');
  return userData ? JSON.parse(userData) : null;
}

/**
 * 检查用户是否已登录
 * @returns {boolean} 是否已登录
 */
function isLoggedIn() {
  return !!storage.getItem('auth_token');
}

/**
 * 用户登出
 * @returns {Object} 登出结果
 */
function logout() {
  storage.removeItem('auth_token');
  storage.removeItem('current_user');
  console.log('已成功登出');
  return { success: true, message: '已成功登出' };
}

/**
 * 生成简单 token（实际项目中应使用更安全的 JWT）
 * @returns {string} 生成的 token
 */
function generateToken() {
  const timestamp = Date.now();
  const random = Math.random().toString(36).substring(2, 15);
  return `token_${timestamp}_${random}`;
}

/**
 * 示例使用方法
 * 可以在浏览器控制台或 Node.js 中测试以下代码：
 * 
 * // 测试登录
 * login('admin', '123');
 * 
 * // 测试错误密码
 * login('admin', 'wrong');
 * 
 * // 测试注册新用户
 * register('testuser', 'testpass');
 * 
 * // 测试登录新用户
 * login('testuser', 'testpass');
 * 
 * // 检查登录状态
 * console.log('已登录:', isLoggedIn());
 * console.log('当前用户:', getCurrentUser());
 * 
 * // 登出
 * logout();
 */

// 导出函数（兼容 CommonJS 和 ES Modules）
if (typeof module !== 'undefined' && module.exports) {
  module.exports = {
    login,
    register,
    isLoggedIn,
    getCurrentUser,
    logout
  };
}