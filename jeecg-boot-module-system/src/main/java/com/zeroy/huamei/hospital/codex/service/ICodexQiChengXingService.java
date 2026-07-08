package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.codex.entity.CodexQiChengXing;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexQiChengXingUploadImage;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 启程星药品信息表
 * @Author: mxf
 * @Date: 2025-12-26
 */
public interface ICodexQiChengXingService extends IService<CodexQiChengXing> {

    IPage<CodexQiChengXing> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexQiChengXing> getAllInfoUnUpload();

    CodexQiChengXing getAllInfoById(Long codexId);

    CodexQiChengXing getAllInfoById(String codexId);

    IPage<CodexQiChengXingUploadImage> listImageNotUpload(BaseQuery query);

    Result<?> updateExcel(MultipartFile file, Integer menuId);

    ApiJDResult upAndDownYiLianShelves(String data);
}
