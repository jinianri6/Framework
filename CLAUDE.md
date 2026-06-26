<!--
  CLAUDE.md —— LiteAdmin 项目全局上下文记忆文件
  每次 AI 编码会话自动加载，确保所有开发工作遵循统一规范。
  当技术选型、模块职责、规范约定发生变更时同步更新此文件。
-->

# LiteAdmin 项目规范文档

## 一、项目概述

**定位**：参考若依 RuoYi-Vue 前后端分离版，保留 RBAC 权限、用户/角色/菜单/部门/字典/日志管理，砍掉代码生成器、定时任务、多数据源、注解式数据权限，做一个更轻、更现代的版本。

**架构**：前后端分离，后端返回 JSON，前端 SPA 单页应用。

| 服务 | 端口 |
|------|:---:|
| 后端 API | 8080 |
| 前端 Dev Server | 3000 |

**技术栈**：

| 层次 | 技术 | 版本 |
|------|------|------|
| JDK | OpenJDK | 17+ |
| 后端框架 | Spring Boot | 3.3.x |
| 安全认证 | Spring Security + JWT（无状态） | - |
| ORM | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis（后期接入） | 7.x |
| 工具库 | Lombok, Hutool | - |
| 前端框架 | Vue 3 + Vite + TypeScript | Vue 3.4+ |
| UI 组件库 | Element Plus | 2.x |
| 状态管理 | Pinia | 2.x |
| 路由 | Vue Router | 4.x |
| HTTP 客户端 | Axios | 1.x |
| 构建工具 | Maven（后端）+ Vite（前端） | - |

**与若依的关键差异**：

1. 模块精简：6 个 Maven 子模块 → **3 个**（lite-admin、lite-common、lite-system）
2. ORM 升级：MyBatis → MyBatis-Plus（减少 XML 配置）
3. 前端升级：Vue 2 + JS → Vue 3 + TS + Vite + Pinia
4. 去掉：代码生成器、定时任务、多数据源、注解式数据权限

---

## 二、后端目录结构

```
Framework/                          # 项目根目录（当前目录）
├── pom.xml                         # 父 POM（管理子模块 + 依赖版本）
├── sql/                            # SQL 脚本（建表 DDL + 种子数据）
├── CLAUDE.md                       # 本文件
│
├── lite-common/                    # 【通用模块】被其他模块依赖，自身不依赖任何业务模块
│   └── src/main/java/com/lite/common/
│       ├── annotation/             # @Log、@RepeatSubmit 等自定义注解
│       ├── config/                 # 跨模块共享的通用配置类
│       ├── constant/               # CacheConstants、Constants、UserConstants
│       ├── core/                   # BaseEntity、BaseController、AjaxResult、TableDataInfo
│       ├── enums/                  # UserStatus、BusinessType 等枚举
│       ├── exception/              # ServiceException、GlobalExceptionHandler
│       └── utils/                  # StringUtils、DateUtils、SecurityUtils、JwtUtils、IpUtils 等
│
├── lite-system/                    # 【系统业务模块】依赖 lite-common，全部业务逻辑
│   └── src/main/java/com/lite/system/
│       ├── domain/                 # 实体类：SysUser、SysRole、SysMenu、SysDept、SysDictType、SysDictData、SysOperLog + 关联表
│       ├── mapper/                 # MyBatis-Plus Mapper 接口（继承 BaseMapper<T>）
│       └── service/               # ISysXxxService 接口 + impl/XxxServiceImpl 实现类
│
└── lite-admin/                     # 【启动入口模块】依赖 lite-system，Controller + 框架配置
    └── src/main/java/com/lite/
        ├── LiteAdminApplication.java
        ├── controller/
        │   ├── system/             # SysUserController、SysRoleController、SysMenuController、SysDeptController、SysDictTypeController、SysDictDataController、SysOperLogController
        │   └── common/             # SysLoginController、SysProfileController
        └── framework/
            ├── config/             # SecurityConfig、MybatisPlusConfig、CorsConfig、RedisConfig
            ├── security/           # JwtAuthenticationFilter、UserDetailsServiceImpl、TokenService
            └── web/                # RepeatSubmitInterceptor
```

**模块依赖链**：`lite-common` ← `lite-system` ← `lite-admin`

**资源文件约定**：

