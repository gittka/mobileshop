package com.marketplace.user.repository;

import com.marketplace.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {

    Optional<UserProfile> findByUserId(UUID userId);

    @Query("SELECT u FROM UserProfile u WHERE u.displayName ILIKE %:query%")
    Iterable<UserProfile> searchByDisplayName(@Param("query") String query);

    boolean existsByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}