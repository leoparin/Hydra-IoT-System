Hydra IoT Monitor 是一套专为弱网环境下设计的、具备高可用状态感知与高并发处理能力的物联网端云联动监控系统。项目采用 Monorepo 架构，实现了从感知层（硬件模拟）、传输层（MQTT Broker）、平台层（Spring Boot）到应用层（Vue3）的全链路打通。

## 💡 核心设计亮点 (亮点呈现)

*   **秒级掉线感知（MQTT 遗嘱机制 LWT）**：针对弱网环境下 TCP 假死导致的状态滞后痛点，利用 MQTT 协议原生 LWT 遗嘱消息，由 Broker 异步驱动设备在线状态，实现秒级状态感知。
*   **状态缓存优化（Redis 读写分离）**：引入 Redis 内存级接管设备频繁上下线的状态流转，阻断高并发状态变更对 MySQL 的行锁争抢与 I/O 瓶颈。
*   **全链路 UTF-8/utf8mb4 对齐**：彻底解决了从 Docker 内部容器化多组件、JDBC 传输到 Nginx 反向代理在跨系统迁移时的乱码难题。
*   **企业级 Docker-Compose 一键部署**：通过容器编排技术，统一 Nginx 反向代理、MySQL 自动初始化、时区同步，实现“一键实施交付”。

## 🏗️ 系统架构图 (Architecture)

```text
[边缘侧/设备端]               [网络传输层]                  [云端服务层]                 [持久化与缓存层]
 
 Python 模拟硬件   <====>   本地 EMQX Broker   <====>   Java Spring Boot   ====>   Redis (存最新在线状态)
 (带温湿度传感器)             (MQTT 协议中转)              (业务逻辑处理)      ====>   MySQL (存历史温湿度)
```
🛠️ 技术栈
边缘端：Python (Paho-MQTT)
传输层：EMQX (MQTT 5.0)
后端：Spring Boot 3.x, MyBatis-Plus, JDK 17/21
缓存与数据库：Redis, MySQL 8.0
前端：Vue 3, Vite, Element Plus, Axios
运维部署：Docker, Docker-Compose, Nginx
🚀 部署与实施指南 (Deployment)
1. 准备物理物料
在后端 hydra-backend 目录下进行产物编译：mvn clean package -DskipTests
将带有初始化 SQL 的脚本放入 mysql/init/init.sql
2. 宿主机环境配置
安装 Docker 和 Docker-Compose。
3. 一键启动
在项目根目录下执行以下命令：
```bash
docker-compose up -d --build
```
👨‍🔧 售后与现场排障标准 SOP
当在客户现场遇到指令无法下发等联调问题时，遵循以下分段排障逻辑：
端到 Broker 检查：使用宿主机测试端口联通性 telnet [IP] 1883。
Broker 到设备检查：通过 EMQX Dashboard 监听控制主题 cmnd/SENSOR-PYTHON-01/power，确认指令是否成功投递。
应用层检查：使用 docker compose logs -f hydra-backend 查看 JVM 堆栈日志，排查网络隔离、连接池溢出等集成报错。