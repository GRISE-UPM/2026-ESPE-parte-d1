package es.upm.grise.profundizacion.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {
	
	private Order order;
	private Item mockItem;
	private Product mockProduct;

	@BeforeEach
	public void setUp() {
		order = new Order();
		mockItem = mock(Item.class);
		mockProduct = mock(Product.class);
	}

	// ==================== CASOS NORMALES ====================

	@Test
	public void testAddItemWithValidPriceAndQuantity() throws IncorrectItemException {
		// Arrange: Crear un item válido (price >= 0, quantity > 0)
		when(mockItem.getProduct()).thenReturn(mockProduct);
		when(mockItem.getPrice()).thenReturn(10.0);
		when(mockItem.getQuantity()).thenReturn(5);

		// Act: Agregar el item a la orden
		order.addItem(mockItem);

		// Assert: Verificar que el item se añadió correctamente
		assertTrue(order.getItems().contains(mockItem));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void testAddMultipleDifferentItems() throws IncorrectItemException {
		// Arrange: Crear dos items diferentes
		Item item1 = mock(Item.class);
		Item item2 = mock(Item.class);
		Product product1 = mock(Product.class);
		Product product2 = mock(Product.class);

		when(item1.getProduct()).thenReturn(product1);
		when(item1.getPrice()).thenReturn(10.0);
		when(item1.getQuantity()).thenReturn(2);

		when(item2.getProduct()).thenReturn(product2);
		when(item2.getPrice()).thenReturn(20.0);
		when(item2.getQuantity()).thenReturn(3);

		// Act: Agregar ambos items
		order.addItem(item1);
		order.addItem(item2);

		// Assert: Verificar que ambos items se almacenaron
		assertTrue(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
		assertEquals(2, order.getItems().size());
	}

	@Test
	public void testAddSameProductSamePriceIncrementsQuantity() throws IncorrectItemException {
		// Arrange: Crear dos items del mismo producto con el mismo precio
		Item item1 = mock(Item.class);
		Item item2 = mock(Item.class);

		when(item1.getProduct()).thenReturn(mockProduct);
		when(item1.getPrice()).thenReturn(15.5);
		when(item1.getQuantity()).thenReturn(3);
		
		when(item2.getProduct()).thenReturn(mockProduct);
		when(item2.getPrice()).thenReturn(15.5);
		when(item2.getQuantity()).thenReturn(2);

		// Act: Agregar el primer item
		order.addItem(item1);
		int sizaAfterFirstAdd = order.getItems().size();
		
		// Agregar el segundo item con el mismo producto y precio
		order.addItem(item2);

		// Assert: Verificar que solo hay un item (no se duplicó)
		// y que setQuantity fue llamado para incrementar la cantidad
		assertEquals(1, order.getItems().size());
		assertEquals(sizaAfterFirstAdd, 1);
		verify(item1, atLeastOnce()).setQuantity(5); // 3 + 2 = 5
	}

	@Test
	public void testAddSameProductDifferentPriceAddsNewItem() throws IncorrectItemException {
		// Arrange: Crear dos items del mismo producto pero diferente precio
		Item item1 = mock(Item.class);
		Item item2 = mock(Item.class);

		when(item1.getProduct()).thenReturn(mockProduct);
		when(item1.getPrice()).thenReturn(10.0);
		when(item1.getQuantity()).thenReturn(2);

		when(item2.getProduct()).thenReturn(mockProduct);
		when(item2.getPrice()).thenReturn(12.0); // Precio diferente
		when(item2.getQuantity()).thenReturn(3);

		// Act: Agregar ambos items
		order.addItem(item1);
		order.addItem(item2);

		// Assert: Verificar que ambos items se almacenan como items separados
		assertEquals(2, order.getItems().size());
		assertTrue(order.getItems().contains(item1));
		assertTrue(order.getItems().contains(item2));
	}

	// ==================== CASOS LÍMITE ====================

	@Test
	public void testAddItemWithZeroPrice() throws IncorrectItemException {
		// Arrange: Item con price = 0 (mínimo válido)
		when(mockItem.getProduct()).thenReturn(mockProduct);
		when(mockItem.getPrice()).thenReturn(0.0);
		when(mockItem.getQuantity()).thenReturn(1);

		// Act & Assert: No debe lanzar excepción
		assertDoesNotThrow(() -> order.addItem(mockItem));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void testAddItemWithQuantityOne() throws IncorrectItemException {
		// Arrange: Item con quantity = 1 (mínimo válido)
		when(mockItem.getProduct()).thenReturn(mockProduct);
		when(mockItem.getPrice()).thenReturn(5.0);
		when(mockItem.getQuantity()).thenReturn(1);

		// Act & Assert: No debe lanzar excepción
		assertDoesNotThrow(() -> order.addItem(mockItem));
		assertEquals(1, order.getItems().size());
	}

	@Test
	public void testOrderIsEmptyAfterInitialization() {
		// Arrange & Act: Order ya está inicializado en setUp()

		// Assert: La lista debe estar vacía pero no nula
		assertNotNull(order.getItems());
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void testAddSameProductMultipleTimes() throws IncorrectItemException {
		// Arrange: Crear tres items del mismo producto y precio
		Item item1 = mock(Item.class);
		Item item2 = mock(Item.class);
		Item item3 = mock(Item.class);

		when(item1.getProduct()).thenReturn(mockProduct);
		when(item1.getPrice()).thenReturn(7.5);
		when(item1.getQuantity()).thenReturn(2);

		when(item2.getProduct()).thenReturn(mockProduct);
		when(item2.getPrice()).thenReturn(7.5);
		when(item2.getQuantity()).thenReturn(3);

		when(item3.getProduct()).thenReturn(mockProduct);
		when(item3.getPrice()).thenReturn(7.5);
		when(item3.getQuantity()).thenReturn(4);

		// Act: Agregar los tres items
		order.addItem(item1);
		order.addItem(item2);
		order.addItem(item3);

		// Assert: Solo debe haber un item en la orden
		// (las cantidades se incrementaron pero es el mismo item1)
		assertEquals(1, order.getItems().size());
		// Verificar que setQuantity fue llamado para actualizar las cantidades
		// Primera suma: 2 + 3 = 5
		// Segunda suma: 5 + 4 = 9
		verify(item1, atLeastOnce()).setQuantity(anyInt());
	}

	// ==================== CASOS DE ERROR ====================

	@Test
	public void testAddItemWithNegativePriceThrowsException() {
		// Arrange: Item con price < 0
		when(mockItem.getPrice()).thenReturn(-5.0);
		when(mockItem.getQuantity()).thenReturn(1);

		// Act & Assert: Debe lanzar IncorrectItemException
		assertThrows(IncorrectItemException.class, () -> order.addItem(mockItem));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void testAddItemWithZeroQuantityThrowsException() {
		// Arrange: Item con quantity = 0
		when(mockItem.getPrice()).thenReturn(10.0);
		when(mockItem.getQuantity()).thenReturn(0);
		when(mockItem.getProduct()).thenReturn(mockProduct);

		// Act & Assert: Debe lanzar IncorrectItemException
		assertThrows(IncorrectItemException.class, () -> order.addItem(mockItem));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void testAddItemWithNegativeQuantityThrowsException() {
		// Arrange: Item con quantity < 0
		when(mockItem.getPrice()).thenReturn(10.0);
		when(mockItem.getQuantity()).thenReturn(-3);
		when(mockItem.getProduct()).thenReturn(mockProduct);

		// Act & Assert: Debe lanzar IncorrectItemException
		assertThrows(IncorrectItemException.class, () -> order.addItem(mockItem));
		assertTrue(order.getItems().isEmpty());
	}

	@Test
	public void testAddItemExceptionPreventionOrder() {
		// Arrange: Items con diferentes estados de validación
		Item validItem = mock(Item.class);
		Item invalidPriceItem = mock(Item.class);

		when(validItem.getProduct()).thenReturn(mockProduct);
		when(validItem.getPrice()).thenReturn(10.0);
		when(validItem.getQuantity()).thenReturn(2);

		when(invalidPriceItem.getPrice()).thenReturn(-1.0);

		// Act: Agregar item válido primero
		assertDoesNotThrow(() -> order.addItem(validItem));

		// Assert: Luego intentar agregar inválido debe fallar sin afectar el item válido
		assertThrows(IncorrectItemException.class, () -> order.addItem(invalidPriceItem));
		assertEquals(1, order.getItems().size());
		assertTrue(order.getItems().contains(validItem));
	}

}
