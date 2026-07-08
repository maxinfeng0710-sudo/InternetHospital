package com.zeroy.huamei.hospital.patient.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.RSAUtil;
import com.zeroy.huamei.common.wx.WeChatBizType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.evaluation.service.IZeroyEvaluationService;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyfilesAddDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.familyfiles.vo.FamilyfilesVO;
import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.zeroy.huamei.hospital.focus.service.IZeroyFocusService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionMassService;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.jiuzt.order.query.OrderStatusQuery;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.patient.dto.AutoLoginPatientDTO;
import com.zeroy.huamei.hospital.patient.dto.PatientRegisterDTO;
import com.zeroy.huamei.hospital.patient.service.PatientService;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.patient.validateGroup.RegisterGroup;
import com.zeroy.huamei.hospital.patient.validateGroup.UpdatePwdGroup;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.dto.QuoteInterrogationDTO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.OutpatientPrescriptionVO;
import com.zeroy.huamei.hospital.suggestions.entity.Suggestions;
import com.zeroy.huamei.hospital.suggestions.service.ISuggestionsService;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 患者相关处理接口
 * @author Zeroy
 *
 */
@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@Slf4j
public class PatientController {

	private final PatientService patientService;
	private final IPersonService personService;
	private final IPersonAddressService personAddressService;
	private final IQuoteInterrogationService quoteInterrogationService;
	private final IFamilyfilesService familyfilesService;
	private final ISuggestionsService suggestionsService;
	private final IZeroyFocusService zeroyFocusService;
	private final HealthCommissionMassService healthCommissionMassService;
	private final IZeroyEvaluationService evaluationService;
	private final WeChatPayService weChatPayService;
	private final HuameiOrderServiceImpl huameiOrderService;
	private final YanXiaoYiPersonService yanXiaoYiPersonService;
	@Autowired
	private ISysDictService sysDictService;

	@GetMapping("/checkChannelId")
	public Result<?> addEvaluation(@RequestParam("channelId") String channelId) {
		log.info("channelId检测：{}", channelId);
		channelId = RSAUtil.decrypt(channelId);
		String finalChannelId = channelId;
		List<DictModel> ls = sysDictService.queryDictItemsByCode("channel");
		log.info("互联网医院,{}", JSON.toJSONString(ls));
		boolean channelExists = ls.stream()
				.anyMatch(dictModel -> dictModel.getValue().equals(finalChannelId));
		if (channelExists) {
			return Result.OK();
		} else {
			return Result.error("渠道号异常");
		}

	}

	/**
	 * 用户填写评价
	 * @param apply
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/addEvaluation")
	public Result<?> addEvaluation(ZeroyEvaluation apply, HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		Person p = personService.getByOpenId(wechatId);

		apply.setCreateTime(new Date());
		apply.setPersonId(p.getId());
		evaluationService.save(apply);
		//更新问诊单为已评价
		QuoteInterrogation quo = quoteInterrogationService.getById(apply.getInterrogationId());
		quo.setIsPj(true);
		quoteInterrogationService.updateById(quo);
		healthCommissionMassService.uploadBusinessInfoAfter(quo,apply);
		return Result.OK("操作成功");
	}
	/**
	 * 患者端微信授权登录
	 */
	@PostMapping(value = "/loginByWx")
	public Result<?> loginByWeixin(@RequestBody Person person) {
		return patientService.loginByWeixin(person);
	}

	/**
	 * 患者端APP授权登录
	 */
	@PostMapping(value = "/loginByApp")
	public Result<?> loginByApp(@RequestBody Person person) {
		return patientService.loginByApp(person);
	}


	/**
	 * 患者端地图坐标转换
	 */
	@GetMapping(value = "/geocoderV1")
	public Result<?> geocoderV1(@RequestParam(value = "longitude") String longitude,
			@RequestParam(value = "latitude") String latitude) {
		return patientService.geocoderV1(longitude,latitude);
	}


	/**
	 * 获取手机号
	 */
	@GetMapping(value = "/getPhoneNumber")
	public Result<?> getPhoneNumber(@RequestParam(value = "code") String code) throws Exception {
		return Result.OK(WechatUtils.codeToPhone(code, WeChatBizType.PATIENT));
	}

