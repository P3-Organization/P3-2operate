package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final IUserService userService;

    public RegisterController(IUserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String phoneNumber,
            @RequestParam String email,
            @RequestParam String adminCode,
            Model model
    ) {

        String message = "";
        if (username.isBlank() || password.isBlank() || confirmPassword.isBlank() || phoneNumber.isBlank() || email.isBlank() || adminCode.isBlank()) {
            message = "Alle felter skal udfyldes";
        }
        else if (password.length() < 8 || password.length() > 32 || confirmPassword.length() < 8 || confirmPassword.length() > 32) {
            message = "Kodeord skal være mellem 8 og 32 karakterer";
        }
        else if (!password.equals(confirmPassword)) {
            message = "De to kodeord skal være ens";
        }
        else if (phoneNumber.length() != 8) {
            message = "Telefon nummer skal bestå af 8 numre";
        }
        else if (!email.contains("@")) {
            message = "Email skal indeholde et @";
        }
        else if (!adminCode.equals("1234")) {
            message = "Admin kode er forkert. Kontakt 2operate for at få en admin kode";
        } else {
            boolean success = userService.createUser(username, password, email, phoneNumber);
            if (success) {
                message = "Din bruger blev oprettet. Gå tilbage til login siden for at logge ind";
            } else {
                message = "En fejl opstod under oprettelse af din bruger. Prøv igen senere, eller kontakt en administrator.";
            }
        }
        model.addAttribute("username", username);
        model.addAttribute("phoneNumber", phoneNumber);
        model.addAttribute("email", email);
        model.addAttribute("message", message);

        return "register";
    }
}
