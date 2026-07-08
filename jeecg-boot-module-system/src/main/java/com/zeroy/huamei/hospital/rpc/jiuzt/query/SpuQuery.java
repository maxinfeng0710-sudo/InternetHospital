package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 标品查询参数
 *
 * @author lty
 */
@Data
public class SpuQuery {
    /**
     * 标品id数组
     */
    private List<String> codeList;

    public SpuQuery(){}

    public SpuQuery(List<CodexSync> list){
        List<String> codeList = new ArrayList<>();
        for (CodexSync codexSync : list) {
            codeList.add(codexSync.getCode());
        }
        this.codeList = codeList;
    }

    public SpuQuery(CodexJiuzt codexJiuzt){
        List<String> codeList = new ArrayList<>();
        codeList.add(codexJiuzt.getCode());
        this.codeList = codeList;
    }
}
