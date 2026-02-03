package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {

    private Order order;
    private Product product;

    // ===== Stub de Item para testing =====
    private static class TestItem implements Item {

        private Product product;
        private int quantity;
        private double price;

        TestItem(Product product, double price, int quantity) {
            this.product = product;
            this.price = price;
            this.quantity = quantity;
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
        public void setQuantity(int i) {
            this.quantity = i;
        }

        @Override
        public double getPrice() {
            return price;
        }
    }
    // ====================================

    @BeforeEach
    void setUp() {
        order = new Order();
        product = new Product();
        product.setId(1L);
    }

    @Test
    public void smokeTest() {
        assertNotNull(order);
    }

    @Test
    public void orderInicialmenteVacia() {
        assertNotNull(order.getItems());
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    public void addItemCorrecto() throws IncorrectItemException {
        Item item = new TestItem(product, 10.0, 2);

        order.addItem(item);

        assertEquals(1, order.getItems().size());
    }

    @Test
    public void addItemPrecioNegativo() {
        Item item = new TestItem(product, -1.0, 1);

        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        });
    }

    @Test
    public void addItemCantidadCero() {
        Item item = new TestItem(product, 5.0, 0);

        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        });
    }

   @Test
public void mismoProductoMismoPrecioIncrementaCantidad() throws IncorrectItemException {
    Item item1 = new TestItem(product, 10.0, 2);
    Item item2 = new TestItem(product, 10.0, 3);

    order.addItem(item1);
    order.addItem(item2);

    assertEquals(1, order.getItems().size());

    Item firstItem = order.getItems().iterator().next();
    assertEquals(5, firstItem.getQuantity());
}
    @Test
    public void mismoProductoDistintoPrecioNuevoItem() throws IncorrectItemException {
        Item item1 = new TestItem(product, 10.0, 2);
        Item item2 = new TestItem(product, 12.0, 1);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size());
    }
}
