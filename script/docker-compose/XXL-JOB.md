# XXL-Job 调度中心低内存部署（xxl-job-admin 3.5.0 / JDK 25）

服务器剩余可用内存约 600MB，本方案只新增 **1 个 JVM 容器**（`xxl-job-admin`），执行器复用已有的 `system-server`、`infra-server` 进程，目标常驻内存 300MB 左右，容器上限 384MB。

## 1. 方案选择

### 1.1 为什么不能直接套官方默认部署

xxl-job 官方没有提供“精简版”调度中心，`xxl-job-admin` 是一个完整的 Spring Boot 单体应用。官方示例通常还会再启动一个 `xxl-job-executor-sample` 执行器，两套 JVM 在 2GB 级别的服务器上会直接挤爆内存。

本项目的情况不同：`full-spring-boot-starter-job` 已经把 `xxl-job-core` 3.5.0 内嵌进业务服务，37 个 `@XxlJob` 处理器都在 `system-server`、`infra-server` 等现有进程里，**不需要再部署独立执行器**。

| 方案 | 新增 JVM | 预计内存 | 结论 |
| --- | --- | --- | --- |
| 官方默认：admin + executor 示例，默认 JVM | 2 个 | 800MB ~ 1.2GB | 排除 |
| 独立部署执行器容器 | 每个服务 1 个 | 每个 300MB+ | 排除，执行器已内嵌 |
| **admin 单容器 + 复用业务执行器（本方案）** | **1 个** | **约 300MB** | **采用** |
| 改用 Spring `@Scheduled` | 0 个 | 0 | 放弃 xxl-job 的调度、日志、重试、告警能力，不采用 |

### 1.2 版本约束（2.4.0 -> 3.5.0 不兼容）

- 项目 `xxl-job-core` 已升级为 **3.5.0**（`full-dependencies/pom.xml`）。
- 调度中心统一使用由 `D:\work\personal\xxl-job` 源码构建的 **`full-xxl-job-admin:3.5.0`**，**不使用**官方 `xuxueli/xxl-job-admin` 镜像。**2.4.0 与 3.5.0 协议不兼容，不能混用**。
- 3.5.0 调度中心基于 Spring Boot 4 / JDK 25，内置了 `-XX:+UseCompactObjectHeaders` 等小内存参数。
- 3.5.0 的四个破坏性变化，升级前必须处理：
  1. **context-path**：2.4.0 默认 `/xxl-job-admin`，3.5.0 默认 `/`；compose 已显式加 `--server.servlet.context-path=/xxl-job-admin` 保持执行器地址不变。
  2. **access token**：3.5.0 不再有全局 `xxl.job.accessToken`，改为按执行器组校验 `xxl_job_group.access_token`，其值必须等于执行器的 `XXL_JOB_ACCESS_TOKEN`。
  3. **密码算法**：登录密码从 MD5 改为 SHA-256，旧哈希无法登录；全量脚本默认 `admin` 密码为 `123456`，登录后必须修改。
  4. **表结构**：`title/job_desc` 改名为 `name`，新增 `access_token`、`token` 列和多个索引；旧库必须备份后删库重建，导入 xxl-job 源码仓库 `doc/db/tables_xxl_job.sql`。

### 1.3 内存预算

| 项目 | 值 |
| --- | --- |
| 堆内存 | `-Xms96m -Xmx192m` |
| 元空间上限 | 128m |
| 代码缓存上限 | 32m |
| 直接内存上限 | 32m |
| 线程栈 | 512k × 约 50 线程 |
| 容器内存上限 | 384m（`mem_limit` = `memswap_limit`） |
| 预期常驻内存 | 250MB ~ 320MB |

`384m` 已包含堆、非堆、线程栈和容器内页缓存，满足“调度中心占用 500MB 以内”的要求。`memswap_limit` 与 `mem_limit` 相同，内存超限时只杀容器，不会把宿主机拖入 swap 假死。

