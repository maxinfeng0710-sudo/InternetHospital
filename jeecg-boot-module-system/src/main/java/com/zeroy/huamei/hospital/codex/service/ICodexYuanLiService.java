package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.codex.entity.CodexYuanLi;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexYuanLiUploadImage;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 原力药品信息表
 * @Author: qyw
 * @Date: 2025-04-14
 */
public interface ICodexYuanLiService extends IService<CodexYuanLi> {

    IPage<CodexYuanLi> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexYuanLi> getAllInfoUnUpload();

    CodexYuanLi getAllInfoById(Long codexId);

    CodexYuanLi getAllInfoById(String codexId);

    IPage<CodexYuanLiUploadImage> listImageNotUpload(BaseQuery query);

    Result<?> updateExcel(MultipartFile file, Integer menuId);

    ApiJDResult upAndDownYiLianShelves(String data);
}
