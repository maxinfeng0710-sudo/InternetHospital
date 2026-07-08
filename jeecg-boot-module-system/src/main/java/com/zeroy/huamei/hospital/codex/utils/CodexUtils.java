package com.zeroy.huamei.hospital.codex.utils;

import cn.hutool.core.bean.BeanUtil;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import org.springframework.stereotype.Component;

@Component
public class CodexUtils {

    /**
     * 搜索条件转为实体
     * @param menuId
     * @param codexQuery
     * @return
     */
    public CodexQuery getCodexQuery(Integer menuId,CodexQueryReq codexQuery) {
        CodexQuery cQuery = new CodexQuery();
        cQuery.setMenuId(menuId);
        BeanUtil.copyProperties(codexQuery,cQuery);
        return cQuery;
    }
}