新增后四个容器的上限合计约 2.18GB（512 + 640 + 640 + 384），这是**上限**，不是实际占用。服务器当前只剩约 600MB 可用，admin 实际占用约 300MB；如果监控发现余量不足 200MB，优先把 `XXL_JOB_JAVA_OPTS` 的 `-Xmx192m` 降到 `-Xmx160m`，而不是关闭 `mem_limit`。

> 本地实测（JDK 25、无数据库、空载）：调优后 RSS 约 181MB，同条件下默认 JVM 参数约 233–247MB。真实负载内存需在 MySQL 环境复测。

## 2. 已经做好的调整

### 2.1 `docker-compose.yml` 新增 `xxl-job-admin`

- 使用由 xxl-job 源码构建的 3.5.0 镜像 `full-xxl-job-admin:3.5.0`（`XXL_JOB_ADMIN_IMAGE` 可覆盖），内部端口 8080，宿主机只绑定 `127.0.0.1:${XXL_JOB_PORT}`（默认 9090）。
- 镜像内置了 JDK 25 与小内存 JVM 默认参数；compose 仍重写 `ENTRYPOINT` 以兼容旧镜像，并把 `$JAVA_OPTS` 放在 `-jar` 之前。
- 复用已有 MySQL，连接 `xxl_job` 库，连接池收紧到 `2~5`。
- 触发线程池收紧到 `50/30`、队列 `500/500`；3.5.0 上游会把小于 200/100 的值静默抬高，本项目使用的自建 3.5.0 已把下限降到 20/10，参数才会真正生效。
- Tomcat 线程上限 20、最大连接 100；调度日志保留 7 天（xxl-job 允许的最小值）。
- 日志目录 bind mount 到 `./xxl-job-admin/applogs`，Docker 自身日志限制为 10MB × 2。

### 2.2 业务服务启用执行器

`x-app-env` 中的执行器配置由原来的 `XXL_JOB_ENABLED: "false"` 改为：

| 环境变量 | 默认值 | 作用 |
| --- | --- | --- |
| `XXL_JOB_ENABLED` | `true` | 启用 xxl-job 执行器自动配置 |
| `XXL_JOB_ADMIN_ADDRESSES` | `http://xxl-job-admin:8080/xxl-job-admin` | 容器网络内通过服务名访问调度中心 |
| `XXL_JOB_ACCESS_TOKEN` | `default_token` | 与调度中心统一的通讯令牌 |
| `XXL_JOB_EXECUTOR_PORT` | `9999` | 每个容器一个执行器端口，容器 IP 不同，端口可复用 |
| `XXL_JOB_EXECUTOR_LOG_RETENTION_DAYS` / `XXL_JOB_EXECUTOR_LOGRETENTIONDAYS` | `7` | 执行器任务日志保留天数 |

执行器 `appname` 继续使用各自 `application.yaml` 中的 `${spring.application.name}`，即 `system-server`、`infra-server`；执行器 IP 由 xxl-job 自动识别为容器在 `baota_net` 上的 IP，无需手工配置。

## 3. 部署前准备（一次性）

以下命令默认在服务器 `/work/full-cloud` 目录执行，MySQL 容器名为 `mysql-mysql-1`。

### 3.1 创建调度中心数据库账号

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' <<'SQL'
CREATE USER IF NOT EXISTS 'xxl_job'@'%' IDENTIFIED BY 'XxlJob@ChangeMe2026';
GRANT ALL PRIVILEGES ON `xxl_job`.* TO 'xxl_job'@'%';
FLUSH PRIVILEGES;
SQL
```

把密码换成 `.env` 里的 `XXL_JOB_DB_PASSWORD`，不要直接复用 root 账号。

### 3.2 导入表结构（全新库或重建旧库）

表结构脚本不在本仓库，统一使用 xxl-job 源码仓库 `doc/db/` 下的文件。先在构建机把 SQL 上传到服务器（与 4.1 构建镜像的是同一份源码）：

```shell
scp /path/to/xxl-job/doc/db/tables_xxl_job.sql root@服务器IP:/work/
```

**新库**：导入上游 3.5.0 脚本（创建 `xxl_job` 库、8 张表和默认账号 `admin / 123456`）：

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < /work/tables_xxl_job.sql
```

