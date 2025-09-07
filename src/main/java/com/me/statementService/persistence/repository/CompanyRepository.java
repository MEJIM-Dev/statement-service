package com.me.statementService.persistence.repository;

import com.me.statementService.persistence.entity.Company;
import com.me.statementService.persistence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
}
