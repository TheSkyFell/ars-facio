package com.hollingsworth.arsnouveau.api.spell.wrapped_caster;

import com.hollingsworth.arsnouveau.api.item.inv.FilterableItemHandler;

import java.util.List;

/** Stub of Ars Nouveau 5.14.0. */
public interface IWrappedCaster {
    default List<FilterableItemHandler> getInventory() {
        throw new AssertionError("stub");
    }
}
