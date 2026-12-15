package com.org.FastSmart.catalog.repository;
import java.util.*;import org.springframework.data.jpa.repository.JpaRepository;import com.org.FastSmart.catalog.entity.Category;
public interface CategoryRepository extends JpaRepository<Category,UUID>{List<Category> findByActiveTrueAndScopeOrderByNameAsc(String scope);}
