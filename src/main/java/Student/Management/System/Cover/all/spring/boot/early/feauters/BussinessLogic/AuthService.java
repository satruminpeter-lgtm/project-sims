package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.ChangePasswordRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.ForgetPasswordRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.JwtResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Auth.LoginRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.*;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.UserRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.security.CustomUserDetails;
import Student.Management.System.Cover.all.spring.boot.early.feauters.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    //injecting repositories for required classes
    final private JwtService jwtService;
    final private AuthenticationManager authenticationManager;
    final private PasswordEncoder passwordEncoder;
    final private UserRepository userRepository;
    final private EmailService emailService;



    //login
    public JwtResponse login(LoginRequest request){
        Authentication  authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword())
        );
        //Retrieve authenticated principal
        CustomUserDetails userDetails=(CustomUserDetails)authentication.getPrincipal();
        User user = userDetails.getUser();
        //check if temporary password is expired
        if (user.isTempPassword()){
            if(user.getTempPasswordExpiry() != null &&
                    LocalDateTime.now().isAfter(user.getTempPasswordExpiry())){
                throw new IllegalStateException("Temporary password expired.Please request reset");
            }

        }
        // Convert authorities to strings for JwtService
        Collection<String> roles=userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        //generate jwt token
        String token=jwtService.generateAccessToken(
                userDetails.getUsername(),roles
        );
        String refreshToken=jwtService.generateRefreshToken(
                userDetails.getUsername()
        );
        Date expirationDate = jwtService.extractExpiration(token);
        Long expireTime = expirationDate.getTime() - System.currentTimeMillis();
        return new JwtResponse( token,
                expireTime,
                roles.isEmpty() ? null : roles.iterator().next(),refreshToken);

    }


    //password temporary(handing changing passwords )
    public String changePassword(ChangePasswordRequest request){
        //Get currently logged-n user
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails=(CustomUserDetails) authentication.getPrincipal();
        User user=userDetails.getUser();
        //check if old password matches
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())){
            throw new IllegalStateException("Old password is incorrect");
        }
        //Check new + confirm
        if (!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new IllegalStateException("New password and confirm password do not match");
        }
        //Encode and update
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setTempPassword(false);
        userRepository.save(user);

    return "change password successfully done";

    }

    //password reset(forget password)
    public String requestPasswordReset(ForgetPasswordRequest request){
        //find by user email if exist
       User user=userRepository.findByEmail(request.getEmail())
               .orElseThrow(()->new IllegalStateException("user not found"));

        Student student = user.getStudent();
        Teacher teacher = user.getTeacher();
        HeadDpt headDpt = user.getHeadDpt();


        //verify name and course match
        if (!student.getFullName().equalsIgnoreCase(request.getFullName())
                ||!student.getCourse().getName().equalsIgnoreCase(request.getCourseName())){
            throw new IllegalStateException("Provided information does not match our records");
        }
        if (!teacher.getFullName().equalsIgnoreCase(request.getFullName())
                ||!teacher.getDepartment().getName().equalsIgnoreCase(request.getCourseName())){
            throw new IllegalStateException("Provided information does not match our records");
        }
        if (!headDpt.getFullName().equalsIgnoreCase(request.getFullName())
                ||!headDpt.getDepartment().getName().equalsIgnoreCase(request.getCourseName())){
            throw new IllegalStateException("Provided information does not match our records");
        }

        //Generate temporary password
        String tempPassword=generateTemporaryPassword();
        //Save as pending admin approval
        user.setPendingTempPassword(passwordEncoder.encode(tempPassword));
        user.setTempPasswordRequestedAt(LocalDateTime.now());
        user.setResetApproved(false);//must be approved by admin
        userRepository.save(user);
        //notify admin(email or dashboard alert)
        emailService.notifyAdminPasswordResetRequest(user);
        return "Password successfully reset";
    }

    private String generateTemporaryPassword() {
        return UUID.randomUUID().toString().substring(0,5);
    }

}
