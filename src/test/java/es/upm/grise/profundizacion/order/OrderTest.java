package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {
	
	private Order order;
	private Product product1;
	private Product product2;
	
	@BeforeEach
	public void setUp() {
		order = new Order();
		product1 = new Product();
		product1.setId(1);
		product2 = new Product();
		product2.setId(2);
	}
	
	// Test 1: Order should be instantiated with an empty but non-null items list
	@Test
	public void testOrderInitializationHasEmptyItemsList() {
		assertNotNull(order.getItems(), "Items list should not be null");
		assertEquals(0, order.getItems().size(), "Items list should be empty");
	}
	
	// Test 2: Adding item with negative price should throw IncorrectItemException
	@Test
	public void testAddItemWithNegativePriceShouldThrow() {
		Item item = new MockItem(product1, 1, -5.0);
		
		assertThrows(IncorrectItemException.class, () -> {
			order.addItem(item);
		}, "Should throw IncorrectItemException for negative price");
	}
	
	// Test 3: Adding item with quantity <= 0 should throw IncorrectItemException
	@Test
	public void testAddItemWithInvalidQuantityShouldThrow() {
		Item itemZeroQty = new MockItem(product1, 0, 10.0);
		Item itemNegativeQty = new MockItem(product1, -1, 10.0);
		
		assertThrows(IncorrectItemException.class, () -> {
			order.addItem(itemZeroQty);
		}, "Should throw IncorrectItemException for zero quantity");
		
		assertThrows(IncorrectItemException.class, () -> {
			order.addItem(itemNegativeQty);
		}, "Should throw IncorrectItemException for negative quantity");
	}
	
	// Test 4: Adding valid item to order
	@Test
	public void testAddValidItem() throws IncorrectItemException {
		Item item = new MockItem(product1, 5, 10.0);
		order.addItem(item);
		
		assertEquals(1, order.getItems().size(), "Order should contain 1 item");
	}
	
	// Test 5: Adding same product with same price should increment quantity
	@Test
	public void testAddSameProductWithSamePriceShouldIncrementQuantity() throws IncorrectItemException {
		Item item1 = new MockItem(product1, 2, 15.0);
		Item item2 = new MockItem(product1, 3, 15.0);
		
		order.addItem(item1);
		order.addItem(item2);
		
		assertEquals(1, order.getItems().size(), "Should still have 1 item");
		assertEquals(5, getItemQuantityInOrder(product1, 15.0), "Quantity should be 5 (2+3)");
	}
	
	// Test 6: Adding same product with different price should add as new item
	@Test
	public void testAddSameProductWithDifferentPriceShouldAddAsNewItem() throws IncorrectItemException {
		Item item1 = new MockItem(product1, 2, 10.0);
		Item item2 = new MockItem(product1, 3, 15.0);
		
		order.addItem(item1);
		order.addItem(item2);
		
		assertEquals(2, order.getItems().size(), "Should have 2 items (same product, different prices)");
		assertEquals(2, getItemQuantityInOrder(product1, 10.0), "First item quantity should be 2");
		assertEquals(3, getItemQuantityInOrder(product1, 15.0), "Second item quantity should be 3");
	}
	
	// Helper method to get quantity of an item in the order
	private int getItemQuantityInOrder(Product product, double price) {
		for (Item item : order.getItems()) {
			if (item.getProduct().equals(product) && Double.compare(item.getPrice(), price) == 0) {
				return item.getQuantity();
			}
		}
		return -1; // Not found
	}
	
	// Mock implementation of Item interface for testing
	private static class MockItem implements Item {
		private Product product;
		private int quantity;
		private double price;
		
		public MockItem(Product product, int quantity, double price) {
			this.product = product;
			this.quantity = quantity;
			this.price = price;
		}
		
		@Override
		public Product getProduct() {
			return product;
		}
		
		@Override
		public int getQuantity() {
			return quantity;
		}
		
		@Override
		public void setQuantity(int quantity) {
			this.quantity = quantity;
		}
		
		@Override
		public double getPrice() {
			return price;
		}
	}

}
