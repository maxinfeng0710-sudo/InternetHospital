package com.zeroy.huamei.hospital.im.controller;

import cn.hutool.core.util.HashUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.RedisKey;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.common.service.QuoteInterrogationService;
import com.zeroy.huamei.hospital.doctor.entity.DoctorCommonPhrases;
import com.zeroy.huamei.hospital.doctor.service.DoctorCommonPhrasesService;
import com.zeroy.huamei.hospital.im.dto.RoomDTO;
import com.zeroy.huamei.hospital.im.entity.IMEntity;
import com.zeroy.huamei.hospital.im.entity.ImageResult;
import com.zeroy.huamei.hospital.im.entity.Summary;
import com.zeroy.huamei.hospital.im.service.IMService;
import com.zeroy.huamei.hospital.im.vo.IMMessageVO;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.patient.service.PatientService;
import com.zeroy.huamei.hospital.quoteinterrogation.bo.ConsultationDelayBO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.ConsultationDelay;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IConsultationDelayService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.ConsultationDelayVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.message.websocket.WebSocket;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Description: IM
 * @Author: zeroy-cloud
 * @Date:   2022-07-04
 * @Version: V1.0
 */
@RestController
@RequestMapping("/imApi")
@RequiredArgsConstructor
@Slf4j
public class IMController {
	private final IMService imService;
	private final IQuoteInterrogationService quoteInterrogationService;
	private final IMessagesService messagesService;
	private final RedisUtil redisUtil;
	private final WebSocket webSocket;
	private final DoctorCommonPhrasesService doctorCommonPhrasesService;
	private final IDoctorService zeroyDoctorService;
	private final IZeroyUserinfoService zeroyUserinfoService;
	private final IConsultationDelayService iConsultationDelayService;
	private final QuoteInterrogationService quoteinterrogationService;
	private final PatientService patientService;

	@PostMapping(value = "/deleteInquireById")
	public Result<?> deleteInquireById(ConsultationDelayVO consultationDelay) {
		return patientService.deleteIMInquireById(Long.valueOf(consultationDelay.getQuoteInterrogationId()));
	}
	/**
	 * 聊天添加好友
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/addFriend")
	public Result<?> addFriend(IMEntity info) {
		return imService.addFriend(info);
	}

	/**
	 * 是否发送消息
	 */
	@PostMapping(value = "/isSendMessage")
	public Result<?> isSendMessage(IMEntity info) {
		return imService.isSendMessage(info);
	}

	/**
	 * 是否发送病情描述
	 */
	//@PostMapping(value = "/isSendIllness")
	//public Result<?> isSendIllness(IMEntity info) {
	//	return imService.isSendIllness(info);
	//}

	/**
	 * 接收消息时，改变消息状态为1
	 */
	@PostMapping(value = "/updateMsgStatus/{mid}")
	public Result<?> updateMsgStatus(@PathVariable Long mid) {
		return imService.updateMsgStatus(mid);
	}

	/**
	 * 获取离线消息
	 */
	@PostMapping(value = "/offlineMessage")
	public Result<?> offlineMessage(IMEntity info) {
		return imService.offlineMessage(info);
	}
	/**
	 * 更新离线消息消息状态为2
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/updateMessageStatus")
	public Result<?> updateMessageStatus(IMEntity info) {
		return imService.updateMessageStatus(info);
	}


	/**
	 * 根据处方ID获取订单明细
	 */
	@GetMapping(value = "/getOrderDetail")
	public Result<?> getOrderDetail(@RequestParam("prescriptionId") Long prescriptionId) {
		return Result.OK(patientService.getOrderDetailIM(prescriptionId));
	}

    /**
     * 根据处方ID获取订单明细
     */
    @GetMapping(value = "/getMedicalPic")
    public Result<?> getMedicalPic(@RequestParam("interrogationId") String interrogationId) {
        return Result.OK(patientService.getMedicalPic(interrogationId));
    }

