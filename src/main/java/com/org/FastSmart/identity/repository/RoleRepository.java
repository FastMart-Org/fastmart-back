package com.org.FastSmart.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.org.FastSmart.identity.entity.Role;

public interface RoleRepository extends JpaRepository<Role, String> {
}
