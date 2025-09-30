import { User } from "../user/user.model";
import { Asset } from "./asset.model";

export interface AssetResponse {
    user: User;
    asset: Asset;
}
