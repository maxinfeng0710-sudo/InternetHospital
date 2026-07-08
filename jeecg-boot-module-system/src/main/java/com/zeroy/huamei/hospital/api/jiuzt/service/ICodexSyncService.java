package com.zeroy.huamei.hospital.api.jiuzt.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;

import java.util.List;

/**
 * @author lty
 */
public interface ICodexSyncService extends IService<CodexSync> {
    void syncSuccess(List<CodexSync> offCodexList);

    void syncFailed(List<CodexSync> updateCodexList);
}
