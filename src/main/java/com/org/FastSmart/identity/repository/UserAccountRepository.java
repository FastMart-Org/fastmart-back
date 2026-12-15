package com.org.FastSmart.identity.repository;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.org.FastSmart.identity.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select u from UserAccount u where u.id = :id")
	Optional<UserAccount> findForUpdateById(@Param("id") UUID id);

	Optional<UserAccount> findByEmailIgnoreCaseOrPhone(String email, String phone);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByPhone(String phone);
}
