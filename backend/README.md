# 设施农业智慧生产大数据平台 - 后端微服务

## 模块结构（Spring Cloud Alibaba 微服务架构）

```
backend/
├── common/                  公共：实体 / Mapper / R / JwtUtil / HeaderUserFilter / Mybatis-Plus 配置
├── auth/    9092            鉴权服务：登录 / 注册 / 用户 / 角色 / 菜单
├── service/ 9091            业务服务：大棚 / 设备 / 种植 / 环境 / 报警 / 产量 / 通知 / 分析 / 文件
└── gateway/ 9090            API 网关：Spring Cloud Gateway + 全局 JWT 鉴权 + CORS
```

### 调用链
```
浏览器 5180 ──→ Gateway 9090 (/api/**)
                  ├── /api/auth/**, /api/user/**, /api/role/**, /api/menu/**  →  smart-farm-auth (9092)
                  ├── /api/file/**                                            →  smart-farm-service (9091)
                  └── /api/**  其余                                            →  smart-farm-service (9091)
```

- 网关在转发前完成 JWT 校验，并通过 `X-User-Id` / `X-User-Name` 请求头把用户身份下传。
- 下游服务用 `HeaderUserFilter` 读取请求头写入 `UserContext`，**不再各自校验 JWT**。
- 所有服务通过 **Nacos** 注册发现：`spring-cloud-starter-alibaba-nacos-discovery`。
- 配置可选地从 **Nacos Config** 加载（`smart-farm-common.yml` / `smart-farm-{appname}.yml`）。

## 前置环境

| 组件 | 版本 | 是否必需 |
|------|------|------|
| JDK | 17 | ✅ 必需 |
| Maven | 3.6+ | ✅ 必需 |
| MySQL | 8.x（端口 3306，root/123456） | ✅ 必需 |
| Nacos | 2.x（standalone，端口 8848） | ⭕ 可选（未装也能启动） |

> **关于 Nacos**：本工程已对 Nacos 做"软依赖"处理（`fail-fast: false`），未启动 Nacos 时三个服务仍可正常启动，
> 网关也已配置为**直连 IP 模式**（见 `gateway/application.yml`），开发期间无需 Nacos 即可完成完整链路联调。
> 当部署到生产并启用 Nacos 时，把网关路由的 `uri: http://localhost:909x` 改回 `uri: lb://smart-farm-xxx` 即可。

## 启动 Nacos

下载 [Nacos 2.x](https://github.com/alibaba/nacos/releases) 解压后：

```powershell
# 单机模式启动（无需数据库）
cd nacos\bin
.\startup.cmd -m standalone
```

控制台地址：http://127.0.0.1:8848/nacos  默认账号 `nacos / nacos`

## 启动顺序

```powershell
# 0. 初始化数据库（一次性）
mysql -uroot -p123456 < ..\sql\init.sql

# 1. 编译全部模块
cd backend
mvn -DskipTests clean package

# 2. 分别启动三个服务（建议三个 PowerShell 窗口）
# Window 1 - 鉴权
java -jar auth\target\smart-farm-auth.jar
# Window 2 - 业务
java -jar service\target\smart-farm-service.jar
# Window 3 - 网关
java -jar gateway\target\smart-farm-gateway.jar

# 或：使用一键脚本
.\start-all.ps1
```

成功启动后，Nacos 控制台「服务管理 → 服务列表」应能看到三个服务实例：

```
smart-farm-auth     192.168.x.x:9092
smart-farm-service  192.168.x.x:9091
smart-farm-gateway  192.168.x.x:9090
```

## 前端

前端入口仍为 `http://localhost:5180`，请求统一走网关 9090，
无需修改 `vite.config.js` 中的 `proxy: '/api' → 'http://localhost:9090'`。

## 默认账号

- admin / 123456 （超级管理员）
- manager / 123456
- farmer / 123456

## 微服务体系亮点

1. **服务拆分**：按"鉴权 / 业务 / 网关"垂直拆分，遵循单一职责。
2. **统一入口**：网关 9090 是唯一对外端口，下游服务可绑 127.0.0.1 仅供内网调用。
3. **统一鉴权**：JWT 校验集中在网关，下游服务专注业务，无需重复鉴权代码。
4. **服务发现**：基于 Nacos 自动注册发现，gateway 用 `lb://` 协议负载均衡。
5. **配置中心**：可选接入 Nacos Config，动态修改业务配置无需重启。
6. **跨服务调用**：当前业务无跨服务依赖；如需扩展可引入 OpenFeign。
