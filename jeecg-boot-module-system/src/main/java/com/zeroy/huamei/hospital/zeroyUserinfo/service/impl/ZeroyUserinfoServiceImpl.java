package com.zeroy.huamei.hospital.zeroyUserinfo.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.CommonConfig;
import com.zeroy.huamei.common.DESUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.common.service.HospitalSystemService;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterFileService;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.UserRegisterDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IRDoctorChannelService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.mapper.ZeroyUserinfoMapper;
import com.zeroy.huamei.hospital.zeroyUserinfo.req.DoctorBatchEditReq;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.SpringContextHolder;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
@DS("hmService")
public class ZeroyUserinfoServiceImpl extends ServiceImpl<ZeroyUserinfoMapper, ZeroyUserinfo> implements IZeroyUserinfoService {

    private final IDoctorService zeroyDoctorService;
    private final IZeroyHospitalService zeroyHospitalService;
    private final HospitalSystemService sysBaseAPI;
    private final RedisUtil redisUtil;
    private final IRDoctorChannelService rDoctorChannelService;
    private final ZeroyUserinfoMapper userinfoMapper;
    private final IDoctorRegisterService iDoctorRegisterService;
    private final IDoctorRegisterFileService registerFileService;
    @Autowired
    private IZeroyOrganizationService zeroyOrganizationService;

    @Autowired
    private HealthCommissionBaseService healthCommissionBaseService;
    private final CAClient caClient;

    public static final String CURRENT_USER_HOSPITAL = "CURRENT:USER:HOSPITAL:";

