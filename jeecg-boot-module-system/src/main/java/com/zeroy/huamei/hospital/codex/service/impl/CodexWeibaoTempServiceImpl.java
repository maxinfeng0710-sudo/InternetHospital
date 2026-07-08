package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoTempMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoTempService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexWeibaoTempServiceImpl extends ServiceImpl<CodexWeibaoTempMapper, CodexWeibaoTemp> implements ICodexWeibaoTempService {

    @Override
    public CodexWeibaoTemp getByProductCode(String productCode) {
        return this.getOne(new LambdaQueryWrapper<CodexWeibaoTemp>().eq(CodexWeibaoTemp::getProductCode, productCode));
    }

    @Override
    public void saveTemp(List<CodexWeibaoTemp> temps) {
        for (CodexWeibaoTemp temp : temps) {
            CodexWeibaoTemp old = this.getOne(
                    new LambdaQueryWrapper<CodexWeibaoTemp>()
                            .eq(CodexWeibaoTemp::getProductCode, temp.getProductCode())
            );
            if (old == null) {
                this.save(temp);
            } else {
                temp.setId(old.getId());
                this.updateById(temp);
            }
        }
    }
}
