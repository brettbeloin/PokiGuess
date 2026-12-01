package edu.neumont.pro150.pokemon.pokiguess.controllor;

import edu.neumont.pro150.pokemon.pokiguess.data.LoginReq;
import edu.neumont.pro150.pokemon.pokiguess.data.UserRepo;
import edu.neumont.pro150.pokemon.pokiguess.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Sign in is handled by Spring Security (see SecurityConfig.formLogin): the form POSTs to
 * /account/signin, Spring checks the password and redirects to "/". There is no controller
 * method for it. This class only shows the two pages and creates new accounts.
 */
@Controller
@RequestMapping("/")
public class SignIn {

    // Spring creates these and passes them into the constructor ("dependency injection")
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public SignIn(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("")
    public String Sign(Model model) {
        return "index";
    }

    @GetMapping("/account/signup")
    public String signUp(Model model) {
        return "signup";
    }

    @PostMapping("/account/signup")
    public String doSignUp(
            @Valid @ModelAttribute LoginReq form,
            BindingResult errors, // must come RIGHT AFTER the @Valid parameter
            HttpServletRequest request,
            Model model)
            throws ServletException {
        if (errors.hasErrors()) {
            model.addAttribute("error", "Username must be 3–30 characters, password at least 8");
            return "signup";
        }

        if (userRepo.existsByUsername(form.username().trim())) {
            model.addAttribute("error", "That username is taken");
            return "signup";
        }

        userRepo.save(new User(form.username().trim(), passwordEncoder.encode(form.password()), "USER", 0));
        request.login(form.username().trim(), form.password()); // signs them in right away
        return "redirect:/game/select";
    }
}
