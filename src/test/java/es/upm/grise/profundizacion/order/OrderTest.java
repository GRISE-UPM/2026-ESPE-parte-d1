package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;

import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {

    // Item “fake” para test (stub)
    private static class TestItem implements Item {
        private final Product product;
        private int quantity;
        private final double price;

        TestItem(Product product, int quantity, double price) {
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
        public void setQuantity(int i) {
            this.quantity = i;
        }

        @Override
        public double getPrice() {
            return price;
        }
    }

    @Test
    public void smokeTest() {}

    @Test
    public void addItem_precioNegativo_lanzaIncorrectItemException() {
        Order order = new Order();
        Product p = new Product();
        Item item = new TestItem(p, 1, -1.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    public void addItem_cantidadCero_lanzaIncorrectItemException() {
        Order order = new Order();
        Product p = new Product();
        Item item = new TestItem(p, 0, 10.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item));
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    public void addItem_nuevoProducto_seAnadeAlPedido() throws IncorrectItemException {
        Order order = new Order();
        Product p = new Product();
        Item item = new TestItem(p, 2, 10.0);

        order.addItem(item);

        assertEquals(1, order.getItems().size());
        Item stored = order.getItems().iterator().next();
        assertSame(p, stored.getProduct());
        assertEquals(2, stored.getQuantity());
        assertEquals(10.0, stored.getPrice(), 0.000001);
    }

    @Test
    public void addItem_mismoProductoMismoPrecio_sumaCantidades() throws IncorrectItemException {
        Order order = new Order();
        Product p = new Product();

        Item item1 = new TestItem(p, 2, 10.0);
        Item item2 = new TestItem(p, 3, 10.0);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(1, order.getItems().size());

        Item stored = order.getItems().iterator().next();
        assertSame(p, stored.getProduct());
        assertEquals(5, stored.getQuantity()); // 2 + 3
        assertEquals(10.0, stored.getPrice(), 0.000001);
    }

    @Test
    public void addItem_mismoProductoPrecioDistinto_seAnadenDosItems() throws IncorrectItemException {
        Order order = new Order();
        Product p = new Product();

        Item item1 = new TestItem(p, 2, 10.0);
        Item item2 = new TestItem(p, 3, 12.0);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size());

        // comprobamos que hay uno con precio 10 y otro con precio 12
        boolean found10 = false;
        boolean found12 = false;

        for (Item it : order.getItems()) {
            if (Double.compare(it.getPrice(), 10.0) == 0) {
                found10 = true;
                assertEquals(2, it.getQuantity());
            }
            if (Double.compare(it.getPrice(), 12.0) == 0) {
                found12 = true;
                assertEquals(3, it.getQuantity());
            }
            assertSame(p, it.getProduct());
        }

        assertTrue(found10);
        assertTrue(found12);
    }
}
