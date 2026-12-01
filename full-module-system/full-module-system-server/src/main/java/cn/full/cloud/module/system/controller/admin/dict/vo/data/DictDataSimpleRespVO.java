package cn.full.cloud.module.system.controller.admin.dict.vo.data;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "管理后台 - 数据字典精简 Response VO")
public record DictDataSimpleRespVO(

        @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "gender")
        String dictType,

        @Schema(description = "字典键值", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        String value,

        @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "男")
        String label,

        @Schema(description = "颜色类型，default、primary、success、info、warning、danger", example = "default")
        String colorType,

        @Schema(description = "css 样式", example = "btn-visible")
        String cssClass) {
}
