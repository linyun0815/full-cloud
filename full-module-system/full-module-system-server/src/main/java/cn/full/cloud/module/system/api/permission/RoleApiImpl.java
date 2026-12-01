package cn.full.cloud.module.system.api.permission;

import cn.full.cloud.framework.common.pojo.CommonResult;
import cn.full.cloud.module.system.api.permission.dto.RoleRespDTO;
import cn.full.cloud.module.system.convert.permission.RoleApiConvert;
import cn.full.cloud.module.system.dal.dataobject.permission.RoleDO;
import cn.full.cloud.module.system.service.permission.RoleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;

import static cn.full.cloud.framework.common.pojo.CommonResult.success;

@RestController // 提供 RESTful API 接口，给 Feign 调用
@Validated
public class RoleApiImpl implements RoleApi {

    @Resource
    private RoleService roleService;

    @Override
    public CommonResult<Boolean> validRoleList(Collection<Long> ids) {
        roleService.validateRoleList(ids);
        return success(true);
    }

    @Override
    public CommonResult<RoleRespDTO> getRole(Long id) {
        RoleDO role = roleService.getRole(id);
        return success(RoleApiConvert.INSTANCE.convert(role));
    }

    @Override
    public CommonResult<List<RoleRespDTO>> getRoleList(Collection<Long> ids) {
        List<RoleDO> list = roleService.getRoleList(ids);
        return success(RoleApiConvert.INSTANCE.convertList(list));
    }

}
