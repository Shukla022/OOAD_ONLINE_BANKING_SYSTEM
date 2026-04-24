package com.banking.repository;

import com.banking.enums.LoanStatus;
import com.banking.model.LoanRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {

    List<LoanRequest> findByStatusOrderByRequestedAtDesc(LoanStatus status);

    List<LoanRequest> findByCustomer_UserIdOrderByRequestedAtDesc(Long customerUserId);
}
