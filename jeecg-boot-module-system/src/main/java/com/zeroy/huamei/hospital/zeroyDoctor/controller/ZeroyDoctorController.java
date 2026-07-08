package com.zeroy.huamei.hospital.zeroyDoctor.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.query.ZeroyDoctorListQuery;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
@Api(tags = "医生信息")
@RestController
@RequestMapping("/zeroyDoctor")
@Slf4j
public class ZeroyDoctorController extends JeecgController<ZeroyDoctor, IDoctorService> {
    @Autowired
    private IDoctorService zeroyDoctorService;

    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;

    @Autowired
    private HealthCommissionBaseService healthCommissionBaseService;


    @Value("${domainUrl}")
    private String domainUrl;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "医生信息-分页列表查询")
    @ApiOperation(value = "医生信息-分页列表查询", notes = "医生信息-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(ZeroyDoctorListQuery query,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                query.setInstitutionId(user.getInstitutionId());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }

        Page<ZeroyDoctorListVO> page = new Page<>(pageNo, pageSize);
        IPage<ZeroyDoctorListVO> pageList = zeroyDoctorService.queryPageList(page, query);
        return Result.OK(pageList);
    }

    ///**
    // *   添加
    // *
    // * @param zeroyDoctor
    // * @return
    // */
    //@AutoLog(value = "医生信息-添加")
    //@ApiOperation(value="医生信息-添加", notes="医生信息-添加")
    //@PostMapping(value = "/add")
    //public Result<?> add(@RequestBody ZeroyDoctor zeroyDoctor) {
    //	zeroyDoctorService.save(zeroyDoctor);
    //
    //	if(StringUtils.isNotBlank(zeroyDoctor.getDoctorImg())) {
    //		zeroyDoctor.setDoctorImg(domainUrl + zeroyDoctor.getDoctorImg());
    //	}
    //
    //	//监管数据
    //	boolean back = healthCommissionBaseService.doctorAll(zeroyDoctor, true);
    //	if(!back) {
    //		return Result.error("卫健委接口调用异常");
    //	}
    //	return Result.OK("添加成功！");
    //}

    /**
     * 编辑
     *
     * @param zeroyDoctor
     * @return
     */
    @AutoLog(value = "医生信息-编辑")
    @ApiOperation(value = "医生信息-编辑", notes = "医生信息-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ZeroyDoctor zeroyDoctor) {

        /*if (StrUtil.isNotBlank(zeroyDoctor.getAvatar()) && !zeroyDoctor.getAvatar().startsWith(domainUrl)) {
            zeroyDoctor.setAvatar(domainUrl + zeroyDoctor.getAvatar());
        }*/
        zeroyDoctor.setAvatar(zeroyDoctor.getAvatar());
        zeroyDoctorService.updateById(zeroyDoctor);
        ZeroyUserinfo user = zeroyUserinfoService.getUserInfoByDoctorId(zeroyDoctor.getId());
        if (null != user && null != user.getIsBackUp() && user.getIsBackUp()) {
            //监管数据
            boolean back = healthCommissionBaseService.doctorAll(zeroyDoctor, user, false);
            if (!back) {
                return Result.error("卫健委接口调用异常");
            }
        }


        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "医生信息-通过id删除")
    @ApiOperation(value = "医生信息-通过id删除", notes = "医生信息-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        ZeroyDoctor zeroyDoctor = zeroyDoctorService.getById(id);
        zeroyDoctorService.removeById(id);

        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "医生信息-批量删除")
    @ApiOperation(value = "医生信息-批量删除", notes = "医生信息-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.zeroyDoctorService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "医生信息-通过id查询")
    @ApiOperation(value = "医生信息-通过id查询", notes = "医生信息-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") Long id) {
        ZeroyDoctor zeroyDoctor = zeroyDoctorService.getById(id);
        if (zeroyDoctor == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(zeroyDoctor);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param zeroyDoctor
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyDoctor zeroyDoctor) {
        return super.exportXls(request, zeroyDoctor, ZeroyDoctor.class, "医生信息");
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
        return super.importExcel(request, response, ZeroyDoctor.class);
    }

}
