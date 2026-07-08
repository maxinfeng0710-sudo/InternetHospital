package com.zeroy.huamei.hospital.im.service;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.FileUtil;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.im.entity.FileEntity;
import com.zeroy.huamei.hospital.im.entity.IMEntity;
import com.zeroy.huamei.hospital.im.entity.ImageResult;
import com.zeroy.huamei.hospital.im.mapper.IMMapper;
import com.zeroy.huamei.hospital.im.vo.IMMessageVO;
import com.zeroy.huamei.hospital.im.vo.MoreMessageVO;
import com.zeroy.huamei.hospital.messages.entity.ImMessagefile;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IImMessagefileService;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.messages.vo.MessagesVO;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: IM
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */

@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class IMService {

    private final IMMapper imMapper;
    private final IPersonService personService;
    private final IDoctorService zeroyDoctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IMessagesService messagesService;
    private final IImMessagefileService messageFileService;

    @Value(value = "${jeecg.path.upload}")
    private String uploadpath;

    /**
     * 创建聊天对象报文
     *
     * @param info
     * @return
     */
    public Result<?> addFriend(IMEntity info) {
        log.info("addFriend:" + info);
        String result = "";
        if ("1".equals(info.getUserfy())) {
            // 患者。进入房间时没有医生信息， info.friend = null
            Person person = personService.getOne(new LambdaQueryWrapper<Person>().eq(Person::getId, info.getMine()));
            ZeroyDoctor doctor = zeroyDoctorService.getOne(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getId, info.getFriend()));
            result = this.createUserPerson(person, doctor);
        } else {
            // 医生。进入房间更新历史会话。
            Person person = personService.getOne(new LambdaQueryWrapper<Person>().eq(Person::getId, info.getFriend()));
            ZeroyDoctor doctor = zeroyDoctorService.getOne(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getId, info.getMine()));
            result = this.createUserDoctor(doctor, person);

            List<Messages> patientToDoctor = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getFromId, info.getFriend())
                            .eq(Messages::getInterrogationId, info.getWzid())
                            .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SEND)
            );
            if (null != patientToDoctor && patientToDoctor.size() > 0) {
                for (Messages msg : patientToDoctor) {
                    msg.setToId(Long.parseLong(info.getMine()));
                }
                messagesService.updateBatchById(patientToDoctor);
            }

            List<Messages> doctorToPatient = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getToId, info.getFriend())
                            .eq(Messages::getInterrogationId, info.getWzid())
                            .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SELF_SEND)
            );
            if (null != doctorToPatient && doctorToPatient.size() > 0) {
                for (Messages msg : doctorToPatient) {
                    msg.setFromId(Long.parseLong(info.getMine()));
                }
                messagesService.updateBatchById(doctorToPatient);
            }

        }
        log.info("addFriend:" + info + "/" + result);
        return Result.OK(result);
    }

    private String getUserDefaultImage(String image) {
        if (StringUtils.isBlank(image)) {
            return "https://xyim.udeyun.cn/image/user.png";
        } else {
            return image;
        }
    }

    /**
     * 获取患者的聊天对象
     *
     * @param patient
     * @param doctor
     * @return
     */
    private String createUserPerson(Person patient, ZeroyDoctor doctor) {
        JSONObject mine = new JSONObject();
        mine.put("avatar", getUserDefaultImage(patient.getAvatar()));
        mine.put("id", patient.getId().toString());
        mine.put("username", patient.getName());

        JSONObject friend = new JSONObject();
        if (doctor != null) {
            ZeroyUserinfo userInfo = zeroyUserinfoService.getById(doctor.getUserId());
            friend.put("avatar", getUserDefaultImage(doctor.getAvatar()));
            friend.put("id", doctor.getId().toString());
            friend.put("username", doctor.getName());
            friend.put("usex", IdcardUtil.getGenderByIdCard(userInfo.getIdCardDesEncrypt()) == 1 ? "男" : "女");
        }

        JSONObject json = new JSONObject();
        json.put("mine", mine);
        json.put("friend", friend);
        return json.toJSONString();
    }

    /**
     * 获取医生的聊天对象
     *
     * @param patient
     * @param doctor
     * @return
     */
    private String createUserDoctor(ZeroyDoctor doctor, Person patient) {
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        String mine = "{\"avatar\": \"" + getUserDefaultImage(doctor.getAvatar()) + "\", \"id\": \"" + doctor.getId() + "\", \"sign\": \"\",\"username\": \"" + doctor.getName() + "\",\"uloginid\": \"\",\"uage\": \"\",\"usex\": \"" + userinfo.sexStr() + "\",\"openid\": \"\"" + "}";
        String friend = "{\"avatar\": \"" + getUserDefaultImage(patient.getAvatar()) + "\", \"id\": \"" + patient.getId() + "\", \"sign\": \"\",\"username\": \"" + patient.getName() + "\",\"uloginid\": \"\",\"uage\": \"\",\"usex\": \"\",\"openid\": \"" + patient.getWechatId() + "\"}";
        String json = "{\"mine\":" + mine + ", \"friend\": " + friend + "}";
        return json;
    }

    //发送消息
    @Transactional
    public Result<?> sendMessage(IMEntity info) {
        log.info("sendMessage:" + info);
        //String userType = info.getUserType();  //1：患者 2：医生
        Long wzid = info.getMessageObj().getJSONObject("to").getLong("wzid");
        JSONObject back = new JSONObject();
        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getOne(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getId, wzid)
        );
        if (null != info.getMessageObj().get("mine")
                && null != info.getMessageObj().getJSONObject("mine").getString("content")
                && info.getMessageObj().getJSONObject("mine").getString("content").contains("chatCount")) {
            String count = info.getMessageObj().getJSONObject("mine").getString("content").split("-")[1];//累加消息次数

            log.info("sendMessage:" + info + "/" + quoteinterrogation.getChatCount() + "/" + count);

            quoteinterrogation.setChatCount(quoteinterrogation.getChatCount() + Integer.parseInt(count));
            quoteInterrogationService.updateById(quoteinterrogation);

            back = JSONObject.parseObject("{\"mid\": \"\",\"limitcount\": 0}");
        } else {

            Messages messages = new Messages();

            if (null != info.getMessageObj().get("mine")) {
                JSONObject min = info.getMessageObj().getJSONObject("mine");

                messages.setMessages(min.getString("content"));
                messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                messages.setCreateTime(new Date());
                messages.setFromId(min.getLong("id"));
                messages.setToId(info.getMessageObj().getJSONObject("to").getLong("id"));
                messages.setInterrogationId(wzid);
                messages.setType(info.getMsgType());
                if(StringUtils.isNotBlank(info.getUserType())){
                    messages.setUserType(info.getUserType());
                    if(ConstantUtil.MESSAGE_PATIENT_IDENTIFICATION.equals(info.getUserType())){
                        messages.setImChatId("患者通知标识");
                    }else if(ConstantUtil.MESSAGE_DOCTOR_IDENTIFICATION.equals(info.getUserType())){
                        messages.setImChatId("医生通知标识");
                    }
                }
                messagesService.save(messages);

                log.info("sendMessage-save:" + info + "/" + messages);
                // List<Messages> msgs = messagesService.list(
                // 		new LambdaQueryWrapper<Messages>().eq(Messages::getMFromuserid, min.getString("id"))
                // 		.eq(Messages::getMTouserid, info.getMessageObj().getJSONObject("to").getString("id"))
                // 		.eq(Messages::getWzid, wzid)
                // 		.notLike(Messages::getMPostmessages, "miniapp")
                // 		.notLike(Messages::getMPostmessages, "illness")
                // 		.notLike(Messages::getMPostmessages, "img")
                // 		.notLike(Messages::getMPostmessages, "face[") //不包含图片和表情
                // );
                // back = JSONObject.parseObject( "{\"mid\": \""+messages.getMId()+"\",\"limitcount\": "+msgs.size()+"}");
                back = JSONObject.parseObject("{\"mid\": \"" + messages.getId() + "\"}");

                quoteinterrogation.setChatCount(quoteinterrogation.getChatCount() - 1);
                quoteInterrogationService.updateById(quoteinterrogation);

                if (null != info.getMessageObj().get("to")) {
                    JSONObject to = info.getMessageObj().getJSONObject("to");
                    if (to.getLongValue("id") < 0) {
                        // 添加一条消息
                        Messages self = new Messages();
                        self.setMessages(min.getString("content"));
                        self.setStatus(ConstantUtil.MESSAGE_STATUS_SELF_SEND);
                        self.setCreateTime(new Date());
                        self.setFromId(min.getLong("id"));
                        self.setToId(info.getMessageObj().getJSONObject("to").getLong("id"));
                        self.setInterrogationId(wzid);
                        self.setType(info.getMsgType());
                        messagesService.save(self);
                    }
                }
            }

        }
        log.info("sendMessage-back:" + info + "/" + back.toJSONString());
        return Result.OK(back);
    }

    //是否发送消息
    public Result<?> isSendMessage(IMEntity info) {
        log.info("isSendMessage:" + info);
        if (null != info) {
            List<Messages> msgs = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getFromId, info.getFriend())
                            .eq(Messages::getToId, info.getMine())
                            .eq(Messages::getInterrogationId, info.getWzid())
                            .notLike(Messages::getMessages, "miniapp")
                            .notLike(Messages::getMessages, "illness")
                            .notLike(Messages::getMessages, "img")
            );
            log.info("isSendMessage:" + info + "/" + msgs.size());
            return Result.OK(msgs.size() + "");
        }
        return Result.OK("0");
    }

    //是否发送病情描述
    //public Result<?> isSendIllness(IMEntity info) {
    //    log.info("isSendIllness:" + info);
    //    JSONObject back = new JSONObject();
    //    if (null != info) {
    //        List<Messages> msgIll = messagesService.list(
    //                new LambdaQueryWrapper<Messages>()
    //                        .eq(Messages::getToId, info.getFriend())
    //                        .eq(Messages::getFromId, info.getMine())
    //                        .eq(Messages::getInterrogationId, info.getWzid())
    //                        .like(Messages::getMessages, "illness")
    //        );
    //        List<Messages> msgs = messagesService.list(
    //                new LambdaQueryWrapper<Messages>()
    //                        .eq(Messages::getFromId, info.getFriend())
    //                        .eq(Messages::getToId, info.getMine())
    //                        .eq(Messages::getInterrogationId, info.getWzid())
    //                        .notLike(Messages::getMessages, "miniapp")
    //                        .notLike(Messages::getMessages, "illness")
    //                        .notLike(Messages::getMessages, "img")
    //                        .notLike(Messages::getMessages, "face[")
    //        );
    //        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getOne(
    //                new LambdaQueryWrapper<QuoteInterrogation>()
    //                        .eq(QuoteInterrogation::getId, info.getWzid())
    //        );
    //        back.put("illnesscount", msgIll.size());
    //        back.put("limitcount", msgs.size());
    //        back.put("totalcount", quoteinterrogation.getChatCount());
    //    }
    //    log.info("isSendIllness:" + info + "/" + back.toJSONString());
    //    return Result.OK(back);
    //}

    //接收消息时，改变消息状态为1
    public Result<?> updateMsgStatus(Long mid) {
        log.info("updateMsgStatus-updateById:" + mid);
        Messages message = messagesService.getById(mid);
        message.setStatus(ConstantUtil.MESSAGE_STATUS_RECEIVE);
        messagesService.updateById(message);
        return Result.OK("1");
    }

    //获取离线消息
    public Result<?> offlineMessage(IMEntity info) {
        log.info("offlineMessage:" + info);
        List<MessagesVO> answers = new ArrayList<>();
        if (null != info) {
            if ("2".equals(info.getUserfy())) {
                // 医生
                answers = imMapper.getOfflineMessagesFromPatient(info.getFriend(),ConstantUtil.MESSAGE_STATUS_SEND, info.getWzid());
                List<MessagesVO> answersFive = imMapper.getOfflineMessagesFromPatient(info.getFriend(),ConstantUtil.MESSAGE_STATUS_SELF_FIVE, info.getWzid());
                List<MessagesVO> selfSend = imMapper.getOfflineMessagesBySelfFormDoctor(info.getFriend(), ConstantUtil.MESSAGE_STATUS_SELF_SEND, info.getWzid());
                answers.addAll(selfSend);
                answers.addAll(answersFive);
                answers = answers.stream().sorted(Comparator.comparing(MessagesVO::getCreateTime)).collect(Collectors.toList());
            } else {
                // 患者
                answers = imMapper.getOfflineMessagesFromDoctor(info.getFriend(), info.getMine(), ConstantUtil.MESSAGE_STATUS_SEND, info.getWzid());
                List<MessagesVO> answersFive = imMapper.getOfflineMessagesFromPatient(info.getFriend(),ConstantUtil.MESSAGE_STATUS_SELF_FIVE, info.getWzid());
                List<MessagesVO> selfSend = imMapper.getOfflineMessagesBySelfFormPatient(info.getMine(), ConstantUtil.MESSAGE_STATUS_SELF_SEND, info.getWzid());
                answers.addAll(selfSend);
                answers.addAll(answersFive);
                answers = answers.stream().sorted(Comparator.comparing(MessagesVO::getCreateTime)).collect(Collectors.toList());
            }
        }
        return Result.OK(answers);
    }

    //更新离线消息消息状态为2
    public Result<?> updateMessageStatus(IMEntity info) {
        log.info("updateMessageStatus:" + info);
        List<Messages> doctorMsgs = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getFromId, info.getFriend())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SEND)
        );
        if (null != doctorMsgs && doctorMsgs.size() > 0) {
            for (Messages msg : doctorMsgs) {
                msg.setStatus(ConstantUtil.MESSAGE_STATUS_RECEIVE_OFFLINE);
                msg.setToId(Long.parseLong(info.getMine()));
            }
            messagesService.updateBatchById(doctorMsgs);
            log.info("updateMessageStatus:" + info);
        }

        List<Messages> patientMsgs = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getToId, info.getFriend())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SEND)
        );
        if (null != patientMsgs && patientMsgs.size() > 0) {
            for (Messages msg : patientMsgs) {
                msg.setFromId(Long.parseLong(info.getMine()));
            }
            messagesService.updateBatchById(patientMsgs);
            log.info("updateMessageStatus:" + info);
        }

        List<Messages> doctorSelf = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getToId, info.getFriend())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SELF_SEND)
        );
        if (null != doctorSelf && doctorSelf.size() > 0) {
            for (Messages msg : doctorSelf) {
                msg.setStatus(ConstantUtil.MESSAGE_STATUS_SELF_RECEIVE);
                msg.setFromId(Long.parseLong(info.getMine()));
            }
            messagesService.updateBatchById(doctorSelf);
        }

        List<Messages> patientSelf = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getFromId, info.getMine())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SELF_SEND)
        );
        if (null != patientSelf && patientSelf.size() > 0) {
            for (Messages msg : patientSelf) {
                msg.setStatus(ConstantUtil.MESSAGE_STATUS_SELF_RECEIVE);
                msg.setToId(Long.parseLong(info.getFriend()));
            }
            messagesService.updateBatchById(patientSelf);
        }

        List<Messages> doctorMsgsFive = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getFromId, info.getFriend())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SELF_FIVE)
        );
        if (null != doctorMsgsFive && doctorMsgsFive.size() > 0) {
            for (Messages msg : doctorMsgsFive) {
                msg.setStatus(ConstantUtil.MESSAGE_STATUS_RECEIVE_OFFLINE);
                msg.setToId(Long.parseLong(info.getMine()));
            }
            messagesService.updateBatchById(doctorMsgsFive);
            log.info("updatedoctorMsgsFive:" + info);
        }

        List<Messages> patientMsgsFive = messagesService.list(
                new LambdaQueryWrapper<Messages>()
                        .eq(Messages::getToId, info.getFriend())
                        .eq(Messages::getInterrogationId, info.getWzid())
                        .eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_SELF_FIVE)
        );
        if (null != patientMsgsFive && patientMsgsFive.size() > 0) {
            for (Messages msg : patientMsgsFive) {
                msg.setFromId(Long.parseLong(info.getMine()));
            }
            messagesService.updateBatchById(patientMsgsFive);
            log.info("updatepatientMsgsFive:" + info);
        }
        return Result.OK("0");
    }


    public Result<?> deleteMessageById(IMEntity info) {
        log.info("deleteMessageById:" + info);
        if (null != info) {
            Messages messages = messagesService.getOne(new LambdaQueryWrapper<Messages>().eq(Messages::getId, info.getMessageid()).eq(Messages::getInterrogationId, info.getWzid()));
            boolean result = messagesService.removeById(messages);
            log.info("deleteMessageById:" + info + "/" + result);
            return result ? Result.OK("1") : Result.error("0");
        }
        return Result.OK("0");
    }


    public Result<?> updateOverVideo(IMEntity info) {
        log.info("updateOverVideo:" + info);
        if (null != info) {
            Messages messages = messagesService.getOne(new LambdaQueryWrapper<Messages>().eq(Messages::getId, info.getMessageid()));
            messages.setMessages(info.getMsgcontent());
            boolean result = messagesService.updateById(messages);
            log.info("updateOverVideo:" + info + "/" + result);
            return result ? Result.OK("1") : Result.error("0");
        }

        return Result.OK("0");
    }

    //public Result<?> updateTimingByInterrogationID(IMEntity info) {
    //    log.info("updateTimingByInterrogationID:" + info);
    //    if (null != info) {
    //        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getOne(new LambdaQueryWrapper<QuoteInterrogation>().eq(QuoteInterrogation::getInterrogationid, info.getChannel()));
    //        quoteinterrogation.setTiming(info.getTiming());
    //        boolean result = quoteinterrogationService.updateById(quoteinterrogation);
    //        log.info("updateTimingByInterrogationID:" + info + "/" + result);
    //        return result ? Result.OK("1") : Result.error("0");
    //    }
    //
    //    return Result.OK("0");
    //}

    public Result<?> getVideoTime(IMEntity info) {
        return Result.OK(HospitalConfig.videoTimes);
    }

    //public Result<?> getTiming(IMEntity info) {
    //    log.info("getTiming:" + info);
    //    return Result.OK(quoteinterrogationService.list(new LambdaQueryWrapper<QuoteInterrogation>().eq(QuoteInterrogation::getInterrogationid, info.getChannel())));
    //}

    public Result<?> getMessageByWzid(IMEntity info) {
        log.info("getMessageByWzid:" + info);
        return Result.OK(imMapper.getMoreMessageById(info.getWzid()));
    }

    public Result<?> moreMessage(IMEntity info) {
        log.info("moreMessage:" + info);
        List<MoreMessageVO> answers = new ArrayList<>();
        if (null != info) {
            ZeroyDoctor doctor;
            Person person;
            if ("2".equals(info.getUserfy())) {
                doctor = zeroyDoctorService.getById(info.getMine());
                person = personService.getById(info.getFriend());
            } else {
                doctor = zeroyDoctorService.getById(info.getFriend());
                person = personService.getById(info.getMine());
            }
            List<Messages> list1 = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getFromId, info.getMine())
                            .eq(Messages::getToId, info.getFriend())
                            .ne(Messages::getType, 4)
            );
            List<Messages> list2 = messagesService.list(
                    new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getFromId, info.getFriend())
                            .eq(Messages::getToId, info.getMine())
                            .ne(Messages::getType, 4)
            );
            for (Messages messages : list1) {
                MoreMessageVO vo = new MoreMessageVO(messages);
                if (Objects.equals(vo.getFromId(), doctor.getId())) {
                    vo.setName(doctor.getName());
                    vo.setAvatar(doctor.getAvatar());
                } else if(Objects.equals(vo.getFromId(), person.getId())){
                    vo.setName(person.getName());
                    vo.setAvatar(person.getAvatar());
                }
                answers.add(vo);
            }
            for (Messages messages : list2) {
                MoreMessageVO vo = new MoreMessageVO(messages);
                if (Objects.equals(vo.getFromId(), doctor.getId())) {
                    vo.setName(doctor.getName());
                    vo.setAvatar(doctor.getAvatar());
                } else if(Objects.equals(vo.getFromId(), person.getId())){
                    vo.setName(person.getName());
                    vo.setAvatar(person.getAvatar());
                }
                answers.add(vo);
            }
        }
        return Result.OK(answers);
    }


    SimpleDateFormat sd = new SimpleDateFormat("yyyy/MM/dd");

    public ImageResult<?> uploadImg(MultipartHttpServletRequest req) {
        MultipartFile files = req.getFile("file");
        // 判断文件是否为图片
        //String suffix = FileUtil.getExtensionName(files.getOriginalFilename());
        //if (!FileUtil.IMAGE.equals(FileUtil.getFileType(suffix))) {
        //    return ImageResult.error("只能上传图片");
        //}

        try {
            FileEntity back = uploadFile(files);
            ImMessagefile messages = new ImMessagefile();
            messages.setMfId(UUID.randomUUID().toString().replaceAll("-", ""));
            messages.setMfContent(back.getFilePath());
            messages.setGmCreatetime(new Date());
            messageFileService.save(messages);
            // messages
            return ImageResult.OK(back.getFilePath());
        } catch (Exception e) {
            e.printStackTrace();
            return ImageResult.error("上传失败");
        }
    }

    @Deprecated
    public String uploadAudio(String audio, String duration) {
        //MultipartFile files = req.getFile("audio");
        log.info("uploadAudio:" + duration);

        try {
            FileEntity back = uploadAudioFile(audio, duration);
            log.info("uploadAudio:" + back.filePath);
            ImMessagefile messages = new ImMessagefile();
            messages.setMfId(UUID.randomUUID().toString().replaceAll("-", ""));
            messages.setMfContent(audio);
            messages.setGmCreatetime(new Date());
            messageFileService.save(messages);

            String backStr = "audio[" + back.getFilePath() + "||" + (new Double(duration)).intValue() + "]";

            log.info("uploadAudio:" + backStr);

            return backStr;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "上传语音失败";
    }

    private FileEntity uploadFile(MultipartFile files) throws Exception {
        //获取文件名
        String fileName = files.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf("."));
        //重新生成文件名
        fileName = System.currentTimeMillis() + suffixName;
        //添加日期目录
        String format = sd.format(new Date());
        //指定本地文件夹存储图片
        String filePath = uploadpath + File.separator + "uploads" + File.separator + format + File.separator + fileName;
        File folder = new File(uploadpath + File.separator + "uploads" + File.separator + format + File.separator, fileName);
        if (!folder.getParentFile().exists()) {
            folder.getParentFile().mkdirs();
        }
        try {
            String base64 = FileUtil.uploadToBase64(files, filePath);

            FileEntity back = new FileEntity();
            back.setFileBase64(base64);
            back.setFilePath(File.separator + "uploads" + File.separator + format + File.separator + fileName);
            return back;
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw e;
        }
    }

    private FileEntity uploadAudioFile(String files, String duration) throws Exception {
        //获取文件名
        String fileName = System.currentTimeMillis() + "_" + duration + ".mp3";
        //添加日期目录
        String format = sd.format(new Date());
        //指定本地文件夹存储图片
        String filePath = uploadpath + File.separator + "uploads" + File.separator + format + File.separator;
        File folder = new File(uploadpath + File.separator + "uploads" + File.separator + format + File.separator, fileName);
        if (!folder.getParentFile().exists()) {
            folder.getParentFile().mkdirs();
        }
        try {
            FileUtil.bytesToFile(files, filePath, fileName);

            FileEntity back = new FileEntity();
            back.setFileBase64(files);
            back.setFilePath(File.separator + "uploads" + File.separator + format + File.separator + fileName);
            return back;
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw e;
        }
    }

    public List<IMMessageVO> getIMMessagesByOutpatientNumber(String id) {
        return imMapper.getIMMessagesByQuoteId(id);
    }
}
