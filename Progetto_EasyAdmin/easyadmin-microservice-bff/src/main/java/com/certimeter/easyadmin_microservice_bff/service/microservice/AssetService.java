package com.certimeter.easyadmin_microservice_bff.service.microservice;

import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAllAssets;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOAssetEmployee;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOAllUsers;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.mapper.AssetMapper;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.model.PageInfo;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.TicketResponse;
import com.certimeter.easyadmin_microservice_bff.response.asset.AssetResponse;
import com.certimeter.easyadmin_microservice_bff.response.asset.AssetStatusCountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final RestTemplate restTemplateAssetMicroservice;

    private final String ASSET_SERVICE_URL = "http://localhost:8082/assets";

    private final AssetMapper assetMapper;
    private final UserMapper userMapper;


    private final UserService userService;

    public DTOAsset getAssetById(Long idAsset){

        ResponseEntity<DTOAsset> response = restTemplateAssetMicroservice.getForEntity(
                ASSET_SERVICE_URL + "/" + idAsset, DTOAsset.class
        );
        return response.getBody();

    }

    public PagedResponse<DTOAsset> searchAssets(int page, int pageSize, String name, String type, String brand,
                                                AssetStatus status, LocalDate purchaseDate, LocalDate failureDate,
                                                LocalDate userAssignmentDate, Long fkIdUser) {
        StringBuilder urlBuilder = new StringBuilder(ASSET_SERVICE_URL + "/search?page=" + page + "&pageSize=" + pageSize);

        if (name != null) urlBuilder.append("&name=").append(name);
        if (type != null) urlBuilder.append("&type=").append(type);
        if (brand != null) urlBuilder.append("&brand=").append(brand);
        if (status != null) urlBuilder.append("&status=").append(status.name());
        if (purchaseDate != null) urlBuilder.append("&purchaseDate=").append(purchaseDate);
        if (failureDate != null) urlBuilder.append("&failureDate=").append(failureDate);
        if (userAssignmentDate != null) urlBuilder.append("&userAssignmentDate=").append(userAssignmentDate);
        if (fkIdUser != null) urlBuilder.append("&fkIdUser=").append(fkIdUser);

        ResponseEntity<PagedResponse<DTOAsset>> response = restTemplateAssetMicroservice.exchange(
                urlBuilder.toString(), HttpMethod.GET, null, new ParameterizedTypeReference<PagedResponse<DTOAsset>>() {}
        );

        return response.getBody();
    }

    public Long countAssets() {

        ResponseEntity<Long> response = restTemplateAssetMicroservice.getForEntity(
                ASSET_SERVICE_URL + "/count", Long.class);

        return response.getBody();

    }

    public List<DTOAllAssets> getAllAssets(){

        ResponseEntity<List<DTOAllAssets>> response = restTemplateAssetMicroservice.exchange(
                ASSET_SERVICE_URL + "/all", HttpMethod.GET, null, new ParameterizedTypeReference<List<DTOAllAssets>>() {});

        return  response.getBody();

    }

    public List<AssetStatusCountResponse> getAssetStatusCounts(){

        ResponseEntity<List<AssetStatusCountResponse>> response = restTemplateAssetMicroservice.exchange(
                ASSET_SERVICE_URL + "/status", HttpMethod.GET, null, new ParameterizedTypeReference<List<AssetStatusCountResponse>>() {});

        return  response.getBody();

    }

    public DTOAsset createAsset(DTOCreateAsset dtoCreateAsset){

        if(dtoCreateAsset.getFkIdUser() != null){
            userService.getUserById(dtoCreateAsset.getFkIdUser());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DTOCreateAsset> entity = new HttpEntity<>(dtoCreateAsset, headers);
        return restTemplateAssetMicroservice.exchange(ASSET_SERVICE_URL, HttpMethod.POST, entity, DTOAsset.class).getBody();

    }

    public DTOAsset updateAsset(Long idAsset, DTOAsset dtoAsset){

        if(dtoAsset.getFkIdUser() != null){
            userService.getUserById(dtoAsset.getFkIdUser());
        }
        String url = ASSET_SERVICE_URL + "/" + idAsset;
        return sendRequest(HttpMethod.PATCH, url, dtoAsset).getBody();

    }

    public void deleteAssetById(Long idAsset){

        String url = ASSET_SERVICE_URL + "/" + idAsset;
        restTemplateAssetMicroservice.exchange(url, HttpMethod.DELETE, null, Void.class);

    }


    public PagedResponse<DTOAssetEmployee> getMyAssetsForEmployee(int page, int pageSize, Long idUser){
        List<DTOAsset> assets = searchAssets(page, pageSize, null, null, null, null, null, null, null, idUser).getContent();
        List<DTOAssetEmployee> assetEmployees = assets.stream().map(assetMapper::toDTOAssetEmployee).collect(Collectors.toList());

        PagedResponse<DTOAssetEmployee> response = new PagedResponse<>();
        response.setContent(assetEmployees);
        response.setPage(new PageInfo(pageSize, page, assets.size(), (int) Math.ceil((double) assets.size() / pageSize)));

        return response;
    }

    public AssetResponse getFullAssetById(Long idAsset) {

        DTOAsset asset = getAssetById(idAsset);
        DTOBasicUser user = safeGetUser(asset.getFkIdUser());
        return new AssetResponse(user, asset);

    }

    public PagedResponse<AssetResponse> searchFullAssets(int page, int pageSize, String name, String type, String brand,
                                                          AssetStatus status, LocalDate purchaseDate, LocalDate failureDate,
                                                          LocalDate userAssignmentDate, Long fkIdUser) {
        PagedResponse<DTOAsset> pagedAssets = searchAssets(page, pageSize, name, type, brand, status, purchaseDate, failureDate, userAssignmentDate, fkIdUser);

        List<AssetResponse> content = pagedAssets.getContent().stream()
                .map(asset -> {
                    DTOBasicUser user = safeGetUser(asset.getFkIdUser());
                    return new AssetResponse(user, asset);
                })
                .toList();

        return new PagedResponse<>(content, pagedAssets.getPage());
    }



    private ResponseEntity<DTOAsset> sendRequest(HttpMethod method, String url, DTOAsset dtoAsset) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DTOAsset> entity = new HttpEntity<>(dtoAsset, headers);
        return restTemplateAssetMicroservice.exchange(url, method, entity, DTOAsset.class);
    }

    private DTOBasicUser safeGetUser(Long userId) {
        try {
            return userMapper.dtoUserToDTOBasicUser(userService.getUserById(userId));
        } catch (Exception e) {
            return null;
        }
    }

}
