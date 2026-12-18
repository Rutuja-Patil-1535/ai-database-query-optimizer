package com.ai.database_project.serivce;

import com.ai.database_project.dto.AuthResponse;
import com.ai.database_project.dto.LoginRequest;
import com.ai.database_project.dto.RegisterRequest;
import com.ai.database_project.dto.UserRegiResponse;
import com.ai.database_project.exception.EmailAlreadyExistsException;
import com.ai.database_project.security.JwtService;
import com.ai.database_project.user.Role;
import com.ai.database_project.user.User;
import com.ai.database_project.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    public UserRegiResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new EmailAlreadyExistsException("Email already exist : "+request.email());
        }
        User user=User.builder()
                .name(request.name())
                .email(request.email())
                .role(Role.USER)
                .password(passwordEncoder.encode(request.password()))
                .build();
        userRepository.save(user);
        return new UserRegiResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest request){
        authenticationManager.authenticate((new UsernamePasswordAuthenticationToken(request.email(),request.password())));
        User user=userRepository.findByEmail(request.email()).orElseThrow(()->new RuntimeException("Use Not Found"));
        String token= jwtService.generateToken(user);
        return new AuthResponse(token,user.getRole());
    }

}
