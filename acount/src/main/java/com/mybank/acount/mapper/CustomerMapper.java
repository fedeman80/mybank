package com.mybank.acount.mapper;

import com.mybank.acount.dto.CustomerDTO;
import com.mybank.acount.model.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  Customer toCustomer(CustomerDTO customerDto);

  CustomerDTO toCustomerDto(Customer customer);
}
