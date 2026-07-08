package com.zeroy.huamei.shop.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.shop.dto.*;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.query.ShopOrderQuery;
import com.zeroy.huamei.shop.query.SwkDataQuery;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import com.zeroy.huamei.shop.util.PdfZipUtil;
import com.zeroy.huamei.shop.vo.ShopOrderDetailVO;
import com.zeroy.huamei.shop.vo.ShopOrderListVO;
import com.zeroy.huamei.shop.vo.ShopOrderPageVO;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/shopOrder")
@RequiredArgsConstructor
@Slf4j
public class ShopOrderController {

    private final IShopOrderService shopOrderService;
    private final IPersonService personService;
    private final InvoiceInformationService invoiceInformationService;
    private final HuameiOrderServiceImpl huameiOrderService;

    /**
     * 管理平台订单页
     */
    @AutoLog(value = "管理平台订单页")
    @ApiOperation(value = "管理平台订单页", notes = "管理平台订单页")
    @GetMapping(value = "/page")
    public Result<?> page(ShopOrderQuery query) {
        IPage<ShopOrderPageVO> page = shopOrderService.page(query);
        return Result.OK(page);
    }

    @AutoLog(value = "修改配送状态")
    @ApiOperation(value = "修改配送状态", notes = "修改配送状态")
    @PutMapping(value = "/changeDeliveryStatus")
    public Result<?> changeDeliveryStatus(@RequestBody ShopOrder order) {
        ShopOrder old = shopOrderService.getById(order.getId());
        if (old == null || old.getPharmacy() != CodexBase.SOURCE_WEIBAO_AGGREGATE) {
            return Result.error("参数异常");
        }
        shopOrderService.update(
                new LambdaUpdateWrapper<ShopOrder>()
                        .eq(ShopOrder::getId, order.getId())
                        .set(ShopOrder::getDeliveryStatus, order.getDeliveryStatus())
        );
        return Result.OK();
    }

    /**
     * 管理平台商城订单导出
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(ShopOrderQuery query) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<ShopOrderPageVO> list = shopOrderService.queryList(query);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "商城订单");
        mv.addObject(NormalExcelConstants.CLASS, ShopOrderPageVO.class);
        ExportParams exportParams = new ExportParams("商城订单报表", "导出人:" + sysUser.getRealname(),"商城订单");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    /**
     * 去结算，生成订单
     */
    @AutoLog(value = "去结算，生成订单")
    @ApiOperation(value = "去结算，生成订单", notes = "去结算，生成订单")
    @PostMapping(value = "/createOrder")
    public Result<?> createOrder(@RequestBody @Validated CreateOrderDTO order,
                                 HttpServletRequest req) throws Exception {
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person person = personService.getByOpenId(wechatId);
        Integer orderId = shopOrderService.createOrder(order, person.getId());
        return Result.OK(orderId);
    }

    /**
     * 我的订单列表
     */
    @AutoLog(value = "我的订单列表")
    @ApiOperation(value = "我的订单列表", notes = "我的订单列表")
    @GetMapping(value = "/orderList")
    public Result<?> orderList(HttpServletRequest req) throws Exception {
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person person = personService.getByOpenId(wechatId);
        ShopOrderListVO result = shopOrderService.orderList(person.getId());
        return Result.OK(result);
    }

    /**
     * 订单详情页
     */
    @AutoLog(value = "订单详情页")
    @ApiOperation(value = "订单详情页", notes = "订单详情页")
    @GetMapping(value = "/orderDetail/{id}")
    public Result<?> orderDetail(@PathVariable("id") Integer orderId) throws Exception {
        ShopOrderDetailVO vo = shopOrderService.orderDetail(orderId);
        return Result.OK(vo);
    }

    /**
     * 订单是否走预下单
     */
    @AutoLog(value = "订单是否走预下单-生成")
    @ApiOperation(value = "订单是否走预下单", notes = "订单是否走预下单")
    @PostMapping(value = "/selectOrder")
    public Result<?> selectOrder(@RequestBody InvoiceInformationDTO dto) throws Exception {
        if("2".equals(dto.getType())){
            HuameiOrder huameiOrder = huameiOrderService.getById(dto.getHuameiOrderId());
            return Result.OK(huameiOrder);
        }else {
            ShopOrder shopOrder = shopOrderService.getById(dto.getHuameiOrderId());
            return Result.OK(shopOrder);
        }
    }

    /**
     * 根据商城订单ID获取订单明细
     */
    @GetMapping(value = "/getOrderExpressDetail")
    public Result<?> getOrderExpressDetail(@RequestParam("id") Long orderId) {
        List<HuameiExpressDetailVO> orderExpressDetail = shopOrderService.getOrderExpressDetail(orderId);
        log.info("getOrderExpressDetail:{}",orderExpressDetail);
        return Result.OK(orderExpressDetail);
    }

    /**
     * 修改订单地址
     */
    @AutoLog(value = "修改订单地址")
    @ApiOperation(value = "修改订单地址", notes = "修改订单地址")
    @PostMapping(value = "/changeOrderAddress")
    public Result<?> changeOrderAddress(@RequestBody ChangeAddressDTO dto) throws Exception {
        ShopOrderDetailVO vo = shopOrderService.changeAddress(dto);
        return Result.OK(vo);
    }

