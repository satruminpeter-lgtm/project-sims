package Student.Management.System.Cover.all.spring.boot.early.feauters.SecurityBond;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.HeadDpt;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.HeadDptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepartmentSecurity {
    private final HeadDptRepository headDptRepository;

    public Long getLoggedInHodDepartment(){
        String emil= SecurityContextHolder.getContext().getAuthentication().getName();
        HeadDpt headDpt=headDptRepository.findByUser_Email(emil)
                .orElseThrow(()->new IllegalStateException("HOD not found"));

        return headDpt.getDepartment().getId();
    }
    public void ensureSameDepartment(Long hodDeptId, Long entityDeptId){
        if (!hodDeptId.equals(entityDeptId)){
            throw new IllegalArgumentException("Access denied: Entity does not belong to your department");
        }
    }
}
