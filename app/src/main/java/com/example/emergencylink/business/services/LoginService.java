package com.example.emergencylink.business.services;

import com.example.emergencylink.Exceptions.InvalidCredentialException;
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
 * Login service exists to authenticate user credentials and return a session token for application state.
 * It never returns or stores a password; the token only carries safe details about the user.
 */
public class LoginService {

    /**
     * Shown for every failed login. It is deliberately the same whether the username does not
     * exist or the password is wrong, so a failed attempt does not reveal which one it was.
     */
    private static final String AUTH_FAIL_MSG = "The Username or Password you entered is Incorrect";

    private final UserRepository userRepo;               // finds the user behind a valid login
    private final CredentialRepository credsRepo;        // holds each user's salt and hashed password
    private final PasswordHasher passwordHasher;         // checks a typed password against the stored hash
    private final LoginValidator loginValidator;         // rejects empty or missing input

    /**
     * Creates the service.
     * @param userRepo where users are looked up
     * @param credsRepo where salts and hashed passwords are looked up
     * @param passwordHasher used to check a typed password against the stored hash
     */
    public LoginService(UserRepository userRepo, CredentialRepository credsRepo, PasswordHasher passwordHasher){
        this.credsRepo = credsRepo;
        this.userRepo = userRepo;
        this.passwordHasher = passwordHasher;
        this.loginValidator = new LoginValidator();
    }

    /**
     * Authenticates a set of username and passwords. Returns a SessionToken if the credentials were
     * validated. Throws if the credentials could not be validated.
     * <p>
     * Steps: the input is validated, the stored credential for the username is loaded, the typed
     * password is checked against its salt and hash, and finally the user is loaded to build the
     * token. Any failure after the validation step throws the same "incorrect" message.
     *
     * @param username to check
     * @param password to check
     * @return SessionToken for valid usernames and password
     * @throws InvalidLoginException for empty username or password
     * @throws InvalidCredentialException for all other non-successful queries
     */
    public SessionToken authenticate(String username, String password) throws InvalidLoginException, InvalidCredentialException {

        //validate user input
        loginValidator.validateOrThrow(User.FromLogin(username, password));

        Credential credential = credsRepo.getCredentialByUserName(username);
        if(credential ==null){
            throw new InvalidCredentialException(AUTH_FAIL_MSG);

        }

        //if username and password are correct return a token
        //otherwise throw exception
        if(passwordHasher.verify(password,credential.getSalt(),credential.getPassword()) ){
            UserQuery query = UserQuery.builder().userName(username).limit(1).build();
            List<User> matches = userRepo.find(query);

            // A credential with no matching user is treated like any other failed login.
            // (Checked first, since get(0) on an empty list would throw IndexOutOfBounds.)
            if (matches.isEmpty()) {
                throw new InvalidCredentialException(AUTH_FAIL_MSG);
            }
            User user = matches.get(0);
            return new SessionToken(user.getId(),user.getUserName(),user.getFirstName(), user.getLastName(),
                    user.getUserType());
        }else{
            throw new InvalidCredentialException(AUTH_FAIL_MSG);
        }
    }
}