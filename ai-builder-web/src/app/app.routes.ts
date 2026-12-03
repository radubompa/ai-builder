import { Routes } from '@angular/router';
import { Catalog } from './catalog/catalog';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'catalog' },
  { path: 'catalog', component: Catalog, title: 'Component catalog | AI Builder' },
];
