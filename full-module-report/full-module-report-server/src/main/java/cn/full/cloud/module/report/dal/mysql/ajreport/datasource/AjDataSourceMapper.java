package cn.full.cloud.module.report.dal.mysql.ajreport.datasource;

import cn.full.cloud.framework.common.pojo.PageResult;
import cn.full.cloud.framework.mybatis.core.mapper.BaseMapperX;
import cn.full.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.full.cloud.module.report.controller.admin.ajreport.datasource.vo.AjDataSourcePageReqVO;
import cn.full.cloud.module.report.dal.dataobject.ajreport.datasource.AjDataSourceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * AJ 数据源 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AjDataSourceMapper extends BaseMapperX<AjDataSourceDO> {

    default PageResult<AjDataSourceDO> selectPage(AjDataSourcePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AjDataSourceDO>()
                .likeIfPresent(AjDataSourceDO::getCode, reqVO.getCode())
                .likeIfPresent(AjDataSourceDO::getName, reqVO.getName())
                .eqIfPresent(AjDataSourceDO::getType, reqVO.getType())
                .orderByDesc(AjDataSourceDO::getUpdateTime)
                .orderByDesc(AjDataSourceDO::getId));
    }

    default AjDataSourceDO selectByCode(String code) {
        return selectOne(AjDataSourceDO::getCode, code);
    }

    default List<AjDataSourceDO> selectList(Integer status, Collection<String> types) {
        return selectList(new LambdaQueryWrapperX<AjDataSourceDO>()
                .eq(AjDataSourceDO::getStatus, status)
                .in(AjDataSourceDO::getType, types)
                .orderByDesc(AjDataSourceDO::getUpdateTime)
                .orderByDesc(AjDataSourceDO::getId));
    }

}
