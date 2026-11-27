package com.mybank.acount.repository;

import com.mybank.acount.model.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
  public Boolean existsCustomersByMobileNumber(String mobileNumber);

  public Optional<Customer> findFirstByMobileNumber(String mobileNumber);
}
