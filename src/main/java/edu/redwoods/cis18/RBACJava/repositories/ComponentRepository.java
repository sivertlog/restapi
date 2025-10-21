package edu.redwoods.cis18.RBACJava.repositories;

import edu.redwoods.cis18.RBACJava.models.Component;
import org.springframework.data.repository.CrudRepository;

public interface ComponentRepository extends CrudRepository<Component, Integer> {}