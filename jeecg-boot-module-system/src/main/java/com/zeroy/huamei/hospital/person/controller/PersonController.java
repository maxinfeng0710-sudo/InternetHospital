package com.zeroy.huamei.hospital.person.controller;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.req.PersonReq;
import com.zeroy.huamei.hospital.person.service.IPersonService;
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

/**
 * @Description: 患者信息
 * @Author: zeroy-cloud
 * @Date: 2021-07-13
 * @Version: V1.0
 */
@Api(tags = "患者信息")
@RestController
@RequestMapping("/person")
@Slf4j
public class PersonController extends JeecgController<Person, IPersonService> {
    @Autowired
    private IPersonService personService;

    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 分页列表查询
     *
     * @param person
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "患者信息-分页列表查询")
    @ApiOperation(value = "患者信息-分页列表查询", notes = "患者信息-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(PersonReq person,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
//        QueryWrapper<Person> queryWrapper = QueryGenerator.initQueryWrapper(person, req.getParameterMap());
        QueryWrapper<Person> queryWrapper = new QueryWrapper<>();
        if(null != person.getName() && !"**".equals(person.getName())){
            String name = StrUtil.replace(person.getName(), "*", "");
            queryWrapper.like("name",name);
        }
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                // 患者不属于任何医院
                //queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        Page<Person> page = new Page<>(pageNo, pageSize);
        IPage<Person> pageList = personService.page(page, queryWrapper);
        for (Person record : pageList.getRecords()) {
            if (StrUtil.isNotBlank(record.getTelephone())) {
                record.setTelephone(DesensitizedUtil.mobilePhone(AesEncryptUtil.desEncrypt(record.getTelephoneDesEncrypt())));
            }
        }
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param person
     * @return
     */
    @AutoLog(value = "患者信息-添加")
    @ApiOperation(value = "患者信息-添加", notes = "患者信息-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Person person) {
        personService.save(person);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param person
     * @return
     */
    @AutoLog(value = "患者信息-编辑")
    @ApiOperation(value = "患者信息-编辑", notes = "患者信息-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Person person) {
        personService.updateById(person);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "患者信息-通过id删除")
    @ApiOperation(value = "患者信息-通过id删除", notes = "患者信息-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        personService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "患者信息-批量删除")
    @ApiOperation(value = "患者信息-批量删除", notes = "患者信息-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.personService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "患者信息-通过id查询")
    @ApiOperation(value = "患者信息-通过id查询", notes = "患者信息-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        Person person = personService.getById(id);
        if (person == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(person);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param person
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Person person) {
        return super.exportXls(request, person, Person.class, "患者信息");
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
        return super.importExcel(request, response, Person.class);
    }

}
