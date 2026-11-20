package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidCredentialExection;
import com.example.emergencylink.business.util.PasswordHasher;
import com.example.emergencylink.business.validators.LoginValidator;
import com.example.emergencylink.objects.Credential;
import com.example.emergencylink.Exceptions.InvalidLoginException;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.persistence.interfaces.CredentialRepository;
import com.example.emergencylink.persistence.interfaces.UserRepository;
import com.example.emergencylink.persistence.query.UserQuery;

import java.util.List;

/**
 * Login service exists to authenticate user credentials and return a session token for application state
 */
public class LoginService {
    private final UserRepository userRepo;
    private CredentialRepository credsRepo;
    private PasswordHasher passwordHasher;
    private LoginValidator loginValidator;

    public LoginService(UserRepository userRepo, CredentialRepository credsRepo, PasswordHasher passwordHasher){
        this.credsRepo = credsRepo;
        this.userRepo = userRepo;
        this.passwordHasher = passwordHasher;
        this.loginValidator = new LoginValidator();
    }

    /**
     * Authenticates a set of username and passwords. Returns a SessionToken if the credentials were
     * validated. Throws if the credentials could not be validated.
     * @param username to check
     * @param password to check
     * @return SessionToken for valid usernames and password
     * @throws InvalidLoginException for empty username or password
     * @throws InvalidCredentialExection for all other non-successful queries
     */
    public SessionToken authenticate(String username, String password) throws InvalidLoginException, InvalidCredentialExection {

        String authFailMsg = "The Username or Password you entered is Incorrect";

        //validate user input
        loginValidator.validateOrThrow(User.FromLogin(username, password));

        Credential credential = credsRepo.getCredentialByUserName(username);
        if(credential ==null){
            throw new InvalidCredentialExection(authFailMsg);

        }

        //if username and password are correct return a token
        //otherwise throw exception
        if(passwordHasher.verify(password,credential.getSalt(),credential.getPassword()) ){
            UserQuery query = UserQuery.builder().userName(username).limit(1).build();
            List<User> matches = userRepo.find(query); //Since get(0) would be indexOutOfBounds

            // A credential with no matching user is treated like any other failed login.
            if (matches.isEmpty()) {
                throw new InvalidCredentialExection(authFailMsg);
            }
            User user = matches.get(0);
            return new SessionToken(user.getId(),user.getUserName(),user.getFirstName(), user.getLastName(),
                    user.getUserType());
        }else{
            throw new InvalidCredentialExection(authFailMsg);
        }
    }

    /**
     * Checks a password against the logged-in user's stored credentials. Used to confirm
     * sensitive actions such as deleting an incident.
     * @param token the current session (identifies whose password to check)
     * @param password what the user typed
     * @return true only if the password is correct for the session's user
     * @throws IllegalArgumentException if token is null
     */
    public boolean confirmPassword(SessionToken token, String password) {
        if (token == null) throw new IllegalArgumentException("Session Token must not be null");

        try {
            authenticate(token.getUserName(), password);
            return true;
        } catch (InvalidLoginException | InvalidCredentialExection e) {
            // empty/null input or wrong credentials: the password is not confirmed
            return false;
        }
    }
}
