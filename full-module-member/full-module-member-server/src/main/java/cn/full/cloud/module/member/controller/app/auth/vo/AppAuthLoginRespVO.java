package cn.full.cloud.module.member.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "用户 APP - 登录 Response VO")
public record AppAuthLoginRespVO(

        @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        Long userId,

        @Schema(description = "访问令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "happy")
        String accessToken,

        @Schema(description = "刷新令牌", requiredMode = Schema.RequiredMode.REQUIRED, example = "nice")
        String refreshToken,

        @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime expiresTime,

        /**
         * 仅社交登录、社交绑定时会返回
         *
         * 为什么需要返回？微信公众号、微信小程序支付需要传递 openid 给支付接口
         */
        @Schema(description = "社交用户 openid", example = "qq768")
        String openid) {
}
