package cn.full.cloud.module.iot.service.rule.scene.timer;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.full.cloud.framework.common.enums.CommonStatusEnum;
import cn.full.cloud.framework.tenant.core.util.TenantUtils;
import cn.full.cloud.module.iot.dal.dataobject.rule.IotSceneRuleDO;
import cn.full.cloud.module.iot.enums.rule.IotSceneRuleTriggerTypeEnum;
import cn.full.cloud.module.iot.framework.job.core.IotSchedulerManager;
import cn.full.cloud.module.iot.job.rule.IotSceneRuleJob;
import cn.full.cloud.module.iot.service.rule.scene.IotSceneRuleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.full.cloud.framework.common.util.collection.CollectionUtils.filterList;

/**
 * IoT 场景规则定时触发器处理器：负责管理定时触发器的注册、更新、删除等操作
 *
 * @author HUIHUI
 */
@Component
@Slf4j
public class IotSceneRuleTimerHandler {

    @Resource(name = "iotSchedulerManager")
    private IotSchedulerManager schedulerManager;

    /**
     * 延迟获取 IotSceneRuleService，避免与 IotSceneRuleServiceImpl 形成循环依赖
     */
    @Resource
    private ObjectProvider<IotSceneRuleService> sceneRuleServiceProvider;

    /**
     * 应用启动后，重新注册所有启用场景规则的定时触发器
     *
     * 定时任务由内存调度器维护，不持久化，所以需要在启动时从数据库重建
     */
    @EventListener(ApplicationReadyEvent.class)
    public void registerAllTimerTriggers() {
        IotSceneRuleService sceneRuleService = sceneRuleServiceProvider.getObject();
        List<IotSceneRuleDO> sceneRules = TenantUtils.executeIgnore(
                () -> sceneRuleService.getSceneRuleListByStatus(CommonStatusEnum.ENABLE.getStatus()));
        if (CollUtil.isEmpty(sceneRules)) {
            return;
        }
        sceneRules.forEach(this::registerTimerTriggers);
        log.info("[registerAllTimerTriggers][启动时注册定时触发器完成，共 {} 个场景规则]", sceneRules.size());
    }

    /**
     * 注册场景规则的定时触发器
     *
     * @param sceneRule 场景规则
     */
    public void registerTimerTriggers(IotSceneRuleDO sceneRule) {
        // 1. 过滤出定时触发器
        if (sceneRule == null || CollUtil.isEmpty(sceneRule.getTriggers())) {
            return;
        }
        List<IotSceneRuleDO.Trigger> timerTriggers = filterList(sceneRule.getTriggers(),
                trigger -> ObjUtil.equals(trigger.getType(), IotSceneRuleTriggerTypeEnum.TIMER.getType()));
        if (CollUtil.isEmpty(timerTriggers)) {
            return;
        }

        // 2. 注册每个定时触发器
        timerTriggers.forEach(trigger -> registerSingleTimerTrigger(sceneRule, trigger));
    }

    /**
     * 更新场景规则的定时触发器
     *
     * @param sceneRule 场景规则
     */
    public void updateTimerTriggers(IotSceneRuleDO sceneRule) {
        if (sceneRule == null) {
            return;
        }

        // 1. 先删除旧的定时任务
        unregisterTimerTriggers(sceneRule.getId());

        // 2.1 如果场景规则已禁用，则不重新注册
        if (CommonStatusEnum.isDisable(sceneRule.getStatus())) {
            log.info("[updateTimerTriggers][场景规则({}) 已禁用，不注册定时触发器]", sceneRule.getId());
            return;
        }

        // 2.2 重新注册定时触发器
        registerTimerTriggers(sceneRule);
    }

    /**
     * 注销场景规则的定时触发器
     *
     * @param sceneRuleId 场景规则 ID
     */
    public void unregisterTimerTriggers(Long sceneRuleId) {
        if (sceneRuleId == null) {
            return;
        }

        schedulerManager.deleteJob(buildJobName(sceneRuleId));
        log.info("[unregisterTimerTriggers][场景规则({}) 定时触发器注销成功]", sceneRuleId);
    }

    /**
     * 暂停场景规则的定时触发器
     *
     * @param sceneRuleId 场景规则 ID
     */
    public void pauseTimerTriggers(Long sceneRuleId) {
        if (sceneRuleId == null) {
            return;
        }

        schedulerManager.pauseJob(buildJobName(sceneRuleId));
        log.info("[pauseTimerTriggers][场景规则({}) 定时触发器暂停成功]", sceneRuleId);
    }

    /**
     * 注册单个定时触发器
     *
     * @param sceneRule 场景规则
     * @param trigger   定时触发器配置
     */
    private void registerSingleTimerTrigger(IotSceneRuleDO sceneRule, IotSceneRuleDO.Trigger trigger) {
        // 1. 参数校验
        if (StrUtil.isBlank(trigger.getCronExpression())) {
            log.error("[registerSingleTimerTrigger][场景规则({}) 定时触发器缺少 CRON 表达式]", sceneRule.getId());
            return;
        }

        // 2. 构建任务名称和任务逻辑
        String jobName = buildJobName(sceneRule.getId());
        IotSceneRuleJob job = new IotSceneRuleJob(sceneRuleServiceProvider.getObject(), sceneRule.getId());
        try {
            // 3. 注册定时任务
            schedulerManager.addOrUpdateJob(jobName, job, trigger.getCronExpression());
            log.info("[registerSingleTimerTrigger][场景规则({}) 定时触发器注册成功，CRON: {}]",
                    sceneRule.getId(), trigger.getCronExpression());
        } catch (Exception e) {
            log.error("[registerSingleTimerTrigger][场景规则({}) 定时触发器注册失败，CRON: {}]",
                    sceneRule.getId(), trigger.getCronExpression(), e);
        }
    }

    /**
     * 构建任务名称
     *
     * @param sceneRuleId 场景规则 ID
     * @return 任务名称
     */
    private String buildJobName(Long sceneRuleId) {
        return "iot_scene_rule_timer_" + sceneRuleId;
    }

}