	/**
	 * 发送消息
	 */
	@PostMapping(value = "/sendMessage")
	public Result<?> sendMessage(IMEntity info) {
		return imService.sendMessage(info);
	}

	/**
	 * JD开方前置校验
	 */
	@PostMapping(value = "/squareRootJDInterrogation")
	public Result<?> squareRootJDInterrogation(IMEntity imEntity){
		if (imEntity.getWzid() == null) {
			return Result.error("缺少必要参数");
		}
		return quoteinterrogationService.squareRootJDInterrogation(Long.valueOf(imEntity.getWzid()));
	}

	/**
	 * 发送消息
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/moreMessage")
	public Result<?> moreMessage(IMEntity info) {
		return imService.moreMessage(info);
	}

	/**
	 * 获取问诊消息
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/getMessageByWzid")
	public Result<?> getMessageByWzid(IMEntity info) {
		return imService.getMessageByWzid(info);
	}

	///**
	// * 发送消息
	// * @param info
	// * @param req
	// * @return
	// */
	//@PostMapping(value = "/getTiming")
	//public Result<?> getTiming(IMEntity info, HttpServletRequest req) {
	//	return imService.getTiming(info);
	//}

	/**
	 * 获取获取聊天时长配置
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/getVideoTime")
	public Result<?> getVideoTime(IMEntity info) {
		return imService.getVideoTime(info);
	}

	///**
	// * 更改聊天时长
	// * @param info
	// * @param req
	// * @return
	// */
	//@PostMapping(value = "/updateTimingByInterrogationID")
	//public Result<?> updateTimingByInterrogationID(IMEntity info, HttpServletRequest req) {
	//	return imService.updateTimingByInterrogationID(info);
	//}

	/**
	 * 更改视频聊天状态
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/updateOverVideo")
	public Result<?> updateOverVideo(IMEntity info) {
		return imService.updateOverVideo(info);
	}

	/**
	 * 删除消息
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/deleteMessageById")
	public Result<?> deleteMessageById(IMEntity info) {
		return imService.deleteMessageById(info);
	}

	@RequestMapping("/uploadImage")
	public ImageResult<?> uploadImg(MultipartHttpServletRequest req){
		return imService.uploadImg(req);
	}

	@Deprecated
	@RequestMapping("/uploadAudio")
	public String uploadAudio(String audio, String duration){
		return imService.uploadAudio(audio, duration);
	}

	 /**
	  * 保存问诊小结
	  * @param summary
	  * @return
	  */
	 @PostMapping(value = "/saveSummary")
	 public Result<?> saveSummary(@RequestBody @Validated Summary summary, BindingResult bindingResult) {
		 if (bindingResult.hasErrors()) {
			 throw new ValidationException(bindingResult.getFieldError().getDefaultMessage());
		 }
		 quoteInterrogationService.saveSummary(summary);
		 return Result.OK();
	 }

	/**
	 * 获取聊天记录
     *
	 * @param id 问诊ID
	 * @return
	 */
	@GetMapping(value = "/getMessages/{id}")
	public Result<List<IMMessageVO>> getMessages(@PathVariable("id") String id) {
		log.info("getMessages:" + id);
        List<IMMessageVO> list = imService.getIMMessagesByOutpatientNumber(id);
        return Result.OK(list);
	}

	@PostMapping("/doctorIn")
	public Result<?> doctorIn(@RequestBody @Validated RoomDTO room){
		log.info("doctorIn:{}", room);
		JSONObject userInRoom = new JSONObject();

		JSONObject doctor = new JSONObject();
		doctor.put("id", room.getDoctorId());
		doctor.put("isIn", true);
		userInRoom.put("doctor", doctor);

		JSONObject patient = new JSONObject();
		patient.put("id", room.getPatientId());
		patient.put("isIn", false);
		userInRoom.put("patient", patient);

		redisUtil.set(room.getRoomId().toString(), userInRoom, 20);
		return Result.OK();
	}

