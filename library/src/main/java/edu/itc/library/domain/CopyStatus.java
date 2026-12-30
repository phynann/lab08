package edu.itc.library.domain;

/**
 * Lifecycle states of a physical {@link Copy}.
 */
public enum CopyStatus {
    AVAILABLE, ON_LOAN, RESERVED, LOST, WITHDRAWN
}