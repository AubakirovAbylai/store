package com.opencode.store.repository;

import com.opencode.store.entity.AppUser;
import com.opencode.store.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    long countByEnabledTrue();

    long countByRoleAndEnabledTrue(UserRole role);

    List<AppUser> findAllByOrderByRoleAscUsernameAsc();
}