| 位置 | 内容 |
|------|------|
| lite-admin/resources/application.yml | 主配置 |
| lite-admin/resources/application-dev.yml | 开发环境 |
| lite-admin/resources/application-prod.yml | 生产环境 |
| lite-system/resources/mapper/*.xml | 复杂 SQL XML 映射 |

---

## 三、前端目录结构

```
lite-admin-ui/                     # 前端项目根目录
├── vite.config.ts
├── tsconfig.json
├── .env.development               # VITE_API_BASE_URL=http://localhost:8080
├── .env.production
├── public/                        # 不编译的静态资源
└── src/
    ├── main.ts                    # 应用入口
    ├── App.vue                    # 根组件
    ├── api/                       # API 请求（按模块分文件，统从 request.ts 导入 axios）
    │   ├── login.ts
    │   └── system/                # user.ts、role.ts、menu.ts、dept.ts、dict.ts、log.ts
    ├── assets/                    # 编译时处理的静态资源（logo、SCSS）
    ├── components/                # 全局公共组件（Breadcrumb、Hamburger、SvgIcon、Pagination、RightToolbar、IconSelect）
    ├── layout/                    # 布局框架（index.vue 组合 Sidebar + Navbar + TagsView + AppMain）
    ├── plugins/                   # element-plus.ts 全局注册
    ├── router/                    # index.ts（静态路由 + 动态路由 + 导航守卫）
    ├── store/modules/             # Pinia 状态（user.ts、permission.ts、app.ts、tagsView.ts）
    ├── styles/                    # 全局 SCSS（variables.scss、sidebar.scss、transition.scss）
    ├── utils/                     # 工具（request.ts、auth.ts、permission.ts、validate.ts）
    └── views/                     # 页面组件
        ├── login/                 # 登录页
        ├── dashboard/             # 仪表盘
        └── system/                # user/、role/、menu/、dept/、dict/、log/
```

**目录职责速查**：

| 目录 | 职责 | 目录 | 职责 |
|------|------|------|------|
| api/ | HTTP 请求封装 | router/ | 路由表 + 守卫 |
| assets/ | 需要编译的静态资源 | store/ | Pinia 状态管理 |
| components/ | 多页面复用组件 | styles/ | 全局 SCSS 变量/混入 |
| layout/ | 页面整体布局 | utils/ | 纯函数工具 |
| plugins/ | 第三方库注册 | views/ | 页面级组件 |

---

## 四、编码规范

### 4.1 后端

**Controller 层**：
- 统一继承 `BaseController`（提供 `startPage()` 分页、`success()`/`error()`/`getDataTable()` 响应方法）
- `@RestController` + `@RequestMapping("/system/xxx")`
- RESTful：`GET` 查、`POST` 增、`PUT` 改、`DELETE` 删
- 参数：`@PathVariable` 取 ID、`@RequestBody` + `@Validated` 取对象
- 方法命名：`list()` 分页、`getInfo()` 详情、`add()` 新增、`edit()` 修改、`remove()` 删除

```java
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
    @GetMapping("/list")         public TableDataInfo list(SysUser user) { startPage(); return getDataTable(userService.selectUserList(user)); }
    @GetMapping("/{userId}")     public AjaxResult getInfo(@PathVariable Long userId) { return success(userService.getById(userId)); }
    @PostMapping                 public AjaxResult add(@Validated @RequestBody SysUser user) { return toAjax(userService.save(user)); }
    @PutMapping                  public AjaxResult edit(@Validated @RequestBody SysUser user) { return toAjax(userService.updateById(user)); }
    @DeleteMapping("/{userIds}") public AjaxResult remove(@PathVariable Long[] userIds) { return toAjax(userService.removeBatchByIds(Arrays.asList(userIds))); }
}
```

**Service 层**：
- 接口 `ISysXxxService extends IService<Entity>`，实现类 `XxxServiceImpl extends ServiceImpl<Mapper, Entity>`
- `@Service` 标注实现类，`@Transactional` 加在需要事务的方法上
- 简单 CRUD 直接用 MyBatis-Plus 内置方法，复杂查询自定义

**Mapper 层**：
- `extends BaseMapper<T>`，简单查询用 `LambdaQueryWrapper`，复杂 SQL 写 XML（放在 `lite-system/resources/mapper/`）

**Entity 层**：
- 继承 `BaseEntity`（公共字段：createBy、createTime、updateBy、updateTime、remark）
- Lombok：`@Data` `@Builder` `@NoArgsConstructor` `@AllArgsConstructor`
- MyBatis-Plus：`@TableName` `@TableId(type = IdType.AUTO)` `@TableField` `@TableLogic`
- JSR 303 校验注解加在字段上

```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
@TableName("sys_user")
public class SysUser extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long userId;
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20)
    private String userName;
    @TableField(exist = false)
    private List<SysRole> roles;  // 非数据库字段
}
```

### 4.2 前端

**Vue 组件**：统一 `<script setup lang="ts">`，Props 用 `defineProps<T>()`，Emits 用 `defineEmits<{}>()`，响应式用 `ref()/reactive()`，计算用 `computed()`。

```vue
<script setup lang="ts">
interface Props { userId?: number; visible: boolean }
const props = withDefaults(defineProps<Props>(), { userId: undefined })
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void }>()
const loading = ref(false)
</script>
```

**TypeScript**：所有 API 响应、Store 状态、组件 Props 定义类型接口，命名 PascalCase 不加 `I` 前缀。

```typescript
interface UserInfo { userId: number; userName: string; status: string; deptId: number }
interface UserQuery { userName?: string; pageNum: number; pageSize: number }
interface PageResult<T> { code: number; msg: string; data: { total: number; rows: T[] } }
```

**API 请求**：每个业务模块一个文件，统一从 `@/utils/request` 导入 axios 实例。

```typescript
import request from '@/utils/request'
export function listUser(query: UserQuery) { return request<PageResult<UserInfo>>({ url: '/system/user/list', method: 'get', params: query }) }
export function addUser(data: Partial<UserInfo>) { return request({ url: '/system/user', method: 'post', data }) }
```

**路由与样式**：
- path 用 kebab-case（`/system/user`），name 用 PascalCase（`SystemUser`）
- 样式用 `<style scoped lang="scss">`，全局变量在 `styles/variables.scss`
- 侧边栏变量：`$sideBarWidth: 210px`、`$hideSideBarWidth: 54px`

---

## 五、命名约定

### 5.1 后端

| 元素 | 规则 | 示例 |
|------|------|------|
| 包名 | 全小写，点分隔 | `com.lite.common.utils` |
| 类名 | PascalCase | `SysUserController`, `StringUtils` |
| 接口 | `I` + PascalCase | `ISysUserService` |
| 实现类 | PascalCase + `Impl` | `SysUserServiceImpl` |
| 方法/变量 | camelCase | `selectUserList()`, `userName` |
| 常量/枚举 | UPPER_SNAKE_CASE | `USER_STATUS_ENABLE` |

### 5.2 前端

| 元素 | 规则 | 示例 |
|------|------|------|
| Vue 文件 | PascalCase | `UserManagement.vue` |
| TS 文件 | kebab-case / camelCase | `request.ts`, `useUser.ts` |
| 变量/函数 | camelCase | `userName`, `getUserList()` |
| 类型/接口 | PascalCase（无 I 前缀） | `UserInfo`, `PageResult<T>` |
| 常量 | UPPER_SNAKE_CASE | `TOKEN_KEY` |
| 路由 path | kebab-case | `/system/user` |
| 路由 name | PascalCase | `SystemUser` |
| CSS 类名 | kebab-case（BEM） | `.table-wrapper__header--bold` |

### 5.3 数据库

| 元素 | 规则 | 示例 |
|------|------|------|
| 表名 | `sys_` + snake_case | `sys_user`, `sys_role_menu` |
| 字段名 | snake_case | `user_name`, `create_time` |
| 主键 | 去前缀 + `_id` | `user_id`, `role_id` |
| 索引 | `idx_表名_字段` | `idx_sys_user_user_name` |
| 唯一约束 | `uk_表名_字段` | `uk_sys_user_user_name` |

### 5.4 API 路径与响应格式

- **不使用 `/api` 前缀**（Vite proxy 转发，前后端路径一致）
- RESTful：`/system/user/list`、`/system/role/{roleId}`
- 统一响应体 `{ code, msg, data }`：

```json
{"code": 200, "msg": "操作成功", "data": {"access_token": "xxx"}}          // 成功
{"code": 500, "msg": "用户名已存在", "data": null}                          // 失败
{"code": 200, "msg": "查询成功", "data": {"total": 100, "rows": [...]}}    // 分页
```

| code | 含义 | code | 含义 |
|:---:|------|:---:|------|
| 200 | 成功 | 403 | 无权限 |
| 401 | 未登录/Token 过期 | 500 | 服务器错误/业务异常 |

---

## 六、数据库设计规范

### 6.1 通用约定

- 字符集 `utf8mb4`，排序 `utf8mb4_general_ci`，引擎 `InnoDB`
- 主键 `BIGINT AUTO_INCREMENT`，每表必须有 `COMMENT`
- 每张业务表包含审计字段（`BaseEntity` 映射）：`create_by` VARCHAR(64)、`create_time` DATETIME（DEFAULT CURRENT_TIMESTAMP）、`update_by` VARCHAR(64)、`update_time` DATETIME（ON UPDATE）、`remark` VARCHAR(500)

### 6.2 通用标记字段

| 字段 | 值约定 | 字段 | 值约定 |
|------|--------|------|--------|
| status | 0 正常 / 1 停用 | del_flag | 0 正常 / 1 删除 |
| sex | 0 男 / 1 女 / 2 未知 | | |

### 6.3 核心数据表

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| sys_user | 用户表 | user_name, password(BCrypt), nick_name, email, phone, sex, avatar, dept_id, status |
| sys_role | 角色表 | role_name, role_key, role_sort, data_scope, status |
| sys_menu | 菜单表 | menu_name, parent_id, path, component, perms, menu_type(M/C/F), icon, order_num, status |
| sys_dept | 部门表 | dept_name, parent_id, ancestors, order_num, leader, phone, status |
| sys_user_role | 用户角色关联 | user_id + role_id 联合主键 |
| sys_role_menu | 角色菜单关联 | role_id + menu_id 联合主键 |
| sys_dict_type | 字典类型表 | dict_name, dict_type, status |
| sys_dict_data | 字典数据表 | dict_label, dict_value, dict_type, css_class, is_default, order_num |
| sys_oper_log | 操作日志表 | module, business_type, method, url, oper_name, oper_ip, oper_param, json_result, cost_time, status |

**关联关系**：

```
sys_user ──M:N── sys_role   (via sys_user_role)
sys_role ──M:N── sys_menu   (via sys_role_menu)
sys_user ──N:1── sys_dept   (dept_id FK)
sys_menu 自关联              (parent_id 树形)
sys_dept 自关联              (parent_id + ancestors 树形)
sys_dict_type ──1:N── sys_dict_data (dict_type 关联)
```

---

## 七、开发工作流约定

### 7.1 通用原则

1. **规范先行**：开发前先确认本文件约束是否足够；缺失则先补充规范再写代码
2. **AI 决策边界**：架构决策（引入新依赖、调整模块划分）、模糊需求、不确定的取舍 → **必须主动询问，禁止自行决定**
3. **注释用中文，标识符用英文**
4. **最小改动**：每次聚焦单一目标，不改"顺便看到的不相关代码"
5. **无需兼容旧版**：本项目从零搭建

### 7.2 开发顺序

```
后端：Entity → Mapper → Service → Controller
前端：API 定义(api/) → 页面组件(views/) → 路由注册(router/) → 菜单配置(sys_menu 表)
```

**每层自检**：
- Entity：字段与数据库一致？校验注解完整？
- Mapper：继承 BaseMapper？XML 路径正确？
- Service：接口完整？事务注解加了吗？
- Controller：RESTful 路径？`@Validated`？
- API：请求方法与后端一致？类型正确？
- 页面：加载/空/错误态覆盖？表单校验完整？
- 路由：layout vs 独立页正确？
- 菜单：parent_id、perms 与后端 `@PreAuthorize` 一致？

### 7.3 验证方式

```bash
# 后端
cd lite-admin && mvn spring-boot:run

# 前端
cd lite-admin-ui && pnpm dev

# 测试登录
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 7.4 Git 提交

格式：`类型: 简述`（中文），类型：feat/fix/refactor/docs/style

---

## 八、项目进度追踪

| 分类 | 功能 | 状态 |
|------|------|:--:|
| **基础设施** | 项目骨架搭建（父 POM + 3 子模块） | ⬜ |
| | 数据库初始化 SQL（建表 + admin 种子数据） | ⬜ |
| | lite-common 核心类（BaseEntity/AjaxResult/BaseController/GlobalExceptionHandler） | ⬜ |
| | MyBatis-Plus 配置（分页插件、逻辑删除） | ⬜ |
| **安全认证** | Spring Security + JWT 无状态认证 | ⬜ |
| | 登录/登出/Token 刷新/验证码接口 | ⬜ |
| | 权限注解（@PreAuthorize）+ 动态权限校验 | ⬜ |
| **后端业务** | 用户管理 CRUD（含重置密码、状态切换） | ⬜ |
| | 角色管理 CRUD + 分配菜单权限 | ⬜ |
| | 菜单管理 CRUD + 树形展示 | ⬜ |
| | 部门管理 CRUD + 树形展示 | ⬜ |
| | 字典管理（类型 + 数据，分栏布局） | ⬜ |
| | 操作日志（AOP @Log 记录 + 列表查询 + 清空） | ⬜ |
| **前端框架** | Vite + Vue3 + TS 项目初始化 | ⬜ |
| | Axios 封装 + Token 注入（request.ts） | ⬜ |
| | 登录页面 | ⬜ |
| | Layout 布局（Sidebar + Navbar + TagsView + AppMain） | ⬜ |
| | 动态路由 + 权限守卫 | ⬜ |
| | Pinia Store（user/permission/app/tagsView） | ⬜ |
| **前端页面** | 用户管理 / 角色管理 / 菜单管理页面 | ⬜ |
| | 部门管理 / 字典管理 / 操作日志页面 | ⬜ |
| **增强（后期）** | Redis 缓存、文件上传、Excel 导出 | ⏸️ |

> 状态：⬜ 待开发 | 🔄 开发中 | ✅ 已完成 | ⏸️ 暂缓

---

*文档最后更新：2026-06-26*
