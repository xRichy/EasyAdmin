import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PagedAssetResponse } from '../model/asset/page-asset-response.model';
import { AssetResponse } from '../model/asset/asset-response.model';
import { Asset } from '../model/asset/asset.model';
import { PagedResponse } from '../model/response/paged-response.model';
import { MyAsset } from '../model/asset/my-asset.model';
import { AllAsset } from '../model/asset/all-asset.model';
import { AssetStatusCountResponse } from '../model/asset/asset-status-count-response.model';

@Injectable({
    providedIn: 'root'
})
export class AssetService {
    private apiUrl = 'http://localhost:8080/assets';

    constructor(private http: HttpClient) { }

    getAssetById(assetId: string): Observable<AssetResponse> {
        return this.http.get<AssetResponse>(`${this.apiUrl}/${assetId}`)
    }

    getAssets(page: number, pageSize: number, filters?: any): Observable<PagedAssetResponse> {
        let params = new HttpParams()
            .set('page', page.toString())
            .set('pageSize', pageSize.toString());

        if (filters) {
            Object.keys(filters).forEach(key => {
                params = params.set(key, filters[key]);
            });
        }

        return this.http.get<PagedAssetResponse>(`${this.apiUrl}/search`, { params });
    }

    countAssets() {
        return this.http.get<number>(`${this.apiUrl}/count`)
    }

    getAllAssets() {
        return this.http.get<AllAsset>(`${this.apiUrl}/all`);
    }

    getAssetStatusCounts() {
        return this.http.get<Array<AssetStatusCountResponse>>(`${this.apiUrl}/status`);
    }

    updateAsset(asset: any): Observable<AssetResponse> {
        return this.http.patch<AssetResponse>(`${this.apiUrl}/${asset.id}`, asset);
    }

    deleteAsset(assetId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${assetId}`);
    }

    createAsset(asset: Asset): Observable<AssetResponse> {
        return this.http.post<AssetResponse>(`${this.apiUrl}`, asset);
    }

    getMyAssets(page: number, pageSize: number, userId: number): Observable<PagedResponse<MyAsset>> {
        let params = new HttpParams()
            .set('page', page.toString())
            .set('pageSize', pageSize.toString());
        return this.http.get<PagedResponse<MyAsset>>(`${this.apiUrl}/myassets/${userId}`, { params })
    }

}