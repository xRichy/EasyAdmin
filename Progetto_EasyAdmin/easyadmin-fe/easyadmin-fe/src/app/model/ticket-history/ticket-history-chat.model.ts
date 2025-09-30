import { PagedResponse } from "../response/paged-response.model";
import { BasicUser } from "../user/user-basic-info.model";
import { TicketHistoryMessage } from "./ticket-history-message.model";

export interface TicketHistoryChat {
    employee: PagedResponse<TicketHistoryMessage>;
    admin: PagedResponse<TicketHistoryMessage>;
}



