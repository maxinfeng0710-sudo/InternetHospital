package com.zeroy.huamei.hospital.common.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.FileUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.common.ZosUtil;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.hospital.common.service.HospitalCommonService;
import com.zeroy.huamei.hospital.frequency.service.IFrequencyService;
import com.zeroy.huamei.hospital.leechdomDosage.entity.LeechdomDosage;
import com.zeroy.huamei.hospital.leechdomDosage.service.ILeechdomDosageService;
import com.zeroy.huamei.hospital.leechdomPurpose.entity.LeechdomPurpose;
import com.zeroy.huamei.hospital.leechdomPurpose.service.ILeechdomPurposeService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationListVO;
import com.zeroy.huamei.hospital.usage.entity.Usage;
import com.zeroy.huamei.hospital.usage.service.IUsageService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.DictModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 通用数据获取接口
 *
 * @author Zeroy
 */
@RestController
@RequestMapping("/common")
@Slf4j
public class HospitalCommonController {

    @Autowired
    private HospitalCommonService hospitalCommonService;
    @Autowired
    private IUsageService usageService;
    @Autowired
    private ILeechdomDosageService leechdomDosageService;
    @Autowired
    private ILeechdomPurposeService leechdomPurposeService;
    @Autowired
    private IFrequencyService frequecyofmedicationService;

    @Autowired
    private IQuoteInterrogationService quoteinterrogationService;
    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;
    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;

    @Value("${path.upload}")
    private String path;


    @GetMapping(value = "/getCurrentHospitalId")
    public Result<?> getCurrentHospitalId() {
    	try {
    		return Result.OK(zeroyUserinfoService.getUserInfoBySystemId().getId());
    	} catch (Exception e) {
    		// TODO Auto-generated catch block
    		e.printStackTrace();
    	}
    	return Result.error("数据异常");
    }

