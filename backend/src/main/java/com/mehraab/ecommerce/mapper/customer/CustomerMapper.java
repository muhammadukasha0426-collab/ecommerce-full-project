package com.mehraab.ecommerce.mapper.customer;

import com.mehraab.ecommerce.dto.response.customer.CustomerResponse;
import com.mehraab.ecommerce.entity.customer.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CustomerMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "active", source = "user.active")
    @Mapping(target = "emailVerified", expression = "java(customer.getUser().isEmailVerified())")
    CustomerResponse toResponse(Customer customer);
}
