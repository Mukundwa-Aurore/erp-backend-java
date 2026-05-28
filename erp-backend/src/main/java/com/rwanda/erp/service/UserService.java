package com.rwanda.erp.service;

import com.rwanda.erp.dto.AuthResponse;
import com.rwanda.erp.dto.LoginRequest;
import com.rwanda.erp.dto.RegisterRequest;
import com.rwanda.erp.entity.Employee;
import com.rwanda.erp.entity.User;
import com.rwanda.erp.exception.BadRequestException;
import com.rwanda.erp.exception.ResourceNotFoundException;
import com.rwanda.erp.repository.EmployeeRepository;
import com.rwanda.erp.repository.UserRepository;
import com.rwanda.erp.security.JwtUtil;
import com.rwanda.erp.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public User registerUser(RegisterRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + request.getEmployeeId()));

        String username = employee.getEmail();
        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("User already exists for employee: " + username);
        }

        User user = User.builder()
                .employee(employee)
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.UserRole.valueOf(request.getRole()))
                .status(User.UserStatus.ACTIVE)
                .build();

        return userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String token = jwtUtil.generateToken(authentication);

        return AuthResponse.builder()
                .token(token)
                .username(userDetails.getUsername())
                .role(userDetails.getAuthorities().iterator().next().getAuthority())
                .build();
    }
}
