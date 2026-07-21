# Conversación con ChatGPT - Pruebas Unitarias

**Estudiante:** Samuel Esteban Dávalos Montalvo

**LLM utilizado:** GEMINI

---

## Usuario

Necesito crear pruebas unitarias para la clase `Order`.

La especificación indica que debo probar el constructor y el método `addItem(Item)`.

¿Qué casos de prueba debería considerar?

---

## GEMINI

De acuerdo con la especificación, es recomendable verificar los siguientes escenarios:

1. El constructor crea una colección vacía y no nula.
2. Se añade correctamente un item válido.
3. Si el precio del item es negativo se lanza `IncorrectItemException`.
4. Si la cantidad es cero o negativa se lanza `IncorrectItemException`.
5. Si se añade el mismo producto con el mismo precio, debe incrementarse la cantidad.
6. Si se añade el mismo producto con distinto precio, debe añadirse un nuevo elemento.

---

## Usuario

La interfaz `Item` no tiene implementación. ¿Cómo puedo probar el método?

---

## GEMINI

Puedes crear una implementación sencilla dentro del propio `OrderTest.java`.

Por ejemplo, una clase `ItemMock` que implemente la interfaz `Item` y permita controlar el producto, la cantidad y el precio utilizados en las pruebas.

---

## Usuario

¿Cómo verifico que la cantidad se incrementó correctamente?

---

## GEMINI

Después de añadir dos items con el mismo producto y el mismo precio:

```java
order.addItem(first);
order.addItem(second);
```

se debe comprobar que:

```java
assertEquals(1, order.getItems().size());
assertEquals(5, first.getQuantity());
```

---

## Usuario

¿Cómo pruebo las excepciones?

---

## GEMINI

JUnit proporciona `assertThrows()`.

Ejemplo:

```java
assertThrows(
    IncorrectItemException.class,
    () -> order.addItem(item)
);
```

---

## Usuario

Ejecuté:

```text
mvn clean test
```

y obtuve:

```text
Tests run: 6
Failures: 0
Errors: 0

BUILD SUCCESS
```

---

## GEMINI

Ese resultado confirma que todas las pruebas unitarias fueron ejecutadas correctamente y que la implementación cumple los escenarios definidos por la especificación.