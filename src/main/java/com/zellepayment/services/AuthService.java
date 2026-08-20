package com.zellepayment.services;

import com.zellepayment.exception.UsersException;
import com.zellepayment.model.AuthResponse;
import com.zellepayment.model.LoginRequest;
import com.zellepayment.model.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest registerRequest) throws UsersException;

    AuthResponse login(LoginRequest loginRequest) throws UsersException;
}
