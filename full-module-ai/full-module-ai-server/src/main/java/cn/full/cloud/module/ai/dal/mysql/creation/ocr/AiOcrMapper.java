package cn.full.cloud.module.ai.dal.mysql.creation.ocr;

import cn.full.cloud.framework.common.pojo.PageParam;
import cn.full.cloud.framework.common.pojo.PageResult;
import cn.full.cloud.framework.mybatis.core.mapper.BaseMapperX;
import cn.full.cloud.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.full.cloud.module.ai.controller.admin.creation.ocr.vo.AiOcrPageReqVO;
import cn.full.cloud.module.ai.dal.dataobject.creation.ocr.AiOcrDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 文字识别 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface AiOcrMapper extends BaseMapperX<AiOcrDO> {

    default PageResult<AiOcrDO> selectPage(AiOcrPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AiOcrDO>()
                .eqIfPresent(AiOcrDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AiOcrDO::getPlatform, reqVO.getPlatform())
                .eqIfPresent(AiOcrDO::getStatus, reqVO.getStatus())
                .likeIfPresent(AiOcrDO::getFileName, reqVO.getFileName())
                .betweenIfPresent(AiOcrDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(AiOcrDO::getId));
    }

    default PageResult<AiOcrDO> selectPageByUserId(Long userId, PageParam reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AiOcrDO>()
                .eq(AiOcrDO::getUserId, userId)
                .orderByDesc(AiOcrDO::getId));
    }

}