再登记 full-cloud 的两个执行器组。3.5.0 按执行器组校验 token，且调度中心只会更新已登记组的地址列表，不预置的话执行器注册后不会出现在「执行器管理」里；上游脚本自带的示例组和示例任务可以在页面里删掉：

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" xxl_job' <<'SQL'
INSERT INTO `xxl_job_group`(`app_name`, `name`, `address_type`, `address_list`, `access_token`, `update_time`)
VALUES ('system-server', 'system-server', 0, NULL, 'default_token', NOW()),
       ('infra-server', 'infra-server', 0, NULL, 'default_token', NOW());
SQL
```

**已有 2.4.0 库**：不再提供原地迁移脚本。先备份（仅用于回滚），再删库重建并导入 3.5.0 全量脚本；旧任务配置、历史日志与旧用户不会保留，执行器组需按上面的 SQL 重新登记：

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysqldump --single-transaction xxl_job' > xxl_job_2.4.0_backup.sql
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -e "DROP DATABASE IF EXISTS xxl_job"'
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < /work/tables_xxl_job.sql
```

确认导入结果：

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" xxl_job -e "SHOW TABLES; SELECT username, role FROM xxl_job_user; SELECT id, app_name, name, access_token FROM xxl_job_group;"'
```

应看到 `xxl_job_info`、`xxl_job_log`、`xxl_job_registry` 等表、默认用户 `admin`，以及 `system-server`、`infra-server` 两个执行器组（上游脚本自带的示例组和示例任务可先删掉）。

> 3.5.0 脚本会 `CREATE DATABASE IF NOT EXISTS` 并建表，重复执行会因表已存在而报错，属于正常现象。脚本包含日志表索引与 `id` 改 `BIGINT` 等大表变更，重建时请在维护窗口执行。

### 3.3 确认 `.env`

在服务器 `/work/full-cloud/.env` 中确认存在以下变量（模板见 `.env.example`）：

```ini
XXL_JOB_ADMIN_IMAGE=full-xxl-job-admin:3.5.0
XXL_JOB_PORT=9090
XXL_JOB_ACCESS_TOKEN=default_token
XXL_JOB_DB_USER=xxl_job
XXL_JOB_DB_PASSWORD=XxlJob@ChangeMe2026
XXL_JOB_JAVA_OPTS=-Xms96m -Xmx192m -XX:MetaspaceSize=64m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=32m -XX:MaxDirectMemorySize=32m -Xss512k -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -XX:+UseCompactObjectHeaders -XX:+ExitOnOutOfMemoryError -Duser.timezone=Asia/Shanghai
XXL_JOB_MEM_LIMIT=384m
XXL_JOB_ADMIN_ADDRESSES=http://xxl-job-admin:8080/xxl-job-admin
XXL_JOB_EXECUTOR_PORT=9999
XXL_JOB_EXECUTOR_LOG_RETENTION_DAYS=7
XXL_JOB_ENABLED=true
```

`XXL_JOB_ACCESS_TOKEN` 只用于执行器；3.5.0 调度中心按执行器组校验，因此还需要保证 `xxl_job_group.access_token` 与它一致（3.2 的登记语句已设为 `default_token`）。建议部署稳定后改成随机值（如 `openssl rand -hex 24` 的输出），同时更新数据库中的组 token，改完重启 admin 和两个业务服务。

## 4. 启动调度中心

### 4.1 构建镜像（full-xxl-job-admin:3.5.0）

本项目统一使用由 xxl-job 源码构建的镜像，**不使用**官方 `xuxueli/xxl-job-admin` 镜像。在能访问源码的构建机（需要 JDK 25 + Maven 3.9+）执行：

```shell
cd /path/to/xxl-job
export JAVA_HOME=/path/to/jdk-25
mvn -pl xxl-job-admin -am -Dmaven.test.skip=true package
docker build -t full-xxl-job-admin:3.5.0 ./xxl-job-admin
```

构建机与服务器不是同一台时，导出后上传：

```shell
docker save full-xxl-job-admin:3.5.0 -o full-xxl-job-admin-3.5.0.tar
scp full-xxl-job-admin-3.5.0.tar root@服务器IP:/work/
ssh root@服务器IP "docker load -i /work/full-xxl-job-admin-3.5.0.tar"
```

也可以在服务器上直接构建（需有源码、JDK 25 与 Maven）。`.env` 中保持 `XXL_JOB_ADMIN_IMAGE=full-xxl-job-admin:3.5.0`。

### 4.2 校验编排并启动

```shell
cd /work/full-cloud
docker compose config
docker compose up -d xxl-job-admin
docker compose logs -f --tail=100 xxl-job-admin
```

看到 `Started XxlJobAdminApplication` 和 `Tomcat started on port(s): 8080` 即启动成功。首次启动会建连接池、加载 FreeMarker 模板，通常 30~60 秒。

### 4.3 检查内存

```shell
docker stats --no-stream --format "table {{.Name}}\t{{.MemUsage}}\t{{.MemPerc}}\t{{.CPUPerc}}"
docker inspect -f 'OOMKilled={{.State.OOMKilled}} Status={{.State.Status}}' xxl-job-admin
```

预期 `xxl-job-admin` 的 `MEM USAGE` 在 `250MiB / 384MiB` 左右。按失败类型分别处理：

- `OOMKilled=true`（容器整体超限）：先确认宿主机可用内存 `free -m` 的 `available` 列；把 `.env` 中 `XXL_JOB_JAVA_OPTS` 的 `-Xmx192m` 降到 `-Xmx160m` 后 `docker compose up -d xxl-job-admin`；仍然不够时再把 `XXL_JOB_MEM_LIMIT` 调到 `448m`，但这会挤压业务服务余量，需要同时下调 `APP_MEM_LIMIT` 或暂时停掉 `infra-server`。
- 日志出现 `java.lang.OutOfMemoryError: Java heap space`（容器未被杀，但堆不够）：说明 192m 堆对该任务量偏小，把 `-Xmx` 提到 `256m`，同时把 `XXL_JOB_MEM_LIMIT` 提到 `448m`，并观察宿主机余量。
- 启动很慢但未失败：JDK 25 首次启动需要类加载和 JIT，给足 60 秒，不要反复重启。

## 5. 启用业务执行器

编排中的执行器配置已经默认启用。按“先 system、后 infra”的顺序逐个重启，避免两个 JVM 同时做类加载和 JIT：

```shell
docker compose up -d system-server
docker compose logs -f --tail=100 system-server | grep -i xxl
docker compose up -d infra-server
docker compose logs -f --tail=100 infra-server | grep -i xxl
```

日志出现 `xxl-job registry success`、`registryValue = http://172.x.x.x:9999` 表示注册成功。再从数据库确认：