	/**
	 * 获取openId
	 */
	@GetMapping(value = "/getOpenId")
	public Result<?> getOpenId(@RequestParam(value = "code") String code) throws Exception {
		return Result.OK(WechatUtils.codeToOpenId(code, WeChatBizType.PATIENT));
	}

	/**
	 * 获取Scheme
	 */
	@GetMapping(value = "/getScheme")
	public Result<?> getScheme(@RequestParam(value = "query", required = false) String query,
							   @RequestParam(value = "path", required = false) String path) throws Exception {
		return Result.OK(WechatUtils.generateScheme(query, path, WeChatBizType.PATIENT));
	}


	/**
	 * 获取问诊详情信息
	 * @param id	问诊ID
	 */
	@GetMapping(value = "/getInterrogationDetail")
	public Result<?> getInterrogationDetail(@RequestParam(value = "id")Long id, HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getInterrogationDetail(id, wechatId);
	}

	/**
	 * 获取用户的系统消息
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/getMyHealth")
	public Result<?> getMyHealth(@RequestParam(value = "id")String id,HttpServletRequest req) {
		return patientService.getMyHealth(id);
	}

	/**
	 * 获取用户所有的处方
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/getMyPrescription")
	public Result<?> getMyPrescriptionAllListById(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getMyPrescriptionAllListByWechatId(wechatId);
	}

	/**
	 * 根据处方ID获取订单明细
	 */
	@GetMapping(value = "/getOrderDetail")
	public Result<?> getOrderDetail(@RequestParam("prescriptionId") Long prescriptionId) {
		return Result.OK(patientService.getOrderDetail(prescriptionId));
	}

	/**
	 * 根据处方ID获取订单明细
	 */
	@GetMapping(value = "/getExpressDetail")
	public Result<?> getExpressDetail(@RequestParam("orderId") Long orderId,
									  @RequestParam(value = "waybillCode",required = false) String waybillCode) {
		return Result.OK(patientService.getExpressDetail(orderId, waybillCode));
	}

	/**
	 * 修改订单地址
	 */
	@PostMapping(value = "/changeOrderAddress")
	public Result<?> changeOrderAddress(@RequestBody HuameiOrder order) throws Exception {
		return patientService.changeOrderAddress(order);
	}

	/**
	 * 保存支付金额及订单号
	 */
	@PostMapping(value = "/savePrescriptionOrderInfo")
	public Result<?> savePrescriptionOrderNumber(@Validated @RequestBody JiuztOrder order) {
		return patientService.savePrescriptionOrderNumber(order);
	}

	/**
	 * 获取订单状态
	 */
	@PostMapping(value = "/checkOrderStatus")
	public Result<?> checkOrderStatus(@Validated @RequestBody OrderStatusQuery query) {
		return patientService.checkOrderStatus(query);
	}

	/**
	 * 获取订单详情页链接
	 */
	@GetMapping(value = "/getOrderDetailUrl")
	public Result<?> getOrderDetailUrl(OrderStatusQuery query) {
		return patientService.getOrderDetailUrl(query);
	}

	///**
	// * 获取地址详情
	// * @param req
	// * @return
	// */
	//@GetMapping(value = "/getPharmacys")
	//public Result<?> getPharmacys(@RequestParam(value = "type")String type, HttpServletRequest req) {
	//	return patientService.getPharmacys(type);
	//}


	/**
	 * 获取用户的地址列表
	 */
	@GetMapping(value = "/getMyAddress")
	public Result<?> getMyAddress(@RequestParam(value = "orderId", required = false) Long orderId,
								  HttpServletRequest req) throws Exception {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return Result.OK(huameiOrderService.getMyAddress(orderId, wechatId));
	}

	/**
	 * 保存地址信息
	 * @param apply
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/saveMyAddress")
	public Result<?> addMyAddress(PersonAddress apply, HttpServletRequest req) {
		log.info("患者保存地址信息：{}", JSONObject.toJSONString(apply));
		String wechatId = JwtUtil.getUserNameByToken(req);
		return Result.OK(personAddressService.save(apply, wechatId));
	}

	/**
	 * 删除地址信息
	 */
	@PostMapping(value = "/deleteApply")
	public Result<?> deleteApply(PersonAddress apply) {
		return Result.OK(personAddressService.update(new LambdaUpdateWrapper<PersonAddress>().eq(PersonAddress::getId,apply.getId()).set(PersonAddress::getIsEnabled,false)));
	}

