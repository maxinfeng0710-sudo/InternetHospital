package com.zeroy.huamei.hospital.api.yifeng.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.common.util.OpenApiAES;
import com.zeroy.huamei.hospital.api.yifeng.dto.*;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYfService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetailRealTime;
import com.zeroy.huamei.hospital.thirdParty.yifeng.mail.EmailSender;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailRealTimeService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailService;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qye
 */
@Api(tags = "益丰API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/unified")
@Slf4j
public class YfController {

    private final IShopOrderService shopOrderService;
    private final ICodexYfService iCodexYfService;
    private final ICodexBaseService codexBaseService;
    private final IYfExpressDetailService iYfExpressDetailService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPrescriptionService prescriptionService;
    private final InvoiceInformationService invoiceInformationService;

    private final IYfExpressDetailRealTimeService iYfExpressDetailRealTimeService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IBusinessSystemClient businessSystemClient;

    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

    public static void main(String[] args) {
        String json= OpenApiAES.decode("FF0598EDD6E277C19B4F16F75A0DF40502AB0924FC5148C768680E84EF562A48C2E5A1A51267AA09E4980619413EF3FEBB93653CFFE925480267C72924B474ECF08CCB2C4B4B29CBDA6D6B44068213A8DF6081B38302E3CBA58BAE356450A7FDA68A2C32A2FF17903C38AE82C7DB795CB00F9D3695D90B59638B2BA965F3060991C39B785A415F92085D73CD876C2B0E037163B2575D714675CE30861697EA325171BC18B8A525F18F17749FCE53F10C8DB3327B9318B7E6CF0AAE28E00B0C423193A0BCD59EFFB45B866F0238D54BF5E650C1E29AF980E8E0626BDDD1A750563810846328B4925CC65B4815CAD85F5B0323F3E50D077AF3FB56EFFE6A4D74A537B716EDD3B33974D9519D66A8E25D48DC37AB27220A63EB030E8B2B8B0CD49A0C1C4142F67A1288543CE69DCA95E7918CCF53AFF49AFBA7D9F13BC6E7ECD85E1C34B3022589370BD9BA10658B887A6E96E89B3C8A5B3A7F6CA36EC153E374F1C9AED5912F9B3A29B288415CACA3FCB9C177341A6EDAE5533A6F2D77E85810BD4AD5A4DB3DE76C66F53D8FA1BB841539B4302341B6FD4CBC0B55F1DB2086EE8E3F624B40849749BF69E92BAB934508BA9B3FB2B04E97859E3E6285140DE13C205FE1EA11E5ADFF858548633B1EB957578BE97441DB4203EA5F23E7062CDB49EBFD0EC65A7C1E8A167C0F301FA8915A32C668627F28AFA5C47B0327EF2EC6C4DF7991F9F0509E6C9B609F2BADD0150468A963F37925DCB90D56B71F4E65B5E7708257412217876949810BF80C54D3357D57EABE8F13A552823BE71AAF7BB4E99F630ED176A7DBF72981C7664C57017B0898B8AFE3D355FEF42CA76B9998EE05270892033BA4059CA2602B3EE61D4D9AA232DDDB2D1C0122006334D2AFDE406D8C6600669624857B057895043741DAE4B722481BC2587C8FFD9A979C2C853DE116795B57B0D01EA97CF0EDFCEEEB056F08DABAC821653E1F2B1454040AF99DA5F74D13399E63829D0908DB0B66B9F3DF6ED66FD30E3201AFB721D463235EC1FCBAEB3D12E96B1C5521158A35D23272AD1AD48E3B5E0C7F137C8725BAF8C416438F7A134565DA72B0C9DE0B79713C0A9C757D3B1A772E51277ADAA8F5209171D31433ADA7186D08A377B783CB79C2D6B103A0D503D5D0A272F7B921DE8ECBEA179C8CDCB612E1BEF54919D5F87218D6B9F5334E6E2B463F1162996A0490029D6DF05F371A3C696EBD544833691B6ADEFF08DB1B1B45541962F6A63BB76E91670B6242593943F067340DF474B280A2007B47FF1A3F13FA91C1BEED93B94D3D245809242D264899307F9EE2DB4C41EF34079095918D08311AD56DB06BD5FC35D924F08FC8E1C7B9ED4C4D0A09495C968CC3EA2998F123729CFE18A10FDCE340B2A1F4A5B51E71FEED049EFB0764D63F3D623168BCD05541CC8022CC32557D61755E9297DCFAD7F510084074FEC53B4ACE80AB261C872C79DCF1578643375EDE100578274338EA84144491DC0BB97029722323D4B4734473FA87C93B164FA63D0C81EC45B03A53D6163AAF00FCE142A6F8CC93DAAE0CEB36FBA27598EF84AEBAA360B09C01BF8412B58EE4C6F2986E4D7128EA609F1D5B9A303B7867D5580F676796FCEFC4B40435BF5C78DC26CDBFC0483C971041879237973D96B01873B7469E169C545E0EE5FDDBCBD47CA782955576B7D4EEC89FD9716FFD1BF5AEAB305EE8C788D4CE8D2A8669B8DB87F2C081322D9AD75AFB806723CE867D65C59B74647C1C79BCE7A6F45022554F1878F1D84F6D404F96935FD98861DA01F8DBADB9B889BE7E86ED628CB20731C6E6635B960B9CFDF76C7884C296361CC1B9F167425629B72845F55D0709179A3C8972AA7704A5D0EEB8257F2AD7C68E9C4CE2587BCF63D918F9C61BF64CF22BADDB8901C709BEA69D5A4C711E4768C60C3F280E930CF2FAB9A4B312B7F4788D5E947B36AAB8FC9067612BEC01EE50B8295EEDDCF1B984400ED04F37B4CE5C665EDB84D815A20C22ADEC93CD633CB2CBDE36B358A41366257ED01F30C4DE4B2BAF52DEEF3DA8C8CDF435FB1BD78AEEA3016B6E9F3C93BA73683315B028E24D186121B4806689CFF81811FA402FA3707B679AC9E9FA111A9DD8CC1C5EE8E9CFCCD3A1898E6EDE817E73FC941D48A6A6F9D5AC59985DF9E5BDBFD04828F17C4E44BA576EFD88C6900295D5E529644C6D96A0A9A115A01E2C6056270730669C7A5FFEA198E7E59877119D58878029065B2EDE6B4F68E77861ABFFDF963994FE97D1FA21D60551E1BB0E75A82631C9496F8E7C864033F8CDE0EDA0246E2FC5944B94097C0995B58EDF102A0AA6409C332B86E0D010AD58A06513DEDF504D05DEB009A9C1E42C82BFE614BCDA4B97851748905DE1739276CECC01B0087A536F929321F65EC03A63DB9DF311E2FA465C7A0E90E79C52AC41B2CAFF1516AFB1130FD15DC92FFD0B53AA1F5E4120F1545C6A06033623B44DF341A86198963DDF4FE020FB11E56C94EC8882D2DA80442748A736D3B50FCD263F0D784CA8DC97575A742ECC065BEEF702C947A144E032CE3609F0FBD70C4B7E113C888AE688F9DE634F73E6C888FA84C5CE9EF3EF83978633217DEB8327170B73107E28D436EFF7D9E149CA42EA17655E9437CC99CEC26932C35CCFE3AFE6E317E32AAD528EEF9F383073927CC5A3CCC6FBFB83CDA1ABD0AAB73AB041A9F5037AD59AF3573BB782EB9AC239743B0A31CB7AE12752E95B03D63C991E85395921625F1A3E803C55058D93DB27535F3775276D01AA0BD6A654FEEDF179FCD1F76379427D90F21A23B2B64D9558451F038CEFD0EFBEAA5635B74C7BF37245AE824E0B62B8EA09AD80B0071F9AB295D37BBBEDF3C188F3B98B966B800338E14693FF338211BBA8AEE7132DE09F7FA2525D46616F92D3E5365D8FE4663809350FD35D9E3736F94E9FFF538821E3FE7497421156082F3866BFFA207FF94C47181B536774369504080266997B09F9F09417035C44ABDFAFFA23B26C73FC6EC13B5EBDCCA9D9F570FD5750936AB7F8C495328EB61037CDCD9C5C028B0FA638A1399842A1716D873A915BA28D0E47AFC4AFEEE37E15397C952521CC893915AEC30345EDFE452E677FA5DB4AA2366874F1AA7116B0648457BCCFF703BB61AFADBEE6FD68741A3ADDF44A7C71AB60D1E701DF2B0D2C2EBFBBD3F946CA8FA5335B04D523E589A65F7C155D6226987D5DB360AF3BF5BD52436F7A7459455DA831E51ECB0E73A5012D7FEAFF8C917AF8BAD74CF7A0843B1E879C028EB4869B2C1339D04C02412AC63D1EF81F9A41F1DE6FF3417947D756A2063F75D01A9AD877C3BAE64519BD5DE2114BD558FA42F877C8B206E1294FF428316057BCA5ACA70242B47BAC8149A8180516112ECE8E6C802CD7FF8BCE7AE308FF0996242A78B36DBB25967C7859F82E3FF6B7612F9B5CAC3CD86A605B9455ABC6A39D6FF2A15FEC664BA720EB298B89AA7163F82293444D66732544482C9C4FB85FE5F548C5C7E78FFF50031A461CA9BEA84F16A4653E28EA1E03B63F575EA337BE0B8FE9D51AFAC1CF4BA25CDB25A683DC1C8E7AC10F640894D2AF15FF36DDAD07D5B67C2DB3594DD1BAD59150D41BA8E5A1A5D915FE2ED0B095F70B9B1EDE604CC2D9552862D69751847B3B75D0AF86E9EA280DCADFF762127C3DF3FABAF573EA0D92B4E63A9100245C26901DA363E0D2C2243A8CF0BD714A5DECE7663F4320FBF847504E362E618C9222620F0C382D3F83668D5B7134F6405BEBB6290B7143D05B19D16AB39005E4B96DA345D2AA192DB26FA3D189B217C93A2D988F59CF45E1034C36E5F2D7AAF96269C0E6A3F0458E9914E2845F934CEE88822DE1A2ED526E1CE2D9C72D289B6841D7FD369358C975AFEC046E61102875D4B85733839D12AFF17F4583AB42D512953A6FAB01F42C60DEE77A2FDAB2577CC1E56FF97C07D77AAF4B08F551440940FD3BEBDDED5AD59AE9DD439B90B07A0A61FBACF828613338D65E");
        System.out.printf(json);

    }
    /**
     * 商品库存同步
     */
    @SecurityParameter
    @RpcLog("商品库存同步")
    @PostMapping("/inventorySynchronization")
    public ApiResult inventorySynchronization(@RequestBody InventorySynchronizationDTO inventorySynchronizationDTO) throws IOException {
        log.info("商品库存同步-------------------------");
        log.info("inventorySynchronization：{}", inventorySynchronizationDTO);
        String json= OpenApiAES.decode(inventorySynchronizationDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        List<InventorySynchronizationDTO> dtoList = objectMapper.readValue(
                json, new TypeReference<List<InventorySynchronizationDTO>>() {}
        );
        for(InventorySynchronizationDTO dto : dtoList) {
            List<CodexYf> list = iCodexYfService.list(new LambdaQueryWrapper<CodexYf>()
                    .eq(CodexYf::getCode, dto.getMedicineId()));
            if (list.size() == 0) {
                continue;
            }
            List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().in(CodexBase::getId, list.stream().map(CodexYf::getBaseId).collect(Collectors.toList())));
            if (codexBases.size() == 0) {
               continue;
            }
            for (CodexBase codexBase : codexBases) {
                codexBase.setStock(new BigDecimal(dto.getInventory()));
                codexBase.setUpdateTime(new Date());
            }
            this.codexBaseService.updateBatchById(codexBases);
        }
        return ApiResult.success();
    }