	@PostMapping("/doctorOut")
	public Result<?> doctorOut(@RequestBody @Validated RoomDTO room){
		log.info("doctorOut:{}", room);
		Object userInRoom = redisUtil.get(room.getRoomId().toString());
		if (userInRoom == null) {
			return Result.OK();
		}
		JSONObject userInRoomArray = (JSONObject) userInRoom;
		JSONObject patient = userInRoomArray.getJSONObject("patient");

		// 如果患者在房间内，需要结束混流
		if (patient.getBoolean("isIn")) {
			boolean decode = TencentApiUtil.StopMCUMixTranscode(room.getRoomId());
		}
		// 给患者端发送消息提醒
		JSONObject notice = new JSONObject();
		notice.put("type","doctorOut");
		notice.put("msg","医生退出视频房间");
		webSocket.sendMessageToUser(room.getInterrogationId() + patient.getString("id"), notice.toJSONString());

		// 删除缓存
		redisUtil.del(room.getRoomId().toString());
		return Result.OK();
	}

	@PostMapping("/doctorAlive")
	public Result<?> doctorAlive(@RequestBody @Validated RoomDTO room){
		log.info("doctorAlive:{}", room);
		Object userInRoom = redisUtil.get(room.getRoomId().toString());
		if (userInRoom == null) {
			return Result.OK();
		}
		JSONObject userInRoomArray = (JSONObject) userInRoom;
		JSONObject doctor = userInRoomArray.getJSONObject("doctor");
		doctor.put("isIn", true);
		redisUtil.set(room.getRoomId().toString(), userInRoom, 20);
		return Result.OK();
	}

	@PostMapping("/patientIn")
	public Result<?> patientIn(@RequestBody @Validated RoomDTO room){
		log.info("patientIn:{}", room);
		Object userInRoom = redisUtil.get(room.getRoomId().toString());
		if (userInRoom == null) {
			return Result.error("房间不存在");
		}
		// 开始混流
		QuoteInterrogation interrogation = quoteInterrogationService.getById(room.getInterrogationId());
		// 在消息表里添加一条视频文件记录
		Messages messages = new Messages(interrogation);
		messagesService.save(messages);

		log.info("startTranscode : " + ",roomId:" + room.getRoomId());
		boolean decode = TencentApiUtil.StartMCUMixTranscode(room.getRoomId(), messages.getId());
		log.info("startTranscode : " + decode);

		JSONObject userInRoomArray = (JSONObject) userInRoom;
		JSONObject patient = userInRoomArray.getJSONObject("patient");
		patient.put("isIn", true);
		redisUtil.set(room.getRoomId().toString(), userInRoom, 20);
		return Result.OK();
	}

	@PostMapping("/patientOut")
	public Result<?> patientOut(@RequestBody @Validated RoomDTO room){
		log.info("patientOut:{}", room);
		Object userInRoom = redisUtil.get(room.getRoomId().toString());
		if (userInRoom == null) {
			return Result.OK();
		}
		JSONObject userInRoomArray = (JSONObject) userInRoom;
		JSONObject doctor = userInRoomArray.getJSONObject("doctor");

		// 如果医生在房间内，需要结束混流
		if (doctor.getBoolean("isIn")) {
			log.info("stopTranscode : " + ",roomId:" + room.getRoomId());
			boolean decode = TencentApiUtil.StopMCUMixTranscode(room.getRoomId());
			log.info("stopTranscode : " + decode);
		}
		// 给医生端发送消息提醒
		JSONObject notice = new JSONObject();
		notice.put("type","patientOut");
		notice.put("msg","患者退出视频房间");
		webSocket.sendMessageToUser(room.getInterrogationId() + doctor.getString("id"), notice.toJSONString());

		// 删除房间缓存
		redisUtil.del(room.getRoomId().toString());
		return Result.OK();
	}