	/**
	 * 保存地址信息
	 * @param apply
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/updateMyAddress")
	public Result<?> updateMyAddress(PersonAddress apply, HttpServletRequest req) {
		if (apply.getId() == null) {
			return Result.error("ID不存在");
		}
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.updateMyAddress(apply, wechatId);
	}

    /**
     * 获取用户的地址列表
     */
    @GetMapping(value = "/getMyAddressDoctor")
    public Result<?> getMyAddressDoctor(@RequestParam(value = "interrogationId", required = false) Long interrogationId,
                                  HttpServletRequest req) throws Exception {
        return Result.OK(huameiOrderService.getMyAddressDoctor(interrogationId));
    }

    /**
     * 保存地址信息
     * @param apply
     * @param req
     * @return
     */
    @PostMapping(value = "/saveMyAddressDoctor")
    public Result<?> addMyAddressDoctor(PersonAddress apply, HttpServletRequest req) {
        log.info("患者(医生)保存地址信息：{}", JSONObject.toJSONString(apply));
        return Result.OK(personAddressService.save(apply));
    }

    /**
     * 删除地址信息
     */
    @PostMapping(value = "/deleteApplyDoctor")
    public Result<?> deleteApplyDoctor(PersonAddress apply) {
        return Result.OK(personAddressService.update(new LambdaUpdateWrapper<PersonAddress>().eq(PersonAddress::getId,apply.getId()).set(PersonAddress::getIsEnabled,false)));
    }

    /**
     * 保存地址信息
     * @param apply
     * @param req
     * @return
     */
    @PostMapping(value = "/updateMyAddressDoctor")
    public Result<?> updateMyAddressDoctor(PersonAddress apply, HttpServletRequest req) {
        if (apply.getId() == null) {
            return Result.error("ID不存在");
        }
        return patientService.updateMyAddressDoctor(apply);
    }

    /**
     * 修改订单地址
     */
    @PostMapping(value = "/changeQuoteAddressDoctor")
    public Result<?> changeQuoteAddressDoctor(@RequestBody QuoteInterrogation quoteInterrogation) {
        return patientService.changeQuoteAddressDoctor(quoteInterrogation);
    }

