package com.procureflow.user;

/**
 * The four fixed roles in ProcureFlow.
 * These names must match the CHECK constraint on users.role in the database.
 */
public enum Role {
    EMPLOYEE,
    MANAGER,
    PROCUREMENT_OFFICER,
    ADMIN
}
