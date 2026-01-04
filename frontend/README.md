# 卡通世界前端项目

## 技术栈

- Vue 3
- Vue Router 4
- Pinia (状态管理)
- Element Plus (UI组件库)
- Axios (HTTP客户端)
- Vue I18n (国际化)

## 项目结构

```
frontend/
├── src/
│   ├── api/           # API请求封装
│   ├── components/    # 公共组件
│   ├── i18n/          # 国际化配置
│   ├── router/        # 路由配置
│   ├── stores/        # Pinia状态管理
│   ├── views/          # 页面组件
│   ├── App.vue        # 根组件
│   └── main.js        # 入口文件
├── index.html
├── package.json
└── vite.config.js
```

## 安装依赖

```bash
cd frontend
npm install
```

## 运行项目

```bash
npm run serve
```

项目将在 http://localhost:3000 启动

## 构建项目

```bash
npm run build
```

## 页面说明

1. **首页** (`/`) - 展示热门内容和推荐
2. **卡通人物列表** (`/characters`) - 分类展示所有人物
3. **人物详情** (`/characters/:id`) - 详细信息展示
4. **电影/漫画全集** (`/media`) - 资源展示
5. **AI问答** (`/ai-chat`) - 智能问答
6. **游戏中心** (`/games`) - 游戏展示
7. **登录** (`/login`) - 用户登录
8. **注册** (`/register`) - 用户注册

## 功能特性

- ✅ 6个核心页面
- ✅ 用户注册/登录
- ✅ 多语言支持（中英文）
- ✅ 响应式设计
- ✅ API集成
- ✅ 路由守卫

## 注意事项

1. 确保后端服务运行在 http://localhost:8080
2. 前端代理配置在 `vite.config.js` 中
3. 多语言切换会自动保存到localStorage

