package cn.full.cloud.module.system.convert.permission;

import cn.full.cloud.module.system.api.permission.dto.RoleRespDTO;
import cn.full.cloud.module.system.dal.dataobject.permission.RoleDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface RoleApiConvert {

    RoleApiConvert INSTANCE = Mappers.getMapper(RoleApiConvert.class);

    RoleRespDTO convert(RoleDO bean);

    List<RoleRespDTO> convertList(List<RoleDO> list);

}
