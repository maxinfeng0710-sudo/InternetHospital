package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.codex.entity.CodexQianbs;
import com.zeroy.huamei.hospital.codex.entity.CodexShuWeiKang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexQianbsUploadImage;
import com.zeroy.huamei.hospital.codex.vo.CodexShuWeiKangUploadImage;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 数维康药品信息表
 * @Author: mxf
 * @Date: 2025/11/21
 */
public interface ICodexShuWeiKangService extends IService<CodexShuWeiKang> {

    IPage<CodexShuWeiKang> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexShuWeiKang> getAllInfoUnUpload();

    CodexShuWeiKang getAllInfoById(Long codexId);

    CodexShuWeiKang getAllInfoById(String codexId);

    IPage<CodexShuWeiKangUploadImage> listImageNotUpload(BaseQuery query);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
