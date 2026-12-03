package cn.full.cloud.module.report.dal.mysql.ajreport.dataset;

import cn.full.cloud.framework.mybatis.core.mapper.BaseMapperX;
import cn.full.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.full.cloud.module.report.dal.dataobject.ajreport.dataset.AjDataSetParamDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * AJ 数据集查询参数 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AjDataSetParamMapper extends BaseMapperX<AjDataSetParamDO> {

    default List<AjDataSetParamDO> selectListBySetCode(String setCode) {
        return selectList(new LambdaQueryWrapperX<AjDataSetParamDO>()
                .eq(AjDataSetParamDO::getSetCode, setCode)
                .orderByAsc(AjDataSetParamDO::getSort)
                .orderByAsc(AjDataSetParamDO::getId));
    }

    default int deleteBySetCode(String setCode) {
        return delete(AjDataSetParamDO::getSetCode, setCode);
    }

}
