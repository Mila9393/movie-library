package be.movielibrary.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.security.Principal;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import be.movielibrary.account.AccountRequests.CurrentPassword;
import be.movielibrary.account.AccountRequests.EmailAddress;

@RestController
@RequestMapping("/api/admin/accounts")
class AccountAdminController {
    private final AccountAdministration administration;

    AccountAdminController(AccountAdministration administration) {
        this.administration = administration;
    }

    @GetMapping
    ResponseEntity<AccountAdministration.AccountsPage> list(
        Principal principal, @RequestParam(defaultValue = "0") @Min(0) int page) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(administration.list(principal.getName(), page));
    }

    @PostMapping("/invitations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void invite(Principal principal, @Valid @RequestBody EmailAddress request) {
        administration.invite(principal.getName(), request.email());
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void setEnabled(Principal principal, @PathVariable long id, @Valid @RequestBody AccountStatus request) {
        administration.setEnabled(principal.getName(), id, request.enabled());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(Principal principal, @PathVariable long id, @Valid @RequestBody CurrentPassword request) {
        administration.delete(principal.getName(), id, request.currentPassword());
    }

    record AccountStatus(@NotNull Boolean enabled) {}
}
