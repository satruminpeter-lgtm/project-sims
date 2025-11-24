package Student.Management.System.Cover.all.spring.boot.early.feauters.BussinessLogic;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Role;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;

    public DataSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotExist("ROLE_ADMIN");
        createRoleIfNotExist("ROLE_TEACHER");
        createRoleIfNotExist("ROLE_HOD");
        createRoleIfNotExist("ROLE_STUDENT");
    }

    private void createRoleIfNotExist(String roleName) {
        roleRepository.findByName(roleName).orElseGet(()->{
            Role role=Role.builder().name(roleName).build();
            return roleRepository.save(role);
        });
    }
}
