package es.upm.grise.profundizacion.order;

import es.upm.grise.exceptions.IncorrectItemException;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private List<Item> items;

    // Constructor
    public Order() {
        this.items = new ArrayList<>(); // Initialize an empty but non-null list
    }

    // Method to add an item to the order
    public void addItem(Item item) throws IncorrectItemException {
        if (item == null) {
            throw new IncorrectItemException("Item cannot be null.");
        }

        if (item.getPrice() < 0) {
            throw new IncorrectItemException("Item price cannot be negative.");
        }

        if (item.getQuantity() <= 0) {
            throw new IncorrectItemException("Item quantity must be greater than zero.");
        }

        boolean itemExists = false;

        for (Item existingItem : items) {
            if (existingItem.getProduct().equals(item.getProduct())) {
                if (existingItem.getPrice() == item.getPrice()) {
                    existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                    itemExists = true;
                    break;
                }
            }
        }

        if (!itemExists) {
            items.add(item);
        }
    }

    // Getter for items
    public List<Item> getItems() {
        return items;
    }
}

