package be.movielibrary.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

final class AccountRequests {
    private AccountRequests() {}

    record EmailAddress(@NotBlank @Email @Size(max = 254) String email) {}

    record CurrentPassword(@NotBlank @Size(max = 254) String currentPassword) {}
}
