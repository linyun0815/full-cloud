package cn.full.cloud.module.system.api.permission.dto;

import lombok.Data;

/**
 * 角色 Response DTO
 *
 * 字段使用原始类型，减少高频 RPC 返回中的 Long/Integer 包装对象；
 * 保持 POJO 形态是因为实测 Jackson 3 反序列化 record 明显慢于 POJO，而 RPC 消费方会频繁反序列化。
 */
@Data
public class RoleRespDTO {

    /**
     * 角色编号
     */
    private long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色编码
     */
    private String code;

    /**
     * 显示顺序
     */
    private int sort;

    /**
     * 角色状态
     */
    private int status;

}
