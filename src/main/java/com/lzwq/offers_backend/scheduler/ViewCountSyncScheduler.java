package com.lzwq.offers_backend.scheduler;

import com.lzwq.offers_backend.common.RedisUtils;
import com.lzwq.offers_backend.service.QuestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 浏览计数同步定时任务
 * 每19分钟将Redis中的浏览计数同步到数据库
 */
@Component
public class ViewCountSyncScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(ViewCountSyncScheduler.class);
    
    // 方案1：使用常量定义（直观且易于修改）
    private static final long SYNC_INTERVAL_MINUTES = 19;
    private static final long SYNC_INTERVAL_MILLIS = SYNC_INTERVAL_MINUTES * 60 * 1000;
    
    // 方案2：从配置文件读取（便于动态调整）
    @Value("${scheduler.viewcount.interval:1140000}")
    private long syncIntervalFromConfig;
    
    @Autowired
    private RedisUtils redisUtils;
    
    @Autowired
    private QuestionService questionService;
    
    /**
     * 每19分钟执行一次浏览计数同步
     * 方案1：使用常量定义（推荐，平衡了可读性和性能）
     */
    @Scheduled(fixedRate = SYNC_INTERVAL_MILLIS)
    public void syncViewCounts() {
        logger.info("开始同步浏览计数到数据库...");
        
        try {
            // 获取所有浏览计数的键
            Set<String> keys = redisUtils.keys(RedisUtils.VIEW_COUNT_PREFIX + "*");
            
            if (keys != null && !keys.isEmpty()) {
                for (String key : keys) {
                    // 解析问题ID
                    String questionIdStr = key.replace(RedisUtils.VIEW_COUNT_PREFIX, "");
                    Long questionId = Long.parseLong(questionIdStr);
                    
                    // 获取Redis中的浏览计数
                    Object countObj = redisUtils.get(key);
                    if (countObj != null) {
                        Integer count = Integer.parseInt(countObj.toString());
                        
                        // 将计数更新到数据库
                        questionService.batchIncrementViewCount(questionId, count);
                        
                        // 同步完成后删除Redis中的计数
                        redisUtils.delete(key);
                        
                        logger.info("同步问题[{}]的浏览计数[{}]到数据库成功", questionId, count);
                    }
                }
                
                logger.info("浏览计数同步完成，共同步了{}个问题的计数", keys.size());
            } else {
                logger.info("没有需要同步的浏览计数");
            }
        } catch (Exception e) {
            logger.error("同步浏览计数失败", e);
        }
    }
    
    /*
     * 方案2：从配置文件读取
     * 需要在application.properties中添加：
     * scheduler.viewcount.interval=1140000
     */
    // @Scheduled(fixedRateString = "${scheduler.viewcount.interval}")
    // public void syncViewCountsFromConfig() {
    //     // 实现逻辑相同
    // }
    
    /*
     * 方案3：使用Spring表达式语言（最灵活）
     */
    // @Scheduled(fixedRateString = "#{19 * 60 * 1000}")
    // public void syncViewCountsWithSpEL() {
    //     // 实现逻辑相同
    // }
}