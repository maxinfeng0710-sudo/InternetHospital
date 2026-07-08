package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexHfqc;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * @Description: 汇方千草药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
public interface CodexHfqcMapper extends BaseMapper<CodexHfqc> {

    IPage<CodexHfqc> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexHfqc> page);

    void saveHfqcList(@Param("list") List<CodexHfqc> fusxList);

    List<CodexHfqc> getAllInfoUnUpload();

    CodexHfqc getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexHfqc getByCodeAndMenuId(@Param("code") String code,
                                 @Param("menuId") Integer menuId);
}
