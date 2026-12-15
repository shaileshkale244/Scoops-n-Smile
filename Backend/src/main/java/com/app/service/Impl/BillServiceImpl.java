package com.app.service.Impl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dto.BillDto;
import com.app.dto.PageResponse;
import com.app.entities.Bill;
import com.app.entities.Order;
import com.app.entities.Order_Item;
import com.app.repository.BillRepository;
import com.app.repository.OrderRepository;
import com.app.service.BillService;

@Service
@Transactional
public class BillServiceImpl implements BillService {

	@Autowired
	private BillRepository billRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Override
	public BillDto generateBill(BillDto billDto) {
		Order order = orderRepository.findById(billDto.getOrderId())
				.orElseThrow(() -> new RuntimeException("Order not found with id: " + billDto.getOrderId()));

		Bill bill = new Bill();
		bill.setOrder(order);
		bill.setPayment_status("Unpaid");
		bill.setTotal(order.getItems().stream().mapToDouble(Order_Item::getSubtotal).sum());
		bill.setDate(LocalDate.now());
		Bill savedBill = billRepository.save(bill);
		return BillDto.fromEntity(savedBill);
	}

	@Override
	public BillDto getBillByOrderId(Long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
		Bill bill = billRepository.findByOrder(order);
		return BillDto.fromEntity(bill);
	}

	@Override
	public BillDto getBillById(Long id) {
		Bill bill = billRepository.findById(id).orElseThrow(() -> new RuntimeException("Bill not found with id: " + id));
		return BillDto.fromEntity(bill);
	}

	@Override
	public BillDto updatePaymentStatus(Long billId, String status) {
		Bill bill = billRepository.findById(billId).orElseThrow(() -> new RuntimeException("Bill not found with id: " + billId));
		bill.setPayment_status(status);
		Bill savedBill = billRepository.save(bill);
		return BillDto.fromEntity(savedBill);
	}

	@Override
	public PageResponse<BillDto> getAllBills(Pageable pageable) {
		Page<Bill> billPage = billRepository.findAll(pageable);
		return PageResponse.fromPage(billPage.map(BillDto::fromEntity));
	}
}
