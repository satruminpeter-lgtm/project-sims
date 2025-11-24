package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt.HeadDptRequest;
import Student.Management.System.Cover.all.spring.boot.early.feauters.DTO.HeadDpt.HeadDptResponse;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Department;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.HeadDpt;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Role;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.DepartmentRepository;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.HeadDptRepository;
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
public class HeadDptService {
    private final UserRepository userRepository;
    private final HeadDptRepository headDptRepository;
    private final PasswordEncoder encoder;
    private final EmailService emailService;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;

    public HeadDptResponse createdHeadDpt(HeadDptRequest dto){
        if (userRepository.existsByEmail(dto.getEmail())){
            throw new IllegalStateException("User with the same email already exist(try new email)");
        }
        //check role
        Role roleHeadDpt=roleRepository.findByName("ROLE_HOD")
                .orElseThrow(()->new IllegalStateException("Head role is missing"));
        //create temp password
        String tempPassword= UUID.randomUUID().toString().substring(0,5);
        //user info entity
        User user= User.builder()
                .email(dto.getEmail())
                .password(encoder.encode(tempPassword))
                .roles(Set.of(roleHeadDpt))
                .enabled(true)
                .tempPassword(true)
                .tempPasswordExpiry(LocalDateTime.now().plusDays(3))
                .build();

        Department dpt=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()->new IllegalStateException("Department not found"));
        HeadDpt hd= HeadDpt.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .gender(dto.getGender())
                .department(dpt)
                .user(user)
                .build();

        // ✅ bidirectional sync
        dpt.setHeadDpt(hd);
       headDptRepository.save(hd);

        //send temporary password
        emailService.sendTemporaryPassword(dto.getEmail(),tempPassword);

        return new HeadDptResponse(
                hd.getId(),
                hd.getFullName(),
                hd.getUser().getEmail(),
                hd.getGender(),
                hd.getDepartment().getName()
        );

    }
    //-------------Reading Head Info----------
    @Transactional(readOnly = true)
    public List<HeadDptResponse> getAllHeads(){


       return headDptRepository.findAll().stream()
               .map(h->new HeadDptResponse(
                       h.getId(),
                       h.getFullName(),
                       h.getUser().getEmail(),
                       h.getGender(),
                       h.getDepartment().getName()
               ))
               .toList();
    }
    //read one head
    public HeadDptResponse getHead(Long id,String name){
        HeadDpt headDpt;
        if (id !=null){
            headDpt=headDptRepository.findById(id)
                    .orElseThrow(()->new IllegalStateException("Head not found"));
        } else if (name !=null) {
            headDpt=headDptRepository.findByFullName(name)
                    .orElseThrow(()->new IllegalStateException("Head not found"));
        }else {
            throw new IllegalArgumentException("Either ID or Name must be provided");
        }

        return new HeadDptResponse(
                headDpt.getId(),
                headDpt.getFullName(),
                headDpt.getUser().getEmail(),
                headDpt.getGender(),
                headDpt.getDepartment().getName()
        );
    }

    //update head info
    public HeadDptResponse updateHeads(Long id,HeadDptRequest dto){
        HeadDpt heads=headDptRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("User not found"));

        Department dpt=departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()->new IllegalStateException("department not found"));

        heads.setFirstName(dto.getFirstName());
        heads.setLastName(dto.getLastName());
        heads.setGender(dto.getGender());
        heads.setDepartment(dpt);

        User user=heads.getUser();
        if (user !=null){
            boolean existsEmail= userRepository.existsByEmail(dto.getEmail());
            if (existsEmail && user.getEmail().equalsIgnoreCase(dto.getEmail())){
                throw new IllegalStateException("Email already in use by another account");
            }
            user.setEmail(dto.getEmail());
        }
        headDptRepository.save(heads);
        return new HeadDptResponse(
                heads.getId(),
                heads.getFullName(),
                heads.getUser().getEmail(),
                heads.getGender(),
                heads.getDepartment().getName()
        );
    }

    //delete head info
    @Transactional
    public String deleteHead(Long id){
        HeadDpt heads=headDptRepository.findById(id)
                .orElseThrow(()->new IllegalStateException("User not found"));

        User user=heads.getUser();

        headDptRepository.delete(heads);
        if (user !=null && userRepository.existsById(user.getId())){
            userRepository.delete(user);
        }
        return "Head successfully deleted";
    }
}
