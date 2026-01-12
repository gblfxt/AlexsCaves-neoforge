package com.github.alexmodguy.alexscaves.server.entity.util;

/**
 * Accessor interface for accessing the protected 'jumping' field in LivingEntity.
 * This should be implemented via mixin to access the protected field.
 */
public interface LivingJumpingAccessor {
    boolean ac_isJumping();
}
