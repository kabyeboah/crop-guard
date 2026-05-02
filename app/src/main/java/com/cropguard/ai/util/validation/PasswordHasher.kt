package com.cropguard.ai.util.validation

import org.mindrot.jbcrypt.BCrypt

/**
 * Utility responsible for client-side password hashing using bcrypt.
 */
class PasswordHasher {

    /**
     * Hashes the plain-text password using bcrypt.
     */
    fun hash(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }
}

