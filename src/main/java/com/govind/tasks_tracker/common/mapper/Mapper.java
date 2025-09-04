package com.govind.tasks_tracker.common.mapper;

/**
 * Simple bi-directional mapper contract.
 * Implementations should be pure and side-effect free.
 */
public interface Mapper<A, B> {
    A fromDto(B b);
    B toDto(A a);
}
