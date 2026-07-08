package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;

import java.util.List;

public interface ICodexWeibaoTempService extends IService<CodexWeibaoTemp> {

    CodexWeibaoTemp getByProductCode(String productCode);

    void saveTemp(List<CodexWeibaoTemp> result);
}
