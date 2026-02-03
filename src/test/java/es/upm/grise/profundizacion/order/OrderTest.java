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
	
	// Test constructor: list should be empty but not null
	@Test
	public void testOrderConstructor() {
		assertNotNull(order.getItems());
		assertEquals(0, order.getItems().size());
	}
	
	// Test adding a valid item
	@Test
	public void testAddValidItem() throws IncorrectItemException {
		Item item = new ItemImpl(product1, 2, 10.0);
		order.addItem(item);
		assertEquals(1, order.getItems().size());
	}
	
	// Test adding multiple different items
	@Test
	public void testAddMultipleDifferentItems() throws IncorrectItemException {
		Item item1 = new ItemImpl(product1, 2, 10.0);
		Item item2 = new ItemImpl(product2, 3, 15.0);
		order.addItem(item1);
		order.addItem(item2);
		assertEquals(2, order.getItems().size());
	}
	
	// Test price validation: price < 0 should throw exception
	@Test
	public void testAddItemWithNegativePrice() {
		Item item = new ItemImpl(product1, 2, -5.0);
		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertEquals(0, order.getItems().size());
	}
	
	// Test price validation: price = 0 should be allowed
	@Test
	public void testAddItemWithZeroPrice() throws IncorrectItemException {
		Item item = new ItemImpl(product1, 2, 0.0);
		order.addItem(item);
		assertEquals(1, order.getItems().size());
	}
	
	// Test quantity validation: quantity <= 0 should throw exception
	@Test
	public void testAddItemWithZeroQuantity() {
		Item item = new ItemImpl(product1, 0, 10.0);
		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertEquals(0, order.getItems().size());
	}
	
	@Test
	public void testAddItemWithNegativeQuantity() {
		Item item = new ItemImpl(product1, -2, 10.0);
		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
		assertEquals(0, order.getItems().size());
	}
	
	// Test: if same product with same price, increment quantity
	@Test
	public void testAddSameProductSamePriceIncrementsQuantity() throws IncorrectItemException {
		Item item1 = new ItemImpl(product1, 2, 10.0);
		Item item2 = new ItemImpl(product1, 3, 10.0);
		order.addItem(item1);
		order.addItem(item2);
		
		// Should have 1 item in the collection
		assertEquals(1, order.getItems().size());
		
		// Get the item and verify quantity was incremented
		Item storedItem = order.getItems().iterator().next();
		assertEquals(5, storedItem.getQuantity()); // 2 + 3
	}
	
	// Test: if same product with different price, add as new item
	@Test
	public void testAddSameProductDifferentPriceAddsNewItem() throws IncorrectItemException {
		Item item1 = new ItemImpl(product1, 2, 10.0);
		Item item2 = new ItemImpl(product1, 3, 12.0);
		order.addItem(item1);
		order.addItem(item2);
		
		// Should have 2 items in the collection
		assertEquals(2, order.getItems().size());
	}
	
	// Test: complex scenario with multiple products and prices
	@Test
	public void testComplexScenarioMultipleProductsAndPrices() throws IncorrectItemException {
		Item item1 = new ItemImpl(product1, 2, 10.0);
		Item item2 = new ItemImpl(product2, 3, 15.0);
		Item item3 = new ItemImpl(product1, 1, 10.0);  // Same product and price as item1
		Item item4 = new ItemImpl(product1, 2, 12.0);  // Same product, different price
		
		order.addItem(item1);  // items = 1
		order.addItem(item2);  // items = 2
		order.addItem(item3);  // Should increment product1 quantity, items = 2
		order.addItem(item4);  // Should add new, items = 3
		
		assertEquals(3, order.getItems().size());
	}
	
	// Test edge case: verify that price validation happens before quantity validation
	@Test
	public void testPriceValidationBeforeQuantityValidation() {
		Item item = new ItemImpl(product1, -1, -5.0);
		// Should throw IncorrectItemException (price < 0 is checked first)
		assertThrows(IncorrectItemException.class, () -> order.addItem(item));
	}
	
	// Test adding item with very small positive quantity
	@Test
	public void testAddItemWithQuantityOne() throws IncorrectItemException {
		Item item = new ItemImpl(product1, 1, 10.0);
		order.addItem(item);
		assertEquals(1, order.getItems().size());
	}
	
	// Test adding item with very small positive price
	@Test
	public void testAddItemWithSmallPositivePrice() throws IncorrectItemException {
		Item item = new ItemImpl(product1, 2, 0.01);
		order.addItem(item);
		assertEquals(1, order.getItems().size());
	}

}
