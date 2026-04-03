package com.epam.finaltask.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name="users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

	@Column(nullable = false)
    private String username;

	@Column(nullable = false)
    private String password;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
    private Role role;

	@OneToMany(
			mappedBy = "user",
			cascade = CascadeType.ALL,
			orphanRemoval = true
	)
    private List<Voucher> vouchers;

	@Column(name="phone_number")
    private String phoneNumber;

//    private BigDecimal balance;

	@Column(name="account_status")
    private boolean active;
}