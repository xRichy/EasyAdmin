import { Asset } from "../asset/asset.model";
import { BasicUser } from "../user/user-basic-info.model";
import { Ticket } from "./ticket.model";

export interface TicketResponse {
    ticket: Ticket;
    user: BasicUser;
    asset: Asset;
}