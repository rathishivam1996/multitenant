//package org.shivam.repository.tenant;
//
//import org.shivam.model.tenant.security.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Component;
//import org.springframework.stereotype.Repository;
//
//import java.util.Optional;
//
//@Component
//public interface UserRepository extends JpaRepository<User, Integer> {
//
//    @Query(value = """
//                   SELECT usr
//                   FROM User usr
//                   WHERE usr.username = :username
//                   AND usr.active = true
//                   """
//    )
//    Optional<User> findByUsername(@Param("username") String username);
//
//}
