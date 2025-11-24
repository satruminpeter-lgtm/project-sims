package Student.Management.System.Cover.all.spring.boot.early.feauters.security;


import Student.Management.System.Cover.all.spring.boot.early.feauters.Model.User;
import Student.Management.System.Cover.all.spring.boot.early.feauters.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;



    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("user not found"));
        return new CustomUserDetails(user);
    }
}
