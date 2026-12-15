package com.app.service;

import com.app.dto.DeliveryDto;
import com.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DeliveryService {
    DeliveryDto createDelivery(DeliveryDto deliveryDto);

    DeliveryDto getDeliveryById(Long id);

    DeliveryDto getDeliveryByOrderId(Long orderId);

    DeliveryDto updateDelivery(DeliveryDto deliveryDto);

    void deleteDelivery(Long id);

    DeliveryDto assignDeliveryPerson(Long deliveryPersonId, Long orderId);

    Boolean verifyOtp(Long orderId, String otpCode);

    PageResponse<DeliveryDto> getDeliveriesByDeliveryPerson(Long deliveryPersonId, Pageable pageable);

    PageResponse<DeliveryDto> getAllDeliveries(Pageable pageable);
}