package com.petlife.life.front.module.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.life.front.module.file.domain.entity.FileRecord;

public interface FileRecordService extends IService<FileRecord> {

    void deleteExpiredFiles();
}
