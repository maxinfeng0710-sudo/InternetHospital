/*
package com.zeroy.huamei.hospital.quartz;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;
import com.zeroy.huamei.hospital.api.jiuzt.service.ICodexSyncService;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexJiuztService;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.SpuQuery;
import com.zeroy.huamei.hospital.rpc.jiuzt.JiuztMallClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

*/
/**
 * 九州通药品同步
 *
 * @author lty
 *//*

@Slf4j
@Component
@RequiredArgsConstructor
public class JiuztCodexSyncJob {

    private final JiuztMallClient mallClient;
    private final ICodexSyncService codexSyncService;
    private final ICodexJiuztService codexJiuztService;
    private final ICodexBaseService codexBaseService;

    */
/**
     * 九州通药品同步
     *//*

    @Scheduled(cron = "0 0 0/1 * * ? ")
    public void sync() {
        // 1.限流：每次查询50个标品

        QueryWrapper<CodexSync> codexSyncQueryWrapper = new QueryWrapper<>();
        codexSyncQueryWrapper.eq("is_success", false);
        codexSyncQueryWrapper.last("limit 50");
        List<CodexSync> syncList = codexSyncService.list(codexSyncQueryWrapper);
        if (syncList.size() == 0) {
            log.info("九州通所有药品信息已同步");
            return;
        }
        log.info("九州通药品同步：" + syncList.size());

        // 处理下架的药品
        List<CodexSync> offCodexList = syncList.stream().filter(a -> CodexSync.TYPE_OFF.equals(a.getType())).collect(Collectors.toList());
        codexSyncService.syncSuccess(offCodexList);
        List<String> offCodes = offCodexList.stream().map(CodexSync::getCode).collect(Collectors.toList());
        List<CodexJiuzt> offCodex = codexJiuztService.listByCodes(offCodes);
        codexBaseService.off(offCodex);

        // 处理在架的药品
        List<CodexSync> updateCodexList = syncList.stream().filter(a -> !CodexSync.TYPE_OFF.equals(a.getType())).collect(Collectors.toList());
        List<String> onCodes = updateCodexList.stream().map(CodexSync::getCode).collect(Collectors.toList());
        List<CodexJiuzt> onCodex = codexJiuztService.listByCodes(onCodes);
        codexBaseService.on(onCodex);

        // 同步在架药品信息
        log.info("九州通药品同步，本次同步 " + updateCodexList.size() + " 条");
        SpuQuery spu = new SpuQuery(updateCodexList);
        List<CodexJiuzt> codexFromJiuzt = mallClient.getSpu(spu);
        if (codexFromJiuzt == null) {
            codexSyncService.syncFailed(updateCodexList);
            log.info("九州通药品同步异常");
            return;
        }

        // 整合添加的药品和更新的药品
        List<CodexJiuzt> addList = new ArrayList<>();
        List<CodexJiuzt> updateList = new ArrayList<>();
        Map<String, Long> codeIdMap = codexJiuztService.getCodeIdMap(codexFromJiuzt);
        for (CodexJiuzt codexJiuzt : codexFromJiuzt) {
            codexJiuzt.setId(codeIdMap.get(codexJiuzt.getCode()));
            if (codexJiuzt.getId() == null) {
                addList.add(codexJiuzt);
            } else {
                updateList.add(codexJiuzt);
            }
        }

        // 更新九州通药品库
        codexJiuztService.updateCodex(updateList);

        // 新增药品，需要保存九州通和基础药品库
        codexJiuztService.addCodex(addList);

        // 更新同步成功与否的标识
        codexSyncService.syncSuccess(updateCodexList);

        log.info("九州通药品同步完成");
    }

}
*/
