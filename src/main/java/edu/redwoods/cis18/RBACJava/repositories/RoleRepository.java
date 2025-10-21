package edu.redwoods.cis18.RBACJava.repositories;

import edu.redwoods.cis18.RBACJava.models.Role;
import org.springframework.data.repository.CrudRepository;

public interface RoleRepository extends CrudRepository<Role, Integer> {}