package com.petlife.life.front.module.file.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.file.domain.entity.UploadTask;
import com.petlife.life.front.module.file.mapper.UploadTaskMapper;
import com.petlife.life.front.module.file.service.UploadTaskService;
import org.springframework.stereotype.Service;

@Service
public class UploadTaskServiceImpl extends ServiceImpl<UploadTaskMapper, UploadTask> implements UploadTaskService {
}