```shell
docker exec -i mysql-mysql-1 sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" xxl_job -e "SELECT registry_key, registry_value, update_time FROM xxl_job_registry ORDER BY update_time DESC LIMIT 10;"'
```

应看到 `system-server`、`infra-server` 两组注册记录。

> 调度中心晚于执行器启动也没问题：执行器每 30 秒重试注册一次。

## 6. 功能验证

### 6.1 访问调度中心

admin 只监听宿主机回环地址，推荐二选一：

- **Nginx 反向代理（长期方案）**：见第 7 节，通过域名或子路径访问。
- **SSH 隧道（临时验证）**：在本地执行 `ssh -L 9090:127.0.0.1:9090 root@服务器IP`，然后浏览器打开 `http://127.0.0.1:9090/xxl-job-admin`。

默认账号 `admin / 123456`（初始化脚本内置；旧库重建后也使用该默认账号）。**登录后第一件事**：右上角“修改密码”，改成强密码。

### 6.2 确认执行器在线

左侧「执行器管理」应看到两个自动注册的执行器：

| AppName | 名称 | 注册方式 |
| --- | --- | --- |
| `system-server` | system-server | 自动注册 |
| `infra-server` | infra-server | 自动注册 |

如果为空，先检查第 5 节的注册日志和第 9 节的排查项。

