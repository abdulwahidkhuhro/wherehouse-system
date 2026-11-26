package com.inverntory.authservice.enums;

import com.inverntory.authservice.entities.Permission;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inverntory.authservice.enums.PermissionConstant.*;


public enum RoleConstant {

        ROLE_SUPER_ADMIN(EnumSet.allOf(PermissionConstant.class)),

    ROLE_ADMIN(EnumSet.of(
                ITEM_READ, ITEM_CREATE, ITEM_UPDATE, ITEM_DELETE,
                CATEGORY_READ, CATEGORY_MANAGE,
                STOCK_VIEW, STOCK_ADJUST, STOCK_TRANSFER,
                PURCHASE_ORDER_READ, PURCHASE_ORDER_CREATE,
                PURCHASE_ORDER_APPROVE, PURCHASE_ORDER_CANCEL,
                SUPPLIER_READ, SUPPLIER_MANAGE,
                SALES_ORDER_READ, SALES_ORDER_CREATE, SALES_ORDER_CANCEL,
                WAREHOUSE_READ, WAREHOUSE_MANAGE,
                REPORT_VIEW, REPORT_EXPORT,
                USER_READ, USER_MANAGE
        )),

    ROLE_INVENTORY_MANAGER(EnumSet.of(
                ITEM_READ, ITEM_CREATE, ITEM_UPDATE,
                CATEGORY_READ, CATEGORY_MANAGE,
                STOCK_VIEW, STOCK_ADJUST, STOCK_TRANSFER,
                PURCHASE_ORDER_READ, PURCHASE_ORDER_CREATE, PURCHASE_ORDER_APPROVE,
                SUPPLIER_READ,
                WAREHOUSE_READ,
                REPORT_VIEW, REPORT_EXPORT
        )),

    ROLE_WAREHOUSE_STAFF(EnumSet.of(
                ITEM_READ,
                STOCK_VIEW, STOCK_ADJUST, STOCK_TRANSFER,
                PURCHASE_ORDER_READ,
                WAREHOUSE_READ
        )),

    ROLE_PURCHASER(EnumSet.of(
                ITEM_READ,
                STOCK_VIEW,
                PURCHASE_ORDER_READ, PURCHASE_ORDER_CREATE, PURCHASE_ORDER_CANCEL,
                SUPPLIER_READ, SUPPLIER_MANAGE
        )),

    ROLE_SALES_STAFF(EnumSet.of(
                ITEM_READ,
                STOCK_VIEW,
                SALES_ORDER_READ, SALES_ORDER_CREATE
        )),

    ROLE_AUDITOR(EnumSet.of(
                ITEM_READ,
                CATEGORY_READ,
                STOCK_VIEW,
                PURCHASE_ORDER_READ,
                SUPPLIER_READ,
                SALES_ORDER_READ,
                WAREHOUSE_READ,
                REPORT_VIEW, REPORT_EXPORT
        )),

    ROLE_VIEWER(EnumSet.of(
                ITEM_READ,
                CATEGORY_READ,
                STOCK_VIEW
        ));

        private final Set<PermissionConstant> permissions;

        RoleConstant(Set<PermissionConstant> permissions) {
            this.permissions = permissions;
        }

        public Set<PermissionConstant> getPermissions() {
            return permissions;
        }

        public boolean hasPermission(PermissionConstant permission) {
            return permissions.contains(permission);
        }

        /** Useful for Spring Security: returns strings like "item:read". */
        public Set<String> getPermissionKeys() {
            return permissions.stream().map(PermissionConstant::getKey).collect(Collectors.toSet());
        }



    }
