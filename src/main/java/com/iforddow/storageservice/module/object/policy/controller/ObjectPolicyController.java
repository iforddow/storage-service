package com.iforddow.storageservice.module.object.policy.controller;

import com.iforddow.storageservice.module.object.policy.dto.ObjectPolicyDTO;
import com.iforddow.storageservice.module.object.policy.request.ObjectPolicyRequest;
import com.iforddow.storageservice.module.object.policy.service.ObjectPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * A controller for managing object policies in the storage service.
 *
 * @author IFD
 * @since 2026-01-19
 */
@RestController
@RequestMapping("/object-policy")
@RequiredArgsConstructor
public class ObjectPolicyController {

    private final ObjectPolicyService objectPolicyService;

    /**
     * A method to retrieve an object policy by its unique identifier.
     *
     * @param id The unique identifier of the object policy.
     * @return A ResponseEntity containing the ObjectPolicyDTO.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @GetMapping
    public ResponseEntity<ObjectPolicyDTO> getObjectPolicy(@RequestParam UUID id) {

        return ResponseEntity.ok(new ObjectPolicyDTO(objectPolicyService.getObjectPolicy(id)));
    }

    /**
     * A method to retrieve all object policies.
     *
     * @return A ResponseEntity containing a list of ObjectPolicyDTOs.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @GetMapping("/all")
    public ResponseEntity<List<ObjectPolicyDTO>> getObjectPolicies() {

        return ResponseEntity.ok(objectPolicyService.getObjectPolicies().stream().map(ObjectPolicyDTO::new).toList());
    }

    /**
     * A method to create a new object policy.
     *
     * @param objectPolicyRequest The request object containing the details of the object policy to be created.
     * @return A ResponseEntity containing the created ObjectPolicyDTO.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @PostMapping
    public ResponseEntity<ObjectPolicyDTO> addObjectPolicy(ObjectPolicyRequest objectPolicyRequest) {

        return ResponseEntity.ok(new ObjectPolicyDTO(objectPolicyService.addObjectPolicy(objectPolicyRequest)));
    }

    /**
     * A method to update an existing object policy.
     *
     * @param id The unique identifier of the object policy to be updated.
     * @param objectPolicyRequest The request object containing the updated details of the object policy.
     * @return A ResponseEntity indicating the result of the update operation.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @PatchMapping
    public ResponseEntity<?> updateObjectPolicy(@RequestParam UUID id, @RequestBody ObjectPolicyRequest objectPolicyRequest) {

        return ResponseEntity.ok(new ObjectPolicyDTO(objectPolicyService.updateObjectPolicy(id, objectPolicyRequest)));
    }

    /**
     * A method to delete an object policy by its unique identifier.
     *
     * @param id The unique identifier of the object policy to be deleted.
     * @return A ResponseEntity indicating the result of the deletion operation.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @DeleteMapping
    public ResponseEntity<?> deleteObjectPolicy(@RequestParam UUID id) {

        objectPolicyService.deleteObjectPolicy(id);

        return ResponseEntity.noContent().build();
    }
}