### 6.3 跑通一次真实调度

1. 左侧「任务管理」→「新增」；
2. 执行器选 `system-server`，运行模式选 `BEAN`；
3. JobHandler 填 `demoJob`（对应 `full-module-system-server` 中的 `DemoJob`，执行时打印“美滋滋”）；
4. Cron 填 `0/30 * * * * ?`，调度类型 `CRON`；
5. 保存后点「执行一次」；
6. 左侧「调度日志」，找到刚生成的记录，确认「调度结果」和「执行结果」都为成功，点「执行日志」可看到 `美滋滋`；
7. 也可以打开「任务管理」把该任务启动，等下一次 30 秒触发，确认自动调度正常；
8. 验证完删除该演示任务，避免长期占用调度资源。

执行器侧的任务日志落盘在宿主机：

```text
/work/full-cloud/system-server/logs/xxl-job/system-server/jobhandler/
```

### 6.4 命令行辅助验证

```shell
# 调度中心是否响应（302 跳转登录页即正常）
curl -sI http://127.0.0.1:9090/xxl-job-admin/ | head -3

# 调度中心与执行器容器是否同网络
docker network inspect baota_net --format '{{range .Containers}}{{println .Name .IPv4Address}}{{end}}'
```

## 7. Nginx 反向代理（可选）

在宝塔站点的 Nginx 配置中加入（按实际域名/路径调整）：

```nginx
location /xxl-job-admin/ {
    proxy_pass http://127.0.0.1:9090;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_read_timeout 300s;
}
```

安全建议（调度中心可以触发任意已注册任务，权限很高）：

- 不要对公网裸露 9090，保持 `127.0.0.1` 绑定；
- 给 `/xxl-job-admin/` 增加宝塔「访问限制」（IP 白名单或 Basic Auth）；
- 上线后立即修改 admin 密码和 `XXL_JOB_ACCESS_TOKEN`。

## 8. 内存监控与长期优化

### 8.1 日常监控命令

```shell
# 各容器实时内存
docker stats --no-stream --format "table {{.Name}}\t{{.MemUsage}}\t{{.MemPerc}}"

# 宿主机整体内存（关注 available）
free -m

# 是否发生过 OOM Kill
docker inspect -f '{{.Name}} OOMKilled={{.State.OOMKilled}} Exit={{.State.ExitCode}}' \
  $(docker compose ps -q)

# 调度中心 cgroup 实际用量（cgroup v2）
cat /sys/fs/cgroup/system.slice/docker-$(docker inspect -f '{{.Id}}' xxl-job-admin).scope/memory.current
```

### 8.2 阈值建议

- `xxl-job-admin` 常驻 > 350MiB：检查是否有大量任务日志或频繁全量查询；必要时把堆降到 160m。
- 宿主机 `available` < 200MB：优先停掉非必要服务（如 `infra-server`）或下调 `APP_MEM_LIMIT`，不要依赖 swap。
- 出现 `OOMKilled=true`：按 4.3 的顺序调整，并检查是否有任务在死循环或大结果集。

### 8.3 磁盘与数据库增长

- 调度日志（数据库）：`xxl.job.logretentiondays=7`，admin 每天清理一次，7 天是最小值，不能再小。
- 调度中心文件日志：官方 `logback.xml` 只按天滚动、**不会自动删除**，需要在宿主机做定时清理。宝塔「计划任务」加一条 Shell 脚本（每天凌晨）：

```shell
find /work/full-cloud/xxl-job-admin/applogs -type f -mtime +7 -delete
```

- 执行器任务日志：`XXL_JOB_EXECUTOR_LOG_RETENTION_DAYS=7`，由执行器自动清理，落盘在 `system-server/logs`、`infra-server/logs`。
- Docker 日志：admin 已限制 10MB × 2；业务服务如需限制，可在各自服务下加：

```yaml
logging:
  driver: json-file
  options:
    max-size: "10m"
    max-file: "2"
```

