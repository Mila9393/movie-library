package be.movielibrary.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class SessionController {
    private final AccountService accounts;

    SessionController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/auth/register")
    ResponseEntity<AccountService.AccountView> register(@Valid @RequestBody Registration request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(
            accounts.register(request.name(), request.email(), request.password()));
    }

    @PostMapping("/auth/login")
    ResponseEntity<LoginResult> login(@Valid @RequestBody Login request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
            new LoginResult(accounts.login(request.email(), request.password())));
    }

    @GetMapping("/api/user/profile")
    ResponseEntity<AccountService.AccountView> profile(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(accounts.profile(principal.getName()));
    }

    record Registration(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 12, max = 72) String password) {}

    record Login(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 254) String password) {}
    record LoginResult(String token) {}
}
