package com.org.FastSmart.identity.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.org.FastSmart.identity.entity.AccountStatus;
import com.org.FastSmart.identity.entity.UserAccount;
import com.org.FastSmart.identity.repository.UserAccountRepository;

@Service
public class UserAccountDetailsService implements UserDetailsService {

	private final UserAccountRepository users;

	public UserAccountDetailsService(UserAccountRepository users) {
		this.users = users;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
		UserAccount account = users.findByEmailIgnoreCaseOrPhone(identifier, identifier)
				.filter(user -> user.getStatus() == AccountStatus.ACTIVE)
				.orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));
		return User.withUsername(account.getId().toString())
				.password(account.getPasswordHash())
				.authorities(account.getRoles().stream()
						.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName())).toList())
				.build();
	}
}
