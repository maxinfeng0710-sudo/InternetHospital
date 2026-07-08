package com.zeroy.huamei.hospital.thirdParty.yifeng.mail;

import com.sun.mail.util.MailSSLSocketFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import javax.activation.DataSource;
import javax.activation.URLDataSource;
import javax.mail.internet.*;
import java.util.Properties;
@Slf4j
public class EmailSender {
    private static final String HOST = "smtphz.qiye.163.com";
    private static final String USERNAME = "haohanzhongkangfapiao@ehealthnow.cn";
    private static final String PASSWORD = "HaoHan!@#..";
    private static final String FROM_NAME = "银川浩瀚众康互联网医院";
    private static final String SUBJECT = "您收到一张药品发票";
    private static final String CONTENT = "尊敬的用户，您好：<br>您申请的数电发票已成功开具，请查阅附件查收";

    /**
     * 发送 HTML 邮件
     * @param recipient 收件人邮箱
     * @param fileUrl   附件的 URL 地址
     */
    public static void sendHtmlMail(String recipient, String fileUrl) {
        JavaMailSenderImpl mailSender = configureMailSender();
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, "utf-8");

            // 设置邮件基本信息
            messageHelper.setFrom(new InternetAddress(MimeUtility.encodeText(FROM_NAME) + " <" + USERNAME + ">"));
            messageHelper.setTo(recipient);
            messageHelper.setSubject(SUBJECT);
            messageHelper.setText(CONTENT, true); // HTML 内容

            // 添加附件
            DataSource dataSource = new URLDataSource(new java.net.URL(fileUrl));
            messageHelper.addAttachment("发票.pdf", dataSource);

            // 发送邮件
            mailSender.send(message);
           log.info("邮件发送成功！收件人：" + recipient);
        } catch (Exception e) {
            log.error("邮件发送失败，收件人：" + recipient);
            e.printStackTrace();
            throw new RuntimeException("邮件发送异常", e);
        }
    }


    public static void sendHtmlMailYaoFangWang(String recipient, String fileUrl) {
        JavaMailSenderImpl mailSender = configureMailSender();
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = new MimeMessageHelper(message, true, "utf-8");

            // 设置邮件基本信息
            messageHelper.setFrom(new InternetAddress(MimeUtility.encodeText(FROM_NAME) + " <" + USERNAME + ">"));
            messageHelper.setTo(recipient);
            messageHelper.setSubject(SUBJECT);
            messageHelper.setText(CONTENT, true); // HTML 内容

            // ========== 核心修改：把附件改成 图片格式 ==========
            DataSource dataSource = new URLDataSource(new java.net.URL(fileUrl));
            // 附件名改为 发票图片.png / 发票图片.jpg
            messageHelper.addAttachment("发票图片.png", dataSource);
            // ===============================================

            // 发送邮件
            mailSender.send(message);
            log.info("邮件发送成功！收件人：" + recipient);
        } catch (Exception e) {
            log.error("邮件发送失败，收件人：" + recipient);
            e.printStackTrace();
            throw new RuntimeException("邮件发送异常", e);
        }
    }

    /**
     * 配置邮件发送器
     * @return JavaMailSenderImpl
     */
    private static JavaMailSenderImpl configureMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(HOST);
        mailSender.setUsername(USERNAME);
        mailSender.setPassword(PASSWORD);
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.timeout", "10000");  // 读取超时 10 秒
        props.put("mail.smtp.connectiontimeout", "10000"); // 连接超时 10 秒
        props.put("mail.smtp.writetimeout", "10000"); // 写超时 10 秒
        try {
            // 启用 SSL
            MailSSLSocketFactory sf = new MailSSLSocketFactory();
            sf.setTrustAllHosts(true);
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.ssl.socketFactory", sf);
        } catch (Exception e) {
            throw new RuntimeException("SSL 配置异常", e);
        }

        mailSender.setJavaMailProperties(props);
        return mailSender;
    }

    public static void main(String[] args) {
        sendHtmlMail("songyingchao@ehealthnow.cn","https://snap.yifengx.com/YFX1326BqMdXsHyu/invoice/2024-12-17/YFSCNH692HdR44r3yMC2/87916910.pdf");
    }
}
