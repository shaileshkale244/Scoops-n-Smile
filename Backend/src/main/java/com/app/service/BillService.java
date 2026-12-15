package com.app.service;

import com.app.dto.BillDto;
import com.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface BillService {
    BillDto generateBill(BillDto billDto);

    BillDto getBillByOrderId(Long orderId);

    BillDto getBillById(Long id);

    BillDto updatePaymentStatus(Long billId, String status);

    PageResponse<BillDto> getAllBills(Pageable pageable);
}
