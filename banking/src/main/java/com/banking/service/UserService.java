package com.banking.service;

import com.banking.enums.UserRole;
import com.banking.model.*;
import com.banking.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public Customer registerCustomer(String name, String email, String password, String address, String phone) {
        if (userRepository.existsByEmail(email)) throw new RuntimeException("Email already registered");
        Customer c = new Customer(name, email, passwordEncoder.encode(password), address, phone);
        return customerRepository.save(c);
    }

    public Admin registerAdmin(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) throw new RuntimeException("Email already registered");
        Admin a = new Admin(name, email, passwordEncoder.encode(password));
        return userRepository.save(a);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<Customer> findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public List<User> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    public long getTotalUsers() { return userRepository.count(); }
    public long getTotalCustomers() { return customerRepository.count(); }
}
