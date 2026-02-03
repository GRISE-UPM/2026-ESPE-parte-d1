package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

import java.util.Iterator;

public class OrderTest {

    /*
     * Stub de Item para las pruebas
     */
    private static class ItemStub implements Item {

        private Product product;
        private int quantity;
        private double price;

        public ItemStub(Product product, double price, int quantity) {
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

    /*
     * Test del constructor
     */
    @Test
    void orderSeInicializaConListaNoNulaYVacia() {
        Order order = new Order();

        assertNotNull(order.getItems(), "La lista de items no debe ser nula");
        assertTrue(order.getItems().isEmpty(), "La lista de items debe comenzar vacía");
    }

    /*
     * Añadir un item válido
     */
    @Test
    void addItemValidoAñadeItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product("Libro");

        Item item = new ItemStub(product, 10.0, 2);
        order.addItem(item);

        assertEquals(1, order.getItems().size(), "Debe haber un item en la orden");
    }

    /*
     * Precio negativo -> excepción
     */
    @Test
    void addItemConPrecioNegativoLanzaExcepcion() {
        Order order = new Order();
        Product product = new Product("Cuaderno");

        Item item = new ItemStub(product, -5.0, 1);

        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        }, "Debe lanzar IncorrectItemException si el precio es negativo");
    }

    /*
     * Cantidad inválida -> excepción
     */
    @Test
    void addItemConCantidadInvalidaLanzaExcepcion() {
        Order order = new Order();
        Product product = new Product("Lápiz");

        Item item = new ItemStub(product, 1.0, 0);

        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        }, "Debe lanzar IncorrectItemException si la cantidad es <= 0");
    }

    /*
     * Mismo producto y mismo precio -> se incrementa la cantidad
     */
    @Test
    void mismoProductoMismoPrecioIncrementaCantidad() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product("Agenda");

        Item item1 = new ItemStub(product, 15.0, 1);
        Item item2 = new ItemStub(product, 15.0, 3);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(1, order.getItems().size(), "No debe añadirse un nuevo item");

        Iterator<Item> iterator = order.getItems().iterator();
        Item result = iterator.next();

        assertEquals(4, result.getQuantity(), "La cantidad debe acumularse");
    }

    /*
     * Mismo producto pero distinto precio -> se añade nuevo item
     */
    @Test
    void mismoProductoDistintoPrecioAñadeNuevoItem() throws IncorrectItemException {
        Order order = new Order();
        Product product = new Product("USB");

        Item item1 = new ItemStub(product, 8.0, 1);
        Item item2 = new ItemStub(product, 10.0, 1);

        order.addItem(item1);
        order.addItem(item2);

        assertEquals(2, order.getItems().size(),
                "Deben existir dos items distintos si el precio cambia");
    }
}
