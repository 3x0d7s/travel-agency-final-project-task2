package com.epam.finaltask.dto;

import java.util.List;

import com.epam.finaltask.model.Voucher;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
public class UserDTO {
	private final String id;
	private final String username;
	private final String password;
	private final String role;
	private final List<Voucher> vouchers;
	private final String phoneNumber;
	private final Double balance;
	private final boolean active;
}
