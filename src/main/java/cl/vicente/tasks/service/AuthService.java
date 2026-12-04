package cl.vicente.tasks.service;

import cl.vicente.tasks.dto.LoginRequest;
import cl.vicente.tasks.dto.RegisterRequest;
import cl.vicente.tasks.dto.TokenResponse;
import cl.vicente.tasks.exception.EmailAlreadyRegisteredException;
import cl.vicente.tasks.exception.InvalidCredentialsException;
import cl.vicente.tasks.model.User;
import cl.vicente.tasks.repository.UserRepository;
import cl.vicente.tasks.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public TokenResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(email);
        }
        users.save(new User(email, encoder.encode(request.password())));
        return TokenResponse.bearer(jwtService.generateToken(email));
    }

    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = users.findByEmail(email)
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);
        return TokenResponse.bearer(jwtService.generateToken(user.getEmail()));
    }
}
