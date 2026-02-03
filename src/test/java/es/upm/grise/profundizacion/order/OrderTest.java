package es.upm.grise.profundizacion.order;

import es.upm.grise.exceptions.IncorrectItemException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    /**
     * Doble de prueba (stub) para Item.
     * Permite controlar product, quantity y price sin depender de una implementación real.
     */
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

    private Product newProduct(long id) {
        Product p = new Product();
        p.setId(id);
        return p;
    }

    @Test
    public void constructor_initialState_itemsCollectionExistsAndEmpty() {
        Order order = new Order();

        assertNotNull(order.getItems(), "La colección de items no debe ser nula al construir Order.");
        assertEquals(0, order.getItems().size(), "Al construir Order, la colección debe iniciar vacía.");
    }

    @Test
    public void addItem_validItem_addsToOrder() {
        Order order = new Order();
        Product product = newProduct(1L);

        Item item = new TestItem(product, 2, 10.0);

        assertDoesNotThrow(() -> order.addItem(item));
        assertEquals(1, order.getItems().size(), "Debe haberse añadido 1 item a la orden.");

        Item stored = order.getItems().iterator().next();
        assertSame(item, stored, "El item almacenado debe ser el mismo objeto añadido (según implementación esperada).");
        assertEquals(2, stored.getQuantity());
        assertEquals(10.0, stored.getPrice());
        assertSame(product, stored.getProduct());
    }

    @Test
    public void addItem_negativePrice_throwsIncorrectItemException() {
        Order order = new Order();
        Product product = newProduct(1L);

        Item item = new TestItem(product, 1, -0.01);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Precio negativo debe lanzar IncorrectItemException.");
        assertEquals(0, order.getItems().size(), "No debe añadirse nada si hay excepción.");
    }

    @Test
    public void addItem_zeroQuantity_throwsIncorrectItemException() {
        Order order = new Order();
        Product product = newProduct(1L);

        Item item = new TestItem(product, 0, 10.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Cantidad cero debe lanzar IncorrectItemException.");
        assertEquals(0, order.getItems().size(), "No debe añadirse nada si hay excepción.");
    }

    @Test
    public void addItem_negativeQuantity_throwsIncorrectItemException() {
        Order order = new Order();
        Product product = newProduct(1L);

        Item item = new TestItem(product, -1, 10.0);

        assertThrows(IncorrectItemException.class, () -> order.addItem(item),
                "Cantidad negativa debe lanzar IncorrectItemException.");
        assertEquals(0, order.getItems().size(), "No debe añadirse nada si hay excepción.");
    }

    @Test
    public void addItem_sameProductSamePrice_incrementsQuantityInsteadOfAddingNewItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = newProduct(1L);

        Item first = new TestItem(product, 2, 10.0);
        Item second = new TestItem(product, 3, 10.0);

        order.addItem(first);
        assertEquals(1, order.getItems().size());

        order.addItem(second);

        assertEquals(1, order.getItems().size(),
                "Si producto y precio coinciden, no se debe añadir un nuevo item; se debe fusionar.");
        Item stored = order.getItems().iterator().next();
        assertEquals(5, stored.getQuantity(), "La cantidad debe incrementarse: 2 + 3 = 5.");
        assertEquals(10.0, stored.getPrice());
        assertSame(product, stored.getProduct());
    }

    @Test
    public void addItem_sameProductDifferentPrice_addsNewItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = newProduct(1L);

        Item first = new TestItem(product, 2, 10.0);
        Item second = new TestItem(product, 1, 12.0);

        order.addItem(first);
        order.addItem(second);

        assertEquals(2, order.getItems().size(),
                "Si el producto coincide pero el precio difiere, debe añadirse un nuevo item.");
    }

    @Test
    public void addItem_twoPricesExist_thenAddingExistingPriceMustMergeCorrectOne() throws IncorrectItemException {
        /*
         * Este test es clave si se permite:
         * - mismo producto con precios distintos coexistiendo,
         * y luego se añade un item con uno de esos precios ya existente.
         *
         * La conducta esperada (por la regla de fusión) es:
         * - fusionar con el item del mismo precio, no crear un tercero.
         */
        Order order = new Order();
        Product product = newProduct(1L);

        Item price10 = new TestItem(product, 2, 10.0);
        Item price12 = new TestItem(product, 1, 12.0);

        order.addItem(price10);
        order.addItem(price12);

        assertEquals(2, order.getItems().size());

        Item addMorePrice12 = new TestItem(product, 3, 12.0);
        order.addItem(addMorePrice12);

        // Deben seguir existiendo solo dos items (precio 10 y precio 12)
        assertEquals(2, order.getItems().size(),
                "Al añadir mismo producto y mismo precio (12.0), debe fusionar con el existente y no crear un tercero.");

        // Verificar que el item de 12.0 ahora tenga cantidad 1 + 3 = 4
        List<Item> list = new ArrayList<>(order.getItems());
        Item found12 = null;

        for (Item i : list) {
            if (Double.compare(i.getPrice(), 12.0) == 0) {
                found12 = i;
                break;
            }
        }

        assertNotNull(found12, "Debe existir un item con precio 12.0.");
        assertEquals(4, found12.getQuantity(), "La cantidad del item de 12.0 debe incrementarse: 1 + 3 = 4.");
    }

    @Test
    public void addItem_differentProducts_addsTwoItems() throws IncorrectItemException {
        Order order = new Order();

        Product p1 = newProduct(1L);
        Product p2 = newProduct(2L);

        order.addItem(new TestItem(p1, 1, 10.0));
        order.addItem(new TestItem(p2, 1, 10.0));

        assertEquals(2, order.getItems().size(), "Productos distintos deben generar items separados.");
    }
}
