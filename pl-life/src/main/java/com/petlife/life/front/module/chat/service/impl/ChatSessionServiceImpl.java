package com.petlife.life.front.module.chat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.chat.doamin.entity.ChatSession;
import com.petlife.life.front.module.chat.mapper.ChatSessionMapper;
import com.petlife.life.front.module.chat.service.IChatSessionService;
import org.springframework.stereotype.Service;

@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements IChatSessionService {
}
