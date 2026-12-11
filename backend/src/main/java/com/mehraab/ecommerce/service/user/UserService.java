package com.mehraab.ecommerce.service.user;

import com.mehraab.ecommerce.dto.request.user.CreateStaffRequest;
import com.mehraab.ecommerce.dto.request.user.UpdateStaffRequest;
import com.mehraab.ecommerce.dto.response.common.PageResponse;
import com.mehraab.ecommerce.dto.response.user.StaffResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    PageResponse<StaffResponse> listStaff(Pageable pageable);

    StaffResponse getStaff(Long id);

    StaffResponse createStaff(CreateStaffRequest request);

    StaffResponse updateStaff(Long id, UpdateStaffRequest request);
}