	@PostMapping("/patientAlive")
	public Result<?> patientAlive(@RequestBody @Validated RoomDTO room){
		log.info("patientAlive:{}", room);
		Object userInRoom = redisUtil.get(room.getRoomId().toString());
		if (userInRoom == null) {
			return Result.OK();
		}
		JSONObject userInRoomArray = (JSONObject) userInRoom;
		JSONObject patient = userInRoomArray.getJSONObject("patient");
		patient.put("isIn", true);
		redisUtil.set(room.getRoomId().toString(), userInRoom, 20);
		return Result.OK();
	}

	@GetMapping("/roomId/{interrogationId}")
	public Result<?> patientAlive(@PathVariable("interrogationId") Long interrogationId){
		if (redisUtil.hasKey(RedisKey.ROOM_KEY + interrogationId)) {
			return Result.OK(redisUtil.get(RedisKey.ROOM_KEY + interrogationId));
		}
		int random = HashUtil.identityHashCode(interrogationId);
		redisUtil.set(RedisKey.ROOM_KEY + interrogationId, random, 86400);
		return Result.OK(random);
	}

	/**
	 * 获取医生常用语
	 *
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/getDoctorCommonPhrases")
	public Result<?> getDoctorDetails(HttpServletRequest req) {
		String phone = JwtUtil.getUserNameByToken(req);
		ZeroyDoctor zeroyDoctor = zeroyDoctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
		if(zeroyDoctor == null){
			return Result.error("常用语异常！");
		}
		LambdaQueryWrapper<DoctorCommonPhrases> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(DoctorCommonPhrases::getDoctorId, zeroyDoctor.getId());
		lambdaQueryWrapper.eq(DoctorCommonPhrases::getStatue, ConstantUtil.DOCTOR_COMMON_PHRASES_STATUE_1);
		lambdaQueryWrapper.orderByAsc(DoctorCommonPhrases::getSort);
		List<DoctorCommonPhrases> commonPhrasesList= doctorCommonPhrasesService.list(lambdaQueryWrapper);
		return Result.OK(commonPhrasesList);
	}

	/**
	 * 修改/添加 医生常用语
	 * @param doctorCommonPhrases
	 * @return
	 */
	@PostMapping(value = "/updateDoctorCommonPhrases")
	public Result<?> updateDoctorCommonPhrases(DoctorCommonPhrases doctorCommonPhrases,HttpServletRequest req) {
		String phone = JwtUtil.getUserNameByToken(req);
		ZeroyDoctor zeroyDoctor = zeroyDoctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
		if(zeroyDoctor == null){
			return Result.error("常用语异常！");
		}
		if(doctorCommonPhrases.getId() == null){
			LambdaQueryWrapper<DoctorCommonPhrases> lambdaQueryWrapper = new LambdaQueryWrapper<>();
			lambdaQueryWrapper.eq(DoctorCommonPhrases::getDoctorId, zeroyDoctor.getId());
			lambdaQueryWrapper.eq(DoctorCommonPhrases::getStatue, ConstantUtil.DOCTOR_COMMON_PHRASES_STATUE_1);
			List<DoctorCommonPhrases> commonPhrasesList= doctorCommonPhrasesService.list(lambdaQueryWrapper);
			if(commonPhrasesList.size() >= 20){
				return Result.error("常用语最多只能添加二十条。");
			}
			doctorCommonPhrases.setCreateTime(new Date());
			doctorCommonPhrases.setDoctorId(String.valueOf(zeroyDoctor.getId()));
			doctorCommonPhrasesService.save(doctorCommonPhrases);
			return Result.OK("常用语添加成功！", doctorCommonPhrases);
		} else {
			doctorCommonPhrases.setUpdateTime(new Date());
			doctorCommonPhrasesService.updateById(doctorCommonPhrases);
			return Result.OK("常用语修改成功！", doctorCommonPhrases);
		}
	}

