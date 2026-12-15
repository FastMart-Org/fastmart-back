package com.org.FastSmart.identity.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.org.FastSmart.identity.dto.ProfilePatchRequest;
import com.org.FastSmart.identity.dto.UserResponse;
import com.org.FastSmart.identity.entity.UserAccount;
import com.org.FastSmart.identity.repository.UserAccountRepository;

@Service
public class ProfileService {

	private final UserAccountRepository users;

	public ProfileService(UserAccountRepository users) {
		this.users = users;
	}

	@Transactional(readOnly = true)
	public UserResponse get(UUID userId) {
		return UserResponse.from(findAccount(userId));
	}

	@Transactional
	public UserResponse update(UUID userId, ProfilePatchRequest request) {
		UserAccount account = findAccount(userId);
		if (request.fullName() == null && request.phone() == null) {
			throw new InvalidIdentityRequestException("Indica pelo menos um campo para actualizar.");
		}
		if (request.fullName() != null) {
			if (!StringUtils.hasText(request.fullName())) {
				throw new InvalidIdentityRequestException("O nome não pode ficar vazio.");
			}
			account.setFullName(request.fullName().trim());
		}
		if (request.phone() != null) {
			String phone = request.phone().trim().replaceAll("\\s+", "");
			phone = StringUtils.hasText(phone) ? phone : null;
			if (phone == null && account.getEmail() == null) {
				throw new InvalidIdentityRequestException("A conta precisa de manter um e-mail ou telefone.");
			}
			if (phone != null && !phone.equals(account.getPhone()) && users.existsByPhone(phone)) {
				throw new IdentityConflictException("Já existe uma conta com esse telefone.");
			}
			account.setPhone(phone);
		}
		return UserResponse.from(account);
	}

	private UserAccount findAccount(UUID userId) {
		return users.findById(userId).orElseThrow(() -> new IllegalStateException("A conta autenticada já não existe."));
	}
}
