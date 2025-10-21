package edu.redwoods.cis18.RBACJava.repositories;

import edu.redwoods.cis18.RBACJava.models.Permission;
import org.springframework.data.repository.CrudRepository;

public interface PermissionRepository extends CrudRepository<Permission, Integer> {}