package es.upm.grise.profundizacion.order;

import es.upm.grise.exceptions.IncorrectItemException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
	
	@Test
    public void smokeTest() {}

    @Test
    public void testAddValidItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product();
        product.setId(1L);
        Item item = new Item(product, 10, 2);

        order.addItem(item);

        List<Item> items = order.getItems();
        assertEquals(1, items.size());
        assertEquals(10, items.get(0).getPrice());
        assertEquals(2, items.get(0).getQuantity());
    }

    @Test
    public void testAddItemWithNegativePriceThrowsException() {
        Order order = new Order();
        Product product = new Product();
        product.setId(1L);
        Item item = new Item(product, -5, 2);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    public void testAddItemWithZeroQuantityThrowsException() {
        Order order = new Order();
        Product product = new Product();
        product.setId(1L);
        Item item = new Item(product, 10, 0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
    }

    @Test
    public void testAddDuplicateItemIncrementsQuantity() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product();
        product.setId(1L);
        Item item1 = new Item(product, 10, 2);
        Item item2 = new Item(product, 10, 3);

        order.addItem(item1);
        order.addItem(item2);

        List<Item> items = order.getItems();
        assertEquals(1, items.size());
        assertEquals(5, items.get(0).getQuantity());
    }

    @Test
    public void testAddDuplicateItemWithDifferentPriceAddsNewItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product();
        product.setId(1L);
        Item item1 = new Item(product, 10, 2);
        Item item2 = new Item(product, 15, 3);

        order.addItem(item1);
        order.addItem(item2);

        List<Item> items = order.getItems();
        assertEquals(2, items.size());
    }
}
