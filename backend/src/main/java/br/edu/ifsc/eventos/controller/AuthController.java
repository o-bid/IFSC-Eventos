package br.edu.ifsc.eventos.controller;

import br.edu.ifsc.eventos.config.JwtService;
import br.edu.ifsc.eventos.domain.AppRole;
import br.edu.ifsc.eventos.domain.AppUser;
import br.edu.ifsc.eventos.repository.AppUserRepository;
import br.edu.ifsc.eventos.repository.StudentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserRepository users; private final StudentRepository students; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthController(AppUserRepository users, StudentRepository students, PasswordEncoder encoder, JwtService jwt){this.users=users;this.students=students;this.encoder=encoder;this.jwt=jwt;}
    public record RegisterRequest(@NotBlank @Size(max=100) String name, @Email @NotBlank @Size(max=190) String email,
                                  @NotBlank @Size(min=10,max=72) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> register(@Valid @RequestBody RegisterRequest req){
        String email=req.email().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"E-mail já cadastrado");
        AppUser user=users.save(new AppUser(req.name().trim(),email,encoder.encode(req.password()),AppRole.STUDENT));
        return tokenResponse(user);
    }
    @PostMapping("/login")
    public Map<String,Object> login(@Valid @RequestBody LoginRequest req){
        AppUser user=users.findByEmailIgnoreCase(req.email().trim()).filter(AppUser::isEnabled)
          .filter(u -> encoder.matches(req.password(),u.getPasswordHash()))
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciais inválidas"));
        return tokenResponse(user);
    }
    private Map<String,Object> tokenResponse(AppUser user){
        return Map.of("accessToken",jwt.generate(user),"tokenType","Bearer","userId",user.getId(),
            "name",user.getName(),"email",user.getEmail(),"role",user.getRole().name());
    }
}
