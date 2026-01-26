# 更新日志

## 2026-01-26

### 新增功能

#### 阅读进度条
- **前端**: 文章详情页顶部添加阅读进度条
  - 根据页面滚动位置显示阅读进度
  - 渐变色样式，平滑过渡效果
  - 新增组件 `components/article/ReadingProgress.vue`

#### 文章编辑器草稿自动保存
- **前端**: 文章编辑页面增加草稿保存功能
  - 离开新建文章页面时，检测是否有未保存的更改
  - 弹出对话框询问用户是否保存草稿（支持三个选项：取消/不保存/保存草稿）
  - 再次进入新建文章页面时，检测是否有已保存的草稿
  - 弹出对话框询问用户是否加载草稿
  - 草稿保存在浏览器 localStorage 中
  - 文章成功发布后自动清除草稿

### 文件变更清单

#### 修改文件
| 文件路径 | 说明 |
|---------|------|
| `blog-frontend/pages/admin/articles/[id].vue` | 添加草稿保存/加载功能 |

---

## 2026-01-02

### 新增功能

#### 站点设置功能
- **后端**: 创建站点配置API
  - `SiteConfigVO.java` - 站点配置返回对象
  - `SiteConfigRequest.java` - 站点配置请求对象
  - `SiteConfigService.java` - 站点配置服务接口
  - `SiteConfigServiceImpl.java` - 站点配置服务实现（使用MongoDB key-value存储）
  - `AdminSiteConfigController.java` - 管理端API `/api/admin/site-config`
  - `SiteConfigController.java` - 公开API `/api/site-config`

- **前端**: 站点设置页面功能完善
  - 更新 `types/index.ts` - 添加 `SiteConfig` 类型
  - 更新 `useApi.ts` - 添加 `getSiteConfig`、`updateSiteConfig`、`getPublicSiteConfig` 方法
  - 更新 `pages/admin/settings.vue` - 实现加载和保存站点配置

#### 关于页面动态化
- 更新 `pages/about.vue` - 使用站点配置API动态显示作者信息
  - 作者名称、描述、GitHub链接、邮箱等从站点配置读取
  - 未配置时显示默认值

### 安全配置
- 更新 `SecurityConfig.java` - 添加公开访问白名单
  - `/api/site-config` - 站点配置公开API
  - `/api/weather` - 天气API（已移除）

### Bug修复
- 修复站点设置保存后刷新页面数据丢失的问题（原为TODO占位实现）

### 配置变更

#### 后端配置 (application.yml)
```yaml
# 和风天气API配置（已配置但功能已移除）
qweather:
  host: mw4t2bntt2.re.qweatherapi.com
  kid: K7WKC976NC
  project-id: 45KX22Q5TW
  private-key: |
    -----BEGIN PRIVATE KEY-----
    ...
    -----END PRIVATE KEY-----
```

### 已移除功能
- 天气特效功能
  - 删除 `WeatherController.java`（可选保留）
  - 删除 `components/common/WeatherEffect.vue`
  - 删除 `composables/useWeather.ts`
  - 移除 `layouts/default.vue` 中的特效组件引用

### 文件变更清单

#### 新增文件
| 文件路径 | 说明 |
|---------|------|
| `blog-backend/src/main/java/com/blog/vo/SiteConfigVO.java` | 站点配置VO |
| `blog-backend/src/main/java/com/blog/dto/SiteConfigRequest.java` | 站点配置请求DTO |
| `blog-backend/src/main/java/com/blog/service/SiteConfigService.java` | 站点配置服务接口 |
| `blog-backend/src/main/java/com/blog/service/impl/SiteConfigServiceImpl.java` | 站点配置服务实现 |
| `blog-backend/src/main/java/com/blog/controller/admin/AdminSiteConfigController.java` | 管理端站点配置API |
| `blog-backend/src/main/java/com/blog/controller/SiteConfigController.java` | 公开站点配置API |
| `blog-backend/src/main/java/com/blog/controller/WeatherController.java` | 天气API（可删除） |
| `blog-backend/ed25519-private.pem` | Ed25519私钥（和风天气JWT认证用） |
| `blog-backend/ed25519-public.pem` | Ed25519公钥 |
| `blog-frontend/.env` | 前端环境变量配置 |
| `docs/CHANGELOG.md` | 更新日志 |

#### 修改文件
| 文件路径 | 说明 |
|---------|------|
| `blog-backend/src/main/resources/application.yml` | 添加和风天气配置 |
| `blog-backend/src/main/java/com/blog/config/SecurityConfig.java` | 添加公开API白名单 |
| `blog-frontend/types/index.ts` | 添加SiteConfig类型 |
| `blog-frontend/composables/useApi.ts` | 添加站点配置API方法 |
| `blog-frontend/pages/admin/settings.vue` | 实现站点设置功能 |
| `blog-frontend/pages/about.vue` | 使用站点配置动态显示 |
| `blog-frontend/layouts/default.vue` | 移除特效组件 |
| `blog-frontend/nuxt.config.ts` | 添加qweatherKey配置（可移除） |

#### 删除文件
| 文件路径 | 说明 |
|---------|------|
| `blog-frontend/components/common/WeatherEffect.vue` | 天气/页面特效组件 |
| `blog-frontend/composables/useWeather.ts` | 天气API composable |

---

## 历史版本

### 2026-01-01 及之前
- TOC侧边栏跟随功能修复
- TagInput组件错误修复
- 403错误处理优化
- 登录跳转问题修复
- Vue Hydration警告修复（Icon组件包裹ClientOnly）
- Redis缓存配置
- PageVO序列化修复
