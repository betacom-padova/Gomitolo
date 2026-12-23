import { Routes } from '@angular/router';

import { Home } from './components/home/home';
import { MainLayout } from './components/main-layout/main-layout';

import { Register } from './auth/register/register';
import { Login } from './auth/login/login';
import { UserProfile } from './components/user-profile/user-profile';
import { ProductsTab } from './components/products-tab/products-tab';
import { UserManagement } from './components/user-management/user-management';
import { ManageOrders } from './components/manage-orders/manage-orders';
// import { ManageShop } from './components/manage-shop/manage-shop';

export const routes: Routes = [
  {
    path: '',
    component: MainLayout,
    children: [
      // Home page
      {
        path: '',
        redirectTo: 'home',
        pathMatch: 'full',
      },
      {
        path: 'home',
        component: Home,
      },

      // User registration page
      {
        path: 'register',
        component: Register,
      },

      // User authentication page
      {
        path: 'login',
        component: Login,
      },

      // Personal user profile page
      {
        path: 'profile',
        component: UserProfile,
      },
      {
        path: 'negozio',
        component: ProductsTab,
      },

      // Administrator user management page
      {
        path: 'manage-users',
        component: UserManagement,
      },
      {
        path: 'manage-orders',
        component: ManageOrders,
      }

      // {
      //   path: 'manage-shop',
      //   component: ManageShop,
      // }
    ],
  },
];
