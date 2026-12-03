package cn.full.cloud.module.report.dal.mysql.ajreport.dashboard;

import cn.full.cloud.framework.mybatis.core.mapper.BaseMapperX;
import cn.full.cloud.module.report.dal.dataobject.ajreport.dashboard.AjDashboardDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * AJ 大屏 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AjDashboardMapper extends BaseMapperX<AjDashboardDO> {

    default AjDashboardDO selectByReportCode(String reportCode) {
        return selectOne(AjDashboardDO::getReportCode, reportCode);
    }

    default int deleteByReportCode(String reportCode) {
        return delete(AjDashboardDO::getReportCode, reportCode);
    }

}
