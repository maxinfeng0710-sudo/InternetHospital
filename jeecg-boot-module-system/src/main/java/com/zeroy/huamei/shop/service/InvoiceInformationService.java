package com.zeroy.huamei.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.shop.dto.InvoiceDataDTO;
import com.zeroy.huamei.shop.dto.InvoiceInformationDTO;
import com.zeroy.huamei.shop.entity.InvoiceInformation;

public interface InvoiceInformationService extends IService<InvoiceInformation> {

    InvoiceInformation saveOrUpdate(InvoiceInformationDTO dto);

    InvoiceInformation selectInvoiceInformation(InvoiceInformationDTO dto);

    void notificationInvoices(InvoiceDataDTO invoiceDataDTO);
}
