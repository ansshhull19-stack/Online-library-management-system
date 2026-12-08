package com.library.service;

import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.User;

public interface AuthService {
    User authenticate(String usernameOrEmail, String plainPassword) throws ValidationException;
    User registerStudent(String fullName, String username, String email, String phone, String password, String confirmPassword)
            throws ValidationException, DuplicateRecordException;
}
