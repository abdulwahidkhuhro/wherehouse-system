package com.inverntory.authservice.enums;

public enum PermissionConstant {

    // Items
    ITEM_READ("item:read"),
    ITEM_CREATE("item:create"),
    ITEM_UPDATE("item:update"),
    ITEM_DELETE("item:delete"),

    // Categories
    CATEGORY_READ("category:read"),
    CATEGORY_MANAGE("category:manage"),

    // Stock
    STOCK_VIEW("stock:view"),
    STOCK_ADJUST("stock:adjust"),
    STOCK_TRANSFER("stock:transfer"),

    // Purchase orders
    PURCHASE_ORDER_READ("purchase_order:read"),
    PURCHASE_ORDER_CREATE("purchase_order:create"),
    PURCHASE_ORDER_APPROVE("purchase_order:approve"),
    PURCHASE_ORDER_CANCEL("purchase_order:cancel"),

    // Suppliers
    SUPPLIER_READ("supplier:read"),
    SUPPLIER_MANAGE("supplier:manage"),

    // Sales orders
    SALES_ORDER_READ("sales_order:read"),
    SALES_ORDER_CREATE("sales_order:create"),
    SALES_ORDER_CANCEL("sales_order:cancel"),

    // Warehouses
    WAREHOUSE_READ("warehouse:read"),
    WAREHOUSE_MANAGE("warehouse:manage"),

    // Reports
    REPORT_VIEW("report:view"),
    REPORT_EXPORT("report:export"),

    // Users
    USER_READ("user:read"),
    USER_MANAGE("user:manage");

    private final String key;

    PermissionConstant(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