    /**
     * 报销配置
     */
    @AutoLog(value = "报销配置")
    @ApiOperation(value = "报销配置", notes = "报销配置")
    @PostMapping(value = "/reimbursement")
    public Result<?> reimbursement(@RequestBody ShopReimbursementDTO dto) throws Exception {
        shopOrderService.reimbursement(dto);
        return Result.OK();
    }

    /**
     * 益丰新增修改发票地址
     */
    @AutoLog(value = "益丰新增修改发票地址")
    @ApiOperation(value = "益丰新增修改发票地址", notes = "益丰新增修改发票地址")
    @PostMapping(value = "/invoiceInformation")
    public Result<?> invoiceInformation(@RequestBody InvoiceInformationDTO dto)  {
        log.info("益丰新增修改发票地址数据推送：{}", JSONObject.toJSONString(dto));
        InvoiceInformation vo = invoiceInformationService.saveOrUpdate(dto);
        if(StringUtils.isNotBlank(dto.getApplyAgain())){
            if(vo != null){
                if(vo.getSendStatue() == InvoiceDataDTO.SEND_STATUE_ONE){
                    return Result.OK(vo);
                } else {
                    InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                    invoiceDataDTO.setSendType(dto.getSendType());
                    HuameiOrder order = huameiOrderService.getById(dto.getHuameiOrderId());
                    if(order != null) {
                        invoiceDataDTO.setHuameiOrderId(order.getOutTradeNo());
                    } else {
                        /**商城**/
                        ShopOrder shopOrder = shopOrderService.getById(dto.getHuameiOrderId());
                        if(shopOrder != null) {
                            invoiceDataDTO.setHuameiOrderId(shopOrder.getOutTradeNo());
                        }
                    }
                    if(StringUtils.isNotBlank(invoiceDataDTO.getHuameiOrderId())) {
                        invoiceInformationService.notificationInvoices(invoiceDataDTO);
                        vo.setSendStatue(InvoiceDataDTO.SEND_STATUE_ONE);
                    }
                    return Result.OK(vo);
                }
            }
        }
        return Result.OK(vo);
    }

    /**
     * 查询益丰发票地址
     */
    @AutoLog(value = "查询益丰发票地址")
    @ApiOperation(value = "查询益丰发票地址", notes = "查询益丰发票地址")
    @PostMapping(value = "/selectInvoiceInformation")
    public Result<?> selectInvoiceInformation(@RequestBody InvoiceInformationDTO dto)  {
        InvoiceInformation vo = invoiceInformationService.selectInvoiceInformation(dto);
        return Result.OK(vo);
    }

    /**
     * 已完成发票信息主动推送
     */
    @AutoLog(value = "已完成发票信息主动推送")
    @ApiOperation(value = "已完成发票信息主动推送", notes = "已完成发票信息主动推送")
    @PostMapping(value = "/invoicesActivelyPushed")
    public Result<?> invoicesActivelyPushed(@RequestBody InvoiceInformationDTO dto)  {
        InvoiceInformation vo = invoiceInformationService.selectInvoiceInformation(dto);
        if(vo != null){
            if(vo.getSendStatue() == InvoiceDataDTO.SEND_STATUE_ONE){
                return Result.OK(vo);
            } else {
                InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                invoiceDataDTO.setSendType(dto.getSendType());
                invoiceDataDTO.setHuameiOrderId(dto.getHuameiOrderId());
                invoiceInformationService.notificationInvoices(invoiceDataDTO);
                vo.setSendStatue(InvoiceDataDTO.SEND_STATUE_ONE);
                return Result.OK(vo);
            }
        }
        return Result.OK(vo);
    }

    @AutoLog(value = "数维康报表查询")
    @ApiOperation(value = "数维康报表查询", notes = "数维康报表查询")
    @GetMapping(value = "/querySwkData")
    public Result<?> querySwkData(SwkDataQuery query){
        IPage<SwkDataDTO> result = shopOrderService.listShopBySwkData(query);
        return Result.OK(result);
    }



    @AutoLog(value = "数维康数据导出")
    @ApiOperation(value = "数维康数据导出", notes = "数维康数据导出")
    @RequestMapping(value = "/querySwkDataExportXls")
    public ModelAndView querySwkDataExportXls(SwkDataQuery query){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<SwkDataDTO> result = shopOrderService.listShopBySwkDataExportXls(query);
        log.info("result:{}",JSONArray.toJSONString(result));
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "数维康数据报表");
        mv.addObject(NormalExcelConstants.CLASS, SwkDataDTO.class);
        ExportParams exportParams = new ExportParams("数维康数据报表", "导出人:"+sysUser.getRealname(),"数维康数据报表");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, result);
        return mv;
    }



    @AutoLog(value = "数维康pdf病例数据批量导出")
    @ApiOperation(value = "数维康pdf病例数据批量导出", notes = "数维康pdf病例数据批量导出")
    @RequestMapping(value = "/querySwkDataPDFsExportXls")
    public ResponseEntity<byte[]> querySwkDataPDFsExportXls(@RequestBody @Validated SwkDataQuery query,HttpServletRequest request){
        IPage<SwkDataDTO> stringIPage = shopOrderService.listShopBySwkPDFData(query);
        ResponseEntity<byte[]>  zip = null;
        try {
            zip = PdfZipUtil.downloadPdfAndZip(request,stringIPage.getRecords(), "PDF");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return zip;
    }

}
