package cn.full.cloud.module.system.convert.auth;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.full.cloud.module.system.api.sms.dto.code.SmsCodeSendReqDTO;
import cn.full.cloud.module.system.api.sms.dto.code.SmsCodeUseReqDTO;
import cn.full.cloud.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.full.cloud.module.system.controller.admin.auth.vo.AuthPermissionInfoRespVO;
import cn.full.cloud.module.system.controller.admin.auth.vo.AuthSmsLoginReqVO;
import cn.full.cloud.module.system.controller.admin.auth.vo.AuthSmsSendReqVO;
import cn.full.cloud.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.full.cloud.module.system.dal.dataobject.permission.MenuDO;
import cn.full.cloud.module.system.dal.dataobject.permission.RoleDO;
import cn.full.cloud.module.system.dal.dataobject.user.AdminUserDO;
import cn.full.cloud.module.system.enums.permission.MenuTypeEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.slf4j.LoggerFactory;

import java.util.*;

import static cn.full.cloud.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.full.cloud.framework.common.util.collection.CollectionUtils.filterList;
import static cn.full.cloud.module.system.dal.dataobject.permission.MenuDO.ID_ROOT;

@Mapper
public interface AuthConvert {

    AuthConvert INSTANCE = Mappers.getMapper(AuthConvert.class);

    /**
     * 将访问令牌转换为登录响应
     */
    AuthLoginRespVO convert(OAuth2AccessTokenDO accessTokenDO);

    /**
     * 将用户转换为权限信息中的用户信息
     */
    AuthPermissionInfoRespVO.UserVO convert(AdminUserDO user);

    /**
     * 将菜单转换为权限信息中的菜单节点；children 初始化为可变列表，供构建菜单树使用
     */
    @Mapping(target = "children", expression = "java(new java.util.ArrayList<>())")
    AuthPermissionInfoRespVO.MenuVO convert(MenuDO menu);

    default AuthPermissionInfoRespVO convert(AdminUserDO user, List<RoleDO> roleList, List<MenuDO> menuList) {
        return new AuthPermissionInfoRespVO(
                convert(user),
                convertSet(roleList, RoleDO::getCode),
                // 权限标识信息
                convertSet(menuList, MenuDO::getPermission),
                // 菜单树
                buildMenuTree(menuList));
    }

    /**
     * 将菜单列表，构建成菜单树
     *
     * @param menuList 菜单列表
     * @return 菜单树
     */
    default List<AuthPermissionInfoRespVO.MenuVO> buildMenuTree(List<MenuDO> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }
        // 移除按钮
        menuList.removeIf(menu -> menu.getType().equals(MenuTypeEnum.BUTTON.getType()));
        // 排序，保证菜单的有序性
        menuList.sort(Comparator.comparing(MenuDO::getSort));

        // 构建菜单树
        // 使用 LinkedHashMap 的原因，是为了排序 。实际也可以用 Stream API ，就是太丑了。
        Map<Long, AuthPermissionInfoRespVO.MenuVO> treeNodeMap = new LinkedHashMap<>();
        menuList.forEach(menu -> treeNodeMap.put(menu.getId(), convert(menu)));
        // 处理父子关系
        treeNodeMap.values().stream().filter(node -> ObjUtil.notEqual(node.parentId(), ID_ROOT)).forEach(childNode -> {
            // 获得父节点
            AuthPermissionInfoRespVO.MenuVO parentNode = treeNodeMap.get(childNode.parentId());
            if (parentNode == null) {
                LoggerFactory.getLogger(getClass()).error("[buildRouterTree][resource({}) 找不到父资源({})]",
                        childNode.id(), childNode.parentId());
                return;
            }
            // 将自己添加到父节点中
            parentNode.children().add(childNode);
        });
        // 获得到所有的根节点
        return filterList(treeNodeMap.values(), node -> ID_ROOT.equals(node.parentId()));
    }

    @Mapping(target = "createIp", ignore = true) // 由调用方设置
    SmsCodeSendReqDTO convert(AuthSmsSendReqVO reqVO);

    SmsCodeUseReqDTO convert(AuthSmsLoginReqVO reqVO, Integer scene, String usedIp);

}
