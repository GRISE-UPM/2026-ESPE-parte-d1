package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {

    static class ItemMock implements Item {

        private Product product;
        private int quantity;
        private double price;

        ItemMock(Product product, int quantity, double price) {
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

    @Test
    void constructorCreatesEmptyCollection() {
        Order order = new Order();

        assertNotNull(order.getItems());
        assertTrue(order.getItems().isEmpty());
    }

    @Test
    void addValidItem() throws IncorrectItemException {

        Order order = new Order();

        Product product = new Product();
        product.setId(1);

        Item item = new ItemMock(product, 2, 15.0);

        order.addItem(item);

        assertEquals(1, order.getItems().size());

    }

    @Test
    void negativePriceThrowsException() {

        Order order = new Order();

        Product product = new Product();
        product.setId(1);

        Item item = new ItemMock(product, 2, -1);

        assertThrows(
                IncorrectItemException.class,
                () -> order.addItem(item)
        );

    }

    @Test
    void zeroQuantityThrowsException() {

        Order order = new Order();

        Product product = new Product();
        product.setId(1);

        Item item = new ItemMock(product, 0, 10);

        assertThrows(
                IncorrectItemException.class,
                () -> order.addItem(item)
        );

    }

    @Test
    void sameProductAndPriceIncreaseQuantity() throws IncorrectItemException {

        Order order = new Order();

        Product product = new Product();
        product.setId(1);

        ItemMock first = new ItemMock(product, 2, 20);
        ItemMock second = new ItemMock(product, 3, 20);

        order.addItem(first);
        order.addItem(second);

        assertEquals(1, order.getItems().size());
        assertEquals(5, first.getQuantity());

    }

    @Test
    void sameProductDifferentPriceAddsNewItem() throws IncorrectItemException {

        Order order = new Order();

        Product product = new Product();
        product.setId(1);

        Item first = new ItemMock(product, 2, 20);
        Item second = new ItemMock(product, 2, 25);

        order.addItem(first);
        order.addItem(second);

        assertEquals(2, order.getItems().size());

    }

}