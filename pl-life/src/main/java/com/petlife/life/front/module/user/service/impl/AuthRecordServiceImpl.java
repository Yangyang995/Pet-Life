package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.user.domain.entity.AuthRecord;
import com.petlife.life.front.module.user.mapper.AuthRecordMapper;
import com.petlife.life.front.module.user.service.IAuthRecordService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class AuthRecordServiceImpl extends ServiceImpl<AuthRecordMapper, AuthRecord> implements IAuthRecordService {
}
