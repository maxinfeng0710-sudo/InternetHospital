package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.codex.entity.CodexQianbs;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexQianbsUploadImage;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 仟佰岁药品信息表
 * @Author: lty
 * @Date: 2023-03-20
 */
public interface ICodexQianbsService extends IService<CodexQianbs> {

    IPage<CodexQianbs> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexQianbs> getAllInfoUnUpload();

    CodexQianbs getAllInfoById(Long codexId);

    CodexQianbs getAllInfoById(String codexId);

    IPage<CodexQianbsUploadImage> listImageNotUpload(BaseQuery query);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
