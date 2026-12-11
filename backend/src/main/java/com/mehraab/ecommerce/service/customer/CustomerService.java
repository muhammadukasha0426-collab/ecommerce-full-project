package com.mehraab.ecommerce.service.customer;

import com.mehraab.ecommerce.dto.request.customer.UpdateCustomerProfileRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.customer.CustomerResponse;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    CustomerResponse getOwnProfile(Long userId);

    CustomerResponse updateOwnProfile(Long userId, UpdateCustomerProfileRequest request);

    PageResponse<CustomerResponse> listCustomers(Pageable pageable);

    CustomerResponse getCustomer(Long customerId);
}
