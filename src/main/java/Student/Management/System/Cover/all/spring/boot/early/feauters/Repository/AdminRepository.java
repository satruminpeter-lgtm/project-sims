package Student.Management.System.Cover.all.spring.boot.early.feauters.Repository;

import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository< Admin,Long> {

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " +
            "FROM Admin a " +
            "WHERE CONCAT(a.firstName, ' ', a.lastName) = :fullName")
    boolean existsByFullName(@Param("fullName") String fullName);

    Optional<Admin> findByUser_Email(String email);

//    Optional<Admin> findByFullNameIgnoreCase(String fullName);

    Optional<Admin> findByUser_Roles_Name(String roleName);




}
