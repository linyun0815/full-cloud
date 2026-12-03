package cn.full.cloud.module.report.framework.rpc.config;

import cn.full.cloud.module.infra.api.file.FileApi;
import cn.full.cloud.module.system.api.permission.PermissionApi;
import cn.full.cloud.module.system.api.user.AdminUserApi;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration(value = "reportRpcConfiguration", proxyBeanMethods = false)
@EnableFeignClients(clients = {FileApi.class, PermissionApi.class, AdminUserApi.class})
public class RpcConfiguration {
}
