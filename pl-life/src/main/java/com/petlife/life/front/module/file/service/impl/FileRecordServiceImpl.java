package com.petlife.life.front.module.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.config.BigFileClient;
import com.petlife.life.front.module.file.domain.entity.FileRecord;
import com.petlife.life.front.module.file.domain.entity.UploadTask;
import com.petlife.life.front.module.file.mapper.FileRecordMapper;
import com.petlife.life.front.module.file.service.FileRecordService;
import com.petlife.life.front.module.file.service.UploadTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileRecordServiceImpl extends ServiceImpl<FileRecordMapper, FileRecord> implements FileRecordService {

    private final BigFileClient bigFileClient;
    private final UploadTaskService uploadTaskService;

    @Value("${minio.bucket-name}")
    private String bucketName;
    @Override
    public void deleteExpiredFiles() {


        List<FileRecord> fileRecords = baseMapper.selectList(new LambdaQueryWrapper<FileRecord>().eq(FileRecord::getIsMerged, 0).le(FileRecord::getExpiredTime, LocalDateTime.now())
        );
        if (fileRecords.isEmpty()) {
            return;
        }

        fileRecords.forEach(fileRecord -> {
            bigFileClient.cancelMultiPartUpload(bucketName, fileRecord.getFileName(), fileRecord.getUploadId());
            uploadTaskService.remove(new LambdaQueryWrapper<UploadTask>().eq(UploadTask::getUploadId, fileRecord.getUploadId()));
        });

        baseMapper.deleteBatchIds(fileRecords);
    }
}