    /**
     * 商品价格同步
     */
    @SecurityParameter
    @RpcLog("商品价格同步")
    @PostMapping("/priceSynchronization")
    public ApiResult priceSynchronization(@RequestBody PriceSynchronizationDTO priceSynchronizationDTO) throws IOException {
        log.info("商品价格同步-------------------------");
        log.info("priceSynchronization：{}", priceSynchronizationDTO);
        String json= OpenApiAES.decode(priceSynchronizationDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        List<PriceSynchronizationDTO> dtoList = objectMapper.readValue(
                json, new TypeReference<List<PriceSynchronizationDTO>>() {}
        );
        log.info("priceSynchronization：{}", dtoList.toString());
        for(PriceSynchronizationDTO dto : dtoList) {
            List<CodexYf> list = iCodexYfService.list(new LambdaQueryWrapper<CodexYf>()
                    .eq(CodexYf::getCode, dto.getMedicineId()));
            if (list.size() == 0) {
               continue;
            }
            List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().in(CodexBase::getId, list.stream().map(CodexYf::getBaseId).collect(Collectors.toList())));
            if (codexBases.size() == 0) {
                continue;
            }
            for (CodexBase codexBase : codexBases) {
                codexBase.setPrice(new BigDecimal(dto.getPrice()));
                codexBase.setUpdateTime(new Date());
            }
            this.codexBaseService.updateBatchById(codexBases);
        }
        return ApiResult.success();
    }

