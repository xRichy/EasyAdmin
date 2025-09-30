package com.certimeter.easyadmin_microservice_bff.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageInfo {
    private int size;
    private int number;
    private int totalElements;
    private int totalPages;
}
