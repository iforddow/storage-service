package com.iforddow.storageservice.common.utility;

import lombok.Getter;

/**
 * A utility enum to represent different provider types.
 *
 * @author IFD
 * @since 2026-01-19
 * */
@Getter
public enum ProviderType {
    DEVELOPMENT("dev"),
    STAGING("staging"),
    PRODUCTION("prod");

    public final String label;

    ProviderType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
