package com.org.FastSmart.identity;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:fastmart;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.flyway.url=jdbc:h2:mem:fastmart;DB_CLOSE_DELAY=-1",
		"spring.flyway.user=sa",
		"spring.flyway.password="
})
@AutoConfigureMockMvc
class IdentityFlowTests {

	private static final Pattern REFRESH_COOKIE_PATTERN = Pattern.compile("fastmart_refresh=([^;]+)");

	@Autowired
	private MockMvc mockMvc;

	@Test
	void registrationProtectsProfileAndRotatesRefreshToken() throws Exception {
		String email = "customer-" + UUID.randomUUID() + "@example.test";
		MvcResult registration = mockMvc.perform(post("/api/v1/auth/register")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content(registrationBody(email)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.user.email").value(email))
			.andExpect(jsonPath("$.user.roles[0]").value("CUSTOMER"))
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andReturn();

		String accessToken = registration.getResponse().getContentAsString().contains("accessToken")
				? com.jayway.jsonpath.JsonPath.read(registration.getResponse().getContentAsString(), "$.accessToken")
				: "";
		String oldRefreshToken = refreshTokenFrom(registration);

		mockMvc.perform(get("/api/v1/users/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.title").value("Não autenticado"));

		mockMvc.perform(get("/api/v1/users/me").header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email));

		MvcResult refreshed = mockMvc.perform(post("/api/v1/auth/refresh")
					.with(csrf())
					.cookie(new jakarta.servlet.http.Cookie("fastmart_refresh", oldRefreshToken)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andReturn();
		String rotatedRefreshToken = refreshTokenFrom(refreshed);
		org.junit.jupiter.api.Assertions.assertNotEquals(oldRefreshToken, rotatedRefreshToken);

		mockMvc.perform(post("/api/v1/auth/refresh")
					.with(csrf())
					.cookie(new jakarta.servlet.http.Cookie("fastmart_refresh", oldRefreshToken)))
			.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/refresh")
					.with(csrf())
					.cookie(new jakarta.servlet.http.Cookie("fastmart_refresh", rotatedRefreshToken)))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void loginAndProfileUpdateWorkForTheAuthenticatedAccount() throws Exception {
		String email = "profile-" + UUID.randomUUID() + "@example.test";
		register(email);

		MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"identifier\":\"" + email + "\",\"password\":\"Strong-password-42\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.tokenType").value("Bearer"))
			.andReturn();
		String accessToken = com.jayway.jsonpath.JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");

		mockMvc.perform(patch("/api/v1/users/me")
					.with(csrf())
					.header("Authorization", "Bearer " + accessToken)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"fullName\":\"Updated Customer\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.fullName").value("Updated Customer"))
			.andExpect(jsonPath("$.email").value(email));

		mockMvc.perform(post("/api/v1/auth/login")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"identifier\":\"" + email + "\",\"password\":\"wrong-password\"}"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void logoutRevokesRefreshTokenAndClearsItsCookie() throws Exception {
		MvcResult registration = mockMvc.perform(post("/api/v1/auth/register")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content(registrationBody("logout-" + UUID.randomUUID() + "@example.test")))
			.andExpect(status().isCreated())
			.andReturn();
		String refreshToken = refreshTokenFrom(registration);

		mockMvc.perform(post("/api/v1/auth/logout")
					.with(csrf())
					.cookie(new jakarta.servlet.http.Cookie("fastmart_refresh", refreshToken)))
			.andExpect(status().isNoContent())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
					.string("Set-Cookie", containsString("Max-Age=0")));

		mockMvc.perform(post("/api/v1/auth/refresh")
					.with(csrf())
					.cookie(new jakarta.servlet.http.Cookie("fastmart_refresh", refreshToken)))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void stateChangingRequestsRequireCsrfAndRegistrationRequiresTerms() throws Exception {
		mockMvc.perform(get("/api/v1/auth/csrf"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
						.string("Set-Cookie", containsString("XSRF-TOKEN=")))
				.andExpect(jsonPath("$.token").isNotEmpty());

		mockMvc.perform(post("/api/v1/auth/register")
					.contentType(MediaType.APPLICATION_JSON)
					.content(registrationBody("csrf-" + UUID.randomUUID() + "@example.test")))
			.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/auth/register")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"fullName\":\"Customer\",\"email\":\"terms-" + UUID.randomUUID() + "@example.test\",\"password\":\"Strong-password-42\",\"acceptTerms\":false}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.title").value("Erro de validação"));
	}

	private void register(String email) throws Exception {
		mockMvc.perform(post("/api/v1/auth/register")
					.with(csrf())
					.contentType(MediaType.APPLICATION_JSON)
					.content(registrationBody(email)))
			.andExpect(status().isCreated())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
					.string("Set-Cookie", containsString("HttpOnly")))
			.andReturn();
	}

	private static String registrationBody(String email) {
		return "{\"fullName\":\"Test Customer\",\"email\":\"" + email
				+ "\",\"password\":\"Strong-password-42\",\"acceptTerms\":true}";
	}

	private static String refreshTokenFrom(MvcResult result) {
		String setCookie = result.getResponse().getHeader("Set-Cookie");
		Matcher matcher = REFRESH_COOKIE_PATTERN.matcher(setCookie == null ? "" : setCookie);
		if (!matcher.find()) {
			throw new AssertionError("Refresh cookie was not returned.");
		}
		return matcher.group(1);
	}
}
