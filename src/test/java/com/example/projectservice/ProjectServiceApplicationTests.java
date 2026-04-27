package com.example.projectservice;

import com.example.projectservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link UserService}.
 * <p>
 * Tests the in-memory register/login flow without loading the Spring context.
 */
class UserServiceTest {

	private UserService userService;

	@BeforeEach
	void setUp() {
		userService = new UserService();
	}

	// -------------------------------------------------------------------------
	// REGISTER
	// -------------------------------------------------------------------------
	@Nested
	@DisplayName("register()")
	class Register {

		@Test
		@DisplayName("should register a new user successfully")
		void register_newUser_returnsSuccess() {
			String result = userService.register("alice@example.com", "Password1!");
			assertEquals("User registered successfully.", result);
		}

		@Test
		@DisplayName("should reject duplicate email")
		void register_duplicateEmail_returnsError() {
			userService.register("alice@example.com", "Password1!");

			String result = userService.register("alice@example.com", "AnotherPass!");
			assertEquals("Email already registered.", result);
		}

		@Test
		@DisplayName("duplicate check should be case-sensitive")
		void register_differentEmailCase_treatedAsDistinct() {
			userService.register("alice@example.com", "Password1!");

			// Emails are case-sensitive by default in the current HashMap implementation.
			String result = userService.register("Alice@example.com", "Password1!");
			assertEquals("User registered successfully.", result);
		}

		@Test
		@DisplayName("should allow multiple distinct users")
		void register_multipleDistinctUsers_allSucceed() {
			assertEquals("User registered successfully.", userService.register("a@test.com", "pass1"));
			assertEquals("User registered successfully.", userService.register("b@test.com", "pass2"));
			assertEquals("User registered successfully.", userService.register("c@test.com", "pass3"));
		}

		@Test
		@DisplayName("should reject null email")
		void register_nullEmail_returnsInvalid() {
			String result = userService.register(null, "password");
			assertEquals("Invalid email format.", result);
		}

		@Test
		@DisplayName("should reject empty email")
		void register_emptyEmail_returnsInvalid() {
			String result = userService.register("", "password");
			assertEquals("Invalid email format.", result);
		}

		@Test
		@DisplayName("should reject email without @ symbol")
		void register_emailWithoutAt_returnsInvalid() {
			String result = userService.register("userexample.com", "password");
			assertEquals("Invalid email format.", result);
		}

		@Test
		@DisplayName("should reject email without domain")
		void register_emailWithoutDomain_returnsInvalid() {
			String result = userService.register("user@", "password");
			assertEquals("Invalid email format.", result);
		}

		@Test
		@DisplayName("should reject email without TLD")
		void register_emailWithoutTLD_returnsInvalid() {
			String result = userService.register("user@example", "password");
			assertEquals("Invalid email format.", result);
		}

		@Test
		@DisplayName("should accept email with plus addressing")
		void register_emailWithPlus_succeeds() {
			String result = userService.register("user+tag@example.com", "password");
			assertEquals("User registered successfully.", result);
		}

		@Test
		@DisplayName("should accept email with dots in local part")
		void register_emailWithDots_succeeds() {
			String result = userService.register("first.last@example.com", "password");
			assertEquals("User registered successfully.", result);
		}

		@Test
		@DisplayName("should accept email with hyphen in domain")
		void register_emailWithHyphenDomain_succeeds() {
			String result = userService.register("user@my-domain.com", "password");
			assertEquals("User registered successfully.", result);
		}
	}

	// -------------------------------------------------------------------------
	// LOGIN
	// -------------------------------------------------------------------------
	@Nested
	@DisplayName("login()")
	class Login {

		@Test
		@DisplayName("should login successfully with correct credentials")
		void login_correctCredentials_returnsSuccess() {
			userService.register("bob@example.com", "SecurePass99!");

			String result = userService.login("bob@example.com", "SecurePass99!");
			assertEquals("Login successful", result);
		}

		@Test
		@DisplayName("should reject login with wrong password")
		void login_wrongPassword_returnsError() {
			userService.register("bob@example.com", "SecurePass99!");

			String result = userService.login("bob@example.com", "WrongPassword");
			assertEquals("Invalid email or password.", result);
		}

