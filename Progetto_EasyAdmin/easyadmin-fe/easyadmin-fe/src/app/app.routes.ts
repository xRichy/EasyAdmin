import { Routes } from '@angular/router';
import LoginPageComponent from './pages/login-page/login-page.component';
import UserPageComponent from './pages/user-page/user-page.component';
import AssetPageComponent from './pages/asset-page/asset-page.component';
import TicketPageComponent from './pages/ticket-page/ticket-page.component';
import NotFoundPageComponent from './pages/not-found-page/not-found-page.component';
import AccessDeniedPageComponent from './pages/access-denied-page/access-denied-page.component';
import { AuthGuard } from './guards/auth.guard';
import DashboardComponent from './pages/dashboard/dashboard.component';

export const routes: Routes = [
    { path: 'login', component: LoginPageComponent },
    { path: 'user', component: UserPageComponent, canActivate: [AuthGuard] },
    { path: 'asset', component: AssetPageComponent, canActivate: [AuthGuard] },
    { path: 'ticket', component: TicketPageComponent, canActivate: [AuthGuard] },
    { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
    { path: '404', component: NotFoundPageComponent },
    { path: '403', component: AccessDeniedPageComponent },
    { path: '', redirectTo: 'login', pathMatch: 'full' },
    { path: '**', redirectTo: '404' }

];
