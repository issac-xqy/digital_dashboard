# 大学生就业可视化数字大屏

Spring Boot 3.5 + Java 21 虚拟线程驱动的就业数据可视化大屏，集成 AI 智能分析，支持 SSE 实时推送。

## 技术栈

| 分层 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.5.6, Spring MVC, Spring JDBC |
| 运行时 | Java 21 虚拟线程 |
| 数据库 | MySQL 8.0 (生产) / H2 (开发), Flyway 迁移 |
| 前端 | ECharts 5, Axios, 原生 JS |
| 实时推送 | Server-Sent Events (SSE)，轮询降级 |
| AI 集成 | 支持 Ollama / DeepSeek / Claude 三家，OpenAI 兼容协议 |
| API 文档 | SpringDoc OpenAPI (Swagger UI) |
| 监控运维 | Spring Boot Actuator + Prometheus + Micrometer |
| 容器化 | Docker + Docker Compose |

## 功能特性

- **7 类数据可视化**：行业分布柱状图、人员变化折线图、年龄饼图、技能水平柱状图、播放量面积图、地区玫瑰图、全国地图热力图
- **AI 智能洞察**：接入大模型自动生成数据趋势分析，AI 不可用时自动回退规则引擎
- **SSE 实时推送**：每 30 秒服务端主动推送全量数据，连接断开自动降级为轮询
- **年份筛选**：2024/2025/2026 不同年份系数模拟数据变化趋势
- **图表联动**：点击任意图表数据项，高亮关联图表中对应省份/类别
- **原生全屏**：首次点击页面自动进入浏览器全屏，F 键切换
- **响应式布局**：三栏网格布局，窗口大小变化图表自适应

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+
- (可选) Docker + Docker Compose
- (可选) Ollama 本地运行，或 DeepSeek/Claude API Key

### 本地开发 (H2 内存数据库)

```bash
# 1. 克隆项目
cd digital_dashboard

# 2. 启动（dev 环境，H2 自动建表 + 示例数据）
mvn spring-boot:run

# 3. 访问
#    大屏：http://localhost:8080
#    API 文档：http://localhost:8080/swagger-ui.html
#    H2 控制台：http://localhost:8080/h2-console
#    健康检查：http://localhost:8080/actuator/health
```

### 接入 AI 分析（可选）

```bash
# 方案一：本地 Ollama（推荐，免费）
set OLLAMA_BASE_URL=http://localhost:11434
set OLLAMA_MODEL=qwen2.5:3b
ollama pull qwen2.5:3b

# 方案二：DeepSeek API
set DEEPSEEK_API_KEY=sk-your-key

# 方案三：Claude API
set ANTHROPIC_API_KEY=your-key
```

AI 调用失败时自动回退规则引擎，不会影响页面正常展示。

### Docker 部署 (MySQL)

```bash
# 先编译
mvn clean package -DskipTests

# 启动（含 MySQL）
docker compose up -d

# 查看日志
docker compose logs -f app
```

## 项目结构

```
src/main/java/com/example/digital_dashboard/
├── DigitalDashboardApplication.java   # 启动类
├── common/
│   ├── ApiResponse.java               # 统一响应格式 {code, message, data, timestamp}
│   └── ResultCode.java                # 业务状态码枚举
├── config/
│   ├── AiConfig.java                  # AI 提供商自动检测配置
│   ├── CorsConfig.java                # CORS 跨域
│   └── SwaggerConfig.java             # OpenAPI 文档
├── controller/
│   ├── ApiController.java             # REST API (7 数据接口 + 洞察接口)
│   └── SseController.java             # SSE 实时推送
├── dto/
│   ├── IndustryData.java              # 行业分布 DTO
│   ├── PersonnelData.java             # 人员变化 DTO
│   ├── AgeDistributionData.java       # 年龄分布 DTO
│   ├── SkillData.java                 # 技能掌握 DTO
│   ├── PlaybackData.java              # 播放量趋势 DTO
│   ├── RegionData.java                # 地区分布 DTO
│   ├── MapData.java                   # 地图数据 DTO
│   └── NameValue.java                 # 通用 {name, value}
├── exception/
│   ├── BusinessException.java         # 业务异常
│   └── GlobalExceptionHandler.java    # 全局异常处理
└── service/
    ├── DataService.java               # 数据查询接口
    ├── DataServiceImpl.java           # 数据查询实现 (JDBC + jitter 波动)
    └── AnalyticsService.java          # AI 分析 + 规则引擎兜底
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/industry-data` | 就业行业分布（柱状图） |
| GET | `/api/v1/personnel-data` | 人员变化趋势（折线图） |
| GET | `/api/v1/age-distribution` | 年龄分布（饼图） |
| GET | `/api/v1/skill-data` | 技能掌握度（水平柱状图） |
| GET | `/api/v1/playback-data` | 播放量趋势（面积图） |
| GET | `/api/v1/region-data` | 地区分布（玫瑰图） |
| GET | `/api/v1/map-data` | 全国地图数据（热力图） |
| GET | `/api/v1/all-raw-data` | 全部原始数据（调试用） |
| GET | `/api/v1/insights` | AI 智能洞察 |
| GET | `/api/v1/stream` | SSE 实时数据流 |
| GET | `/actuator/health` | 健康检查 |
| GET | `/actuator/prometheus` | Prometheus 指标 |

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { "categories": ["旅游行业", ...], "values": [100, 200, ...] },
  "timestamp": 1716259200000
}
```

## AI 提供商优先级

应用按以下顺序自动检测 AI 提供商：

1. **Ollama** — 设置了 `OLLAMA_BASE_URL` 环境变量时使用（本地免费）
2. **DeepSeek** — 设置了 `DEEPSEEK_API_KEY` 时使用
3. **Claude** — 设置了 `ANTHROPIC_API_KEY` 时使用
4. **规则引擎** — 以上均未配置时使用内置规则生成洞察

可在 `application.yml` 中自定义 AI system prompt：

```yaml
ai:
  system-prompt: 你是数据分析专家。根据就业数据生成...
```

## 配置说明

| 环境变量 | 默认值 | 说明 |
|----------|--------|------|
| `OLLAMA_BASE_URL` | - | Ollama 服务地址 |
| `OLLAMA_MODEL` | `qwen2.5:3b` | Ollama 模型名称 |
| `DEEPSEEK_API_KEY` | - | DeepSeek API Key |
| `ANTHROPIC_API_KEY` | - | Claude API Key |
| `DB_HOST` | `localhost` | MySQL 主机 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `root` | 数据库密码 |
| `SPRING_PROFILES_ACTIVE` | `dev` | 环境配置 (dev/prod) |
