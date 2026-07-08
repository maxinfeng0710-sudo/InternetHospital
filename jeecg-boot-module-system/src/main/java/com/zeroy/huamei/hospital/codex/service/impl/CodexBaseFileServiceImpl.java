package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexBaseFileMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class CodexBaseFileServiceImpl extends ServiceImpl<CodexBaseFileMapper, CodexBaseFile> implements ICodexBaseFileService {

    @Override
    public List<CodexBaseFile> listByBaseIds(List<Long> baseIds) {
        return this.list(
                new LambdaQueryWrapper<CodexBaseFile>()
                        .in(CodexBaseFile::getBaseId, baseIds)
        );
    }

    @Override
    public void updateFile(CodexQianbs codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFile(CodexDingDang codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public void updateFile(CodexYuanLi codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public void updateFile(CodexShuWeiKang codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public void updateFile(CodexQiChengXing codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public void updateFile(CodexWeibaoAggregate codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFile(CodexYaoFangWang codex) {
        this.removeFile(codex.getBaseId());
        if (codex.getFiles() == null) {
            return;
        }
        List<CodexBaseFile> list = codex.getFiles().stream().map(a->{
            CodexBaseFile file = new CodexBaseFile();
            file.setBaseId(codex.getBaseId());
            file.setFilePath(a);
            return file;
        }).collect(Collectors.toList());
        this.saveBatch(list);
    }

    @Override
    public void updateFile(List<CodexBaseFile> list) {
        if (list.size() == 0) {
            return;
        }
        this.remove(
                new LambdaQueryWrapper<CodexBaseFile>()
                        .in(CodexBaseFile::getBaseId, list.stream().map(CodexBaseFile::getBaseId).collect(Collectors.toList()))
        );
        this.saveBatch(list);
    }

    @Override
    public void removeFile(Long baseId) {
        this.remove(new LambdaUpdateWrapper<CodexBaseFile>().eq(CodexBaseFile::getBaseId, baseId));
    }
}
