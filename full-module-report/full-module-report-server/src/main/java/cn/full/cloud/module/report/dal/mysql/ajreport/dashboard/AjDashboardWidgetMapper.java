package cn.full.cloud.module.report.dal.mysql.ajreport.dashboard;

import cn.full.cloud.framework.mybatis.core.mapper.BaseMapperX;
import cn.full.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.full.cloud.module.report.dal.dataobject.ajreport.dashboard.AjDashboardWidgetDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * AJ 大屏组件 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AjDashboardWidgetMapper extends BaseMapperX<AjDashboardWidgetDO> {

    default List<AjDashboardWidgetDO> selectListByReportCode(String reportCode) {
        return selectList(new LambdaQueryWrapperX<AjDashboardWidgetDO>()
                .eq(AjDashboardWidgetDO::getReportCode, reportCode)
                .orderByAsc(AjDashboardWidgetDO::getSort)
                .orderByAsc(AjDashboardWidgetDO::getId));
    }

    default int deleteByReportCode(String reportCode) {
        return delete(AjDashboardWidgetDO::getReportCode, reportCode);
    }

}
