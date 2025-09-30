package com.certimeter.easyadmin_microservice_asset.service;

import com.certimeter.easyadmin_microservice_asset.dto.DTOAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_asset.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_asset.exception.FailureException;
import com.certimeter.easyadmin_microservice_asset.mapper.AssetMapper;
import com.certimeter.easyadmin_microservice_asset.model.Asset;
import com.certimeter.easyadmin_microservice_asset.repository.AssetRepository;
import com.certimeter.easyadmin_microservice_asset.response.AssetStatusCountResponse;
import com.certimeter.easyadmin_microservice_asset.specification.AssetSpecification;
import com.certimeter.easyadmin_microservice_asset.utility.AssetUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;

    private final AssetMapper assetMapper;

    public DTOAsset getAssetById(Long idAsset) {

        Optional<Asset> optionalAsset = assetRepository.findById(idAsset);
        if (optionalAsset.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }

        return assetMapper.assetToDTOAsset(optionalAsset.get());
    }

    public Page<DTOAsset> listAssets(int page, int pageSize) {

        PageRequest pageRequest = PageRequest.of(page, pageSize);

        Page<Asset> assets = assetRepository.findAll(pageRequest);
        if (assets.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return assets.map(assetMapper::assetToDTOAsset);

    }

    public Page<DTOAsset> searchAssets(int page, int pageSize, String name, String type, String brand,
                                       AssetStatus status, LocalDate purchaseDate, LocalDate failureDate,
                                       LocalDate userAssignmentDate, Long fkIdUser) {

        Specification<Asset> spec = AssetSpecification.searchAssets(name, type, brand, status,
                purchaseDate, failureDate,
                userAssignmentDate, fkIdUser);

        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<Asset> assets = assetRepository.findAll(spec, pageRequest);

        if (assets.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }

        return assets.map(assetMapper::assetToDTOAsset);

    }

    public Long countAssets(){

        return assetRepository.count();

    }

    public List<DTOBasicAsset> getAllAssets(){

        return assetRepository.findAll().stream().map((assetMapper::assetTODTOBasicAsset)).collect(Collectors.toList());

    }

    public List<AssetStatusCountResponse> getAssetStatusCounts() {
        Map<AssetStatus, Long> counts = assetRepository.countAssetsByStatus()
                .stream()
                .collect(Collectors.toMap(AssetStatusCountResponse::getStatus, AssetStatusCountResponse::getCount));

        return Arrays.stream(AssetStatus.values())
                .map(status -> new AssetStatusCountResponse(status, counts.getOrDefault(status, 0L)))
                .collect(Collectors.toList());
    }


    public DTOAsset createAsset(DTOCreateAsset dtoAsset) {

        if (dtoAsset.getStatus() == null || !AssetUtility.isValidAssetStatus(dtoAsset.getStatus())) {
            throw new FailureException(ResponseEnum.INVALID_ASSET_STATUS);
        }

        Asset asset = assetRepository.save(assetMapper.dtoCreateAssetToAsset(dtoAsset));
        return assetMapper.assetToDTOAsset(asset);

    }

    public DTOAsset updateAssetById(Long idAsset, DTOAsset dtoAsset) {

        Asset asset = assetRepository.findById(idAsset).orElseThrow(() -> new FailureException(ResponseEnum.RESOURCE_NOT_FOUND));

        AssetUtility.updateAssetFields(asset, dtoAsset);

        Asset updatedAsset = assetRepository.save(asset);
        return assetMapper.assetToDTOAsset(updatedAsset);

    }

    public void deleteAssetById(Long idAsset){

        if(!assetRepository.existsById(idAsset)){
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        assetRepository.deleteById(idAsset);

    }

}