    /**
     * 商品上下架同步
     */
    @SecurityParameter
    @RpcLog("商品上下架同步")
    @PostMapping("/upAndDownShelves")
    public ApiResult upAndDownShelves(@RequestBody UpAndDownShelvesDTO upAndDownShelvesDTO) throws IOException {
        String json= OpenApiAES.decode(upAndDownShelvesDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        List<UpAndDownShelvesDTO> upAndDownShelvesDTOS = objectMapper.readValue(
                json, new TypeReference<List<UpAndDownShelvesDTO>>() {}
        );
        //log.info("upAndDownShelves：{}", upAndDownShelvesDTOS);
        for(UpAndDownShelvesDTO dto : upAndDownShelvesDTOS) {
            List<CodexYf> list = iCodexYfService.list(new LambdaQueryWrapper<CodexYf>()
                    .eq(CodexYf::getCode, dto.getMedicineId()));
            if (list.size() == 0) {
                return ApiResult.fail(ApiResult.CodeEnum.FAIL);
            }
            for (CodexYf codexYf : list) {
                codexYf.setGoodsState(Integer.valueOf(dto.getState()));
            }
            this.iCodexYfService.updateBatchById(list);
        }
        return ApiResult.success();
    }

    /**
     * O2O推送物流消息 - 通过
     */
    @SecurityParameter
    @RpcLog("O2O推送物流消息")
    @PostMapping("/logisticsInformation")
    public ApiResult logisticsInformation(@RequestBody LogisticsInformationDTO logisticsInformationDTO) throws IOException {
        log.info("O2O推送物流消息-------------------------");
        log.info("logisticsInformation：{}", logisticsInformationDTO);
        String json= OpenApiAES.decode(logisticsInformationDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        LogisticsInformationDTO dto =  objectMapper.readValue(
                json, new TypeReference<LogisticsInformationDTO>() {}
        );
        log.info("logisticsInformation：{}", dto);
        YfExpressDetail yfExpressDetail = iYfExpressDetailService.getOne(new LambdaQueryWrapper<YfExpressDetail>().eq(YfExpressDetail::getThirdPartyId, dto.getThirdPartyId()));
        if(yfExpressDetail == null){
            yfExpressDetail = new YfExpressDetail();
            yfExpressDetail.setThirdPartyId(dto.getThirdPartyId());
            yfExpressDetail.setRiderName(dto.getRiderName());
            yfExpressDetail.setStatus(Integer.valueOf(dto.getStatus()));
            yfExpressDetail.setRiderPhone(dto.getRiderPhone());
            yfExpressDetail.setOperationTime(new Date());
            yfExpressDetail.setIntraCityCompany("同城配送");
            yfExpressDetail.setSameCityTrackingNumber(dto.getSameCityTrackingNumber());
        } else {
            yfExpressDetail.setThirdPartyId(dto.getThirdPartyId());
            yfExpressDetail.setRiderName(dto.getRiderName());
            yfExpressDetail.setStatus(Integer.valueOf(dto.getStatus()));
            yfExpressDetail.setRiderPhone(dto.getRiderPhone());
            yfExpressDetail.setOperationTime(new Date());
            yfExpressDetail.setIntraCityCompany("同城配送");
            yfExpressDetail.setSameCityTrackingNumber(dto.getSameCityTrackingNumber());
        }
        iYfExpressDetailService.saveOrUpdate(yfExpressDetail);

        YfExpressDetailRealTime yfExpressDetailRealTime = new YfExpressDetailRealTime();
        yfExpressDetailRealTime.setThirdPartyId(dto.getThirdPartyId());
        yfExpressDetailRealTime.setRiderName(dto.getRiderName());
        yfExpressDetailRealTime.setStatus(Integer.valueOf(dto.getStatus()));
        yfExpressDetailRealTime.setRiderPhone(dto.getRiderPhone());
        yfExpressDetailRealTime.setOperationTime(new Date());
        yfExpressDetailRealTime.setIntraCityCompany("同城配送");
        yfExpressDetailRealTime.setSameCityTrackingNumber(dto.getSameCityTrackingNumber());
        iYfExpressDetailRealTimeService.save(yfExpressDetailRealTime);

        /**处方**/
        HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getOutTradeNo, dto.getThirdPartyId()));
        if(order != null) {
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            if (dto.getStatus() == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING) {
                if (ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST != prescription.getExpressStatus()) {
                    prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
                    prescriptionService.updateById(prescription);
                } else {
                    log.info("只记录订单轨迹信息！");
                }
            } else if (dto.getStatus() == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
                prescriptionService.updateById(prescription);
            } else if (dto.getStatus() == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
                prescriptionService.updateById(prescription);
            } else if (dto.getStatus() == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK) {
                /**特殊处理--退款逻辑**/
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK);
                prescriptionService.updateById(prescription);
            }
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutTradeNo, dto.getThirdPartyId()));
            if (dto.getStatus() == ShopOrder.DELIVERY_STATUS_DISPENSING) {
                if (shopOrder.getDeliveryStatus() != ShopOrder.DELIVERY_STATUS_SEND_POST) {
                    shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_DISPENSING);
                } else {
                    log.info("只记录订单轨迹信息！");
                }
            } else if (dto.getStatus() == ShopOrder.DELIVERY_STATUS_SEND_POST) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_POST);
                shopOrder.setFinishTime(new Date());
            } else if (dto.getStatus() == ShopOrder.DELIVERY_STATUS_WAITING) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_WAITING);
            } else if (dto.getStatus() == ShopOrder.DELIVERY_STATUS_SEND_BACK) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_BACK);
            }
            shopOrderService.updateById(shopOrder);
        }
        return ApiResult.success();
    }

    /**
     * 推送发票消息
     */
    @SecurityParameter
    @RpcLog("推送发票消息")
    @PostMapping("/invoiceMessage")
    public ApiResult invoiceMessage(@RequestBody InvoiceMessageDTO invoiceMessageDTO) throws IOException {
        log.info("推送发票消息-------------------------");
        log.info("invoiceMessage：{}", invoiceMessageDTO);
        String json= OpenApiAES.decode(invoiceMessageDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        InvoiceMessageDTO dto =  objectMapper.readValue(
                json, new TypeReference<InvoiceMessageDTO>() {}
        );
        log.info("invoiceMessage：{}", dto);
        /**处方**/
        HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getOutTradeNo, dto.getThirdPartyId()));
        InvoiceInformation invoiceInformation;
        if(order != null) {
            invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,order.getId()));
            if(invoiceInformation != null){
                invoiceInformation.setInvoiceUrl(dto.getInvoiceUrl());
                invoiceInformationService.updateById(invoiceInformation);
                if(StringUtils.isNoneBlank(invoiceInformation.getEmail())){
                    EmailSender.sendHtmlMail(invoiceInformation.getEmail(),invoiceInformation.getInvoiceUrl());
                }
            }
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutTradeNo, dto.getThirdPartyId()));
            invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,shopOrder.getId()));
            if(invoiceInformation != null){
                invoiceInformation.setInvoiceUrl(dto.getInvoiceUrl());
                invoiceInformationService.updateById(invoiceInformation);
                if(StringUtils.isNoneBlank(invoiceInformation.getEmail())){
                    EmailSender.sendHtmlMail(invoiceInformation.getEmail(),invoiceInformation.getInvoiceUrl());
                }
            }
        }
        return ApiResult.success();
    }

    /**
     * 订单状态推送
     */
    @SecurityParameter
    @RpcLog("订单状态推送")
    @PostMapping("/pushOrderStatus")
    public ApiResult pushOrderStatus(@RequestBody OrderStatusDTO orderStatusDTO) throws IOException {
        log.info("订单状态推送-------------------------");
        log.info("orderStatusDTO：{}", orderStatusDTO);
        String json= OpenApiAES.decode(orderStatusDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OrderStatusDTO dto =  objectMapper.readValue(
                json, new TypeReference<OrderStatusDTO>() {}
        );
        log.info("orderStatusDTO：{}", dto);
        /**处方**/
        HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getOutTradeNo, dto.getThirdPartyId()));
        if(order != null) {
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            if (dto.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND || dto.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_FOUR ) {
                prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                prescription.setRefundRemark(dto.getRemark());
                prescriptionService.updateById(prescription);
                order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                huameiOrderService.updateById(order);
                QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                if(interrogation != null) {
                    String source = interrogation.getSource();
                    Integer quanyiId = order.getDiscountId();
                    if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
                        if (quanyiId != null) {
                            businessSystemClient.returnOfRights(quanyiId);
                        }
                    }
                }
            } else if(dto.getStatus() == 2){
                //微信支付
                if(order.getStatus() != ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID){
                    log.info("进入微信支付益丰处方：{}",dto.getThirdPartyId());
                    iCodexYfService.prescriptionPayNotify(dto.getThirdPartyId());
                }
            }
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutTradeNo, dto.getThirdPartyId()));
            if (dto.getStatus() == ShopOrder.STATUS_REFUND || dto.getStatus() == ShopOrder.STATUS_EXPIRE ) {
                shopOrder.setRefundRemark(dto.getRemark());
                shopOrder.setStatus(ShopOrder.STATUS_REFUND);
                shopOrderService.updateById(shopOrder);
            } else if(dto.getStatus() == ShopOrder.STATUS_PAID){
                //微信支付
                if(shopOrder.getStatus() !=  ShopOrder.STATUS_PAID) {
                    log.info("进入微信支付益丰商城：{}", dto.getThirdPartyId());
                    shopOrderService.shopYfPayNotify(dto.getThirdPartyId());
                }
            }
        }
        return ApiResult.success();
    }
}