    /**
     * 获取自己医院的所有科室--字典
     */
    @GetMapping(value = "/organizationList")
    public Result<?> organizationList() {
        List<ZeroyOrganization> pageList = hospitalCommonService.getMyOrganizationList();
        List<DictModel> back = new ArrayList<>();
        for (ZeroyOrganization temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getOrganizationName());
            e.setValue(temp.getId().toString());
            back.add(e);
        }
        return Result.OK(back);
    }

    /**
     * 获取自己医院的所有医生
     */
    @GetMapping(value = "/myDoctorList")
    public Result<?> myDoctorList() {
        List<ZeroyDoctor> pageList = hospitalCommonService.getMyDoctorList(true);
        List<DictModel> back = new ArrayList<>();
        for (ZeroyDoctor temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getName());
            e.setValue(temp.getId().toString());
            back.add(e);
        }
        return Result.OK(back);
    }

    /**
     * 获取指定科室的所有医生
     *
     * @return
     */
    @GetMapping(value = "/getDoctorListByDepartmentId")
    public Result<?> getDoctorListByDepartmentId(HttpServletRequest req) {
        List<ZeroyDoctor> pageList = hospitalCommonService.getDoctorListByOrg(req.getParameter("departmentId"));
        List<DictModel> back = new ArrayList<>();
        for (ZeroyDoctor temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getName());
            e.setValue(temp.getId().toString());
            back.add(e);
        }
        return Result.OK(back);
    }

    /**
     * 获取通用字典 - 用法
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getUsageList")
    public Result<?> getUsageList(HttpServletRequest req) {
        QueryWrapper<Usage> queryWrapper = new QueryWrapper<>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        queryWrapper.select("usage_id", "medusage");
        String[] exectypes = req.getParameterValues("exectype");
        if (null != exectypes && exectypes.length > 0) {
            queryWrapper.eq("herbsself", exectypes[0]);
        } else {
            queryWrapper.eq("herbsself", "0");
        }
        queryWrapper.ne("stopflag", "1");
        queryWrapper.orderByAsc("sort");

        List<Usage> pageList = usageService.list(queryWrapper);
        List<DictModel> back = new ArrayList<DictModel>();
        for (Usage temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getMedusage());
            e.setValue(temp.getUsageId());
            back.add(e);
        }

        return Result.OK(back);
    }

    /**
     * 获取通用字典 - 药品用途
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getLeechdomPurposeList")
    public Result<?> getLeechdomPurposeList(HttpServletRequest req) {
        QueryWrapper<LeechdomPurpose> queryWrapper = new QueryWrapper<LeechdomPurpose>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        queryWrapper.select("leechdompurposeno", "leechdomname");
        List<LeechdomPurpose> pageList = leechdomPurposeService.list(queryWrapper);
        List<DictModel> back = new ArrayList<DictModel>();
        for (LeechdomPurpose temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getLeechdomname());
            e.setValue(temp.getLeechdomclassno());
            back.add(e);
        }

        return Result.OK(back);
    }

    /**
     * 获取通用字典 - 药品剂型
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getLeechdomDosageList")
    public Result<?> getLeechdomDosageList(HttpServletRequest req) {
        QueryWrapper<LeechdomDosage> queryWrapper = new QueryWrapper<LeechdomDosage>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        queryWrapper.select("dosageno", "leechdomdosage");
        List<LeechdomDosage> pageList = leechdomDosageService.list(queryWrapper);
        List<DictModel> back = new ArrayList<DictModel>();
        for (LeechdomDosage temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getLeechdomdosage());
            e.setValue(temp.getDosageno());
            back.add(e);
        }

        return Result.OK(back);
    }

    /**
     * 获取通用字典 - 用药频次
     *
     * @param req
     * @return
     */
    //@GetMapping(value = "/getFrequecyofmedicationList")
    //public Result<?> getFrequecyofmedicationList(HttpServletRequest req) {
    //    QueryWrapper<Frequency> queryWrapper = new QueryWrapper<Frequency>();
    //    try {
    //        ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
    //        if (!user.checkSystemAdmin()) {
    //            queryWrapper.eq("sys_org_code", user.getSysOrgCode());
    //        }
    //    } catch (Exception e) {
    //        // TODO Auto-generated catch block
    //        log.error(e.getMessage());
    //        return Result.error("查询异常");
    //    }
    //    queryWrapper.select("frequecy_id", "chinesename");
    //    String[] exectypes = req.getParameterValues("exectype");
    //    if (null != exectypes && exectypes.length > 0) {
    //        queryWrapper.eq("herbsself", exectypes[0]);
    //    } else {
    //        queryWrapper.eq("herbsself", "0");
    //    }
    //    queryWrapper.ne("stopflag", "1");
    //    queryWrapper.orderByAsc("sort");
    //
    //
    //    List<Frequency> pageList = frequecyofmedicationService.list(queryWrapper);
    //    List<DictModel> back = new ArrayList<DictModel>();
    //    for (Frequency temp : pageList) {
    //        DictModel e = new DictModel();
    //        e.setText(temp.getChineseName());
    //        e.setValue(temp.getId());
    //        back.add(e);
    //    }
    //
    //    return Result.OK(back);
    //}

    /**
     * 获取通用字典 - 用药频次(只有名称)
     *
     * @param req
     * @return
     */
    //@GetMapping(value = "/getFrequecyofmedicationNameList")
    //public Result<?> getFrequecyofmedicationNameList(HttpServletRequest req) {
    //    QueryWrapper<Frequency> queryWrapper = new QueryWrapper<Frequency>();
    //    try {
    //        ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
    //        if (!user.checkSystemAdmin()) {
    //            queryWrapper.eq("sys_org_code", user.getSysOrgCode());
    //        }
    //    } catch (Exception e) {
    //        // TODO Auto-generated catch block
    //        log.error(e.getMessage());
    //        return Result.error("查询异常");
    //    }
    //    queryWrapper.select("frequecy_id", "chinesename");
    //    String[] exectypes = req.getParameterValues("exectype");
    //    if (null != exectypes && exectypes.length > 0) {
    //        queryWrapper.eq("herbsself", exectypes[0]);
    //    } else {
    //        queryWrapper.eq("herbsself", "0");
    //    }
    //    queryWrapper.ne("stopflag", "1");
    //    queryWrapper.orderByAsc("sort");
    //
    //    List<Frequency> pageList = frequecyofmedicationService.list(queryWrapper);
    //    List<DictModel> back = new ArrayList<DictModel>();
    //    for (Frequency temp : pageList) {
    //        DictModel e = new DictModel();
    //        e.setText(temp.getChineseName());
    //        e.setValue(temp.getChineseName());
    //        back.add(e);
    //    }
    //
    //    return Result.OK(back);
    //}


    /**
     * 获取通用字典 - 用药频次(频次对应的次数)
     *
     * @param req
     * @return
     */
    //@GetMapping(value = "/getFrequecyofmedicationTimesList")
    //public Result<?> getFrequecyofmedicationTimesList(HttpServletRequest req) {
    //    QueryWrapper<Frequency> queryWrapper = new QueryWrapper<Frequency>();
    //    try {
    //        ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
    //        if (!user.checkSystemAdmin()) {
    //            queryWrapper.eq("sys_org_code", user.getSysOrgCode());
    //        }
    //    } catch (Exception e) {
    //        // TODO Auto-generated catch block
    //        log.error(e.getMessage());
    //        return Result.error("查询异常");
    //    }
    //    queryWrapper.select("chinesename", "times");
    //    String[] frequecyId = req.getParameterValues("frequecyId");
    //    if (null != frequecyId && frequecyId.length > 0) {
    //        queryWrapper.eq("frequecy_id", frequecyId[0]);
    //    } else {
    //        return Result.error("参数错误");
    //    }
    //
    //    List<Frequency> pageList = frequecyofmedicationService.list(queryWrapper);
    //    List<DictModel> back = new ArrayList<DictModel>();
    //    for (Frequency temp : pageList) {
    //        DictModel e = new DictModel();
    //        e.setText(temp.getChineseName());
    //        e.setValue(temp.getTimes() + "");
    //        back.add(e);
    //    }
    //
    //    return Result.OK(back);
    //}

    /**
     * 获取通用字典 - 用法(只有名称)
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getUsageNameList")
    public Result<?> getUsageNameList(HttpServletRequest req) {
        QueryWrapper<Usage> queryWrapper = new QueryWrapper<Usage>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        queryWrapper.select("usage_id", "medusage");
        String[] exectypes = req.getParameterValues("exectype");
        if (null != exectypes && exectypes.length > 0) {
            queryWrapper.eq("herbsself", exectypes[0]);
        } else {
            queryWrapper.eq("herbsself", "0");
        }
        queryWrapper.ne("stopflag", "1");
        queryWrapper.orderByAsc("sort");

        List<Usage> pageList = usageService.list(queryWrapper);
        List<DictModel> back = new ArrayList<DictModel>();
        for (Usage temp : pageList) {
            DictModel e = new DictModel();
            e.setText(temp.getMedusage());
            e.setValue(temp.getMedusage());
            back.add(e);
        }

        return Result.OK(back);
    }


    /**
     * 查询本机构在线问诊列表
     *
     * @return
     */
    @GetMapping(value = "/queryQuoteinterrogationList")
    public Result<?> queryQuoteInterrogationList(HttpServletRequest req, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

        QueryWrapper<QuoteInterrogationListVO> queryWrapper = new QueryWrapper<>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            log.info(user.toString());
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("D.institution_id", user.getInstitutionId());
                if (!user.checkHospitalAdmin()) { //查看本人
                    try {
                        queryWrapper.eq("A.id", user.getId());
                    } catch (Exception e) {
                        e.printStackTrace();
                        return Result.error(e.getMessage());
                    }
                }
            }


        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        String[] names = req.getParameterValues("name");
        if (null != names && names.length > 0 && StrUtil.isNotBlank(names[0])) {
            queryWrapper.like("H.name", names[0]);
        }
        queryWrapper.eq("B.m_type", 1);
        //queryWrapper.ne("B.interrogation_type", ConstantUtil.QUOTE_INTERROGATION_TYPE_FREE);
        queryWrapper.ne("B.interrogation_state", ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);

        IPage<QuoteInterrogationListVO> list = quoteinterrogationService.queryQuoteInterrogationList(new Page<>(pageNo, pageSize), queryWrapper);
        if (null != list.getRecords() && list.getRecords().size() > 0) {
            //超过一天的进行中的问诊自动更新为已完成
            for (QuoteInterrogationListVO temp : list.getRecords()) {
                Date newDate = DateUtil.offsetDay(temp.getCreateTime(),1);
                if (newDate.getTime() <= new Date().getTime()) {
                    QuoteInterrogation quoteInterrogation = new QuoteInterrogation();
                    quoteInterrogation.setId(temp.getId());
                    quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                    quoteinterrogationService.updateById(quoteInterrogation);

                    quoteinterrogationService.callBackChannel(quoteInterrogation);
                }
                if (StrUtil.isNotEmpty(temp.getIdCard()) && IdcardUtil.isValidCard(temp.getIdCard())) {
                    temp.setSex(IdcardUtil.getGenderByIdCard(temp.getIdCard()) == 1 ? "男" : "女");
                }
            }
        }
        return Result.OK(list);
    }

    /**
     * 身份验证
     */
    @PostMapping(value = "/checkUserIdCard")
    public Result<?> checkUserIdCard(String name, String cardNo) {
        String back = TencentApiUtil.checkUserIdCard(name, cardNo);
        if(!"ok".equals(back)) {
            return Result.error(back);
        }
        return Result.OK("验证成功");
    }

    @PostMapping("/uploadFile")
    public Result<String> uploadReleaseImg(@RequestParam("file") MultipartFile file) {
        String upload = ZosUtil.upload(file);
        return Result.OK("上传成功",upload);
    }

    @RequestMapping("/uploadFiles")
    public Result<?> uploadImg(MultipartFile uploadFile){
        log.info("uploadFiles");
        // 判断文件是否为图片
        String suffix = FileUtil.getExtensionName(uploadFile.getOriginalFilename());
        log.info("uploadFiles:"+suffix+"/"+FileUtil.IMAGE.equals(FileUtil.getFileType(suffix)));
        if (!FileUtil.IMAGE.equals(FileUtil.getFileType(suffix))) {
            return Result.error("只能上传图片");
        }

        //获取文件名
        String fileName = uploadFile.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf("."));
        //重新生成文件名
        fileName = System.currentTimeMillis()+suffixName;
        //添加日期目录
        String format = DateUtil.today();
        //指定本地文件夹存储图片
        String filePath = path + format + "/" + fileName;
        File file = new File(path + format + "/", fileName);
        log.info("uploadFiles:" + path + format + "/" + fileName);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try {
            FileUtil.upload(uploadFile, filePath);
            String pkg = path.substring(path.lastIndexOf("/", path.length() - 2) + 1);
            return Result.OK(pkg + format + "/" + fileName);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败");
        }
    }
}
