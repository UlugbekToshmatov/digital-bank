package com.example.customer_service.mappers;

import com.example.customer_service.dtos.*;
import com.example.customer_service.entities.Customer;
import org.springframework.beans.BeanUtils;

public class CustomerMapper {

    public static Customer toEntity(CustomerRequest request, String requestFingerprint) {
        Customer customer = new Customer();
        BeanUtils.copyProperties(request, customer);
        customer.setRequestFingerprint(requestFingerprint);
//        customer.setVersion(0);
//        customer.setKycStatus(KycStatus.PENDING);
//        customer.setActive(Boolean.FALSE);

        return customer;
    }

    public static CustomerResponse toResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        BeanUtils.copyProperties(customer, response);

        return response;
    }

    public static CustomerCreatedResponse toCreateResponse(Customer customer) {
        CustomerCreatedResponse response = new CustomerCreatedResponse();
        BeanUtils.copyProperties(customer, response);

        return response;
    }

    public static CustomerKycStatusUpdateResponse toStatusUpdateResponse(Customer customer) {
        CustomerKycStatusUpdateResponse response = new CustomerKycStatusUpdateResponse();
        BeanUtils.copyProperties(customer, response);

        return response;
    }

    public static void fromUpdateRequest(CustomerUpdateRequest request, Customer customer) {
        BeanUtils.copyProperties(request, customer);
    }

}
