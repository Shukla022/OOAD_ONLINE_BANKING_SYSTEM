package com.banking.model;

import com.banking.enums.UserRole;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Customer extends User {

    private String address;
    private String phone;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Account> accounts = new ArrayList<>();

    public Customer() {
        setRole(UserRole.CUSTOMER);
    }

    public Customer(String name, String email, String password, String address, String phone) {
        super(name, email, password, UserRole.CUSTOMER);
        this.address = address;
        this.phone = phone;
    }

    public void openAccount(Account account) {
        accounts.add(account);
        account.setCustomer(this);
    }

    // Getters and Setters
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<Account> getAccounts() { return accounts; }
    public void setAccounts(List<Account> accounts) { this.accounts = accounts; }
}
