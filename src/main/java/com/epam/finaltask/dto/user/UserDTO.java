package com.epam.finaltask.dto.user;

import java.util.List;

import com.epam.finaltask.model.Voucher;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
	private String id;
	private String username;
	private String role;
	private String email;
	private List<Voucher> vouchers;
	private String phoneNumber;
	private Double balance;
	private boolean active;
}
