package com.petlife.base.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;


/**
 * <p>
 * EmailService
 * </p>
 *
 * @author han
 * @since 2025/7/23
 */
/*
* 邮件服务
* */
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine){
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * 发送验证码邮件
     * @param to 收件人
     * @param code 验证码
     */
    public void sendCodeEmail(String to,String code) throws MessagingException {
        //创建邮件
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message,true);

        //设置邮件内容
        Context context = new Context();
        context.setVariable("code",code);  //验证码
        context.setVariable("ttl",2L);    //验证码有效期
        String content = templateEngine.process("email-template",context);
//        邮件内容
        helper.setFrom("352173371@qq.com");
        helper.setTo(to);
        helper.setSubject("【宠物之家】 邮箱验证码");
        helper.setText(content,true);
    //发送邮件
        mailSender.send(message);
    }

    public void sendEmail(String to ,String content){
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message,true);
            helper.setFrom("352173371@qq.com");
            helper.setTo(to);
            helper.setSubject("【宠物之家】 错误信息");
            helper.setText(content,true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }




}