	/**
	 * 检查医生和患者是否在接诊中
	 */
	@GetMapping(value = "/checkWenZhen")
	public Result<?> checkWenZhen(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		Person person = personService.getByOpenId(wechatId);
		List<Integer> states = new ArrayList<>();
		states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
		states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
		states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
		LambdaQueryWrapper<QuoteInterrogation> wrapper = new LambdaQueryWrapper<QuoteInterrogation>()
				.eq(QuoteInterrogation::getPersonId, person.getId())
				.in(QuoteInterrogation::getInterrogationState, states);
		QuoteInterrogation quoteInterrogation = quoteInterrogationService.getOne(wrapper);

		if (quoteInterrogation == null) {
			return Result.OK();
		}

		Date now = new Date();
		Date begin = quoteInterrogation.getCreateTime();
		Date end = DateUtil.offsetDay(begin, 1);
		if (end.before(now)) {
			if (quoteInterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING) {
				quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE);
				quoteInterrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_REFUND);
				quoteInterrogationService.updateById(quoteInterrogation);
				weChatPayService.refund(quoteInterrogation, person);
				return Result.OK();
			} else if (quoteInterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING) {
				quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
				quoteInterrogationService.updateById(quoteInterrogation);
				quoteInterrogationService.callBackChannel(quoteInterrogation);
				return Result.OK();
			}
		}

		end = DateUtil.offsetMinute(begin, 30);
		if (end.before(now)) {
			if (quoteInterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID) {
				quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL);
				quoteInterrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL);
				quoteInterrogationService.updateById(quoteInterrogation);
			}
			return Result.OK();
		}

		if (quoteInterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID) {
			return Result.error(600, "有未支付的问诊单，请先取消问诊单或前往支付！");
		}
		return Result.error(601,"有问诊中的订单",quoteInterrogation);
	}

	/**
	 * 获取用户的就诊人列表
	 * @param personId
	 * @return
	 */
	@GetMapping(value = "/getPatientsById")
	public Result<?> getPatientsById(@RequestParam("personId") String personId,
									 @RequestParam(value = "isFromBusiness", required = false) Boolean isFromBusiness,
									 @RequestParam(value = "businessUserId", required = false) String businessUserId) {
		LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
				.eq(Familyfiles::getPersonId, personId);
		if (StrUtil.isNotBlank(businessUserId)) {
			wrapper.eq(Familyfiles::getBusinessUserId,businessUserId);
		}
		if (isFromBusiness != null && isFromBusiness) {
			wrapper.isNotNull(Familyfiles::getBusinessPatientId);
		}
		List<Familyfiles> list = familyfilesService.list(wrapper);
		List<FamilyfilesVO> result = new ArrayList<>();
		for(Familyfiles temp : list) {
			FamilyfilesVO vo = new FamilyfilesVO(temp);
			if(StrUtil.isNotBlank(vo.getIdCard())) {
				if (temp.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
					int age = IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(temp.getIdCard()));
					isGuardian(temp, vo, age);
					vo.setAge(age);
				}
			}else if (StrUtil.isNotBlank(vo.getYanxiaoyiUid())){
				List<YanXiaoYiPerson> yanXiaoYiPersonList = yanXiaoYiPersonService.list(
						new LambdaQueryWrapper<YanXiaoYiPerson>()
								.eq(YanXiaoYiPerson::getUId, vo.getYanxiaoyiUid()));
				if (!CollectionUtils.isEmpty(yanXiaoYiPersonList)){
					YanXiaoYiPerson yanXiaoYiPerson = yanXiaoYiPersonList.get(0);
					int age = DateUtil.ageOfNow(yanXiaoYiPerson.getBirthDate());
					isGuardian(temp, vo, age);
					vo.setAge(age);
				}
			}
			result.add(vo);
		}
		return Result.OK(result);
	}

	private void isGuardian(Familyfiles temp, FamilyfilesVO vo, int age) {
		if (age <= 18 && StrUtil.isBlank(temp.getSupervisionIdCard())) { //小于18 无监护人
			vo.setAgeStatus("0");
		} else if (age <= 18 && StrUtil.isNotBlank(temp.getSupervisionIdCard())) { //小于18 有监护人
			vo.setAgeStatus("2");
		} else {
			vo.setAgeStatus("1");
		}
	}

	/**
	 * 获取就诊人详情
	 */
	@GetMapping(value = "/getPatientInfosById")
	public Result<?> getPatientInfosById(@RequestParam(value = "familyfilesId")Long familyfilesId) {
		return patientService.getPatientInfosById(familyfilesId);
	}

	/**
	 * 就诊人分页列表查询
	 *
	 * @param familyfiles
	 * @param pageNo
	 * @param pageSize
	 * @return
	 */
	@AutoLog(value = "就诊人分页列表查询")
	@ApiOperation(value="就诊人分页列表查询", notes="就诊人分页列表查询")
	@GetMapping(value = "/patientList")
	public Result<?> queryPageList(Familyfiles familyfiles,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		Page<Familyfiles> page = new Page<>(pageNo, pageSize);
		IPage<FamilyfilesVO> pageList = patientService.newPage(familyfiles,page);
		return Result.OK(pageList);
	}

	/**
	 * 保存就诊人信息
	 */
	@PostMapping(value = "/addFamily")
	public Result<?> addFamily(FamilyfilesAddDTO dto, HttpServletRequest req) {
		log.info("addFamily:{}", dto);
		int age;
		if (dto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
			age = IdcardUtil.getAgeByIdCard(dto.getIdCard());
		} else {
			age = DateUtil.ageOfNow(dto.getBirthday());
		}
		if(age < 6 && (StrUtil.isBlank(dto.getSupervisionIdCard()) || StrUtil.isBlank(dto.getSupervisionName()) || StrUtil.isBlank(dto.getSupervisionPhone()))){
			return Result.error(410,"请填写监护人信息");
		}
		String wechatId = JwtUtil.getUserNameByToken(req);
		familyfilesService.addFamily(dto, wechatId);
		return Result.OK("保存成功");
	}

	/**
	 * 修改就诊人信息
	 */
	@PostMapping(value = "/updateFamily")
	public Result<?> updateFamily(Familyfiles dto) {
		log.info("updateFamily:{}", dto);
		Familyfiles familyfiles = new Familyfiles(dto);
		log.info("updateFamily1:{}",dto);
		familyfilesService.updateById(familyfiles);
		return Result.OK("添加成功");
	}

	/**
	 * 发起问诊，2023.07.03版
	 */
	@PostMapping(value = "/outpatientPrescription")
	public Result<?> outpatientPrescription(@RequestBody @Validated OutpatientPrescriptionVO vo) throws Exception {
		return patientService.outpatientPrescription(vo);
	}
    /**
	 * 发起问诊，数维康渠道发起问诊
	 */
	@PostMapping(value = "/shuWeiKangOutpatientPrescription")
	public Result<?> shuWeiKangOutpatientPrescription(@RequestBody @Validated OutpatientPrescriptionVO vo) throws Exception {
		return patientService.shuWeiKangOutpatientPrescription(vo);
	}

	/**
	 * 填写问诊单
	 * @param info
	 * @return
	 */
	@PostMapping(value = "/addQuoteInterrogation")
	public Result<?> addQuoteInterrogation(@RequestBody QuoteInterrogationDTO info) {
		int ongoingCountUtmost = 3;
		List<DictModel> ls = sysDictService.queryDictItemsByCode("ongoing_count");
		if(ls.size() > 0){
			DictModel dictModel = ls.get(0);
			ongoingCountUtmost = Integer.parseInt(dictModel.getValue());
		}
		info.setOngoingCountUtmost(ongoingCountUtmost);
		return patientService.addQuoteInterrogation(info);
	}

	/**
	 * 取消支付
	 */
	@PostMapping(value = "/cancelQuoteInterrogationPay")
	public Result<?> cancelQuoteInterrogationPay(@RequestBody QuoteInterrogation info) {
		return patientService.cancelQuoteInterrogationPay(info);
	}

	@GetMapping(value = "/getQuoteInterrogation")
	public Result<?> getQuoteInterrogation(@RequestParam(value = "id") Long id) {
		return patientService.getQuoteInterrogation(id);
	}

	/**
	 * 获取就诊类型
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/getTypeByInterrogationId")
	public Result<?> getTypeByInterrogationId(@RequestParam(value = "id")Long id) {
		return patientService.getTypeByInterrogationId(id);
	}

	/**
	 * 获取用户健康档案数据
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/getHealthDataById")
	public Result<?> getHealthDataById(@RequestParam(value = "id")String id) {
		return patientService.getHealthDataById(id);
	}

	/**
	 * 获取病历列表
	 * @param id
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/getPatientMedicalRecordsListByPersonId")
	public Result<?> getPatientMedicalRecordsListByPersonId(@RequestParam(value = "id")String id, String type, HttpServletRequest req) {
		return patientService.getPatientMedicalRecordsListByPersonId(id);
	}

	/**
	 * 待支付订单
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/getInquireUnpaid")
	public Result<?> getInquireUnpaid(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getInquireUnpaidByWechatId(wechatId);
	}

	@GetMapping(value = "/getInquireNoReceiveById")
	public Result<?> getInquireNoReceiveById(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getInquiryNoReceiveByWechatId(wechatId);
	}

	//问诊中
	@GetMapping(value = "/getInquireOnGoing")
	public Result<?> getInquireOnGoing(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getInquireOnGoing(wechatId);
	}

	//取消问诊
	@PostMapping(value = "/deleteInquireById")
	public Result<?> deleteInquireById(@RequestParam(value = "id") Long id, HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.deleteInquireById(wechatId, id);
	}

	/**
	 * 获取用户的问诊单列表
	 */
	@RequestMapping("/getMyInquiries")
	public Result<?> getMyInquiries(HttpServletRequest req){
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getMyInquiries(wechatId);
	}

	/**
	 * 用户填写建议
	 * @param apply
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/addSuggest")
	public Result<?> addSuggest(Suggestions apply, HttpServletRequest req) {
		apply.setCreattime(new Date());

		return Result.OK(suggestionsService.save(apply));
	}

	/**
	 * 修改监护人信息
	 * @param id
	 * @param idcardno
	 * @param name
	 * @param phone
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/updateSupervision")
	public Result<?> updateSupervision(@RequestParam(value = "id")String id, @RequestParam(value = "idcardno")String idcardno
			, @RequestParam(value = "name")String name, @RequestParam(value = "phone")String phone, HttpServletRequest req) {
		Familyfiles file = familyfilesService.getById(id);
		if(null==file) {
			Result.error("参数错误");
		}

		file.setSupervisionIdCard(idcardno);
		file.setSupervisionName(name);
		file.setSupervisionPhone(phone);

		return Result.OK(familyfilesService.updateById(file));
	}


	@PostMapping(value = "/addFocus")
	public Result<?> addFocus(@RequestParam(value = "id")Long id, @RequestParam(value = "doctorId")Long doctorId,
							  @RequestParam(value = "type")String type, HttpServletRequest req) {

		if (id == null || doctorId == null) {
			Result.error("参数错误");
		}
		List<ZeroyFocus> file = zeroyFocusService.list(new LambdaQueryWrapper<ZeroyFocus>().eq(ZeroyFocus::getDoctorId, doctorId).eq(ZeroyFocus::getPersonHealthId, id));
		if(null!=file && file.size()>0) {
			if("2".equals(type)) { //取关
				zeroyFocusService.removeById(file.get(0).getId());
				return Result.OK("取消关注");
			}
		}
		if("1".equals(type)) { //关注
			ZeroyFocus focus= new ZeroyFocus();
			focus.setDoctorId(doctorId);
			focus.setPersonHealthId(id);
			focus.setCreateTime(new Date());
			zeroyFocusService.save(focus);
		}

		return Result.OK("操作成功");
	}

	@PostMapping(value = "/patientRegister")
	public Result<?> patientRegister(@RequestBody @Validated(RegisterGroup.class) PatientRegisterDTO patient) {
		return patientService.patientRegister(patient);
	}

	/**
	 * 修改患者的登录密码
	 */
	@PostMapping("/updatePatientPwd")
	public Result<?> updatePatientPwd(@RequestBody @Validated(UpdatePwdGroup.class) PatientRegisterDTO patient){
		return patientService.updatePatientPwd(patient);
	}

	/**
	 * 患者注册时发短信验证码
	 * @param hospitalId
	 * @param phone
	 * @return
	 */
	@RequestMapping("/regSendSMS")
	public Result<?> regSendSMS(String hospitalId, String phone){
		String back = patientService.regSendSMS(hospitalId, phone);
		if(!"ok".equals(back)) {
			return Result.error( back);
		}
		return Result.OK("发送成功");
	}

	//问诊中
	@GetMapping(value = "/getMyDoctor")
	public Result<?> getMyDoctor(HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return patientService.getMyDoctorByWechatId(wechatId);
	}

	@PostMapping(value = "/autoLogin")
	public Result<?> autoLogin(@RequestBody @Validated AutoLoginPatientDTO patient, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			throw new javax.validation.ValidationException(bindingResult.getFieldError().getDefaultMessage());
		}
		return patientService.autoLogin(patient);
	}

	// 获取用户的提问列表
	@GetMapping(value = "/listQuestion")
	public Result<?> listQuestion(@RequestParam(value = "page", defaultValue = "1") Integer page,
								  @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize,
								  HttpServletRequest req) {
		String wechatId = JwtUtil.getUserNameByToken(req);
		return Result.OK(patientService.listQuestion(wechatId, page, pageSize));
	}

	/**
	 * 修改订单地址
	 */
	@PostMapping(value = "/changeQuoteAddress")
	public Result<?> changeQuoteAddress(@RequestBody QuoteInterrogation quoteInterrogation) {
		return patientService.changeQuoteAddress(quoteInterrogation);
	}

	@GetMapping("/getJumpCustomerService")
	public Result<?> getJumpCustomerService(@RequestParam(value = "prescriptionID") String prescriptionID) throws UnsupportedEncodingException {
		return patientService.getJumpCustomerService(prescriptionID);
	}


}
