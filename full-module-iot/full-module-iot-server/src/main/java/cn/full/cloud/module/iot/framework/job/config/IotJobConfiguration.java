package cn.full.cloud.module.iot.framework.job.config;

import cn.full.cloud.module.iot.framework.job.core.IotSchedulerManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * IoT 模块的 Job 自动配置类
 *
 * @author 芋道源码
 */
@Configuration
public class IotJobConfiguration {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public IotSchedulerManager iotSchedulerManager() {
        return new IotSchedulerManager();
    }

}