    private final IDoctorRegisterFileService fileService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addEnroll(ZeroyDoctorListVO doctor) throws Exception {
        ZeroyUserinfo zeroyUserinfo = new ZeroyUserinfo(doctor);
        zeroyUserinfo.setTelephone(AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
        // 身份证校验
        String b = TencentApiUtil.checkUserIdCard(zeroyUserinfo.getUserName(), zeroyUserinfo.getIdCard());
        if(!"ok".equals(b)) {
            throw new Exception(b);
        }
        zeroyUserinfo.setIdCard(AesEncryptUtil.encrypt(zeroyUserinfo.getIdCard()));
        if (!zeroyUserinfo.validateTelephoneReminder()) {
            throw new Exception("电话提醒时间设置异常");
        }
        log.info("create doctor");
        Long institutionId;
        try {
            ZeroyUserinfoBO user = this.getUserInfoBySystemId();
            institutionId = user.getInstitutionId();
            if(institutionId == null) {
                Result.error("添加失败");
            }
            log.info("create zeroyUserinfo["+institutionId+"]");
        } catch (Exception e) {
            log.error(e.getMessage());
            Result.error("添加失败");
        }

        QueryWrapper<ZeroyUserinfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("telephone", AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
        List<ZeroyUserinfo> back = this.list(queryWrapper);
        if(StringUtils.isBlank(doctor.getUserinfoId())){
            if (null != back && back.size() > 0) {
                throw new Exception(zeroyUserinfo.getUserAccount() + " 账号重复");
            }
        } else {
            //新老对比
            ZeroyUserinfo zeroyUserinfoOld = this.getById(doctor.getUserinfoId());
            if(!zeroyUserinfoOld.getTelephone().equals(zeroyUserinfo.getTelephone())){
                if (null != back && back.size() >= 1) {
                    throw new Exception(zeroyUserinfo.getUserAccount() + " 账号重复");
                }
            }
        }
        ZeroyOrganization zeroyOrganization =   zeroyOrganizationService.getById(doctor.getOrganizationId());
        DoctorRegisterPageVO doctorRegisterNew = doctor.getDoctorRegister();
        DoctorRegister doctorRegister = new DoctorRegister();
        if(doctorRegisterNew != null){
            if(doctorRegisterNew.getId() != null){
                //添加账号信息
                DoctorRegister doctorRegisterOld = iDoctorRegisterService.getBaseMapper().selectById(doctorRegisterNew.getId());
                doctor.setDepartment(zeroyOrganization.getOrganizationName());
                if (doctorRegisterOld != null ) {
                    doctorRegister = doctorRegisterOld.doctorRegisterUpdate(doctor);
                    //资格证颁发日期：年-月-日选择项；资格证颁发日期距今需大于等于1095天，否则自动进入审核失败页
                    Date operatingTime = doctor.getOperatingTime();
                    boolean aBoolean = validateLicenseDate(operatingTime);
                    if(!aBoolean){
                        doctorRegister.setState(DoctorRegister.STATE_REJECT);
                        doctorRegister.setReasonRejection("资格获取日期距今不足3年不可上线执业");
                    }
                    iDoctorRegisterService.updateById(doctorRegister);
                }
            } else {
                doctor.setDepartment(zeroyOrganization.getOrganizationName());
                doctorRegister = new DoctorRegister(doctor);
                //资格证颁发日期：年-月-日选择项；资格证颁发日期距今需大于等于1095天，否则自动进入审核失败页
                Date operatingTime = doctor.getOperatingTime();
                boolean aBoolean = validateLicenseDate(operatingTime);
                if(!aBoolean){
                    doctorRegister.setState(DoctorRegister.STATE_REJECT);
                    doctorRegister.setReasonRejection("资格获取日期距今不足3年不可上线执业");
                }
                iDoctorRegisterService.save(doctorRegister);
            }
        }
        //图片逻辑
        if(doctor.getDoctorRegister() != null) {
            registerFileService.updateLicensePhotosEnroll(doctor.getDoctorRegister(), doctorRegister.getId());
            if (doctor.getDoctorRegister().getAvatar() != null && doctor.getDoctorRegister().getAvatar().getId() != null) {
                List<DoctorRegisterFile> doctorRegisterFile = fileService.getBaseMapper().selectList(new LambdaUpdateWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getId, doctor.getDoctorRegister().getAvatar().getId())
                        .eq(DoctorRegisterFile::getRegisterId, doctorRegister.getId())
                        .eq(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                        .eq(DoctorRegisterFile::getIsEnabled, true));
                DoctorRegisterFile doctorRegisterFile1 = doctorRegisterFile.get(0);
                doctor.setAvatar(doctorRegisterFile1.getFilePath());
            }
        }
        log.info("添加账号信息，进行备案");

        if(StringUtils.isNoneBlank(doctor.getUserinfoId())) {
            zeroyUserinfo.setId(Long.valueOf(doctor.getUserinfoId()));
        } else {
            if(StringUtils.isNoneBlank(doctor.getUserPwd())){
                String userPwd = DESUtil.encrypt(doctor.getUserPwd());
                zeroyUserinfo.setUserPwd(userPwd);
            } else {
                zeroyUserinfo.setUserPwd("DF7Fef/yhEk="); //默认密码 123456
            }
        }
        this.saveOrUpdate(zeroyUserinfo);
        return this.saveOrUpdateZeroyDoctor(doctor , zeroyUserinfo, doctorRegister);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addEnrollExportXls(ZeroyDoctorListVO doctor) throws Exception {
        ZeroyUserinfo zeroyUserinfo = new ZeroyUserinfo(doctor);
        zeroyUserinfo.setTelephone(AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
        // 身份证校验
        String b = TencentApiUtil.checkUserIdCard(zeroyUserinfo.getUserName(), zeroyUserinfo.getIdCard());
        if(!"ok".equals(b)) {
            throw new Exception(b);
        }
        zeroyUserinfo.setIdCard(AesEncryptUtil.encrypt(zeroyUserinfo.getIdCard()));
        if (!zeroyUserinfo.validateTelephoneReminder()) {
            return "电话提醒时间设置异常";
        }
        List<ZeroyUserinfo> zeroyUserinfoList = this.list(new LambdaQueryWrapper<ZeroyUserinfo>()
                .eq(ZeroyUserinfo::getIdCard, AesEncryptUtil.encrypt(zeroyUserinfo.getIdCard())));
        if (zeroyUserinfoList.size() > 0) {
            return "身份证号重复";
        }
        log.info("create doctor");
        Long institutionId;
        try {
            ZeroyUserinfoBO user = this.getUserInfoBySystemId();
            institutionId = user.getInstitutionId();
            if(institutionId == null) {
                Result.error("添加失败");
            }
            log.info("create zeroyUserinfo["+institutionId+"]");
        } catch (Exception e) {
            log.error(e.getMessage());
            Result.error("添加失败");
        }

        QueryWrapper<ZeroyUserinfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("telephone", AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
        List<ZeroyUserinfo> back = this.list(queryWrapper);
        if(StringUtils.isBlank(doctor.getUserinfoId())){
            if (null != back && back.size() > 0) {
                return zeroyUserinfo.getUserAccount() + " 账号重复";
            }
        } else {
            //新老对比
            ZeroyUserinfo zeroyUserinfoOld = this.getById(doctor.getUserinfoId());
            if(!zeroyUserinfoOld.getTelephone().equals(zeroyUserinfo.getTelephone())){
                if (null != back && back.size() >= 1) {
                    return zeroyUserinfo.getUserAccount() + " 账号重复";
                }
            }
        }
        ZeroyOrganization zeroyOrganization =   zeroyOrganizationService.getById(doctor.getOrganizationId());
        DoctorRegisterPageVO doctorRegisterNew = doctor.getDoctorRegister();
        DoctorRegister doctorRegister = new DoctorRegister();
        if(doctorRegisterNew != null){
            if(doctorRegisterNew.getId() != null){
                //添加账号信息
                DoctorRegister doctorRegisterOld = iDoctorRegisterService.getBaseMapper().selectById(doctorRegisterNew.getId());
                doctor.setDepartment(zeroyOrganization.getOrganizationName());
                if (doctorRegisterOld != null ) {
                    doctorRegister = doctorRegisterOld.doctorRegisterUpdate(doctor);
                    //资格证颁发日期：年-月-日选择项；资格证颁发日期距今需大于等于1095天，否则自动进入审核失败页
                    Date operatingTime = doctor.getOperatingTime();
                    boolean aBoolean = validateLicenseDate(operatingTime);
                    if(!aBoolean){
                        doctorRegister.setState(DoctorRegister.STATE_REJECT);
                        doctorRegister.setReasonRejection("资格获取日期距今不足3年不可上线执业");
                    }
                    iDoctorRegisterService.updateById(doctorRegister);
                }
            } else {
                doctor.setDepartment(zeroyOrganization.getOrganizationName());
                doctorRegister = new DoctorRegister(doctor);
                //资格证颁发日期：年-月-日选择项；资格证颁发日期距今需大于等于1095天，否则自动进入审核失败页
                Date operatingTime = doctor.getOperatingTime();
                boolean aBoolean = validateLicenseDate(operatingTime);
                if(!aBoolean){
                    doctorRegister.setState(DoctorRegister.STATE_REJECT);
                    doctorRegister.setReasonRejection("资格获取日期距今不足3年不可上线执业");
                }
                iDoctorRegisterService.save(doctorRegister);
            }
        }
        //图片逻辑
        if(doctor.getDoctorRegister() != null) {
            registerFileService.updateLicensePhotosEnroll(doctor.getDoctorRegister(), doctorRegister.getId());
            if (doctor.getDoctorRegister().getAvatar() != null && doctor.getDoctorRegister().getAvatar().getId() != null) {
                List<DoctorRegisterFile> doctorRegisterFile = fileService.getBaseMapper().selectList(new LambdaUpdateWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getId, doctor.getDoctorRegister().getAvatar().getId())
                        .eq(DoctorRegisterFile::getRegisterId, doctorRegister.getId())
                        .eq(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                        .eq(DoctorRegisterFile::getIsEnabled, true));
                DoctorRegisterFile doctorRegisterFile1 = doctorRegisterFile.get(0);
                doctor.setAvatar(doctorRegisterFile1.getFilePath());
            }
        }
        log.info("添加账号信息，进行备案");
        if(StringUtils.isNoneBlank(doctor.getUserinfoId())) {
            zeroyUserinfo.setId(Long.valueOf(doctor.getUserinfoId()));
        } else {
            zeroyUserinfo.setUserPwd("DF7Fef/yhEk="); //默认密码 123456
        }
        this.saveOrUpdate(zeroyUserinfo);
        this.saveOrUpdateZeroyDoctor(doctor , zeroyUserinfo, doctorRegister);
        return "添加成功";
    }

    @Override
    public Result<?> batchEditDoctors(DoctorBatchEditReq request) throws Exception {
        for(String doctorId : request.getSelectedRowKeys()) {
            // 1. 接诊渠道处理
            ZeroyDoctor doctor = zeroyDoctorService.getById(doctorId);
            if(doctor == null){
                continue;
            }
            if (Boolean.TRUE.equals(request.getEditReceptionChannel())) {
                ZeroyUserinfo zeroyUserinfo = new ZeroyUserinfo();
                zeroyUserinfo.setDoctorId(doctor.getId());
                zeroyUserinfo.setChannel(request.getChannel());
                if ("replace".equals(request.getReceptionChannelMode())) {
                    // 全量替换逻辑
                    this.rDoctorChannelService.add(zeroyUserinfo);
                } else if ("delete".equals(request.getReceptionChannelMode())) {
                    // 删除逻辑
                    this.rDoctorChannelService.delete(zeroyUserinfo);
                }
            }
            // 3. 是否备案
            ZeroyUserinfo zeroyUserinfo = new ZeroyUserinfo();
            zeroyUserinfo.setId(doctor.getUserId());
            // 2. 是否启用
            if (Boolean.TRUE.equals(request.getEditEnable())) {
                zeroyUserinfo.setIsEnabled(request.getIsEnabled());
            }
            // 3. 是否备案
            if (Boolean.TRUE.equals(request.getEditFiling())) {
                zeroyUserinfo.setIsBackUp(request.getIsBackUp());
            }
            // 4. 是否开启自由电话提醒
            if (Boolean.TRUE.equals(request.getEditFreeCallRemind())) {
                zeroyUserinfo.setIsOpenTelephoneReminder(request.getIsOpenTelephoneReminder());
                if (Boolean.TRUE.equals(request.getIsOpenTelephoneReminder())) {
                    zeroyUserinfo.setTelephoneReminderBeginMinute(request.getTelephoneReminderBeginMinute());
                    zeroyUserinfo.setTelephoneReminderBeginHour(request.getTelephoneReminderBeginHour());
                    zeroyUserinfo.setTelephoneReminderEndMinute(request.getTelephoneReminderEndMinute());
                    zeroyUserinfo.setTelephoneReminderEndHour(request.getTelephoneReminderEndHour());
                }
            }
            // 5. 是否开启结语提醒
            if (Boolean.TRUE.equals(request.getEditClosingRemind())) {
                zeroyUserinfo.setSmsAlerts(request.getSmsAlerts());
            }
            this.updateById(zeroyUserinfo);
            // 6. 医保
            if (Boolean.TRUE.equals(request.getEditInsurance())) {
                doctor.setPolicyNo(request.getPolicyNo());
                doctor.setPolicyStartDate(request.getPolicyStartDate());
                doctor.setPolicyEndDate(request.getPolicyEndDate());
                zeroyDoctorService.updateById(doctor);
            }
        }
        return Result.OK("批量编辑成功");
    }

    public static boolean validateLicenseDate(Date operatingTime) {
        if (operatingTime != null) {
            LocalDate licenseDate = operatingTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            LocalDate currentDate = LocalDate.now();
            long daysDifference = ChronoUnit.DAYS.between(licenseDate, currentDate);
            if (daysDifference >= 1095) {
                return true;
            } else {
                log.info("资格证颁发日期距今不足1095天，审核失败");
                return false;
            }
        }
        return false;
    }

    private boolean saveOrUpdateZeroyDoctor(ZeroyDoctorListVO zeroyDoctorListVO, ZeroyUserinfo zeroyUserinfo,DoctorRegister doctorRegister) throws Exception {
        log.info("create zeroyUserinfo");
        //医生信息
        ZeroyDoctor doctor = new ZeroyDoctor(zeroyDoctorListVO);
        doctor.setUserId(zeroyUserinfo.getId());
        zeroyDoctorService.saveOrUpdate(doctor);
        zeroyUserinfo.setDoctorId(doctor.getId());
        this.rDoctorChannelService.add(zeroyUserinfo);
        //审核通过调用监管
        if(doctorRegister.getState() == DoctorRegister.STATE_PASS) {
            if (null != zeroyUserinfo && null != zeroyUserinfo.getIsBackUp() && zeroyUserinfo.getIsBackUp()) {
                log.info("调用监管");
                //监管数据
                String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
                if (activeProfiles.equals("prod") ) {
                    boolean back = healthCommissionBaseService.doctorAll(doctor, zeroyUserinfo, false);
                    if (!back) {
                        log.info("卫健委接口调用异常");
                        throw new Exception("卫健委接口调用异常");
                    }
                }
            }
        }
        //修改
        String phone = AesEncryptUtil.desEncrypt(zeroyUserinfo.getTelephone());
        String idCard = AesEncryptUtil.desEncrypt(zeroyUserinfo.getIdCard());
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUserName(zeroyUserinfo.getUserName());
        userRegisterDTO.setId(phone);
        userRegisterDTO.setIdNoType("1");
        userRegisterDTO.setIdNo(idCard);
        userRegisterDTO.setTelephone(phone);
        caClient.registerUpdate(userRegisterDTO);

        return true;
    }

    public static void main(String[] args) throws UnsupportedEncodingException {
        System.out.printf(URLEncoder.encode("齐英伟", "UTF-8"));
    }

    @Override
    public IPage<ZeroyUserinfo> newPage(Page<ZeroyUserinfo> page, QueryWrapper<ZeroyUserinfo> queryWrapper) {
        List<ZeroyUserinfo> records = this.getBaseMapper().findListByNewPage(page, queryWrapper);
        for (ZeroyUserinfo record : records) {
            List<RDoctorChannel> list = rDoctorChannelService.listByDoctorId(record.getDoctorId());
            record.setChannel(list.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList()));
        }
        return page.setRecords(records);
    }

    @Override
    public ZeroyUserinfo getUserInfoByDoctorId(Long doctorId) {
        ZeroyDoctor doctor = zeroyDoctorService.getById(doctorId);
        if (doctor == null) {
            return null;
        }
        return this.getById(doctor.getUserId());
    }

    @Override
    public ZeroyUserinfo getByTelephone(String doctorPhone) {
        return this.getOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getTelephone, doctorPhone));
    }


    @Override
    public ZeroyUserinfo getByUserAccount(String phone) {
        return this.getOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getUserAccount, phone));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(ZeroyUserinfo zeroyUserinfo) throws Exception {
        // 身份证校验
        String b = TencentApiUtil.checkUserIdCard(zeroyUserinfo.getUserName(), zeroyUserinfo.getIdCard());
        if(!"ok".equals(b)) {
            throw new Exception(b);
        }
        zeroyUserinfo.setIdCard(AesEncryptUtil.encrypt(zeroyUserinfo.getIdCard()));
        if (!zeroyUserinfo.validateTelephoneReminder()) {
            throw new Exception("电话提醒时间设置异常");
        }
        log.info("create doctor");
        LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
        String sysOrgCode = sysUser.getOrgCode();
        Long institutionId;

        try {
            ZeroyUserinfoBO user = this.getUserInfoBySystemId();
            institutionId = user.getInstitutionId();

            if(institutionId == null) {
                Result.error("添加失败");
            }
            log.info("create zeroyUserinfo["+institutionId+"]");
        } catch (Exception e) {
            log.error(e.getMessage());
            Result.error("添加失败");
        }

        QueryWrapper<ZeroyUserinfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account", zeroyUserinfo.getUserAccount());
        List<Object> back = this.listObjs(queryWrapper);
        if(null!=back && back.size()>0) {
            throw new Exception(zeroyUserinfo.getUserAccount()+" 账号重复");
        }
        //boolean hava = sysBaseAPI.checkUserByUserName(zeroyUserinfo.getUserAccount());
        //if(hava) {
        //    throw new Exception(zeroyUserinfo.getUserAccount()+" 账号重复");
        //}

        //新增药师和医生后台数据
        //String selectedRoles = "1414566262039654402"; //默认是医生
        //添加后台系统的用户
        //if(!zeroyUserinfo.izDoctor()) {
        //    selectedRoles = "1414566372991578114";
        //}
        //SysUser user = new SysUser();
        //user.setUsername(zeroyUserinfo.getUserAccount());
        //user.setRealname(zeroyUserinfo.getUserName());
        //user.setCreateTime(new Date());//设置创建时间
        //user.setPassword("123456");
        //user.setOrgCode(sysOrgCode);
        //String salt = oConvertUtils.randomGen(8);
        //user.setSalt(salt);
        //String passwordEncode = PasswordUtil.encrypt(user.getUsername(), user.getPassword(), salt);
        //user.setPassword(passwordEncode);
        //user.setStatus(1);
        //user.setDelFlag(CommonConstant.DEL_FLAG_0);
        //sysBaseAPI.addDoctor(user, selectedRoles, sysOrgCode);
        //zeroyUserinfo.setSystemId(user.getId());
        return this.addDoctor(zeroyUserinfo);
    }

    @Override
    public void edit(ZeroyUserinfo zeroyUserinfo) throws Exception {
        // 身份证校验
        String back = TencentApiUtil.checkUserIdCard(zeroyUserinfo.getUserName(), zeroyUserinfo.getIdCard());
        if(!"ok".equals(back)) {
            throw new Exception(back);
        }
        zeroyUserinfo.setIdCard(AesEncryptUtil.encrypt(zeroyUserinfo.getIdCard()));
        if (!zeroyUserinfo.validateTelephoneReminder()) {
            throw new Exception("电话提醒时间设置异常");
        }

        if(StrUtil.isBlank(zeroyUserinfo.getSystemId())) {
            Result.error("系统异常");
        }
        //新增药师和医生后台数据
        String selectedRoles = "doctor"; //默认是医生
        //添加后台系统的用户
        if(!zeroyUserinfo.izDoctor()) {
            selectedRoles = "druggist";
        }
        sysBaseAPI.editDoctor(zeroyUserinfo.getSystemId(), selectedRoles, zeroyUserinfo.getIsEnabled());

        ZeroyDoctor doctor = zeroyDoctorService.getByUserId(zeroyUserinfo.getId());
        doctor.setName(zeroyUserinfo.getUserName());
        zeroyDoctorService.updateById(doctor);

        zeroyUserinfo.setDoctorId(doctor.getId());
        this.rDoctorChannelService.add(zeroyUserinfo);
        this.updateById(zeroyUserinfo);

    }

    @Override
    public List<ZeroyUserinfo> zeroyUserinfos() {
        return userinfoMapper.zeroyUserinfoList();
    }

    private boolean addDoctor(ZeroyUserinfo zeroyUserinfo) {
        log.info("create zeroyUserinfo");
        zeroyUserinfo.setUserPwd("DF7Fef/yhEk="); //默认密码 123456
        this.save(zeroyUserinfo);

        //医生信息
        ZeroyDoctor doctor = new ZeroyDoctor();
        doctor.setName(zeroyUserinfo.getUserName());
        doctor.setBriefIntroduction("");
        doctor.setUserId(zeroyUserinfo.getId());
        doctor.setImageFee(new BigDecimal(0));
        doctor.setPhoneFee(new BigDecimal(0));
        doctor.setVideoFee(new BigDecimal(0));
        doctor.setOperatingTime(new Date());
        doctor.setScgedule("8:00-12:00,14:00-17:00");
        zeroyDoctorService.save(doctor);

        zeroyUserinfo.setDoctorId(doctor.getId());
        this.rDoctorChannelService.add(zeroyUserinfo);
        return true;
    }

    @Override
    public ZeroyUserinfoBO getUserInfoBySystemId() throws Exception {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        ZeroyUserinfoBO loginUser;
        redisUtil.set(CURRENT_USER_HOSPITAL + sysUser.getId(), null);

        if (CommonConfig.SYSTEM_ADMIN_ID.equals(sysUser.getId())) { //超级管理员
            loginUser = new ZeroyUserinfoBO();
            loginUser.setId(CommonConfig.SYSTEM_ADMIN);
            loginUser.setIsSystemAdmin(true);//超级管理员
            loginUser.setUserName("超级管理员");
            redisUtil.set(CURRENT_USER_HOSPITAL + sysUser.getId(), loginUser);
            return loginUser;
        } else {
            boolean hospital_admin = sysBaseAPI.isHospitalAdmin();
            if (hospital_admin) {
                QueryWrapper<ZeroyHospital> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("sys_org_code", sysUser.getOrgCode());
                ZeroyHospital hospital = zeroyHospitalService.getOne(queryWrapper);
                if (null != hospital) {
                    ZeroyUserinfoBO user2 = new ZeroyUserinfoBO();
                    user2.setIsSystemAdmin(false);
                    user2.setIsHospitalAdmin(true);//医院管理员
                    user2.setSysOrgCode(hospital.getSysOrgCode());
                    user2.setInstitutionId(hospital.getId());
                    user2.setUserName(hospital.getName() + "管理员");
                    redisUtil.set(CURRENT_USER_HOSPITAL + sysUser.getId(), user2);
                    return user2;
                }
            } else {
                QueryWrapper<ZeroyUserinfo> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("system_id", sysUser.getId());
                List<ZeroyUserinfo> user = this.getBaseMapper().selectList(queryWrapper);
                if (null != user && user.size() > 0) {
                    ZeroyUserinfoBO bo = (ZeroyUserinfoBO) user.get(0);
                    bo.setIsSystemAdmin(false);
                    bo.setIsHospitalAdmin(false);
                    redisUtil.set(CURRENT_USER_HOSPITAL + sysUser.getId(), bo);
                    return bo;
                } else {
                    loginUser = new ZeroyUserinfoBO();
                    loginUser.setIsSystemAdmin(false);
                    loginUser.setIsHospitalAdmin(false);
                    redisUtil.set(CURRENT_USER_HOSPITAL + sysUser.getId(), loginUser);
                    return loginUser;
                }
            }
        }

        throw new Exception("当前用户对应的账号不存在");
    }

}
