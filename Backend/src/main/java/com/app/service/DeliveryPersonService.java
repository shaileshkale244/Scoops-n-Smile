package com.app.service;

import org.springframework.data.domain.Pageable;

import com.app.dto.DeliveryPersonDto;
import com.app.dto.PageResponse;

public interface DeliveryPersonService {

	PageResponse<DeliveryPersonDto> getAllDeliveryPersons(Pageable pageable);

	DeliveryPersonDto getDeliverypersonById(Long id);

	DeliveryPersonDto addNewDeliveryperson(DeliveryPersonDto deliveryPersonDto);

	DeliveryPersonDto updateDeliveryperson(Long did, DeliveryPersonDto deliveryPersonDto);

	String deleteDeliveryperson(Long id);

}
