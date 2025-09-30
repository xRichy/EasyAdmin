package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAllAssets;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOAssetEmployee;
import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_bff.mapper.AssetMapper;
import com.certimeter.easyadmin_microservice_bff.response.asset.AssetResponse;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.asset.AssetStatusCountResponse;
import com.certimeter.easyadmin_microservice_bff.service.microservice.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/assets")
public class AssetController {

    private final AssetService assetService;

    private final RequestContext requestContext;

    private final AssetMapper assetMapper;

    @GetMapping("/{idAsset}")
    public ResponseEntity<AssetResponse> getAssetById(@PathVariable Long idAsset){

        AssetResponse dtoAsset = assetService.getFullAssetById(idAsset);
        return ResponseEntity.ok(dtoAsset);

    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<AssetResponse>> searchAssets(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate purchaseDate,
            @RequestParam(required = false) LocalDate failureDate,
            @RequestParam(required = false) LocalDate userAssignmentDate,
            @RequestParam(required = false) Long fkIdUser) {

        AssetStatus assetStatus = (status != null) ? AssetStatus.valueOf(status.toUpperCase()) : null;

        PagedResponse<AssetResponse> assets = assetService.searchFullAssets(
                page, pageSize, name, type, brand, assetStatus, purchaseDate, failureDate, userAssignmentDate, fkIdUser
        );

        return ResponseEntity.ok(assets);
    }

    @GetMapping("/myassets/{idUser}")
    public ResponseEntity<PagedResponse<DTOAssetEmployee>> getMyAssets(@RequestParam int page, @RequestParam int pageSize,
                                                                       @PathVariable Long idUser){

        PagedResponse<DTOAssetEmployee> assets = assetService.getMyAssetsForEmployee(page, pageSize, idUser);
        return ResponseEntity.ok(assets);

    }

    @GetMapping("/count")
    public ResponseEntity<Long> countAssets(){

        return ResponseEntity.ok(assetService.countAssets());

    }

    @GetMapping("/all")
    public ResponseEntity<List<DTOAllAssets>> getAllAssets(){

        return ResponseEntity.ok(assetService.getAllAssets());

    }

    @GetMapping("/status")
    public ResponseEntity<List<AssetStatusCountResponse>> getAssetStatusCounts(){

        return ResponseEntity.ok(assetService.getAssetStatusCounts());

    }

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(@Valid @RequestBody DTOCreateAsset dtoCreateAsset){

        DTOAsset createdAsset = assetService.createAsset(dtoCreateAsset);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AssetResponse(null,createdAsset));

    }

    @PatchMapping("/{idAsset}")
    public ResponseEntity<AssetResponse> updateAsset(@PathVariable Long idAsset,@Valid @RequestBody DTOAsset dtoAsset){

        DTOAsset updatedAsset = assetService.updateAsset(idAsset, dtoAsset);
        return ResponseEntity.ok(new AssetResponse(null,updatedAsset));

    }

    @DeleteMapping("/{idAsset}")
    public ResponseEntity<Void> deleteAssetById(@PathVariable Long idAsset){

        assetService.deleteAssetById(idAsset);
        return ResponseEntity.noContent().build();

    }



}
