package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin.AdminRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.Admin.AdminResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Admin;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Role;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.AdminRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.RoleRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder  encoder;
    private final RoleRepository roleRepository;
    private final EmailService emailService;

    public AdminResponse createAdmin(AdminRequest dto){
        if (userRepository.existsByEmail(dto.getEmail())){
            throw new IllegalStateException("User with the same email already exist(try new email)");
        }
        String fullName = dto.getFirstName() + " " + dto.getLastName();
        if (adminRepository.existsByFullName(fullName)) {
            throw new IllegalStateException("User with the name already exists (try a new email)");
        }
        //check role
        Role roleAdmin=roleRepository.findByName("ROLE_ADMIN").orElseThrow(()->
                new IllegalStateException("Admin role missed"));
        //create temporary password
        String tempPassword= UUID.randomUUID().toString().substring(0,5);

        User user= User.builder()
                .email(dto.getEmail())
                .password(encoder.encode(tempPassword))
                .roles(Set.of(roleAdmin))
                .enabled(true)
                .tempPassword(true)
                .tempPasswordExpiry(LocalDateTime.now().plusDays(3))
                .build();

        Admin admin= Admin.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .gender(dto.getGender())
                .user(user)
                .build();

        adminRepository.save(admin);

        //send temporary password to admin
        emailService.sendTemporaryPassword(dto.getEmail(),tempPassword);

        return new AdminResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getGender(),
                admin.getUser().getEmail()
        );
    }
    //read admin
    @Transactional(readOnly = true)
    public AdminResponse getAdmin(Long id){
        Admin admin=adminRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Admin not found"));
        return new AdminResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getGender(),
                admin.getUser().getEmail()
        );
    }
    @Transactional(readOnly = true)
    public List<AdminResponse> getAllAdmin(){
        return adminRepository.findAll().stream()
                .map(admin -> new AdminResponse(
                        admin.getId(),
                        admin.getFullName(),
                        admin.getGender(),
                        admin.getUser().getEmail()
                ))
                .toList();
    }
    //update admin
    @Transactional
    public AdminResponse updateAdmin(Long id,AdminRequest dto){
        Admin admin=adminRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Admin not found"));

        admin.setFirstName(dto.getFirstName());
        admin.setLastName(dto.getLastName());
        admin.setGender(dto.getGender());

        User user=admin.getUser();
        if (user !=null){
            boolean existEmail= userRepository.existsByEmail(dto.getEmail());
            if (existEmail && user.getEmail().equalsIgnoreCase(dto.getEmail())){
                throw new IllegalStateException("Email already in use by another account");
            }
            user.setEmail(dto.getEmail());
        }
        adminRepository.save(admin);
        return new AdminResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getGender(),
                admin.getUser().getEmail()
        );
    }
    //delete admin
    public String deleteAdmin(Long id){
        Admin admin=adminRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("Admin not found"));
        adminRepository.delete(admin);

        User user=admin.getUser();
        if (user !=null && userRepository.existsById(user.getId())){
            userRepository.delete(user);
        }

        return "Admin Successfully deleted";
    }

    //admin approve reset password
    @Transactional
    public  String approvePassword(Long userId){
        User user=userRepository.findById(userId).orElseThrow(()->new IllegalStateException("user not found"));

        if (user.getPendingTempPassword()==null){
            throw new IllegalStateException("No pending reset request for this user");
        }
        //approve reset: apply the pending temporary password
        user.setPassword(user.getPendingTempPassword());
        user.setPendingTempPassword(null);
        user.setResetApproved(true);
        user.setResetApproved(true);
        user.setTempPassword(true);
        user.setTempPasswordExpiry(LocalDateTime.now().plusDays(3));

        userRepository.save(user);

        emailService.sendTemporaryPasswordApprove(user);

        return "Password reset approved and temporary password sent to user.";
    }

    //admin reject password reset
    @Transactional
    public String rejectPasswordReset(Long userId){
        User user=userRepository.findById(userId).orElseThrow(()->new IllegalStateException("user not found"));
        if (user.getPendingTempPassword()==null){
            throw new IllegalStateException("No pending reset request for this user");
        }
        //reject the reset request
        user.setPendingTempPassword(null);
        user.setResetApproved(false);
        user.setTempPasswordRequestedAt(null);
        userRepository.save(user);

        emailService.sendPasswordResetRejection(user);

        return "Password reset request rejected";
    }


}
