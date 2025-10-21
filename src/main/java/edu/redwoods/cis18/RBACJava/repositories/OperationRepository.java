package edu.redwoods.cis18.RBACJava.repositories;

import edu.redwoods.cis18.RBACJava.models.Operation;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface OperationRepository extends CrudRepository<Operation, Integer> {
    Optional<Operation> findByOpRoute(String opRoute);
}