package cn.full.cloud.module.system.convert.permission;

import cn.full.cloud.module.system.controller.admin.permission.vo.menu.MenuRespVO;
import cn.full.cloud.module.system.dal.dataobject.permission.MenuDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface MenuConvert {

    MenuConvert INSTANCE = Mappers.getMapper(MenuConvert.class);

    MenuRespVO convert(MenuDO bean);

    List<MenuRespVO> convertList(List<MenuDO> list);

}
