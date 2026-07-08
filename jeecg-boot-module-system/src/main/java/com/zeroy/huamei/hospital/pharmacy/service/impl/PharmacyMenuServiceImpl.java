package com.zeroy.huamei.hospital.pharmacy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyChannelConfigMapper;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyMenuMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.validation.ValidationException;
import java.util.Arrays;
import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacyMenuServiceImpl extends ServiceImpl<PharmacyMenuMapper, PharmacyMenu> implements IPharmacyMenuService {

    private final PharmacyChannelConfigMapper pharmacyChannelConfigMapper;

    private void updateNotDefaultByPharmacyId(Long pharmacyId) {
        this.update(
                new LambdaUpdateWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getPharmacyId, pharmacyId)
                        .set(PharmacyMenu::getIsDefault, false)
        );
    }

    @Override
    public void edit(PharmacyMenu menu) {
        if (menu.getIsDefault()) {
            // 修改其它为非默认
            this.updateNotDefaultByPharmacyId(menu.getPharmacyId());
        } else {
            // 检查有没有默认
            if (!this.hasDefaultByPharmacyId(menu.getPharmacyId(), menu.getId())) {
                throw new ValidationException("默认目录同一药店下必须开启一个");
            }
        }
        this.updateById(menu);
    }

    @Override
    public int countByPharmacyId(Long pharmacyId) {
        return this.count(
                new LambdaQueryWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getPharmacyId, pharmacyId)
        );
    }

    @Override
    public void add(PharmacyMenu menu) {
        if (menu.getIsDefault()) {
            this.updateNotDefaultByPharmacyId(menu.getPharmacyId());
        }
        this.save(menu);
    }

    @Override
    public PharmacyMenu getDefaultByPharmacy(Long pharmacyId) {
        return this.getOne(
                new LambdaQueryWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getPharmacyId, pharmacyId)
                        .eq(PharmacyMenu::getIsDefault, true)
        );
    }

    @Override
    public PharmacyMenu getByConfigAndPharmacyId(PharmacyChannelConfig config, Long pharmacyId) {
        PharmacyMenu result = null;
        if (config == null || StrUtil.isBlank(config.getMenuIds())) {
            result = this.getDefaultByPharmacy(pharmacyId);
        } else {
            List<String> menuIds = Arrays.asList(config.getMenuIds().split(","));
            List<PharmacyMenu> list = this.listByIds(menuIds);
            for (PharmacyMenu pharmacyMenu : list) {
                if (pharmacyMenu.getPharmacyId().equals(pharmacyId)) {
                    result = pharmacyMenu;
                    break;
                }
            }
        }
        if (result == null) {
            result = this.getDefaultByPharmacy(pharmacyId);
        }
        return result;
    }

    @Override
    public List<PharmacyMenu> getAllDefault() {
        return this.list(
                new LambdaQueryWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getIsDefault, true)
        );
    }

    @Override
    public List<PharmacyMenu> listByPharmacyId(Long pharmacyId) {
        return this.list(
                new LambdaQueryWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getPharmacyId, pharmacyId)
        );
    }

    private boolean hasDefaultByPharmacyId(Long pharmacyId, Integer excludeId) {
        return this.count(
                new LambdaQueryWrapper<PharmacyMenu>()
                        .eq(PharmacyMenu::getPharmacyId, pharmacyId)
                        .ne(PharmacyMenu::getId, excludeId)
                        .eq(PharmacyMenu::getIsDefault, true)
        ) > 0;
    }
}
