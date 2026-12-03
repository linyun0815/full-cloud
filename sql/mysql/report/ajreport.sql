-- ----------------------------
-- AJ-Report 报表模块 MySQL 脚本
-- 由 sql/sync/schema_sync.py 从上游 2026.11 同步生成
-- ----------------------------

-- ----------------------------
-- Table structure for report_aj_dashboard
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_dashboard`;
CREATE TABLE `report_aj_dashboard`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `report_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表编码 关联 AjReportDO#getCode()',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '大屏标题',
  `width` int NULL DEFAULT NULL COMMENT '宽度，单位 px',
  `height` int NULL DEFAULT NULL COMMENT '高度，单位 px',
  `background_color` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '背景色',
  `background_image_url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '背景图片地址',
  `preset_line` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '设计器辅助线 JSON',
  `refresh_seconds` int NULL DEFAULT NULL COMMENT '自动刷新间隔，单位秒；为空或 0 不刷新',
  `fit_mode` int NULL DEFAULT NULL COMMENT '适配方式，查看器（后台预览、匿名分享）按它铺满视口 枚举 AjDashboardFitModeEnum；列默认 AjDashboardFitModeEnum#CONTAIN',
  `version` int NULL DEFAULT NULL COMMENT '版本号，乐观锁；组件随大屏整组替换，由这里的版本号一并保护',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 大屏';

-- ----------------------------
-- Records of report_aj_dashboard
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_dashboard_widget
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_dashboard_widget`;
CREATE TABLE `report_aj_dashboard_widget`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `report_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表编码 关联 AjReportDO#getCode()，即所属的 AjDashboardDO#getReportCode()',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '组件类型，例如 widget-text、widget-barchart 取值由前端设计器注册的组件决定，保持开放字符串，不建后端枚举',
  `setup` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '渲染属性 JSON',
  `data` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据属性 JSON，含引用的数据集编码 setCode',
  `collapse` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '折叠面板属性 JSON',
  `position` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '大小位置属性 JSON',
  `options` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置项 JSON',
  `sort` int NULL DEFAULT NULL COMMENT '排序，即图层顺序，升序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 大屏组件';

-- ----------------------------
-- Records of report_aj_dashboard_widget
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_data_set
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_data_set`;
CREATE TABLE `report_aj_data_set`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集编码，唯一，创建后不可修改',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '数据集名称',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集描述',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集类型 枚举 AjDataSetTypeEnum；决定 #query 的格式和取数方式',
  `source_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据源编码，http 类型为空 关联 AjDataSourceDO#getCode()',
  `query` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '查询内容 sql 类型为查询 SQL，可含 ${参数名}； http 类型为请求信息 JSON（apiUrl、method、header、body）',
  `sample_result` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结果样例 JSON，只保留第一行，用于设计器列出可选字段',
  `status` int NULL DEFAULT NULL COMMENT '状态 枚举 CommonStatusEnum；关闭的数据集不出现在精简列表里',
  `cache_time` int NULL DEFAULT NULL COMMENT '结果缓存时长，单位：秒；0 表示不缓存（默认） 对应 AJ-Report Pro 的 cache_time（Pro 只有字段、取数链没有使用）。生效范围见 AjDataSetResultCache',
  `version` int NULL DEFAULT NULL COMMENT '版本号，乐观锁',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 数据集';

-- ----------------------------
-- Records of report_aj_data_set
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_data_set_param
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_data_set_param`;
CREATE TABLE `report_aj_data_set_param`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `set_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集编码 关联 AjDataSetDO#getCode()',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '参数名，对应 SQL 里的 ${参数名}，也是取数时 contextData 的键',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '参数描述',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '参数类型，例如 int 页面可手工输入其他值，保持开放字符串；取数只认 sql：校验脚本的返回值作为 SQL 片段拼入（AjSqlTemplate），其余类型不影响取数； 带校验脚本的参数改为或改离 sql 需要脚本权限',
  `sample_value` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '示例值，预览取数和设计器的默认参数值',
  `required` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否必填',
  `validation_script` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '校验脚本（JS），返回 true 表示通过，也可以返回转换后的参数值',
  `sort` int NULL DEFAULT NULL COMMENT '排序，升序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 数据集查询参数 DO 独立子表：取数、预览、设计器按数据集编码查询参数，校验脚本单独做权限判断； 随数据集保存：按编号和库里的比对，匹配的修改、其余新增、提交里没有的逻辑删除，排序按提交顺序重排； 没有状态、版本号，由数据集的版本号保护';

-- ----------------------------
-- Records of report_aj_data_set_param
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_data_set_transform
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_data_set_transform`;
CREATE TABLE `report_aj_data_set_transform`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `set_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集编码 关联 AjDataSetDO#getCode()',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '转换类型 枚举 AjDataSetTransformTypeEnum',
  `transform_script` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '转换脚本，与 AJ-Report 的 transform_script 同名，数据集导入导出也用 transformScript 键。按 #type 区分： 1. js：JS 脚本，入口函数 dataTransform 2. javaBean：Groovy 脚本 3. dict：AJ 原版的字段映射 JSON，格式为 {字段: {键: 显示值}}，例如 {"status":{"0":"禁用","1":"启用"}}； 这是报表自己的转换配置，不读取宿主 system 字典',
  `stage` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '执行阶段：前置处理、后置转换；保存时空白按后置写入，旧数据由列默认值补为后置 枚举 AjDataSetTransformStageEnum',
  `sort` int NULL DEFAULT NULL COMMENT '排序，升序依次执行；前置、后置各自按排序执行',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 数据集数据转换 DO 独立子表：取数时按数据集编码查询，按 #sort 依次执行，脚本类转换单独做权限判断； 随数据集保存：按编号和库里的比对，匹配的修改（含执行顺序）、其余新增、提交里没有的逻辑删除； 没有状态、版本号，由数据集的版本号保护';

-- ----------------------------
-- Records of report_aj_data_set_transform
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_data_source
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_data_source`;
CREATE TABLE `report_aj_data_source`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据源编码，唯一，创建后不可修改',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '数据源名称',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据源描述',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据源类型 枚举 AjDataSourceTypeEnum',
  `config` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '连接配置 JSON 结构随 #type 变化，键见 CONFIG_KEY_ 开头的常量；直接以 JSON 原文存储（不加密），详情接口不返回 password； 长度不超过 #CONFIG_MAX_LENGTH，由请求 VO 校验',
  `status` int NULL DEFAULT NULL COMMENT '状态 枚举 CommonStatusEnum；关闭的数据源不出现在精简列表里',
  `version` int NULL DEFAULT NULL COMMENT '版本号，乐观锁',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 数据源';

