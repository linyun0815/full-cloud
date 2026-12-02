package cn.full.cloud.module.iot.job.rule;

import cn.full.cloud.module.iot.service.rule.scene.IotSceneRuleService;

/**
 * IoT 规则场景 Job，用于执行 {@link cn.full.cloud.module.iot.enums.rule.IotSceneRuleTriggerTypeEnum#TIMER} 类型的规则场景
 *
 * @author 芋道源码
 */
public class IotSceneRuleJob implements Runnable {

    private final IotSceneRuleService sceneRuleService;

    /**
     * 规则场景编号
     */
    private final Long sceneRuleId;

    public IotSceneRuleJob(IotSceneRuleService sceneRuleService, Long sceneRuleId) {
        this.sceneRuleService = sceneRuleService;
        this.sceneRuleId = sceneRuleId;
    }

    @Override
    public void run() {
        sceneRuleService.executeSceneRuleByTimer(sceneRuleId);
    }

    /**
     * 创建 Job 名字
     *
     * @param sceneRuleId 规则场景编号
     * @return Job 名字
     */
    public static String buildJobName(Long sceneRuleId) {
        return String.format("%s_%d", IotSceneRuleJob.class.getSimpleName(), sceneRuleId);
    }

}
