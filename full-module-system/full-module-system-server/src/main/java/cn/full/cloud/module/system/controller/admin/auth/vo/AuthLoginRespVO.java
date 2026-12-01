package cn.full.cloud.module.system.controller.admin.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 登录 Response VO")
public record AuthLoginRespVO(

        @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        Long userId,

        @Schema(description = "访问令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "happy")
        String accessToken,

        @Schema(description = "刷新令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "nice")
        String refreshToken,

        @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime expiresTime) {
}
