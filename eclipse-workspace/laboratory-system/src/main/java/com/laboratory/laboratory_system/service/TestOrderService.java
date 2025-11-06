package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.TestOrder;
import java.util.List;

public interface TestOrderService {
	
	TestOrder saveTestOrder(TestOrder testOrder);
	
	List<TestOrder> getAllTestOrder();
	
	TestOrder getTestOrderById(Long id);
	
	void deleteTestOrder(Long id);
	
	TestOrder updateOrderStatus(Long id, String newStatus);
	
	List<TestOrder> searchTestOrders(String searchTerm);

	TestOrder updateTestOrder(Long id, TestOrder testOrder);

}
