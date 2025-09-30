package com.certimeter.easyadmin_microservice_bff.response;

import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.model.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> {
    private List<T> content;
    private PageInfo page;

}
