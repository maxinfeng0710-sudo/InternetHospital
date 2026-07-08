package com.zeroy.huamei.hospital.doctor.controller;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.hospital.doctor.dto.DoctorBaseDTO;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterFileService;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterVO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.UserRegisterDTO;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyOrganization.vo.ZeroyOrganizationVO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/doctorRegister")
@Slf4j
@RequiredArgsConstructor
public class DoctorRegisterController extends JeecgController<DoctorRegister, IDoctorRegisterService> {

    private final IDoctorRegisterService service;
    private final IDoctorRegisterFileService fileService;
    private final IZeroyOrganizationService organizationService;
    private final CAClient caClient;
    private final IZeroyUserinfoService iZeroyUserinfoService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "分页列表查询")
    @ApiOperation(value="分页列表查询", notes="分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        Page<DoctorRegisterPageVO> page = new Page<>(pageNo, pageSize);
        IPage<DoctorRegisterPageVO> pageList = service.queryPageList(page);
        return Result.OK(pageList);
    }

    //sendTextMessageStatue 发送短信 0不发送 1发送
    @PutMapping(value = "/apply/{id}/{type}/{reasonRejection}/{sendTextMessageStatue}")
    public Result<?> saveBase(@PathVariable("id") Long id,
                              @PathVariable("type") String type,
                              @PathVariable("reasonRejection") String reasonRejection,
                              @PathVariable("sendTextMessageStatue") Integer sendTextMessageStatue) throws UnsupportedEncodingException {
        DoctorRegister register = service.getById(id);
        if (register == null) {
            return Result.error("接口调用失败！");
        }
        if ("pass".equals(type)) {
            register.setState(DoctorRegister.STATE_PASS);
            service.updateById(register);
            if(sendTextMessageStatue == 1){
               ChuanglanUtil.sendSMSByPhone("您提交的备案资料审核已通过，请登录医生端查看信息", register.getPhone());
            }
            ZeroyUserinfo zeroyUserinfo = iZeroyUserinfoService.getByUserAccount(register.getPhone());
            //注册
            String phone = AesEncryptUtil.desEncrypt(zeroyUserinfo.getTelephone());
            String idCard = AesEncryptUtil.desEncrypt(zeroyUserinfo.getIdCard());
            UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
            userRegisterDTO.setUserName(zeroyUserinfo.getUserName());
            userRegisterDTO.setId(phone);
            userRegisterDTO.setIdNoType("1");
            userRegisterDTO.setIdNo(idCard);
            userRegisterDTO.setTelephone(phone);
            caClient.register(userRegisterDTO);
        } else if ("reject".equals(type)) {
            register.setState(DoctorRegister.STATE_REJECT);
            register.setReasonRejection(reasonRejection);
            register.setReasonRejectionDate(new Date());
            service.updateById(register);
            if(sendTextMessageStatue == 1){
               ChuanglanUtil.sendSMSByPhone("您提交的备案资料审核未通过，拒绝原因:"+reasonRejection+"，请登录医生端重新修改提交",  register.getPhone());
            }
        }
        return Result.OK("保存成功");
    }

    @PutMapping(value = "/saveBase")
    public Result<?> saveBase(@RequestBody @Validated DoctorBaseDTO doctor, BindingResult bindingResult) {
        checkBindResult(bindingResult);
        boolean result = service.saveBase(doctor);
        if (result) {
            return Result.OK("保存成功");
        } else {
            return Result.error("保存失败");
        }
    }

    @PutMapping(value = "/saveLicense")
    public Result<?> saveLicense(@RequestBody @Validated DoctorLicenseDTO doctor, BindingResult bindingResult) {
        checkBindResult(bindingResult);
        if (!IdcardUtil.isValidCard(doctor.getIdCardNumber())) {
            return Result.error("请填写正确的身份证号！");
        }
        boolean result = service.saveLicense(doctor);
        if (result) {
            return Result.OK("保存成功");
        } else {
            return Result.error("保存失败");
        }
    }

    @GetMapping(value = "/queryByOpenId")
    public Result<?> queryByOpenId(@RequestParam("openId") String openId) {
        DoctorRegisterVO vo = service.getByOpenId(openId);
        return Result.OK(vo);
    }

    @AutoLog(value = "科室列表")
    @ApiOperation(value = "科室管理-分页列表查询", notes = "科室管理-分页列表查询")
    @GetMapping(value = "/organizationList")
    public Result<?> organizationList() {
        List<ZeroyOrganization> list = organizationService.list(new LambdaQueryWrapper<ZeroyOrganization>().eq(ZeroyOrganization::getIsEnabled, true));
        return Result.OK(list.stream().map(ZeroyOrganizationVO::new).collect(Collectors.toList()));
    }

    /**
     * 图片文件上传
     */
    @PostMapping(value = "/upload")
    public Result<?> upload(MultipartFile file) {
        if (file == null) {
            return Result.error("缺少必要参数！");
        }
        Long fileId = fileService.upload(file);
        if (fileId != null) {
            return Result.OK("上传成功", fileId.toString());
        } else {
            return Result.error("上传失败");
        }
    }

    /**s
     * 导出excel
     *
     * @param request
     * @param doctorRegister
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, DoctorRegister doctorRegister) {
        return super.exportXls(request, doctorRegister, DoctorRegister.class, "医生注册申请");
    }

    private void checkBindResult(BindingResult result) {
        if (result.hasErrors()) {
            throw new ValidationException(result.getFieldError().getDefaultMessage());
        }
    }
}
