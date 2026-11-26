package edu.neumont.pro150.pokemon.pokiguess.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The fields from the sign-up form. @Valid in SignIn.doSignUp checks these rules. */
public record LoginReq(
        @NotBlank(message = "You MUST give a username") @Size(min = 3, max = 30) String username,
        @NotBlank(message = "You MUST give a password") @Size(min = 8, max = 72) String password) {}
