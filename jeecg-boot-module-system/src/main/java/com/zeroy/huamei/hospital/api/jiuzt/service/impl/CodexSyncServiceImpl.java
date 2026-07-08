package com.zeroy.huamei.hospital.api.jiuzt.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;
import com.zeroy.huamei.hospital.api.jiuzt.mapper.CodexSyncMapper;
import com.zeroy.huamei.hospital.api.jiuzt.service.ICodexSyncService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author admin
 */
@Slf4j
@Service
@DS("hmService")
@AllArgsConstructor
public class CodexSyncServiceImpl extends ServiceImpl<CodexSyncMapper, CodexSync> implements ICodexSyncService {

    @Override
    public void syncSuccess(List<CodexSync> codexList) {
        if (codexList == null || codexList.size() == 0) {
            return;
        }
        Date update = new Date();
        for (CodexSync codexSync : codexList) {
            codexSync.setIsSuccess(true);
            codexSync.setRetryTimes(codexSync.getRetryTimes() + 1);
            codexSync.setUpdateTime(update);
        }
        this.updateBatchById(codexList);
    }

    @Override
    public void syncFailed(List<CodexSync> codexList) {
        if (codexList == null || codexList.size() == 0) {
            return;
        }
        Date update = new Date();
        for (CodexSync codexSync : codexList) {
            codexSync.setIsSuccess(false);
            codexSync.setRetryTimes(codexSync.getRetryTimes() + 1);
            codexSync.setUpdateTime(update);
        }
        this.updateBatchById(codexList);
    }
}