	/**
	 * 修改 医生常用语-顺序
	 * @param doctorCommonPhrasesList
	 * @return
	 */
	@PostMapping(value = "/updateDoctorCommonPhrasesSort")
	public Result<?> updateDoctorCommonPhrasesSort(@RequestBody List<DoctorCommonPhrases> doctorCommonPhrasesList,HttpServletRequest req) {
		AtomicInteger index = new AtomicInteger(1);
		doctorCommonPhrasesList.forEach(doctorCommonPhrases -> {
			doctorCommonPhrases.setUpdateTime(new Date());
			doctorCommonPhrases.setSort(index.getAndIncrement());
			doctorCommonPhrasesService.updateById(doctorCommonPhrases);
		});
		return Result.OK(doctorCommonPhrasesList);
	}

	/**
	 * 患者咨询延期查询
	 *
	 * @param consultationDelay
	 * @return
	 */
	@PostMapping(value = "/consultationDelayList")
	public Result<?> consultationDelayList(ConsultationDelayVO consultationDelay) {
		ConsultationDelayBO consultationDelayBO = new ConsultationDelayBO();
		List<ConsultationDelay> consultationDelayList =iConsultationDelayService.list(new LambdaQueryWrapper<ConsultationDelay>().eq(ConsultationDelay::getQuoteInterrogationId, consultationDelay.getQuoteInterrogationId()));
		if(consultationDelayList.size() > 0){
			int totalDuration = consultationDelayList.stream()
					.mapToInt(ConsultationDelay::getDuration)
					.sum();
			consultationDelayBO.setDuration(totalDuration);
			consultationDelayBO.setDurationCount(2 - consultationDelayList.size());
		} else {
			consultationDelayBO.setDurationCount(2);
			consultationDelayBO.setDuration(0);
		}
		if(consultationDelayBO.getDurationCount() == 0){
			consultationDelayBO.setDurationBoolean(false);
		} else {
			consultationDelayBO.setDurationBoolean(true);
		}
		return Result.OK(consultationDelayBO);
	}

	/**
	 *  患者咨询延期添加
	 *
	 * @param consultationDelay
	 * @return
	 */
	@PostMapping(value = "/consultationDelayAdd")
	public Result<?> consultationDelayAdd(ConsultationDelay consultationDelay) {
		try {
			List<ConsultationDelay> consultationDelayList =iConsultationDelayService.list(new LambdaQueryWrapper<ConsultationDelay>().eq(ConsultationDelay::getQuoteInterrogationId, consultationDelay.getQuoteInterrogationId()));
			if(consultationDelayList.size() > 2){
				return Result.error("问诊延期已达到最大值");
			}
			consultationDelay.setCreateTime(new Date());
			iConsultationDelayService.save(consultationDelay);
		} catch (Exception e) {
			e.printStackTrace();
			return Result.error(e.getMessage());
		}
		return Result.OK("添加成功！");
	}

	@GetMapping("/accessPage")
	public Result<?> accessPage(
			@RequestParam String token,
			@RequestHeader(value = "X-Client-ID", required = false) String clientId) {
		log.info("防分享验证：{},{}",token,clientId);
		String key = "jdtoken:" + token;
		Object storedValue = redisUtil.get(key);
		// 1. 检查Token是否存在
		if (storedValue == null) {
			return Result.error("链接已过期或无效！");
		}
		// 2. 首次访问（pending状态）
		String str = String.valueOf(storedValue);
		if ("pending".equals(str)) {
			if (clientId == null || clientId.isEmpty()) {
				return Result.error("缺少客户端标识！");
			}
			// 绑定clientId，设置1小时有效期
			redisUtil.setHOURS(key, clientId, 12);
			return Result.OK("首次访问成功，链接已绑定此设备！");
		}

		// 3. 非首次访问，校验clientId一致性
		if (!storedValue.equals(clientId)) {
			return Result.error("链接已在其它设备打开，无法访问！");
		}
		// 4. 校验通过
		return Result.OK("欢迎访问页面");
	}
}
