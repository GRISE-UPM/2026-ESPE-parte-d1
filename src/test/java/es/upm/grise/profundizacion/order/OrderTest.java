package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;

import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {

    /**
     * Fake (test double) de Item para poder probar Order sin frameworks de mocking.
     */
    private static class FakeItem implements Item {
        private final Product product;
        private int quantity;
        private final double price;

        FakeItem(Product product, int quantity, double price) {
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
    public void constructor_itemsCollectionIsNotNullAndEmpty() {
        Order order = new Order();

        assertNotNull(order.getItems(), "La lista de items no debe ser nula");
        assertTrue(order.getItems().isEmpty(), "La lista de items debe iniciar vacía");
    }

    @Test
    public void addItem_negativePrice_throwsIncorrectItemException() {
        Order order = new Order();
        Product p = new Product();
        Item item = new FakeItem(p, 1, -0.01);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Si price < 0 debe lanzar IncorrectItemException");
    }

    @Test
    public void addItem_zeroQuantity_throwsIncorrectItemException() {
        Order order = new Order();
        Product p = new Product();
        Item item = new FakeItem(p, 0, 10.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Si quantity <= 0 debe lanzar IncorrectItemException");
    }

    @Test
    public void addItem_negativeQuantity_throwsIncorrectItemException() {
        Order order = new Order();
        Product p = new Product();
        Item item = new FakeItem(p, -3, 10.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Si quantity <= 0 debe lanzar IncorrectItemException");
    }

    @Test
    public void addItem_validItemToEmptyOrder_addsToCollection() throws IncorrectItemException {
        Order order = new Order();
        Product p = new Product();
        Item item = new FakeItem(p, 2, 5.5);

        order.addItem(item);

        assertEquals(1, order.getItems().size(), "Debe añadir el item a la lista");
        assertTrue(order.getItems().contains(item), "La colección debe contener el item agregado");
    }

    @Test
    public void addItem_sameProductSamePrice_incrementsQuantityWithoutAddingNewItem() throws IncorrectItemException {
        Order order = new Order();
        Product sameProduct = new Product();

        FakeItem first = new FakeItem(sameProduct, 2, 10.0);
        FakeItem second = new FakeItem(sameProduct, 3, 10.0);

        order.addItem(first);
        order.addItem(second);

        assertEquals(1, order.getItems().size(),
                "Si el product ya existe y el price es igual, no debe agregar un nuevo item");

        Item onlyItem = order.getItems().iterator().next();
        assertSame(first, onlyItem, "Debe mantenerse el item existente (se modifica su quantity)");
        assertEquals(5, onlyItem.getQuantity(), "Debe incrementarse la quantity: 2 + 3 = 5");
    }

    @Test
    public void addItem_sameProductDifferentPrice_addsNewItem() throws IncorrectItemException {
        Order order = new Order();
        Product sameProduct = new Product();

        FakeItem first = new FakeItem(sameProduct, 2, 10.0);
        FakeItem secondDifferentPrice = new FakeItem(sameProduct, 3, 12.0);

        order.addItem(first);
        order.addItem(secondDifferentPrice);

        assertEquals(2, order.getItems().size(),
                "Si el product ya existe pero el price varía, debe agregarse un nuevo item");

        // Validamos que estén ambos items (con sus quantities intactas)
        assertTrue(order.getItems().contains(first));
        assertTrue(order.getItems().contains(secondDifferentPrice));

        // Extra: verificamos cantidades exactas
        int qtyFirst = 0;
        int qtySecond = 0;
        for (Item i : order.getItems()) {
            if (i == first) qtyFirst = i.getQuantity();
            if (i == secondDifferentPrice) qtySecond = i.getQuantity();
        }
        assertEquals(2, qtyFirst);
        assertEquals(3, qtySecond);
    }

    @Test
    public void addItem_differentProduct_addsNewItem() throws IncorrectItemException {
        Order order = new Order();

        Product p1 = new Product();
        Product p2 = new Product();

        FakeItem item1 = new FakeItem(p1, 1, 10.0);
        FakeItem item2 = new FakeItem(p2, 1, 10.0);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size(), "Products diferentes => items diferentes en la lista");
        assertTrue(order.getItems().contains(item1));
        assertTrue(order.getItems().contains(item2));
    }
}
