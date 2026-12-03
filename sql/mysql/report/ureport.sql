-- UReport2 报表：模板表（仅 MySQL 5.7+）
-- 独立脚本：UReport2 的模板表只由本脚本初始化，新项目、已有项目开启 UReport2 时，都需要导入本脚本。
-- 菜单：[UReport2 报表] 菜单与 [报表设计] 按钮的初始化、升级语句已统一维护在 sql/mysql/system.sql
--      的「UReport2 报表菜单」段；已有项目开启 UReport2 时，建表后执行该段即可。
-- 可重复执行：模板表已存在时不重建。

SET NAMES utf8mb4;

-- ----------------------------
-- Table structure for report_ureport_file
-- ----------------------------
CREATE TABLE IF NOT EXISTS `report_ureport_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '模板名称，不包含存储前缀',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '模板内容（UReport XML）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'UReport2 报表模板表（删除时逻辑删除）';
