package com.mybank.acount.repository;

import com.mybank.acount.model.Accounts;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountsRepository extends JpaRepository<Accounts, Long> {
  public List<Accounts> findByCustomerId(Long customerId);

  @Modifying
  @Query("delete from Accounts account where account.customerId = :customerId")
  int deleteAllByCustomerId(@Param("customerId") Long customerId);
}
