package com.flowsync.auth;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface UserRepository extends MongoRepository<User, String> {
    @Query(value = "{ '_id': ?0 }", fields = "{ 'email': 1, 'role': 1, 'enabled': 1, 'refreshSessions.familyId': 1, 'refreshSessions.expiresAt': 1 }")
    Optional<User> findForAuthenticationById(String id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByBootstrapAdminTrue();
    long countByRoleAndEnabled(com.flowsync.security.Role role, boolean enabled);
}
