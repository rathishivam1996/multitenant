//package org.shivam.service.tenant.impl;
//
//import org.shivam.model.tenant.security.EPayUserDetails;
//import org.shivam.model.tenant.security.User;
//import org.shivam.service.tenant.UserService;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//
//public class EPayUserDetailsService implements UserDetailsService {
//
//    private final UserService userService;
//
//    public EPayUserDetailsService(UserService userService) {
//        this.userService = userService;
//    }
//
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        User user = this.userService.findByUserName(username);
//
//        return new EPayUserDetails(user);
//    }
//}
