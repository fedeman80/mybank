package com.mybank.loans.mapper;

import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.model.Loans;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoansMapper {

  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)

  Loans toEntity(LoanDTO loanDTO);
  LoanDTO toDTO(Loans loan);

}
