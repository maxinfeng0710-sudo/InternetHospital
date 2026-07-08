package com.zeroy.huamei.hospital.thirdParty.shopAudit.controller;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAuditLog;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.req.ShopAuditReq;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditLogService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.vo.ShopAuditListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @Description: 药房审批管理
 * @Author: zeroy-cloud
 * @Date:   2025-09-04
 * @Version: V1.0
 */
@Api(tags="药房审批管理")
@RestController
@RequestMapping("/shopAudit")
@RequiredArgsConstructor
@Slf4j
public class ShopAuditController extends JeecgController<ShopAudit, ShopAuditService> {

    // 日期格式：年月日时分秒
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");

    // 随机数位数
    private static final int RANDOM_LENGTH = 3;

	private final ShopAuditService shopAuditService;
    private final ShopAuditLogService shopAuditLogService;
    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;

	/**
	 * 分页列表查询
	 *
	 * @param pharmacy
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "药房审批管理-分页列表查询")
	@ApiOperation(value="药房审批管理-分页列表查询", notes="药房审批管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ShopAuditReq shopAuditReq,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        IPage<ShopAuditListVO> result = new Page<>(pageNo, pageSize);
		IPage<ShopAuditListVO> pageList = shopAuditService.queryPage(shopAuditReq, result);
		return Result.OK(pageList);
	}


    @AutoLog(value = "药房审批管理-详情查询")
    @ApiOperation(value="药房审批管理-详情查询", notes="药房审批管理-详情查询")
    @GetMapping(value = "/details")
    public Result<?> queryDetails(ShopAuditReq shopAuditReq) throws MalformedURLException, UnsupportedEncodingException {
        ShopAuditListVO shopAuditListVO = shopAuditService.queryDetails(shopAuditReq);
        return Result.OK(shopAuditListVO);
    }

    @AutoLog(value = "药房审批管理-添加修改")
    @ApiOperation(value="药房审批管理-添加修改", notes="药房审批管理-添加修改")
    @PostMapping(value = "/addOrEdit")
    public Result<?> addOrEdit(@RequestBody ShopAuditReq shopAuditReq) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //新增
        ShopAudit shopAudit = new ShopAudit();
        shopAudit.setPharmacyId(shopAuditReq.getShopId());
        shopAudit.setQualification(shopAuditReq.getQualification());
        shopAudit.setAuditStatus(shopAuditReq.getAuditStatus());
        if(StringUtils.isEmpty(shopAuditReq.getBatchNumber())){
            shopAudit.setBatchNumber(generateBatchNumber());
        } else {
            shopAudit.setBatchNumber(shopAuditReq.getBatchNumber());
        }
        if(shopAuditReq.getAuditStatus() != null &&
                (shopAuditReq.getAuditStatus() == ShopAudit.AUDIT_STATUS_REJECTED
                || shopAuditReq.getAuditStatus() == ShopAudit.AUDIT_STATUS_APPROVED)
        ){
            shopAudit.setRejectReason(shopAuditReq.getRejectReason());
            shopAudit.setBatchNumber(generateBatchNumber());
        }
        if(shopAuditReq.getAuditStatus() != null &&
                (shopAuditReq.getAuditStatus() == ShopAudit.AUDIT_STATUS_APPROVED ||
                shopAuditReq.getAuditStatus() == ShopAudit.AUDIT_STATUS_REJECTED)){
            shopAudit.setAuditTime(new Date());
        }
        if(shopAuditReq.getId() != null){
            shopAudit.setId(shopAuditReq.getId());
            shopAudit.setUpdateTime(new Date());
        }
        shopAuditService.saveOrUpdate(shopAudit);
        ShopAuditLog shopAuditLog = new ShopAuditLog();
        shopAuditLog.setShopAuditId(shopAudit.getId());
        shopAuditLog.setAuditName(sysUser.getRealname());
        shopAuditLog.setAuditTime(shopAudit.getAuditTime());
        shopAuditLog.setUploadType(shopAuditReq.getUploadType());
        shopAuditLog.setAuditStatus(shopAuditReq.getAuditStatus());
        shopAuditLog.setQualification(shopAuditReq.getQualification());
        if(StringUtils.isEmpty(shopAuditReq.getBatchNumber())){
            shopAuditReq.setBatchNumber(shopAudit.getBatchNumber());
        }
        shopAuditLog.setBatchNumber(shopAuditReq.getBatchNumber());
        if(shopAuditReq.getAuditStatus() != null && shopAuditReq.getAuditStatus() == ShopAudit.AUDIT_STATUS_REJECTED){
            shopAuditLog.setRejectReason(shopAuditReq.getRejectReason());
        }
        shopAuditLog.setUpdateTime(new Date());
        shopAuditLogService.save(shopAuditLog);

        LambdaUpdateWrapper<ShopAuditLog> wrapper = new LambdaUpdateWrapper<ShopAuditLog>()
                .eq(ShopAuditLog::getBatchNumber, shopAuditReq.getBatchNumber())
                .set(ShopAuditLog::getAuditStatus, shopAuditReq.getAuditStatus());
        shopAuditLogService.update(wrapper);
        return Result.OK("操作成功！");
    }

    @PostMapping("/uploadFile")
    public Result<String> uploadReleaseImg(@RequestParam("file") MultipartFile file,
                                           ShopAuditReq shopAuditReq) {
        String filePath = huaweiyunBOSTemplate.huaweixunbos(file);
        shopAuditReq.setUploadType(ShopAuditLog.UPLOAD_STATUS_UPLOADED);
        shopAuditReq.setQualification(filePath);
        shopAuditReq.setAuditStatus(ShopAudit.AUDIT_STATUS_PENDING);
        shopAuditReq.setBatchNumber(shopAuditReq.getBatchNumber());
        this.addOrEdit(shopAuditReq);
        return Result.OK("上传成功",filePath);
    }


    /**
     * 生成批次号
     * @return 唯一批次号字符串
     */
    public static String generateBatchNumber() {
        // 获取当前时间字符串
        String timeStr = DATE_FORMAT.format(new Date());

        // 生成指定长度的随机数
        int randomNum = generateRandomNumber(RANDOM_LENGTH);

        // 拼接时间和随机数，确保随机数位数不足时前面补0
        return timeStr + String.format("%0" + RANDOM_LENGTH + "d", randomNum);
    }

    /**
     * 生成指定长度的随机数
     * @param length 随机数长度
     * @return 随机数
     */
    private static int generateRandomNumber(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("随机数长度必须大于0");
        }

        // 计算最大值，例如3位则是999
        int max = (int) Math.pow(10, length) - 1;

        // 使用ThreadLocalRandom确保线程安全
        return ThreadLocalRandom.current().nextInt(0, max + 1);
    }
}
