package com.onlineshopping.backend.service;

import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.ShippingAddress;

import com.onlineshopping.backend.repository.ShippingAddressRepository;

@Service
public class ShippingAddressService {

    private final ShippingAddressRepository shippingAddressRepository;

    public ShippingAddressService(
            ShippingAddressRepository shippingAddressRepository) {

        this.shippingAddressRepository = shippingAddressRepository;
    }

    // Validate shipping address before payment.

    public boolean isValidAddress(ShippingAddress address) {

        if (address == null) {
            return false;
        }

        // Check required fields.

        if (isEmpty(address.getFullName()) ||
                isEmpty(address.getMobileNumber()) ||
                isEmpty(address.getAddressLine()) ||
                isEmpty(address.getCity()) ||
                isEmpty(address.getState()) ||
                isEmpty(address.getPinCode())) {

            return false;
        }

        // Validate mobile number.

        if (!address.getMobileNumber()
                .matches("[6-9][0-9]{9}")) {

            return false;
        }

        // Validate PIN code.

        if (!address.getPinCode()
                .matches("[1-9][0-9]{5}")) {

            return false;
        }

        // Check database field lengths.

        if (address.getFullName().trim().length() > 100 ||
                address.getAddressLine().trim().length() > 255 ||
                address.getCity().trim().length() > 100 ||
                address.getState().trim().length() > 100) {

            return false;
        }

        if (!isEmpty(address.getAddressType()) &&
                address.getAddressType().length() > 50) {

            return false;
        }

        return true;
    }

    // Save shipping address during order placement.

    public int saveShippingAddress(ShippingAddress address) {

        if (address == null || address.getCustomer() == null) {
            return 0;
        }

        Integer customerId =
                address.getCustomer().getCustomerID();

        if (customerId == null || customerId <= 0) {
            return 0;
        }

        if (!isValidAddress(address)) {
            return 0;
        }

        address.setFullName(address.getFullName().trim());

        address.setMobileNumber(
                address.getMobileNumber().trim());

        address.setAddressLine(
                address.getAddressLine().trim());

        address.setCity(address.getCity().trim());

        address.setState(address.getState().trim());

        address.setPinCode(address.getPinCode().trim());

        if (isEmpty(address.getAddressType())) {

            address.setAddressType("Home");
        }

        address.setShippingAddressId(null);

        ShippingAddress savedAddress =
                shippingAddressRepository.save(address);

        return savedAddress.getShippingAddressId();
    }

    // Find shipping address using ID.

    public ShippingAddress getShippingAddressById(int addressId) {

        if (addressId <= 0) {
            return null;
        }

        return shippingAddressRepository
                .findById(addressId)
                .orElse(null);
    }

    // Check empty values.

    private boolean isEmpty(String value) {

        return value == null || value.trim().isEmpty();
    }
}