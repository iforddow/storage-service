package com.iforddow.storageservice.module.bucket.controller;

import com.iforddow.storageservice.module.bucket.dto.BucketDTO;
import com.iforddow.storageservice.module.bucket.request.BucketRequest;
import com.iforddow.storageservice.module.bucket.service.BucketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * A controller class to manage bucket-related operations.
 *
 * @author IFD
 * @since 2026-01-18
 * */
@RestController
@RequestMapping("/bucket")
@RequiredArgsConstructor
public class BucketController {

    private final BucketService bucketService;

    /**
     * A GET endpoint to retrieve all storage buckets.
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @GetMapping("/all")
    public ResponseEntity<List<BucketDTO>> getBuckets() {

        return ResponseEntity.ok(bucketService.getBuckets().stream().map(BucketDTO::new).toList());
    }

    /**
     * A GET endpoint to retrieve a storage bucket by its ID.
     *
     * @param id the UUID of the bucket
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @GetMapping
    public ResponseEntity<BucketDTO> getBucket(@RequestParam UUID id) {

        return ResponseEntity.ok(new BucketDTO(bucketService.getBucket(id)));
    }

    /**
     * A POST endpoint to add a new storage bucket.
     *
     * @param bucketRequest the request object containing bucket details
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @PostMapping
    public ResponseEntity<BucketDTO> addBucket(@RequestBody BucketRequest bucketRequest) {

        return ResponseEntity.ok(new BucketDTO(bucketService.addBucket(bucketRequest)));
    }

    /**
     * A PATCH endpoint to update an existing storage bucket.
     *
     * @param id the UUID of the bucket
     * @param bucketRequest the request object containing updated bucket details
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @PatchMapping
    public ResponseEntity<BucketDTO> updateBucket(@RequestParam UUID id, @RequestBody BucketRequest bucketRequest) {

        return ResponseEntity.ok(new BucketDTO(bucketService.updateBucket(id, bucketRequest)));
    }

    /**
     * A DELETE endpoint to delete a storage bucket.
     *
     * @param id the UUID of the bucket
     *
     * @author IFD
     * @since 2026-01-19
     * */
    @DeleteMapping
    public ResponseEntity<?> deleteBucket(@RequestParam UUID id) {
        bucketService.deleteBucket(id);

        return ResponseEntity.ok().build();
    }

}
