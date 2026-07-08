package com.zeroy.huamei.hospital.zeroyOrganization.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionRecordService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.req.ZeroyOrganizationReq;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 科室管理
 * @Author: zeroy-cloud
 * @Date: 2021-07-03
 * @Version: V1.0
 */
@Api(tags = "科室管理")
@RestController
@RequestMapping("/zeroyOrganization")
@Slf4j
public class ZeroyOrganizationController extends JeecgController<ZeroyOrganization, IZeroyOrganizationService> {
    @Autowired
    private IZeroyOrganizationService zeroyOrganizationService;

    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;
    @Autowired
    private HealthCommissionBaseService healthCommissionBaseService;


    @Autowired
    private HealthCommissionRecordService healthCommissionRecordService;

    /**
     * 分页列表查询
     *
     * @param zeroyOrganization
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "科室管理-分页列表查询")
    @ApiOperation(value = "科室管理-分页列表查询", notes = "科室管理-分页列表查询")
    @GetMapping(value = "/zeroyOrganizationList")
    public Result<?> queryPageList(ZeroyOrganizationReq zeroyOrganization, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        LambdaQueryWrapper<ZeroyOrganization> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(null != zeroyOrganization.getOrganizationName() && !"**".equals(zeroyOrganization.getOrganizationName())){
            String organizationName = StrUtil.replace(zeroyOrganization.getOrganizationName(), "*", "");
            lambdaQueryWrapper.like(ZeroyOrganization::getOrganizationName, organizationName);
        }
        if(null != zeroyOrganization.getOrganizationCode() && !"**".equals(zeroyOrganization.getOrganizationCode())){
            String organizationCode = StrUtil.replace(zeroyOrganization.getOrganizationCode(), "*", "");
            lambdaQueryWrapper.like(ZeroyOrganization::getOrganizationCode, organizationCode);
        }

//        QueryWrapper<ZeroyOrganization> queryWrapper = QueryGenerator.initQueryWrapper(zeroyOrganization, req.getParameterMap());
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                lambdaQueryWrapper.eq(ZeroyOrganization::getInstitutionId, user.getInstitutionId());
//                queryWrapper.eq("institution_id", user.getInstitutionId());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }

        Page<ZeroyOrganization> page = new Page<>(pageNo, pageSize);
        IPage<ZeroyOrganization> pageList = zeroyOrganizationService.page(page, lambdaQueryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 添加
     *
     * @param zeroyOrganization
     * @return
     */
    @AutoLog(value = "科室管理-添加")
    @ApiOperation(value = "科室管理-添加", notes = "科室管理-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ZeroyOrganization zeroyOrganization) {
        zeroyOrganization.setPrincipalDoctorCertId(AesEncryptUtil.encrypt(zeroyOrganization.getPrincipalDoctorCertId()));
        zeroyOrganization.setDeputyDoctorCertId(AesEncryptUtil.encrypt(zeroyOrganization.getDeputyDoctorCertId()));
        try {
            String codeName = HospitalConfig.medicalDepartmentCode.getString(zeroyOrganization.getOrganizationCode());
            if (StringUtils.isBlank(codeName)) {
                log.error("卫健委接口异常 -  医疗科目代码错误：" + zeroyOrganization.getOrganizationCode());
                return Result.error("卫健委接口异常");
            }

            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            zeroyOrganization.setInstitutionId(user.getInstitutionId());//保存医院ID
            zeroyOrganizationService.save(zeroyOrganization);

            boolean back = healthCommissionRecordService.openOrganSubject(zeroyOrganization.getOrganizationCode(), codeName);
            if (!back) {
                return Result.error("卫健委接口调用异常");
            }
            back = healthCommissionBaseService.uploadDeptIndicators(zeroyOrganization);
            if (!back) {
                return Result.error("卫健委接口调用异常");
            }
            return Result.OK("添加成功！");
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
        return Result.error("添加失败");
    }

    /**
     * 编辑
     *
     * @param zeroyOrganization
     * @return
     */
    @AutoLog(value = "科室管理-编辑")
    @ApiOperation(value = "科室管理-编辑", notes = "科室管理-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ZeroyOrganization zeroyOrganization) {
        zeroyOrganization.setPrincipalDoctorCertId(AesEncryptUtil.encrypt(zeroyOrganization.getPrincipalDoctorCertId()));
        zeroyOrganization.setDeputyDoctorCertId(AesEncryptUtil.encrypt(zeroyOrganization.getDeputyDoctorCertId()));
        String codeName = HospitalConfig.medicalDepartmentCode.getString(zeroyOrganization.getOrganizationCode());
        if (StringUtils.isBlank(codeName)) {
            log.error("卫健委接口异常 -  医疗科目代码错误：" + zeroyOrganization.getOrganizationCode());
            return Result.error("卫健委接口异常");
        }

        zeroyOrganizationService.updateById(zeroyOrganization);

        boolean back = healthCommissionBaseService.uploadDeptIndicators(zeroyOrganization);
        if (!back) {
            return Result.error("卫健委接口调用异常");
        }
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "科室管理-通过id删除")
    @ApiOperation(value = "科室管理-通过id删除", notes = "科室管理-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        zeroyOrganizationService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "科室管理-批量删除")
    @ApiOperation(value = "科室管理-批量删除", notes = "科室管理-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.zeroyOrganizationService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "科室管理-通过id查询")
    @ApiOperation(value = "科室管理-通过id查询", notes = "科室管理-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        ZeroyOrganization zeroyOrganization = zeroyOrganizationService.getById(id);
        if (zeroyOrganization == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(zeroyOrganization);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param zeroyOrganization
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyOrganization zeroyOrganization) {
        return super.exportXls(request, zeroyOrganization, ZeroyOrganization.class, "科室管理");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZeroyOrganization.class);
    }

    /**
     * 首页推荐科室
     */
    @AutoLog(value = "首页推荐科室")
    @ApiOperation(value = "首页推荐科室", notes = "首页推荐科室")
    @GetMapping(value = "/getPopularDepartmentList")
    public Result<?> getPopularDepartmentList(@RequestParam(name = "hospitalId") Long hospitalId) {
        return Result.OK(zeroyOrganizationService.list(
                new LambdaQueryWrapper<ZeroyOrganization>()
                        .eq(ZeroyOrganization::getInstitutionId, hospitalId)
                        .eq(ZeroyOrganization::getIsRecommend, true)
                        .eq(ZeroyOrganization::getIsEnabled, true)
                ));
    }

    /**
     * 获取所有科室
     */
    @AutoLog(value = "获取所有科室")
    @ApiOperation(value = "获取所有科室", notes = "获取所有科室")
    @GetMapping(value = "/getAllDepartmentList")
    public Result<?> getAllDepartmentList(@RequestParam(name = "hospitalId") Long hospitalId,
                                          @RequestParam(name = "name", required = false) String name) {
        LambdaQueryWrapper<ZeroyOrganization> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isBlank(name)) {
            queryWrapper = queryWrapper.eq(ZeroyOrganization::getInstitutionId, hospitalId);
        } else {
            queryWrapper = queryWrapper.eq(ZeroyOrganization::getInstitutionId, hospitalId)
                            .like(ZeroyOrganization::getOrganizationName, name);
        }
        queryWrapper = queryWrapper.eq(ZeroyOrganization::getIsEnabled, true);
        return Result.OK(zeroyOrganizationService.list(queryWrapper));
    }

}