### 8.4 进一步压缩内存的手段

按影响从大到小：

1. 降低 `XXL_JOB_JAVA_OPTS` 的 `-Xmx192m` → `-Xmx160m`（约省 30MB）；
2. 减少执行器进程数：只保留 `system-server`，暂时停掉 `infra-server`（约省 300MB，但 infra 功能不可用）；
3. 下调业务服务的 `APP_JAVA_OPTS` 堆上限（影响业务吞吐，谨慎）；
4. 增加服务器内存，这是最彻底的方式；当前 2GB 级别机器长期跑 4 个 JVM 属于极限状态。

## 9. 故障排查

| 现象 | 排查与处理 |
| --- | --- |
| 启动报找不到镜像 `full-xxl-job-admin:3.5.0` | 按 4.1 在构建机执行 `docker build`，或 `docker save` / `docker load` 到服务器 |
| admin 启动报 `Table 'xxl_job.xxl_job_info' doesn't exist` | 未导入 SQL，执行 3.2 |
| 启动报 `Unknown column 'job_desc'` / `'title'` | 旧库未重建，按 3.2 备份后删库并导入 3.5.0 全量脚本 |
| 页面 404（`/xxl-job-admin/` 不存在） | 3.5.0 默认 context-path 为 `/`；确认 compose 的 `PARAMS` 含 `--server.servlet.context-path=/xxl-job-admin` |
| 登录提示用户名或密码错误（旧库升级后） | 3.5.0 使用 SHA-256，旧 MD5 哈希失效；旧库应备份后重建（默认 `admin/123456`），如保留旧用户则执行 `UPDATE xxl_job_user SET password=SHA2('新密码',256)` |
| 注册成功但触发报 token 不匹配 | 3.5.0 按执行器组校验 `xxl_job_group.access_token`，需与执行器 `XXL_JOB_ACCESS_TOKEN` 一致 |
| admin 启动报数据库连接失败 | 检查 `XXL_JOB_DB_*`、MySQL 容器网络别名、账号权限 |
| admin 启动报 `Access denied` | MySQL 9 默认 `caching_sha2_password`，Connector/J 8.0.32 支持；确认密码与 `CREATE USER` 一致 |
| 页面 502 / 无法访问 | `docker compose logs xxl-job-admin`；确认 9090 只绑定回环，需经 Nginx 或隧道 |
| 执行器列表为空 | ① `XXL_JOB_ENABLED` 是否为 true；② `XXL_JOB_ADMIN_ADDRESSES` 是否为容器内地址；③ token 是否一致；④ Nacos 中是否覆盖了 `xxl.job.*` 配置 |
| 注册报 token 不匹配 | admin 与执行器的 `XXL_JOB_ACCESS_TOKEN` 必须一致，改完两边都重启 |
| 执行器注册了但调度失败 | 检查 admin 到执行器 `http://<容器IP>:9999` 是否可达（同一 `baota_net`）；确认没给执行器设置错误的手工 IP |
| `OOMKilled=true` | 见 4.3；先降低堆，再考虑提高上限 |
| 任务执行成功但看不到日志 | 执行器日志路径挂载为 `/root/logs`，检查宿主机 `system-server/logs` 权限与磁盘空间 |

## 10. 回滚

**注意**：3.5.0 的表结构与 2.4.0 不兼容，旧库只能备份后重建。回滚到 2.4.0 必须同时恢复 3.2 中备份的 `xxl_job_2.4.0_backup.sql`，并把业务服务的 `xxl-job-core` 退回 2.4.0。

临时停用调度中心但保留 3.5.0 数据：

```shell
# 1. 关闭业务执行器，避免反复重连
#    在 .env 中把 XXL_JOB_ENABLED=true 改为 false，然后：
docker compose up -d system-server infra-server

# 2. 停止调度中心（restart 策略不会把它重新拉起）
docker compose stop xxl-job-admin
```

`xxl_job` 库和宿主机日志目录都不受影响。需要彻底移除时，再删除 compose 中的 `xxl-job-admin` 服务、`.env` 变量和数据库。
