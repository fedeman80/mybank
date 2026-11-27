package com.mybank.acount.service;

import com.mybank.acount.dto.CustomerDTO;

/** Defines account-related service operations. */
public interface AccountsService {
  /**
   * Processes the supplied account details.
   *
   * @param account the account details to process
   */
  public void createAccounts(CustomerDTO account);

  public CustomerDTO getAccounts(String mobileNumber);

  public void updateAccounts(CustomerDTO account);

  public void deleteAccounts(String mobileNumber);
}
