package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.exceptions.IncorrectItemException;

public class OrderTest {
    
    private Order order;
    
    // Clase auxiliar para simular un Item sin usar Mockito.
    // Al estar dentro del test, no afecta al código de producción.
    class ItemStub implements Item {
        private Product product;
        private int quantity;
        private double price;

        public ItemStub(Product product, int quantity, double price) {
            this.product = product;
            this.quantity = quantity;
            this.price = price;
        }

        @Override
        public Product getProduct() {
            return this.product;
        }

        @Override
        public int getQuantity() {
            return this.quantity;
        }

        @Override
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        @Override
        public double getPrice() {
            return this.price;
        }
    }

    @BeforeEach
    public void setUp() {
        // Inicializamos una orden limpia antes de cada test
        order = new Order();
    }

    @Test
    public void testOrderItemsCollectionIsInitializedEmptyNotNULL() {
        // REQUISITO: La lista de items deberá estar vacía, pero no nula.
        // Verificamos que el constructor crea la lista correctamente.
        assertNotNull(order.getItems(), "La colección de items no debe ser nula tras inicializar Order");
        assertTrue(order.getItems().isEmpty(), "La colección de items debe estar vacía al inicio");
    }

    @Test
    public void testAddItemWithNegativePriceThrowsException() {
        // REQUISITO: El price del item deberá ser mayor o igual a cero.
        Product product = new Product();
        Item item = new ItemStub(product, 1, -1.0); // Precio negativo
        
        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        }, "Debe lanzar excepción si el precio es negativo");
    }

    @Test
    public void testAddItemWithZeroQuantityThrowsException() {
        // REQUISITO: La quantity del item será mayor que cero.
        Product product = new Product();
        Item item = new ItemStub(product, 0, 10.0); // Cantidad 0
        
        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item);
        }, "Debe lanzar excepción si la cantidad es 0");
    }

    @Test
    public void testAddItemAddsNewItemCorrectly() throws IncorrectItemException {
        // REQUISITO: Si el producto no existe, se añade a la lista.
        Product product = new Product();
        Item item = new ItemStub(product, 1, 10.0);

        order.addItem(item);
        
        assertEquals(1, order.getItems().size(), "La orden debe tener 1 elemento");
        assertTrue(order.getItems().contains(item), "El item añadido debe estar presente en la lista");
    }

    @Test
    public void testAddExistingProductWithSamePriceIncrementsQuantity() throws IncorrectItemException {
        // REQUISITO: Si el product ya existe (misma instancia) y el precio es igual, se incrementa la cantidad.
        
        Product sharedProduct = new Product(); // IMPORTANTE: Usamos la misma instancia de producto
        
        // Item 1: Cantidad 5, Precio 10
        Item item1 = new ItemStub(sharedProduct, 5, 10.0);
        // Item 2: Cantidad 3, Precio 10 (Mismo producto)
        Item item2 = new ItemStub(sharedProduct, 3, 10.0);

        order.addItem(item1);
        order.addItem(item2);

        // Verificaciones
        assertEquals(1, order.getItems().size(), "No debe aumentar el tamaño de la lista, solo actualizar cantidad");
        
        // Verificamos que la cantidad del item1 haya subido a 8 (5 + 3)
        assertEquals(8, item1.getQuantity(), "La cantidad debe ser la suma de ambos items (5+3=8)");
    }

    @Test
    public void testAddExistingProductWithDifferentPriceAddsNewItem() throws IncorrectItemException {
        // REQUISITO: Si el product ya existe, pero el price varía, se añade como nuevo item.
        
        Product sharedProduct = new Product(); // Misma instancia de producto
        
        // Item 1: Precio 10
        Item item1 = new ItemStub(sharedProduct, 1, 10.0);
        // Item 2: Precio 20 (Diferente precio)
        Item item2 = new ItemStub(sharedProduct, 1, 20.0);

        order.addItem(item1);
        order.addItem(item2);

        // Verificaciones
        assertEquals(2, order.getItems().size(), "Deben existir 2 items separados porque el precio es distinto");
        assertTrue(order.getItems().contains(item1));
        assertTrue(order.getItems().contains(item2));
    }
    
    @Test
    public void testAddItemBoundaryPriceZeroIsAccepted() throws IncorrectItemException {
        // ROBUSTEZ: El precio 0.0 es un caso límite válido (gratis).
        Product product = new Product();
        Item item = new ItemStub(product, 1, 0.0);

        assertDoesNotThrow(() -> order.addItem(item), "El precio 0.0 no debe lanzar excepción");
        assertEquals(1, order.getItems().size());
    }

    @Test
    public void testComplexScenarioMultipleProducts() throws IncorrectItemException {
        // ROBUSTEZ: Escenario mixto.
        // Producto A: Se añade, luego se actualiza cantidad, luego se añade otro con distinto precio.
        // Producto B: Se añade independiente.
        
        Product productA = new Product();
        Product productB = new Product();
        
        Item itemA_1 = new ItemStub(productA, 2, 10.0);
        Item itemA_2 = new ItemStub(productA, 3, 10.0); // Update de A_1
        Item itemA_3 = new ItemStub(productA, 1, 50.0); // Nuevo precio para A
        Item itemB_1 = new ItemStub(productB, 5, 10.0); // Producto B distinto

        // Ejecución
        order.addItem(itemA_1); // Lista: [A_1(2)]
        order.addItem(itemA_2); // Lista: [A_1(5)] -> Actualiza
        order.addItem(itemB_1); // Lista: [A_1(5), B_1(5)]
        order.addItem(itemA_3); // Lista: [A_1(5), B_1(5), A_3(1)]

        assertEquals(3, order.getItems().size(), "Deben quedar 3 items únicos en la lista");
        
        // Verificamos estado final
        assertEquals(5, itemA_1.getQuantity(), "Item A original debe tener cantidad 5");
        assertEquals(5, itemB_1.getQuantity(), "Item B debe tener cantidad 5");
        assertEquals(1, itemA_3.getQuantity(), "Item A (caro) debe tener cantidad 1");
    }
}