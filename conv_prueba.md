# Conversación con LLM – Pruebas unitarias (JUnit) para Order

Fecha: 2026-XX-XX  
Asignatura: ESPE  
Parte: D – Pruebas unitarias  

---

**Usuario:**  
Tengo que confeccionar pruebas unitarias con JUnit para la especificación del método `Order.addItem(Item item)` del proyecto.  
El método puede lanzar `IncorrectItemException` y gestiona la colección interna de items.  
¿Puedes ayudarme a identificar casos de prueba relevantes y a estructurar los tests?

---

**LLM:**  
Sí. Para `Order.addItem(Item)` conviene cubrir:

1. **Validaciones de entrada**:
   - Si `item.getPrice() < 0` debe lanzar `IncorrectItemException`.
   - Si `item.getQuantity() <= 0` debe lanzar `IncorrectItemException`.
   Además, conviene comprobar que en estos casos el pedido no se modifica.

2. **Inserción de items**:
   - Si el pedido está vacío, al añadir un item debe quedar exactamente 1 elemento.
   - Si se añade un item con un producto nuevo, debe añadirse a la colección.

3. **Gestión de mismo producto**:
   - Si ya existe un item con el mismo producto y el mismo precio, el método debe **sumar cantidades** en el item existente.
   - Si ya existe un item con el mismo producto pero distinto precio, el método debe **añadir un nuevo item** adicional.

---

**Usuario:**  
No tengo una implementación concreta de `Item`, solo es una interfaz. ¿Cómo puedo testear `Order.addItem` igualmente?

---

**LLM:**  
Puedes crear un **stub** o clase “fake” dentro del test que implemente `Item` y permita controlar:
- `Product getProduct()`
- `int getQuantity()` / `void setQuantity(int)`
- `double getPrice()`

Así los tests se centran en el comportamiento de `Order.addItem` sin depender de otras implementaciones.

---

**Usuario:**  
¿Hay alguna consideración con la igualdad de `Product`?

---

**LLM:**  
Sí. En el código proporcionado, `Product` no redefine `equals()`, por lo que la comparación `i.getProduct().equals(item.getProduct())` se basa en la igualdad por referencia (misma instancia).  
En los tests, para simular “mismo producto”, debes reutilizar la **misma instancia** de `Product` para los items implicados.

---

**Usuario:**  
Perfecto. ¿Qué tests concretos propones implementar?

---

**LLM:**  
Propuesta mínima y suficiente:

1. `addItem_precioNegativo_lanzaIncorrectItemException`  
   - Crear `Order`, crear `Item` con precio negativo y cantidad válida.  
   - Verificar `assertThrows` y que `order.getItems()` queda vacío.

2. `addItem_cantidadCero_lanzaIncorrectItemException` (o cantidad negativa)  
   - Crear `Item` con cantidad 0 y precio válido.  
   - Verificar excepción y que no se modifica el pedido.

3. `addItem_nuevoProducto_seAnadeAlPedido`  
   - Pedido vacío + item válido.  
   - Verificar tamaño 1 y que el contenido coincide.

4. `addItem_mismoProductoMismoPrecio_sumaCantidades`  
   - Añadir item1 (producto P, precio X, cantidad A).  
   - Añadir item2 (misma instancia P, mismo precio X, cantidad B).  
   - Verificar tamaño 1 y cantidad total A+B.

5. `addItem_mismoProductoPrecioDistinto_seAnadenDosItems`  
   - Añadir item1 (producto P, precio X).  
   - Añadir item2 (misma instancia P, precio Y != X).  
   - Verificar tamaño 2 y que existen ambos precios con sus cantidades.

---

**Usuario:**  
Implementaré esos tests en `OrderTest.java`, manteniendo el `smokeTest` inicial y creando un stub interno `TestItem` para controlar producto, cantidad y precio.

---

**LLM:**  
Correcto. Con esa batería de pruebas cubres validación, caso nominal, caso de acumulación y caso de inserción adicional, alineado con la especificación y el código proporcionado.
