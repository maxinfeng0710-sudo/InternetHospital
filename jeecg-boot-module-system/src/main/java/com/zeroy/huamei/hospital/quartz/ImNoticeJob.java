package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.RedisKey;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.RedisUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;

/**
 * 定时推送消息 - 医患者双方
 *
 * @author lty
 */
@Slf4j
@Component("imNoticeJob")
@AllArgsConstructor
public class ImNoticeJob {

    private final IQuoteInterrogationService quoteInterrogationService;
    private final IMessagesService messagesService;
    private final RedisUtil redisUtil;
    private final IPersonService personService;
    private final IDoctorService zeroyDoctorService;
    private final IFamilyfilesService familyfilesService;

    /**
     * 定时推送消息 - 医患者双方
     */
    @Scheduled(cron = "0 */2 * * * *")
    public void imNotice() {
        log.info("imNotice开始执行");
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .and(wrapper -> wrapper
                                .eq(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING)
                                .or()
                                .eq(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING)
                        ));

        for (QuoteInterrogation quoteInterrogation : result){
            List<Messages> messagesList = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getStatus,ConstantUtil.MESSAGE_STATUS_SEND)
                            .eq(Messages::getInterrogationId,quoteInterrogation.getId())
                            .and(wrapper -> wrapper
                                    .eq(Messages::getImChatId, "患者通知标识")
                                    .or()
                                    .eq(Messages::getImChatId, "医生通知标识")
                            )
                            .and(wrapper -> wrapper
                                    .eq(Messages::getUserType, ConstantUtil.MESSAGE_PATIENT_IDENTIFICATION)
                                    .or()
                                    .eq(Messages::getUserType, ConstantUtil.MESSAGE_DOCTOR_IDENTIFICATION)
                            ));

            for (Messages messages : messagesList){
                if(ConstantUtil.MESSAGE_DOCTOR_IDENTIFICATION.equals(messages.getUserType())){
                    String personFriend = RedisKey.PERSON_FRIEND + messages.getToId();
                    String str = redisUtil.get(personFriend) + "";
                    log.info("医生IM:医生值 发送订阅消息给患者：{}",str);
                    if (StrUtil.isBlank(str) || "null".equals(str)) {
                        ZeroyDoctor doctor = zeroyDoctorService.getById(messages.getFromId());
                        Person person = personService.getById(messages.getToId());
                        // 发送订阅消息给患者
                        WechatUtils.sendPersonSubscribe(SubscribeType.REMINDERSPERSON, person.getWechatId(), "/pages/im/im?idd=" + quoteInterrogation.getId() + "&id=" + quoteInterrogation.getDoctorId(), doctor.getName());
                        redisUtil.set(personFriend, messages.getToId(), 60 * 30); //30分钟失效
                    }
                }else{
                    String doctorFriend = RedisKey.DOCTOR_FRIEND + messages.getToId();
                    String str = redisUtil.get(doctorFriend) + "";
                    log.info("患者IM:患者 发送订阅消息给医生 :{}",str);
                    if (StrUtil.isBlank(str) || "null".equals(str)) {
                        ZeroyDoctor doctor = zeroyDoctorService.getById(messages.getToId());
                        Familyfiles familyfiles = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
                        // 发送订阅消息给医生
                        String page ="/pages-noshow/remind/remindIM?interrogationId=" + quoteInterrogation.getId()+"&doctorId="+doctor.getId()+"&doctorImType=TZ";
                        WechatUtils.sendPersonSubscribe(SubscribeType.DOCTORPERSON, doctor.getOpenId(), page, familyfiles.getName());
                        redisUtil.set(doctorFriend, messages.getToId(), 60 * 30); //30分钟失效
                    }
                }
                messages.setStatus(ConstantUtil.MESSAGE_STATUS_SELF_FIVE);
                messagesService.updateById(messages);
            }

        }
    }

}
