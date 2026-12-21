package com.kerjainaja.service;

import java.math.BigDecimal;
import java.util.Objects;

import com.kerjainaja.model.CartItem;
import com.kerjainaja.model.PackageOption;
import com.kerjainaja.model.Product;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

public class CartService {
    private final ObservableList<CartItem> items = FXCollections.observableArrayList();
    private final ReadOnlyObjectWrapper<BigDecimal> total = new ReadOnlyObjectWrapper<>(BigDecimal.ZERO);
    private final ReadOnlyIntegerWrapper count = new ReadOnlyIntegerWrapper(0);

    public CartService() {
        items.addListener((ListChangeListener<CartItem>) change -> recompute());
    }

    public ObservableList<CartItem> getItems() {
        return items;
    }

    public ReadOnlyObjectProperty<BigDecimal> totalProperty() {
        return total.getReadOnlyProperty();
    }

    public BigDecimal getTotal() {
        return total.get();
    }

    public ReadOnlyIntegerProperty countProperty() {
        return count.getReadOnlyProperty();
    }

    public int getCount() {
        return count.get();
    }

    public void add(Product product, PackageOption pkg) {
        if (product == null) {
            return;
        }
        PackageOption chosen = pkg == null ? product.firstPackage() : pkg;
        if (chosen == null) {
            chosen = product.firstPackage();
        }
        String serviceId = product.getId() == null ? "" : product.getId();
        String packageName = chosen.getName() == null ? "" : chosen.getName();
        for (CartItem existing : items) {
            if (existing != null
                    && Objects.equals(existing.getServiceId(), serviceId)
                    && Objects.equals(existing.getPackageName(), packageName)) {
                existing.setQuantity(existing.getQuantity() + 1);
                recompute();
                return;
            }
        }
        CartItem item = new CartItem(product, chosen);
        item.quantityProperty().addListener((obs, oldValue, newValue) -> recompute());
        item.priceProperty().addListener((obs, oldValue, newValue) -> recompute());
        items.add(item);
        recompute();
    }

    public void remove(CartItem item) {
        if (item == null) {
            return;
        }
        items.remove(item);
        recompute();
    }

    public void setQuantity(CartItem item, int qty) {
        if (item == null) {
            return;
        }
        if (qty < 1) {
            remove(item);
            return;
        }
        item.setQuantity(qty);
        recompute();
    }

    public void clear() {
        items.clear();
        recompute();
    }

    private void recompute() {
        BigDecimal sum = BigDecimal.ZERO;
        int quantity = 0;
        for (CartItem item : items) {
            if (item == null) {
                continue;
            }
            BigDecimal line = item.lineTotal();
            if (line != null) {
                sum = sum.add(line);
            }
            quantity += Math.max(0, item.getQuantity());
        }
        total.set(sum);
        count.set(quantity);
    }
}