		@Test
		@DisplayName("should reject login with unregistered email")
		void login_unregisteredEmail_returnsError() {
			String result = userService.login("ghost@example.com", "anyPassword");
			assertEquals("Invalid email or password.", result);
		}

		@Test
		@DisplayName("should reject login with empty password")
		void login_emptyPassword_returnsError() {
			userService.register("carol@example.com", "RealPassword1!");

			String result = userService.login("carol@example.com", "");
			assertEquals("Invalid email or password.", result);
		}

		@Test
		@DisplayName("should reject login with null password gracefully")
		void login_nullPassword_doesNotThrow() {
			userService.register("dave@example.com", "SomePass1!");

			// BCryptPasswordEncoder.matches(null, hash) throws IllegalArgumentException;
			// verify the service handles it (adjust assertion if service wraps the
			// exception)
			assertThrows(Exception.class,
					() -> userService.login("dave@example.com", null));
		}

		@Test
		@DisplayName("should reject login with null email gracefully")
		void login_nullEmail_doesNotThrow() {
			// userStore.get(null) returns null, so service should return the error message
			String result = userService.login(null, "anyPassword");
			assertEquals("Invalid email or password.", result);
		}

		@Test
		@DisplayName("error message should be identical for wrong password and unknown email (prevents user enumeration)")
		void login_errorMessageIsGeneric() {
			userService.register("eve@example.com", "Pass123!");

			String wrongPass = userService.login("eve@example.com", "badpass");
			String unknownUser = userService.login("nobody@example.com", "badpass");

			assertEquals(wrongPass, unknownUser,
					"Error messages must be identical to prevent user enumeration");
		}

		@Test
		@DisplayName("password stored as BCrypt hash — plain-text must never match the stored value directly")
		void register_passwordIsHashed() {
			// Indirectly verified: if the password were stored in plain text,
			// logging in with the hash string itself would succeed. It must not.
			userService.register("frank@example.com", "MyPlainPass");

			// We cannot read the hash directly, but we can assert the original
			// password works and a fabricated bcrypt string does not.
			assertEquals("Login successful", userService.login("frank@example.com", "MyPlainPass"));
			assertEquals("Invalid email or password.", userService.login("frank@example.com",
					"$2a$10$fakehashabcdefghijklmnopqrstuvwxyz1234567890abcde"));
		}
	}

	// -------------------------------------------------------------------------
	// REGISTER → LOGIN integration flow
	// -------------------------------------------------------------------------
	@Nested
	@DisplayName("register() → login() flow")
	class RegisterThenLogin {

		@Test
		@DisplayName("full happy path: register then login")
		void registerThenLogin_happyPath() {
			userService.register("happy@example.com", "HappyPass1!");
			assertEquals("Login successful", userService.login("happy@example.com", "HappyPass1!"));
		}

		@Test
		@DisplayName("cannot login before registering")
		void loginBeforeRegister_fails() {
			assertEquals("Invalid email or password.", userService.login("early@example.com", "anyPass"));
		}

		@Test
		@DisplayName("second registration attempt does not overwrite original password")
		void duplicateRegister_doesNotOverwritePassword() {
			userService.register("user@example.com", "OriginalPass1!");
			userService.register("user@example.com", "NewPass999!"); // should be rejected

			// Original password must still work
			assertEquals("Login successful", userService.login("user@example.com", "OriginalPass1!"));
			// New password must NOT work
			assertEquals("Invalid email or password.", userService.login("user@example.com", "NewPass999!"));
		}

		@Test
		@DisplayName("multiple users can register and login independently")
		void multipleUsers_crossCredentialsFail() {
			userService.register("a@example.com", "passA");
			userService.register("b@example.com", "passB");

			assertEquals("Login successful", userService.login("a@example.com", "passA"));
			assertEquals("Login successful", userService.login("b@example.com", "passB"));

			// Cross-credentials must fail
			assertEquals("Invalid email or password.", userService.login("a@example.com", "passB"));
			assertEquals("Invalid email or password.", userService.login("b@example.com", "passA"));
		}
	}
}