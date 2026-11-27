package com.mybank.acount.mapper;

import com.mybank.acount.dto.AccountsDTO;
import com.mybank.acount.model.Accounts;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountsMapper {
  @Mapping(target = "customerId", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  Accounts toEntity(AccountsDTO dto);

  AccountsDTO toDto(Accounts entity);
}
