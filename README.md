# 基于SpringBoot+Vue的设施农业智慧生产大数据平台的设计与实现

**项目编号** `A-197`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-197，基于SpringBoot+Vue的设施农业智慧生产大数据平台的设计与实现」。具体材料以回复为准。

## 项目简介

解决温室大棚环境数据 + 业务数据“孤岛”问题。

提供环境异常识别、产量影响因子分析、产量预测等模型化能力。

通过可视化看板与分析报告，让种植者基于数据科学决策。

**数据分析**　基于历史采收记录用最小二乘法预测下一周期产量。基于温度均值与产量做皮尔逊相关系数分析。按计划聚合生成可导出的 HTML 分析报告。

#### 适用角色

- 菜单管理（前端始终隐藏。分配菜单弹窗中也隐藏“菜单管理”选项）。
- 个人信息（头像上传、昵称、手机、邮箱）。
- 为角色分配菜单（树形 checkbox，但隐藏“菜单管理”节点）。
- **操作**　新增 / 编辑 / 分配菜单（树形多选）/ 删除（内置 ADMIN/MANAGER/FARMER 不可删）。

#### 核心功能

**登录 / 注册**

账户密码登录（含图形/简单滑动校验，密码 BCrypt）。JWT 颁发，前端 Pinia 存储。过期自动跳转。

**用户管理（ADMIN）**

- **列表（分页、搜索**　用户名/昵称/状态/角色）。
- 新增/编辑/删除/重置密码（BCrypt 加密）。

**大棚管理**

- **字段**　编号、名称、位置、面积(㎡)、棚型(玻璃温室/塑料温室/连栋温室/日光温室)、负责人、状态(运行中/停用/维护中)、封面图（图片上传）、备注、创建时间。
- **列表（分页、搜索**　名称/状态/棚型）。

**设备管理**

- **字段**　编号、所属大棚、设备名称、设备类型(温度/湿度/光照/CO2/土壤湿度/控制器)、品牌、设备图(图片上传)、安装时间、状态、备注。
- 列表分页、按大棚/类型/状态筛选。

- **字段**　编号、作物名称、品种、生长周期(天)、适宜温度区间、适宜湿度区间、适宜光照、封面图(上传)、栽培要点、创建时间。

**种植计划**

- **字段**　编号、大棚、作物、计划名称、计划开始/结束、负责人、状态(待开始/进行中/已结束/已取消)、计划产量(kg)、备注、创建时间。
- 列表/分页/筛选/增删改/状态流转。

- **字段**　编号、种植计划、肥料名称、肥料类型(基肥/追肥/叶面肥/有机肥)、用量(kg)、施肥方式、施肥人、施肥时间、效果备注、附件图(图片上传)。

**产量记录**

- **字段**　编号、种植计划、采收日期、采收重量(kg)、品质等级(优/良/合格/次)、记录人、备注。
- 分页/筛选/增删改、按计划汇总。

**环境监测（时序）**

- **异常报警**　当指标超阈值生成报警记录（编号、大棚、指标、值、阈值、级别、状态(未处理/已处理)、产生时间、处理人、处理时间、备注）。
- 阈值规则可在作物管理中定义（适宜区间）。

**数据分析**

- **产量预测**　根据历史产量记录 + 计划环境数据，简单线性回归预测下一周期产量。
- **分析报告**　按种植计划生成 PDF/HTML 报告（导出）。

- **字段**　标题、内容(富文本)、发布人、发布时间、置顶、封面图(上传)。

**工作台（首页看板）**

- **顶部 4 张统计卡**　大棚总数 / 设备总数 / 进行中计划 / 未处理报警。
- **雷达图**　当前大棚环境综合评分（温/湿/光/CO2/土壤）。

#### 系统设计

**技术栈（严格遵循开题报告）**

- **后端框架**　Spring Boot 2.7 + Spring Cloud Alibaba（Nacos 配置/注册依赖、Spring Cloud Gateway 风格的 Filter）。
- **时序数据存储**　TDengine（开发环境无 TDengine 时通过 MySQL 时序表 t_env_data 兼容，预留 TDengine 适配层接口）。
- **鉴权**　JWT + Spring Security 思路（轻量自实现拦截器）。

## 界面截图

[![项目界面 1](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/01.jpg)
[![农业生产工作台](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/02.jpg)

[![种植大棚](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/03.jpg)
[![种植计划](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/04.jpg)

[![环境监控](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/05.jpg)
[![历史趋势](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/06.jpg)

[![温室环境大屏](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/07.jpg)
[![种植大棚新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/08.jpg)

[![作物管理新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/09.jpg)
[![种植计划新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-197/10.jpg)

图片来自项目原始截图、本地运行截图（演示数据）。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
