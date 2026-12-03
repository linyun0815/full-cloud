package cn.full.cloud.module.erp.controller.admin.product.vo.category;

import cn.full.cloud.framework.excel.core.annotations.DictFormat;
import cn.full.cloud.framework.excel.core.convert.DictConvert;
import cn.full.cloud.module.system.enums.DictTypeConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * ERP 产品分类 Excel 导入 VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErpProductCategoryImportExcelVO {

    @ExcelProperty("父分类编码")
    private String parentCode;

    @ExcelProperty("分类编码")
    private String code;

    @ExcelProperty("分类名称")
    private String name;

    @ExcelProperty("分类排序")
    private Integer sort;

    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

}
