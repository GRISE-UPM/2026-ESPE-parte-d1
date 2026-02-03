package es.upm.grise.profundizacion.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.upm.grise.exceptions.IncorrectItemException;

@ExtendWith(MockitoExtension.class)
public class OrderTest {
    
    @InjectMocks
    private Order order;

    @Mock
    private Item item1;
    
    @Mock
    private Item item2;
    
    @Mock
    private Product product1;
    
    @Test
    public void testAddItem_AgregaItemCorrectamente() throws IncorrectItemException {
        // Configuración
        when(item1.getPrice()).thenReturn(10.0);
        when(item1.getQuantity()).thenReturn(1);
        
        // Ejecución
        order.addItem(item1);
        
        // Verificación
        Collection<Item> items = order.getItems();
        assertEquals(1, items.size(), "La lista debería contener 1 item");
        assertTrue(items.contains(item1), "La lista debería contener el item agregado");
    }
    
    @Test
    public void testAddItem_PrecioNegativo_LanzaExcepcion() {
        // Configuración
        when(item1.getPrice()).thenReturn(-1.0);
        
        // Verificación
        assertThrows(IncorrectItemException.class, () -> {
            order.addItem(item1);
        }, "Debería lanzar IncorrectItemException si el precio es negativo");
    }

    @Test
    public void testAddItem_CantidadCero_LanzaExcepcion() {
         // Configuración
         when(item1.getPrice()).thenReturn(10.0);
         when(item1.getQuantity()).thenReturn(0);
         
         // Verificación
         assertThrows(IncorrectItemException.class, () -> {
             order.addItem(item1);
         }, "Debería lanzar IncorrectItemException si la cantidad es cero o menor");
    }

    @Test
    public void testAddItem_MismoProductoMismoPrecio_IncrementaCantidad() throws IncorrectItemException {
        // Configuración: El item1 ya está en la orden conceptualmente tras la primera llamada
        when(item1.getProduct()).thenReturn(product1);
        when(item1.getPrice()).thenReturn(10.0);
        when(item1.getQuantity()).thenReturn(1);
        
        // item2 representa el nuevo item a añadir con el mismo producto y precio
        when(item2.getProduct()).thenReturn(product1);
        when(item2.getPrice()).thenReturn(10.0); // Mismo precio
        when(item2.getQuantity()).thenReturn(2);

        // Ejecución
        order.addItem(item1);
        order.addItem(item2);
        
        // Verificación
        // Se espera que setQuantity sea llamado en el item original (item1) con la suma de cantidades (1+2=3)
        verify(item1).setQuantity(3);
        
        // La lista no debe crecer
        assertEquals(1, order.getItems().size(), "No se debería agregar un nuevo item a la lista, solo actualizar la cantidad");
    }
    
    @Test
    public void testAddItem_MismoProductoDiferentePrecio_AgregaNuevoItem() throws IncorrectItemException {
        // Configuración
        when(item1.getProduct()).thenReturn(product1);
        when(item1.getPrice()).thenReturn(10.0);
        when(item1.getQuantity()).thenReturn(1);

        when(item2.getProduct()).thenReturn(product1);
        when(item2.getPrice()).thenReturn(12.0); // Diferente precio
        when(item2.getQuantity()).thenReturn(1);

        // Ejecución
        order.addItem(item1);
        order.addItem(item2);
        
        // Verificación
        Collection<Item> items = order.getItems();
        assertEquals(2, items.size(), "Debería haber 2 items en la lista porque el precio es diferente");
        assertTrue(items.contains(item1));
        assertTrue(items.contains(item2));
    }
}
