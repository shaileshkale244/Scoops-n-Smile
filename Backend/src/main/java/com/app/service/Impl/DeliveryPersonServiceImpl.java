package com.app.service.Impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.DeliveryPersonDto;
import com.app.dto.PageResponse;
import com.app.entities.Delivery_Person;
import com.app.repository.DeliveryPersonRepository;
import com.app.service.DeliveryPersonService;

@Service
@Transactional
public class DeliveryPersonServiceImpl implements DeliveryPersonService {

	@Autowired
	private DeliveryPersonRepository deliveryPersonRepository;
	@Autowired
	private PasswordEncoder encoder;

	@Override
	public PageResponse<DeliveryPersonDto> getAllDeliveryPersons(Pageable pageable) {
		Page<Delivery_Person> page = deliveryPersonRepository.findAll(pageable);
		return new PageResponse<>(page.map(DeliveryPersonDto::fromEntity));
	}

	@Override
	public DeliveryPersonDto getDeliverypersonById(Long id) {
		Optional<Delivery_Person> optional = deliveryPersonRepository.findById(id);
		return optional.map(DeliveryPersonDto::fromEntity)
				.orElseThrow(() -> new CustomException("Invalid Delivery id"));
	}

	@Override
	public DeliveryPersonDto addNewDeliveryperson(DeliveryPersonDto deliveryPersonDto) {
		Delivery_Person entity = deliveryPersonDto.toEntity();
		entity.setPassword(encoder.encode(entity.getPassword()));
		Delivery_Person saved = deliveryPersonRepository.save(entity);
		return DeliveryPersonDto.fromEntity(saved);
	}

	@Override
	public DeliveryPersonDto updateDeliveryperson(Long did, DeliveryPersonDto deliveryPersonDto) {
		if (deliveryPersonRepository.existsById(did)) {
			Delivery_Person existing = deliveryPersonRepository.findById(did).orElseThrow();
			existing.setName(deliveryPersonDto.getName());
			existing.setEmail(deliveryPersonDto.getEmail());
			existing.setPhone(deliveryPersonDto.getPhone());
			existing.setVehDetails(deliveryPersonDto.getVehDetails());
			if (deliveryPersonDto.getPassword() != null && !deliveryPersonDto.getPassword().isEmpty()) {
				existing.setPassword(encoder.encode(deliveryPersonDto.getPassword()));
			}
			Delivery_Person saved = deliveryPersonRepository.save(existing);
			return DeliveryPersonDto.fromEntity(saved);
		}
		throw new CustomException("Invalid Delivery Person Id");
	}

	@Override
	public String deleteDeliveryperson(Long id) {
		if (deliveryPersonRepository.existsById(id)) {
			deliveryPersonRepository.deleteById(id);
			return "Delivery person removed";
		}
		throw new CustomException("Delivery Person Custom Operation failed");
	}

}
