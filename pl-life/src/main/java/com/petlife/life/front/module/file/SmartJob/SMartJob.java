package com.petlife.life.front.module.file.SmartJob;

import com.petlife.life.front.module.file.service.FileRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SMartJob {
    private final FileRecordService fileRecordService;

    /**
     * 每天凌晨0点执行 - 删除过期文件
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void deleteExpiredFilesDaily() {
        fileRecordService.deleteExpiredFiles();
    }

}