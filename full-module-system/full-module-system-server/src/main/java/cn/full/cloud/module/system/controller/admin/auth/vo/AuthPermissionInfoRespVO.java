package cn.full.cloud.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;

@Schema(description = "管理后台 - 登录用户的权限信息 Response VO，额外包括用户信息和角色列表")
public record AuthPermissionInfoRespVO(

        @Schema(description = "用户信息", requiredMode = Schema.RequiredMode.REQUIRED)
        UserVO user,

        @Schema(description = "角色标识数组", requiredMode = Schema.RequiredMode.REQUIRED)
        Set<String> roles,

        @Schema(description = "操作权限数组", requiredMode = Schema.RequiredMode.REQUIRED)
        Set<String> permissions,

        @Schema(description = "菜单树", requiredMode = Schema.RequiredMode.REQUIRED)
        List<MenuVO> menus) {

    @Schema(description = "用户信息 VO")
    public record UserVO(

            @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
            Long id,

            @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
            String nickname,

            @Schema(description = "用户头像", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/xx.jpg")
            String avatar,

            @Schema(description = "部门编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
            Long deptId,

            @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "yudao")
            String username,

            @Schema(description = "用户邮箱", example = "yudao@iocoder.cn")
            String email) {
    }

    @Schema(description = "管理后台 - 登录用户的菜单信息 Response VO")
    public record MenuVO(

            @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
            Long id,

            @Schema(description = "父菜单 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
            Long parentId,

            @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
            String name,

            @Schema(description = "路由地址,仅菜单类型为菜单或者目录时，才需要传", example = "post")
            String path,

            @Schema(description = "组件路径,仅菜单类型为菜单时，才需要传", example = "system/post/index")
            String component,

            @Schema(description = "组件名", example = "SystemUser")
            String componentName,

            @Schema(description = "菜单图标,仅菜单类型为菜单或者目录时，才需要传", example = "/menu/list")
            String icon,

            @Schema(description = "是否可见", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
            Boolean visible,

            @Schema(description = "是否缓存", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
            Boolean keepAlive,

            @Schema(description = "是否总是显示", example = "false")
            Boolean alwaysShow,

            /**
             * 子路由
             */
            List<MenuVO> children) {
    }

}
