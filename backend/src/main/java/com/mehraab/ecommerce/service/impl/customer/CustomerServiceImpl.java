package com.mehraab.ecommerce.service.impl.customer;

import com.mehraab.ecommerce.dto.request.customer.UpdateCustomerProfileRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.customer.CustomerResponse;
import com.mehraab.ecommerce.entity.customer.Customer;
import com.mehraab.ecommerce.exception.ResourceNotFoundException;
import com.mehraab.ecommerce.mapper.customer.CustomerMapper;
import com.mehraab.ecommerce.repository.customer.CustomerRepository;
import com.mehraab.ecommerce.service.customer.CustomerService;
import com.mehraab.ecommerce.util.PageUtil;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private static final Set<String> ALLOWED_SORT = Set.of("createdAt", "lastActiveAt");

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getOwnProfile(Long userId) {
        Customer customer = customerRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile", userId));
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse updateOwnProfile(Long userId, UpdateCustomerProfileRequest request) {
        Customer customer = customerRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile", userId));

        if (request.firstName() != null && !request.firstName().isBlank()) {
            customer.getUser().setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            customer.getUser().setLastName(request.lastName().trim());
        }
        if (request.phone() != null) {
            customer.getUser().setPhone(request.phone().isBlank() ? null : request.phone().trim());
        }
        if (request.dateOfBirth() != null) {
            customer.setDateOfBirth(request.dateOfBirth());
        }
        if (request.gender() != null) {
            customer.setGender(request.gender().isBlank() ? null : request.gender().trim().toUpperCase());
        }
        if (request.marketingOptIn() != null) {
            customer.setMarketingOptIn(request.marketingOptIn());
        }
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> listCustomers(Pageable pageable) {
        Pageable sanitized = PageUtil.sanitize(pageable, ALLOWED_SORT, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Customer> spec = (root, query, cb) -> cb.isNull(root.get("deletedAt"));
        return PageResponse.from(customerRepository.findAll(spec, sanitized), customerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        Customer customer = customerRepository.findByIdAndDeletedAtIsNull(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
        return customerMapper.toResponse(customer);
    }
}