-- ----------------------------
-- Records of report_aj_data_source
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_excel
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_excel`;
CREATE TABLE `report_aj_excel`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `report_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表编码 关联 AjReportDO#getCode()',
  `set_codes` json NULL DEFAULT NULL COMMENT '引用的数据集编码 每个编码关联 AjDataSetDO#getCode()，匿名分享取数只允许这些数据集；库里存为逗号分隔的字符串（例如 a,b）； 读取时按宿主 StringListTypeHandler 切分并 Hutool trim，写入前由 VO 保证每个编码 trim 后不变、不含逗号',
  `set_param` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '数据集查询参数 JSON，格式 {数据集编码: {参数名: 参数值}} 按数据集编码分组的对象，不是数组；预览、导出请求可以传入同格式的参数覆盖',
  `content` text NULL DEFAULT NULL COMMENT '表格内容 JSON（Luckysheet sheets）',
  `version` int NULL DEFAULT NULL COMMENT '版本号，乐观锁',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ Excel 报表';

-- ----------------------------
-- Records of report_aj_excel
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_report
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_report`;
CREATE TABLE `report_aj_report`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表编码，唯一，创建后不可修改',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '报表名称',
  `group_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表分组',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表类型 枚举 AjReportTypeEnum',
  `pic_url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '缩略图地址',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表描述',
  `author` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表作者',
  `download_count` bigint NULL DEFAULT NULL COMMENT '下载次数',
  `status` int NULL DEFAULT NULL COMMENT '状态 枚举 CommonStatusEnum；关闭后分享链接不可访问',
  `version` int NULL DEFAULT NULL COMMENT '版本号，乐观锁',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 报表';

-- ----------------------------
-- Records of report_aj_report
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for report_aj_share
-- ----------------------------
DROP TABLE IF EXISTS `report_aj_share`;
CREATE TABLE `report_aj_share`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分享编码，唯一，系统生成',
  `valid_days` int NULL DEFAULT NULL COMMENT '有效天数，0 表示永久',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间，永久分享为 2099-01-01',
  `token_seed` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '访问令牌种子，随机生成，用于签发和校验匿名访问令牌',
  `url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分享链接：应用内路径 /report/aj/share-link/{分享编码}，不含域名和前端部署路径',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '访问密码，为空表示不需要密码',
  `report_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表编码 关联 AjReportDO#getCode()',
  `report_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表类型，创建分享时取自报表目录写入，之后不变 枚举 AjReportTypeEnum；匿名访问要求当前同编码报表的类型与它相同，为空（升级前的旧分享）时不可访问',
  `report_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报表名称快照 冗余 AjReportDO#getName()，创建分享时写入，报表改名后不同步；用于管理列表按名称查询',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AJ 报表分享';

-- ----------------------------
-- Records of report_aj_share
-- ----------------------------
BEGIN;
COMMIT;

