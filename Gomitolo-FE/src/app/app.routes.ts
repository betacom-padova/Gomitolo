import { Routes } from '@angular/router';

import { Home } from './components/home/home';
import { MainLayout } from './components/main-layout/main-layout';

import { Register } from './auth/register/register';
import { Login } from './auth/login/login';
import { UserProfile } from './components/user-profile/user-profile';
import { ProductsTab } from './components/products-tab/products-tab';
import { ProductDetail } from './components/product-detail/product-detail';
import { ManageShop } from './components/manage-shop/manage-shop';
import { UserManagement } from './components/user-management/user-management';
import { Cart } from './models/cart';
import { CartComponent } from './components/cart-component/cart-component';

// Import cat component
import { CatListComponent } from './components/cat-list/cat-list';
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

      // User registration page
      {
        path: 'cart',
        component: CartComponent,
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

      {
        path: 'negozio/:id',
        component: ProductDetail,
      },
      {
        path: 'manage-shop',
        component: ManageShop,
      },

      // Administrator user management page
      {
        path: 'manage-users',
        component: UserManagement,
      },


          
      //  Vista pubblica / catalogo per i Customer
      { 
        path: 'gatti', 
        component: CatListComponent 
      },

      //  Vista di gestione amministrativa per gli Admin
      { 
        path: 'manage-cats', 
        component: CatListComponent 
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
