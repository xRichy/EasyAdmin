package com.certimeter.easyadmin_microservice_asset.controller;

import com.certimeter.easyadmin_microservice_asset.dto.DTOAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_asset.response.AssetStatusCountResponse;
import com.certimeter.easyadmin_microservice_asset.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @GetMapping("/assets/{idAsset}")
    public ResponseEntity<DTOAsset> getAssetById(@PathVariable Long idAsset) {

        DTOAsset dtoAsset = assetService.getAssetById(idAsset);
        return ResponseEntity.ok(dtoAsset);

    }

    @GetMapping("/assets")
    public ResponseEntity<Page<DTOAsset>> getListAssets(@RequestParam int page, @RequestParam int pageSize) {

        Page<DTOAsset> assets = assetService.listAssets(page, pageSize);
        return ResponseEntity.ok(assets);

    }

    @GetMapping("/assets/search")
    public ResponseEntity<Page<DTOAsset>> searchAssets(@RequestParam int page, @RequestParam int pageSize,
                                                       @RequestParam(required = false) String name,
                                                       @RequestParam(required = false) String type,
                                                       @RequestParam(required = false) String brand,
                                                       @RequestParam(required = false) AssetStatus status,
                                                       @RequestParam(required = false) LocalDate purchaseDate,
                                                       @RequestParam(required = false) LocalDate failureDate,
                                                       @RequestParam(required = false) LocalDate userAssignmentDate,
                                                       @RequestParam(required = false) Long fkIdUser) {

        Page<DTOAsset> assets = assetService.searchAssets(page, pageSize, name, type, brand, status, purchaseDate, failureDate, userAssignmentDate, fkIdUser);
        return ResponseEntity.ok(assets);

    }

    @GetMapping("/assets/count")
    public ResponseEntity<Long> countAssets(){

        return ResponseEntity.ok(assetService.countAssets());

    }

    @GetMapping("/assets/all")
    public ResponseEntity<List<DTOBasicAsset>> getAllAssets(){

        return ResponseEntity.ok(assetService.getAllAssets());

    }

     @GetMapping("/assets/status")
     public ResponseEntity<List<AssetStatusCountResponse>> getAssetStatusCounts(){

        return ResponseEntity.ok(assetService.getAssetStatusCounts());

     }

    @PostMapping("/assets")
    public ResponseEntity<DTOAsset> postAsset(@Valid @RequestBody DTOCreateAsset asset){

        DTOAsset newAsset = assetService.createAsset(asset);
        return ResponseEntity.ok(newAsset);

    }

    @PatchMapping("/assets/{idAsset}")
    public ResponseEntity<DTOAsset> patchAssetById(@PathVariable Long idAsset, @Valid @RequestBody DTOAsset dtoAsset){

        DTOAsset updatedAsset = assetService.updateAssetById(idAsset, dtoAsset);
        return ResponseEntity.ok(updatedAsset);

    }

    @DeleteMapping("/assets/{idAsset}")
    public ResponseEntity<Void> deleteAssetById(@PathVariable Long idAsset){

        assetService.deleteAssetById(idAsset);
        return ResponseEntity.ok(null);

    }




}
