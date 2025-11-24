package Student.Management.System.Cover.all.spring.boot.early.feauters.AppController;

import Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic.AuthService;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.ChangePasswordRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.ForgetPasswordRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.LoginRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    //handle login request
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid  @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }
    //change password
    @PostMapping("/change/password")
    public ResponseEntity<?> changePasswordTemp(@Valid @RequestBody ChangePasswordRequest request){
        return ResponseEntity.ok(authService.changePassword(request));
    }
    //handle forgotten password
    @PostMapping("/reset/password")
    public ResponseEntity<?> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request){
        return ResponseEntity.ok(authService.requestPasswordReset(request));
    }

}
