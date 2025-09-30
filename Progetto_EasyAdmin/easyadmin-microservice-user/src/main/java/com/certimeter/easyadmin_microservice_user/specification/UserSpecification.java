package com.certimeter.easyadmin_microservice_user.specification;

import com.certimeter.easyadmin_microservice_user.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_user.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;


public class UserSpecification {

    public static Specification<User> searchUsers(UserRoleEnum userRoleEnum, String name, String surname,
                                                  String username, String email, String phone){
        return (root, query, criteriaBuilder) ->{
            Predicate predicate = criteriaBuilder.conjunction();

            if (userRoleEnum != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("role"), userRoleEnum));
            }

            if (name != null && !name.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }

            if (surname != null && !surname.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("surname"), "%" + surname + "%"));
            }

            if (email != null && !email.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("email"), "%" + email + "%"));
            }

            if (phone != null && !phone.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("phone"), "%" + phone + "%"));
            }

            return predicate;
        };
    }
}
