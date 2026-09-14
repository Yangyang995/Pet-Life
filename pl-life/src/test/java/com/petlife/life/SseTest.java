package com.petlife.life;

import com.petlife.base.message.manager.SseEmitterManager;
import com.petlife.base.message.service.ISseMessageService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * <p>
 * SseTest
 * </p>
 *
 * @author han
 * @since 2025/12/4
 */
@SpringBootTest
public class SseTest {

    @Resource
    private ISseMessageService sseMessageService;
    @Resource
    private SseEmitterManager sseEmitterManager;


   //测试sse的组播消息发送
   @Test
   public void testSseGroupMessageSend() {
       // 模拟用户在线
//       List<Long> userIds = List.of(8L, 9L, 10L,11L,12L,13L);
//       for( Long userId : userIds ) {
//           SseEmitter emitter = sseEmitterManager.createSseEmitter(String.valueOf(userId));
//           System.out.println("创建在线用户: " + userId);
//       }
//       // 模拟发送广播消息
//       MessageSendFormTwo messageSendForm = new MessageSendFormTwo();
//       messageSendForm.setMessageType(MessageTypeEnum.SYSTEM_NOTICE)
//                      .setMessageTitle("组播测试")
//                      .setMessageContent("这是一条广播消息");


   }




}
