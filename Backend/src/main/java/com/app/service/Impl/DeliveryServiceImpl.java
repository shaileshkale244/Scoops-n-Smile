package com.app.service.Impl;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.custom_exception.CustomException;
import com.app.dto.DeliveryDto;
import com.app.dto.PageResponse;
import com.app.entities.Bill;
import com.app.entities.Delivery;
import com.app.entities.Delivery_Person;
import com.app.entities.Order;
import com.app.entities.OrderStatus;
import com.app.entities.Otp;
import com.app.repository.BillRepository;
import com.app.repository.DeliveryPersonRepository;
import com.app.repository.DeliveryRepository;
import com.app.repository.OrderRepository;
import com.app.service.DeliveryService;
import com.app.service.EmailService;
import com.app.service.OtpService;

@Service
@Transactional
public class DeliveryServiceImpl implements DeliveryService {

	@Autowired
	private DeliveryRepository deliveryRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private OtpService otpService;

	@Autowired
	private EmailService emailService;

	@Autowired
	private DeliveryPersonRepository deliveryPersonRepository;

	@Autowired
	private BillRepository billRepository;

	@Override
	public DeliveryDto createDelivery(DeliveryDto deliveryDto) {
		Order order = orderRepository.findById(deliveryDto.getOrderId())
				.orElseThrow(() -> new CustomException("Order not found with id: " + deliveryDto.getOrderId()));

		Delivery delivery = new Delivery();
		Otp otp = otpService.createOtp(order);

		// send the otp to the customer
		emailService.sendOtpEmail(order.getCustomer().getEmail(), otp.getOtp_code());

		delivery.setOrder(order);
		delivery.setStatus("Pending");
		delivery.setOtp(otp);

		Bill bill = billRepository.findByOrder(order);
		if (bill != null) {
			bill.setPayment_status("Paid");
			billRepository.save(bill);
		}

		Delivery savedDelivery = deliveryRepository.save(delivery);
		return DeliveryDto.fromEntity(savedDelivery);
	}

	@Override
	public DeliveryDto getDeliveryById(Long id) {
		Delivery delivery = deliveryRepository.findById(id)
				.orElseThrow(() -> new CustomException("Invalid Delivery Id: " + id));
		return DeliveryDto.fromEntity(delivery);
	}

	@Override
	public DeliveryDto getDeliveryByOrderId(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new CustomException("Order not found with id: " + orderId));
		Delivery delivery = deliveryRepository.findByOrder(order)
				.orElseThrow(() -> new CustomException("Delivery not found for order: " + orderId));
		return DeliveryDto.fromEntity(delivery);
	}

	@Override
	public DeliveryDto updateDelivery(DeliveryDto deliveryDto) {
		Delivery delivery = deliveryRepository.findById(deliveryDto.getId())
				.orElseThrow(() -> new CustomException("Delivery not found with id: " + deliveryDto.getId()));

		if (deliveryDto.getStatus() != null) {
			delivery.setStatus(deliveryDto.getStatus());
		}
		if (deliveryDto.getDate() != null) {
			delivery.setDate(deliveryDto.getDate());
		}

		Delivery savedDelivery = deliveryRepository.save(delivery);
		return DeliveryDto.fromEntity(savedDelivery);
	}

	@Override
	public void deleteDelivery(Long id) {
		if (deliveryRepository.existsById(id)) {
			deliveryRepository.deleteById(id);
		} else {
			throw new CustomException("Deletion operation of delivery failed - not found: " + id);
		}
	}

	@Override
	public DeliveryDto assignDeliveryPerson(Long deliveryPersonId, Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new CustomException("Order not found with id: " + orderId));

		Delivery delivery = deliveryRepository.findByOrder(order)
				.orElseThrow(() -> new CustomException("Delivery not found for order: " + orderId));

		Delivery_Person deliveryPerson = deliveryPersonRepository.findById(deliveryPersonId)
				.orElseThrow(() -> new CustomException("Delivery person not found with id: " + deliveryPersonId));

		delivery.setDelivery_Person(deliveryPerson);
		Delivery savedDelivery = deliveryRepository.save(delivery);
		return DeliveryDto.fromEntity(savedDelivery);
	}

	@Override
	public Boolean verifyOtp(Long orderId, String otpCode) {
		if (otpService.validateOtp(orderId, otpCode)) {
			// update order and delivery status
			Order order = orderRepository.findById(orderId)
					.orElseThrow(() -> new CustomException("Order not found with id: " + orderId));
			Delivery delivery = deliveryRepository.findByOrder(order)
					.orElseThrow(() -> new CustomException("Delivery not found for order: " + orderId));

			order.setStatus(OrderStatus.DELIVERED);
			delivery.setStatus("Delivered");

			orderRepository.save(order);
			deliveryRepository.save(delivery);
			return true;
		}
		return false;
	}

	@Override
	public PageResponse<DeliveryDto> getDeliveriesByDeliveryPerson(Long deliveryPersonId, Pageable pageable) {
		Page<Delivery> deliveryPage = deliveryRepository.findDeliveriesByDeliveryPerson(deliveryPersonId, pageable);
		return PageResponse.fromPage(deliveryPage.map(DeliveryDto::fromEntity));
	}

	@Override
	public PageResponse<DeliveryDto> getAllDeliveries(Pageable pageable) {
		Page<Delivery> deliveryPage = deliveryRepository.findAll(pageable);
		return PageResponse.fromPage(deliveryPage.map(DeliveryDto::fromEntity));
	}

}
